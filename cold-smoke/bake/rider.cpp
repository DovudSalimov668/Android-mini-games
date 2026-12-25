// Sews the rider: every garment is its own surface with its own folds, in the stance he rides in, tied to the bones that move it.
// ./rider out  -> rider.mesh.   Left foot forward. +z where he rides, +y up, +x the side his heels are on.
// Built with -DSKI he stands on two skis instead, facing +z, his left at +x -> skier.mesh
#include "common.h"
#include <map>
#include <array>
struct Fr{V o,x,y,z;V in(V p)const{V d=p-o;return{dot(d,x),dot(d,y),dot(d,z)};}};
static float uni(float a,float b,float k){float h=sat(.5f+.5f*(b-a)/k);return mixf(b,a,h)-k*h*(1-h);}
static float rbox(V p,V b,float r){V q{fabsf(p.x)-b.x+r,fabsf(p.y)-b.y+r,fabsf(p.z)-b.z+r};V m{max(q.x,0.f),max(q.y,0.f),max(q.z,0.f)};return len(m)+min(max(q.x,max(q.y,q.z)),0.f)-r;}
static float ell(V p,V r){float k=len({p.x/r.x,p.y/r.y,p.z/r.z}),l=len({p.x/(r.x*r.x),p.y/(r.y*r.y),p.z/(r.z*r.z)});return l<1e-6f?-min(r.x,min(r.y,r.z)):k*(k-1)/l;}
static float seg(V p,V a,V b,float&t){V d=b-a;t=sat(dot(p-a,d)/dot(d,d));return len(p-a-d*t);}
static float cone(V p,V a,V b,float r0,float r1){float t;float d=seg(p,a,b,t);return d-mixf(r0,r1,t);}
// ---- joints in the stance
enum{BOARD,PELVIS,SPINE,CHEST,HEAD,UAL,FAL,HAL,UAR,FAR_,HAR,THL,SHL,FTL,THR,SHR,FTR,NBONE};
#ifdef SKI
static const V AL{.108f,.150f,0},AR{-.108f,.150f,0},KL{.128f,.475f,.200f},KR{-.128f,.475f,.200f},HL{.095f,.800f,-.100f},HR{-.095f,.800f,-.100f},PV{0,.845f,-.115f},CH{0,1.130f,.050f},NK{0,1.335f,.145f},HD{0,1.475f,.212f};
static const float YAW0=PI/2,YAW=PI/2;static const V FACE{0,0,1},LEFT{1,0,0};
#ifdef YETI
static const V SL=NK+LEFT*.235f+V{0,-.085f,.010f},SR=NK-LEFT*.235f+V{0,-.085f,.010f},EL=SL+nrm(V{.44f,-.62f,.40f})*.395f,WL=EL+nrm(V{-.16f,-.12f,.90f})*.375f,ER=SR+nrm(V{-.44f,-.62f,.40f})*.395f,WR=ER+nrm(V{.16f,-.12f,.90f})*.375f;
#else
static const V SL=NK+LEFT*.178f+V{0,-.050f,-.012f},SR=NK-LEFT*.178f+V{0,-.050f,-.012f},EL=SL+nrm(V{.44f,-.62f,.40f})*.312f,WL=EL+nrm(V{-.16f,-.12f,.90f})*.285f,ER=SR+nrm(V{-.44f,-.62f,.40f})*.312f,WR=ER+nrm(V{.16f,-.12f,.90f})*.285f;
#endif
static const V HEMN{0,.86f,-.50f},HIPS{.168f,.135f,.150f},WAIST{0,-.115f,-.012f},TOE{0,-.07f,.15f};
#else
static const V AL{.050f,.135f,.265f},AR{.050f,.135f,-.265f},KL{-.185f,.455f,.345f},KR{-.165f,.445f,-.290f},HL{.085f,.725f,.095f},HR{.085f,.720f,-.095f},PV{.105f,.765f,0},CH{-.010f,1.075f,.030f},NK{-.085f,1.300f,.065f},HD{-.112f,1.440f,.098f};
static const float YAW=35*PI/180;static const V FACE{-cosf(YAW),0,sinf(YAW)},LEFT{sinf(YAW),0,cosf(YAW)};
static const V SL=NK+LEFT*.178f+V{.012f,-.050f,0},SR=NK-LEFT*.178f+V{.012f,-.050f,0},EL=SL+nrm(V{.02f,-.62f,.78f})*.285f,WL=EL+nrm(V{-.42f,-.02f,.90f})*.255f,ER=SR+nrm(V{.10f,-.70f,-.70f})*.285f,WR=ER+nrm(V{-.52f,-.10f,-.85f})*.255f;
static const float YAW0=.12f;static const V HEMN{.50f,.86f,0},HIPS{.150f,.135f,.168f},WAIST{.012f,-.115f,0},TOE{-.15f,-.07f,.01f};
#endif
static V BONE[NBONE][2];static void bones(){auto b=[&](int i,V a,V c){BONE[i][0]=a;BONE[i][1]=c;};b(BOARD,{0,0,-.6f},{0,0,.6f});b(PELVIS,PV,PV+(CH-PV)*.32f);b(SPINE,PV+(CH-PV)*.32f,CH);b(CHEST,CH,NK);b(HEAD,NK,HD+V{0,.1f,0});b(UAL,SL,EL);b(FAL,EL,WL);b(HAL,WL,WL+(WL-EL)*.45f);b(UAR,SR,ER);b(FAR_,ER,WR);b(HAR,WR,WR+(WR-ER)*.45f);b(THL,HL,KL);b(SHL,KL,AL);b(FTL,AL,AL+TOE);b(THR,HR,KR);b(SHR,KR,AR);b(FTR,AR,AR+TOE);}
// folds: ridges that run round a limb, askew and broken, with sharp valleys
static float folds(V p,float along,float ang,float wl,float amp,int s){float w=fbm3(p*9.f,2,s);float f=along/wl+.85f*w+.16f*sinf(ang+s)+.30f*sinf(ang*2+1.7f*s);float r=powf(fabsf(sinf(f*PI)),.75f);float g=sat(.62f+1.1f*noise3(p*V{7,5,7}+V{(float)s,0,0},s+3));return -amp*(1-r)*g;}
static float around(V p,V a,V b){V d=nrm(b-a),u=nrm(cross(d,V{.3f,1,.2f})),v=cross(d,u);V q=p-a;return atan2f(dot(q,u),dot(q,v));}
// ---- garments
static float torso(V p,float grow,float&t,float&l,float&f){V a=PV+WAIST;float t1,t2;float d1=seg(p,a,CH,t1),d2=seg(p,CH,NK,t2);float T=d1<d2?t1*.6f:.6f+.4f*t2;V c=d1<d2?mixv(a,CH,t1):mixv(CH,NK,t2);float y=mixf(YAW0,YAW,sst(0,.65f,T));V F{-cosf(y),0,sinf(y)},L{sinf(y),0,cosf(y)};V ax=nrm(d1<d2?CH-a:NK-CH);V q=p-c;l=dot(q,L);V ff=nrm(F-ax*dot(F,ax));f=dot(q,ff);float up=dot(q,ax);t=T;
  float A=T<.35f?mixf(.222f,.172f,sst(0,.35f,T)):T<.75f?mixf(.170f,.196f,sst(.35f,.75f,T)):mixf(.196f,.135f,sst(.75f,1,T)),B=T<.35f?mixf(.196f,.142f,sst(0,.35f,T)):T<.75f?mixf(.140f,.142f,sst(.35f,.75f,T)):mixf(.142f,.098f,sst(.75f,1,T));A+=grow;B+=grow;
  float k=sqrtf(l*l/(A*A)+f*f/(B*B)+up*up/(.10f*.10f));return(k-1)*min(A,B)*.93f;}
static float jacket(V p){float t,l,f;float d=torso(p,.012f,t,l,f);d=uni(d,len(p-SL)-.088f,.07f);d=uni(d,len(p-SR)-.088f,.07f);float tu;
  // each half of the sleeve is folded by itself, so that nothing jumps where they meet
  auto tube=[&](V A,V B,float r0,float r1,float L0,float L1,int s){float t;float d=seg(p,A,B,t),m=d-mixf(r0,r1,t);if(m>.05f)return m;float L=mixf(L0,L1,t),g=around(p,A,B),near=expf(-powf((L-.285f)/.085f,2.f)),cuff=sst(.40f,.50f,L);m+=folds(p,L,g,.036f,.012f*(.30f+.9f*near+.55f*cuff),s)+folds(p,L+.3f*p.y,g,.071f,.007f,s+5)+.005f*fbm3(p*14.f,2,s);return m;};
  auto arm=[&](V S,V E,V W,int s){return uni(tube(S,E,.078f,.066f,0,.285f,s),tube(E,W,.067f,.054f,.285f,.54f,s),.03f);};
  float a=arm(SL,EL,WL,1),b=arm(SR,ER,WR,2);d=uni(d,a,.045f);d=uni(d,b,.045f);
  // collar and the hood that hangs behind it
  float c=cone(p,NK+V{0,-.03f,0},NK+(HD-NK)*.46f,.096f,.088f);d=uni(d,c,.03f);V hd=NK-FACE*.105f+V{0,.012f,0};float h=ell(p-hd,{.112f,.070f,.112f});d=uni(d,h+.006f*noise3(p*22.f,9),.022f);
  if(d<.05f&&min(a,b)>0){float g=around(p,PV,NK),d0=d,on=sst(0,.045f,min(a,b));d+=folds(p,t*.52f+.10f*l,g,.060f,.013f*(.45f+.9f*sst(.55f,.15f,t)),11)+folds(p,t*.5f-.35f*fabsf(l),g,.11f,.010f,17)+.006f*fbm3(p*9.f,3,20);float zip=fabsf(l+.0f);if(f>0)d+=.0045f*(1-sst(.003f,.010f,zip));
    d=d0+(d-d0)*on;}
  // the hem
  float cut=dot(PV+V{0,-.050f,0}-p,nrm(HEMN))+.006f*sinf((p.z+p.x)*34.f);d=max(d,cut);
#ifdef SKI
  d=min(d,min(a,b));   // the hem is cut from the coat, not from the sleeves that hang in front of it
#endif
  (void)tu;return d;}
static float pants(V p){float d=ell(p-(PV+V{0,-.045f,0}),HIPS);auto tube=[&](V A,V B,float r0,float r1,float L0,float L1,int s){float t;float d=seg(p,A,B,t),m=d-mixf(r0,r1,t);if(m>.05f)return m;float L=mixf(L0,L1,t),g=around(p,A,B),kn=expf(-powf((L-.45f)/.10f,2.f)),low=sst(.66f,.83f,L),hip=sst(.16f,0,L);m+=folds(p,L,g,.047f,.016f*(.22f+.95f*kn+.9f*low+.7f*hip),s)+folds(p,L+.4f*p.z,g,.095f,.012f,s+7)+.007f*fbm3(p*8.f,3,s);return m;};
  auto leg=[&](V H,V K,V A,int s){return uni(tube(H,K,.106f,.092f,0,.45f,s),tube(K,A+(K-A)*.02f,.092f,.098f,.45f,.85f,s),.035f);};
  float a=leg(HL,KL,AL,31),b=leg(HR,KR,AR,37);
#ifdef SKI
  // the legs stand close together: below the crotch each keeps to its own side
  {float cut=sst(.70f,.62f,p.y),far=.05f*(1-cut);a=max(a,.007f-p.x-far);b=max(b,.007f+p.x-far);}
#endif
#ifdef SKI
  {float k=mixf(.05f,.003f,sst(.72f,.64f,p.y));d=uni(uni(d,a,k),b,k);}
#else
  d=uni(uni(d,a,.05f),b,.05f);
#endif
d=max(d,.105f-p.y);return max(d,p.y-(PV.y+.095f));}
#ifdef SKI
static Fr foot(int s){float a=PI/2;
#else
static Fr foot(int s){float a=(s?-7:16)*PI/180;
#endif
 V t{-cosf(a),0,sinf(a)};return{s?AR:AL,cross(V{0,1,0},t),{0,1,0},t};}       // z to the toes, x to his left
static float bootS(V p,int s){V q=foot(s).in(p);V K=foot(s).in(s?KR:KL);V up=nrm(K);
#ifdef SKI
  float d=cone(q,{0,-.03f,-.012f},up*.175f,.064f,.074f);
#else
  float d=cone(q,{0,-.02f,-.005f},up*.17f,.066f,.074f);
#endif
 float toe=rbox(q-V{0,-.048f,.050f},{.054f,.046f,.150f},.042f);d=uni(d,toe,.045f);float sole=rbox(q-V{0,-.088f,.048f},{.057f,.012f,.156f},.010f);d=min(uni(d,sole,.006f),sole);if(q.y>-.07f){float lace=fabsf(fmodf(fabsf(q.y*1.f+q.z*.7f)+.0f,.026f)-.013f);if(fabsf(q.x)<.030f&&q.z>.02f)d+=.004f*sst(.005f,.0f,lace)-.002f;}return d+.0015f*noise3(p*60.f,3);}
#ifdef SKI
static float bindS(V p,int s){V q=foot(s).in(p);V up=nrm(foot(s).in(s?KR:KL));float b=bootS(p,s);float toe=rbox(q-V{0,-.095f,.205f},{.036f,.026f,.036f},.012f),wing=rbox(V{fabsf(q.x)-.040f,q.y+.082f,q.z-.186f},{.010f,.012f,.022f},.006f),heel=rbox(q-V{0,-.080f,-.150f},{.031f,.038f,.050f},.014f),lever=rbox(q-V{0,-.052f,-.205f},{.017f,.010f,.036f},.006f),plate=rbox(q-V{0,-.112f,.02f},{.040f,.008f,.200f},.005f);
  auto strap=[&](V n,float at,float w){float h=dot(q,nrm(n))-at;return max(max(fabsf(b-.003f)-.0055f,fabsf(h)-w),-.075f-q.y);};float s1=strap({0,.95f,.30f},.115f,.011f),s2=strap({0,.95f,.30f},.060f,.011f),s3=strap({0,.35f,.94f},.075f,.010f);(void)up;return min(min(min(toe,wing),min(heel,min(lever,plate))),min(s1,min(s2,s3)));}
#else
static float bindS(V p,int s){V q=foot(s).in(p);V K=foot(s).in(s?KR:KL),up=nrm(K);float b=bootS(p,s);float plate=rbox(q-V{0,-.101f,.035f},{.066f,.007f,.150f},.005f);
  float t=dot(q,up);V r=q-up*t;float R=len(r);float back=max(max(fabsf(R-.085f)-.0055f,r.z+.030f),max(-.055f-t,t-.205f+.6f*fabsf(r.x)));back=max(back,-(max(fabsf(r.x)-.020f,max(.06f-t,t-.15f))));
  auto strap=[&](V n,float at,float w,float th){float h=dot(q,nrm(n))-at;return max(max(fabsf(b-.004f)-th,fabsf(h)-w),-.075f-q.y);};
  float s1=strap({0,.80f,.62f},.052f,.021f,.0085f),s2=strap({0,.05f,1},.128f,.016f,.0075f);float wing=max(max(fabsf(fabsf(q.x)-.069f)-.004f,fabsf(q.z-.01f)-.085f+.6f*(q.y+.10f)),max(-.105f-q.y,q.y-.0f));return min(min(min(plate,back),min(s1,s2)),wing);}
#endif
static float glove(V p,int s){V E=s?ER:EL,W=s?WR:WL,d=nrm(W-E);V x=nrm(cross({0,1,0},d)),y=cross(d,x);Fr f{W,x,y,d};V q=f.in(p);float c=cone(q,{0,0,-.045f},{0,0,.02f},.060f,.048f);float g=ell(q-V{0,-.004f,.065f},{.043f,.027f,.052f});
#ifdef SKI
  c=cone(q,{0,0,-.03f},{0,0,.03f},.040f,.036f);
#endif
  g=uni(g,c,.025f);for(int i=0;i<4;i++){float X=(i-1.5f)*.0205f;V a{X,-.004f,.095f},b{X*1.08f,-.026f,.133f-.004f*abs(i-1)},e{X*1.05f,-.062f,.128f};g=uni(g,min(cone(q,a,b,.0148f,.0140f),cone(q,b,e,.0140f,.0125f)),.007f);}float sx=s?-1:1;g=uni(g,cone(q,{-sx*.034f,-.012f,.045f},{-sx*.050f,-.036f,.092f},.0165f,.014f),.012f);
  if(q.z<.02f)g+=.0035f*(1-sst(.003f,.008f,fabsf(q.z+.012f)));return g+.002f*noise3(p*45.f,4)+folds(p,q.z,atan2f(q.x,q.y),.022f,.0025f,3);}
#ifdef SKI
static Fr headF(){float a=PI/2;
#else
static Fr headF(){float a=66*PI/180;
#endif
 V z=nrm(V{-cosf(a),-.10f,sinf(a)}),x=nrm(cross({0,1,0},z));return{HD,x,cross(z,x),z};}                 // z where he looks
static float helmetRaw(V q){float e=ell(q-V{0,.028f,-.012f},{.116f,.123f,.140f});return e;}
static float helmet(V p){static Fr F=headF();V q=F.in(p);float e=helmetRaw(q);float low=mixf(.044f,-.095f,sst(.062f,.012f,q.z));float d=max(e,low-q.y);float in=ell(q-V{0,.015f,-.005f},{.100f,.107f,.121f});d=max(d,-in);
  // ear pieces, a small peak, vents, a ridge
  float ear=ell(V{fabsf(q.x)-.094f,q.y+.050f,q.z+.022f},{.024f,.058f,.046f});d=uni(d,ear,.018f);float brim=max(fabsf(helmetRaw(q)-.004f)-.006f,max(fabsf(q.y-.056f)-.008f,.070f-q.z));d=uni(d,brim,.008f);
  for(int i=-1;i<=1;i++){float X=q.x-i*.042f;float v=max(rbox({X,0,fmodf(q.z+.30f,.075f)-.0375f},{.0085f,1,.024f},.008f),.075f-q.y);v=max(v,-(e+.016f));d=max(d,-v);}d-=.0022f*(1-sst(.0f,.006f,fabsf(fabsf(q.x)-.066f)))*sst(.03f,.06f,q.y);return d;}
static float strapH(V p){static Fr F=headF();V q=F.in(p);float e=helmetRaw(q);float h=q.y-.002f+.10f*(q.z);return max(max(fabsf(e-.0025f)-.0035f,fabsf(h)-.0195f),q.z-.075f);}
static float gogS(V p,bool lens){static Fr F=headF();V q=F.in(p)-V{0,-.004f,.030f};float X=q.x/.090f,Y=(q.y+.012f*(1-min(1.f,q.x*q.x/.0016f))*(q.y<0?-1:0))/.050f;float rim=powf(powf(fabsf(X),3.2f)+powf(fabsf(Y),3.2f),1/3.2f);float shell=ell(q,{.106f,.120f,.094f});
  if(lens)return max(fabsf(shell+.002f)-.0035f,max((rim-.90f)*.050f,-q.z));float out=max(fabsf(shell+.016f)-.018f,max((rim-1.04f)*.050f,-q.z+.01f));return max(out,-max((rim-.88f)*.050f,-(shell+.010f)));}
static float mask(V p){static Fr F=headF();V q=F.in(p);float h=ell(q-V{0,-.005f,.002f},{.083f,.112f,.099f});float jaw=ell(q-V{0,-.062f,.036f},{.062f,.054f,.062f});h=uni(h,jaw,.03f);float n=cone(p,NK+V{0,.0f,0},HD+V{0,-.03f,0},.078f,.074f);h=uni(h,n,.03f);h=uni(h,ell(q-V{0,-.030f,.098f},{.015f,.022f,.018f}),.02f);return h+folds(p,q.y,atan2f(q.x,q.z),.024f,.005f,8)*sst(.02f,-.03f,q.y);}
static Fr packF(){V up=nrm(NK-CH+V{.02f,0,0});V z=nrm(FACE-up*dot(FACE,up))*-1.f;return{CH+V{0,.055f,0},cross(up,z),up,z};}        // z away from his back
static float pack(V p){static Fr F=packF();V q=F.in(p);q.z-=.145f;float w=.128f-.012f*sat(q.y/.2f);float d=rbox(q-V{0,.0f,.045f},{w,.225f,.075f},.045f);float lid=rbox(q-V{0,.195f,.045f},{.112f,.050f,.078f},.035f);d=uni(d,lid,.012f);float poc=rbox(q-V{0,-.075f,.108f},{.098f,.110f,.036f},.028f);d=uni(d,poc,.010f);float sp=rbox(V{fabsf(q.x)-.128f,q.y+.115f,q.z-.045f},{.026f,.085f,.045f},.02f);d=uni(d,sp,.012f);
  if(d<.03f){d+=folds(p,q.y,atan2f(q.x,q.z),.066f,.007f,51)+.005f*fbm3(p*13.f,2,52);d+=.004f*(1-sst(.001f,.005f,fabsf(q.y-.150f)));d+=.0035f*(1-sst(.001f,.004f,fabsf(rbox(q-V{0,-.075f,.135f},{.085f,.095f,.05f},.02f))));for(float Y:{.070f,-.020f})d+=.006f*(1-sst(.008f,.014f,fabsf(q.y-Y)))*sst(.06f,.1f,fabsf(q.x));}
  return d;}
static float straps(V p){static Fr F=packF();V q=F.in(p);float t,l,f;float b=torso(p,.012f,t,l,f);b=uni(b,len(p-SL)-.088f,.07f);b=uni(b,len(p-SR)-.088f,.07f);float d=max(max(fabsf(b-.006f)-.0085f,fabsf(fabsf(q.x)-.098f+.25f*max(0.f,-q.z-.08f)*.4f)-.024f),max(-.17f-q.y,q.z-.13f));float chest=max(max(fabsf(b-.008f)-.006f,fabsf(q.y-.065f)-.0105f),max(q.z+.02f,fabsf(q.x)-.10f));float hip=max(max(fabsf(b-.006f)-.007f,fabsf(q.y+.205f)-.017f),0.f*q.z-1);
  // buckles, and ties for skis on the back
  float k=rbox(q-V{0,.0f,.0f},{9,9,9},0)*0+1;static Fr G=packF();V g=G.in(p);g.z-=.145f;float tie=rbox(V{fabsf(g.x)-.060f,g.y-.03f,g.z-.128f},{.010f,.205f,.0045f},.003f);float pull=rbox(V{fabsf(g.x)-.060f,g.y+.215f,g.z-.135f},{.007f,.055f,.0025f},.002f);return min(min(min(d,chest),min(hip,tie)),min(k,pull));}
#ifdef YETI
// all of him is one pelt: broad, shaggy, hair combed downwards
static float shag(V p){float a=0;V q{p.x*30,p.y*9,p.z*30};a+=.55f*fabsf(noise3(q,3))+.45f*fabsf(noise3(q*2.1f+V{3,1,7},5));return a;}
static float pelt(V p){float t,l,f,d=torso(p,.095f,t,l,f);d=uni(d,ell(p-(CH+V{0,.075f,-.035f}),{.375f,.250f,.270f}),.10f);d=uni(d,ell(p-(NK+V{0,-.045f,-.075f}),{.300f,.155f,.180f}),.09f);d=uni(d,ell(p-(PV+V{0,.03f,.035f}),{.300f,.270f,.270f}),.10f);for(int s=0;s<2;s++){V S=s?SR:SL,E=s?ER:EL,W=s?WR:WL,H=s?HR:HL,K=s?KR:KL,A=s?AR:AL,G=nrm(W-E);d=uni(d,ell(p-S,{.165f,.160f,.165f}),.06f);d=uni(d,uni(cone(p,S,E,.150f,.115f),uni(cone(p,E,mixv(E,W,.45f),.118f,.128f),cone(p,mixv(E,W,.45f),W,.128f,.088f),.03f),.04f),.07f);float leg=uni(cone(p,H,K,.165f,.130f),cone(p,K,A+V{0,.02f,0},.130f,.125f),.05f),cut=sst(.70f,.60f,p.y);leg=max(leg,(s?p.x:-p.x)+.010f-.06f*(1-cut));d=uni(d,leg,mixf(.07f,.003f,cut));d=uni(d,ell(p-(W+G*.085f),{.088f,.078f,.105f}),.03f);d=uni(d,ell(p-(A+V{s?-.012f:.012f,-.085f,.070f}),{.096f,.062f,.185f}),.03f);}
  Fr F=headF();V q=F.in(p);float h=ell(q-V{0,.050f,-.020f},{.150f,.178f,.160f});h=uni(h,ell(q-V{0,-.085f,.045f},{.135f,.095f,.120f}),.06f);h=uni(h,ell(q-V{0,.062f,.115f},{.112f,.030f,.045f}),.03f);d=uni(d,uni(h,cone(p,NK-V{0,.05f,0},HD,.19f,.14f),.06f),.07f);
  // the face stays bare
  float face=ell(q-V{0,-.022f,.150f},{.100f,.108f,.085f});d=max(d,-face);float hair=1-.92f*sst(.05f,.0f,fabsf(face));d=d-.036f*shag(p)*hair+.012f;return max(d,.011f-fabsf(p.x)-.05f*sst(.60f,.70f,p.y));}   // hair or not, the legs never meet
static float mug(V p){Fr F=headF();V q=F.in(p);float d=ell(q-V{0,-.022f,.080f},{.108f,.116f,.078f});
  d=uni(d,ell(q-V{0,.048f,.140f},{.078f,.016f,.024f}),.018f);d=uni(d,ell(q-V{0,-.018f,.152f},{.034f,.022f,.022f}),.018f);d=uni(d,ell(q-V{0,-.066f,.135f},{.064f,.036f,.040f}),.025f);for(int s=-1;s<2;s+=2){d=uni(d,ell(q-V{s*.062f,-.012f,.118f},{.026f,.022f,.024f}),.02f);d=max(d,-ell(q-V{s*.013f,-.026f,.172f},{.0065f,.005f,.012f}));d=max(d,-ell(q-V{s*.038f,.019f,.158f},{.020f,.015f,.017f}));}d=max(d,-ell(q-V{0,-.073f+.35f*q.x*q.x*8,.178f},{.050f,.0065f,.022f}));
  return d+.0035f*noise3(p*46.f,2)+.004f*sat(sinf(q.y*150))*sst(.03f,.06f,q.y);}
static float eyes(V p){Fr F=headF();V q=F.in(p);return min(len(q-V{.038f,.017f,.139f})-.0150f,len(q-V{-.038f,.017f,.139f})-.0150f);}
#endif
struct Out{vector<V>p,n;vector<float>ao;vector<uint8_t>mat;vector<int>t;vector<std::array<float,NBONE>>w;};

static vector<f32>UG;static V UO{-.62f,-.02f,-.92f};static const float UC=.012f;static const int UX=104,UY=140,UZ=154;       // all of him, coarsely, to find what shades what
static float allOf(V p){V q=(p-UO)*(1/UC);if(q.x<0||q.y<0||q.z<0||q.x>UX-1.01f||q.y>UY-1.01f||q.z>UZ-1.01f)return .3f;int i=q.x,j=q.y,k=q.z;float u=q.x-i,v=q.y-j,w=q.z-k;auto A=[&](int a,int b,int c){return UG[((size_t)c*UY+b)*UX+a];};return mixf(mixf(mixf(A(i,j,k),A(i+1,j,k),u),mixf(A(i,j+1,k),A(i+1,j+1,k),u),v),mixf(mixf(A(i,j,k+1),A(i+1,j,k+1),u),mixf(A(i,j+1,k+1),A(i+1,j+1,k+1),u),v),w);}
template<class F>static void sew(Out&m,F f,V a,V b,float c,int mat,vector<int>bs,float soft){int nx=(b.x-a.x)/c+2,ny=(b.y-a.y)/c+2,nz=(b.z-a.z)/c+2;vector<f32>g((size_t)nx*ny*nz);
  // coarse first: only cells near the surface are looked at closely
  const int B=6;int bx=nx/B+1,by=ny/B+1,bz=nz/B+1;
  #pragma omp parallel for schedule(dynamic,1)
  for(int k=0;k<bz;k++)for(int j=0;j<by;j++)for(int i=0;i<bx;i++){V m{a.x+(i+.5f)*B*c,a.y+(j+.5f)*B*c,a.z+(k+.5f)*B*c};float d=f(m);bool far=fabsf(d)>B*c*1.5f+.03f;for(int z=k*B;z<min(nz,k*B+B);z++)for(int y=j*B;y<min(ny,j*B+B);y++)for(int x=i*B;x<min(nx,i*B+B);x++)g[((size_t)z*ny+y)*nx+x]=far?d:f({a.x+x*c,a.y+y*c,a.z+z*c});}
  vector<int>id(g.size(),-1);int base=m.p.size();auto ix=[&](int i,int j,int k){return((size_t)k*ny+j)*nx+i;};
  for(int k=0;k<nz-1;k++)for(int j=0;j<ny-1;j++)for(int i=0;i<nx-1;i++){float v[8];int in=0;for(int q=0;q<8;q++){v[q]=g[ix(i+(q&1),j+(q>>1&1),k+(q>>2))];in+=v[q]<0;}if(in==0||in==8)continue;V s{0,0,0};int n=0;static const int E[12][2]={{0,1},{2,3},{4,5},{6,7},{0,2},{1,3},{4,6},{5,7},{0,4},{1,5},{2,6},{3,7}};for(auto&e:E){float A=v[e[0]],Bb=v[e[1]];if((A<0)==(Bb<0))continue;float t=A/(A-Bb);V P{(float)(e[0]&1),(float)(e[0]>>1&1),(float)(e[0]>>2)},Q{(float)(e[1]&1),(float)(e[1]>>1&1),(float)(e[1]>>2)};s=s+mixv(P,Q,t);n++;}id[ix(i,j,k)]=m.p.size();m.p.push_back(a+(V{(float)i,(float)j,(float)k}+s*(1.f/n))*c);}
  auto quad=[&](int a,int b,int c,int d,bool f){if(a<0||b<0||c<0||d<0)return;if(f){int q[6]={a,b,c,a,c,d};m.t.insert(m.t.end(),q,q+6);}else{int q[6]={a,c,b,a,d,c};m.t.insert(m.t.end(),q,q+6);}};
  for(int k=1;k<nz-1;k++)for(int j=1;j<ny-1;j++)for(int i=1;i<nx-1;i++){bool A=g[ix(i,j,k)]<0;if(A!=(g[ix(i+1,j,k)]<0))quad(id[ix(i,j-1,k-1)],id[ix(i,j,k-1)],id[ix(i,j,k)],id[ix(i,j-1,k)],A);if(A!=(g[ix(i,j+1,k)]<0))quad(id[ix(i-1,j,k-1)],id[ix(i-1,j,k)],id[ix(i,j,k)],id[ix(i,j,k-1)],A);if(A!=(g[ix(i,j,k+1)]<0))quad(id[ix(i-1,j-1,k)],id[ix(i,j-1,k)],id[ix(i,j,k)],id[ix(i-1,j,k)],A);}
  int n=m.p.size();m.n.resize(n);m.ao.resize(n);m.mat.resize(n,mat);m.w.resize(n);
  #pragma omp parallel for schedule(dynamic,256)
  for(int i=base;i<n;i++){V p=m.p[i];float e=c*.7f;V N=nrm({f(p+V{e,0,0})-f(p-V{e,0,0}),f(p+V{0,e,0})-f(p-V{0,e,0}),f(p+V{0,0,e})-f(p-V{0,0,e})});m.n[i]=N;Rng R(i);float open=0;const int Q=40;for(int q=0;q<Q;q++){float g=R.f()*2*PI,z=1-2*R.f(),r=sqrtf(max(0.f,1-z*z));V d=nrm(N*1.02f+V{r*cosf(g),z,r*sinf(g)});float t=.016f,v=1;while(t<.45f){float h=allOf(p+N*.004f+d*t);if(h<-.002f){v=t/.45f*.5f;break;}t+=max(.008f,h*.8f);}open+=v;}m.ao[i]=open/Q;
    auto&W=m.w[i];W.fill(0);float s=0;for(int b:bs){
#ifdef SKI
      if((mat==1
#ifdef YETI
        ||mat==0
#endif
        )&&p.y<.74f&&((p.x>0&&(b==THR||b==SHR))||(p.x<0&&(b==THL||b==SHL))))continue;
#endif
      float t;float d=seg(p,BONE[b][0],BONE[b][1],t);float rr=b==PELVIS||b==SPINE||b==CHEST?.10f:.055f;float w=1/powf(max(.012f,d-rr*.6f)+soft,5.f);W[b]=w;s+=w;}for(int b:bs)W[b]/=s;
#ifdef SKI
    if(mat==2){float k=sst(.175f,.255f,p.y);int f=p.x>0?FTL:FTR,h=p.x>0?SHL:SHR;W.fill(0);W[f]=1-k;W[h]=k;}
#endif
    }
  fprintf(stderr,"part %d: %d points\n",mat,n-base);}
#ifdef SKI
static void tube(Out&m,V a,V b,float r0,float r1,int mat,int bone){int B=m.p.size();const int S=10;V d=nrm(b-a),u=nrm(cross(d,V{.3f,.2f,1})),v=cross(d,u);std::array<float,NBONE>w;w.fill(0);w[bone]=1;for(int j=0;j<4;j++){float t=j<2?0:1,r=(j==0||j==3)?0:(j==1?r0:r1);for(int i=0;i<=S;i++){float g=i*2*PI/S;V n=u*cosf(g)+v*sinf(g);m.p.push_back(mixv(a,b,t)+n*max(r,.0004f));m.n.push_back(j==0?d*-1.f:j==3?d:n);m.ao.push_back(1);m.mat.push_back(mat);m.w.push_back(w);}}for(int j=0;j<3;j++)for(int i=0;i<S;i++){int k=B+j*(S+1)+i,q[6]={k,k+1,k+S+1,k+1,k+S+2,k+S+1};m.t.insert(m.t.end(),q,q+6);}}
static void board(Out&m){const int L=90,W=8;const float T0=-.80f,T1=.98f;auto half=[&](float z){float w=z>0?mixf(.050f,.066f,powf(min(1.f,z/.74f),2.f)):mixf(.050f,.061f,powf(min(1.f,-z/.70f),2.f));if(z>.74f)w*=powf(max(0.f,1-powf((z-.74f)/(T1-.74f),2.2f)),.5f);if(z<-.72f)w*=powf(max(0.f,1-powf((-z-.72f)/(-T0-.72f),3.f)),.5f);return w;};auto rise=[&](float z){return z>.52f?.40f*powf(z-.52f,1.6f):z<-.62f?.22f*powf(-z-.62f,1.5f):0.f;};
  for(int f=0;f<2;f++){int base=m.p.size();float X0=f?AR.x:AL.x;std::array<float,NBONE>w0;w0.fill(0);w0[f?FTR:FTL]=1;for(int s=0;s<2;s++)for(int j=0;j<=L;j++){float z=T0+(T1-T0)*j/L;for(int i=0;i<=W;i++){float u=-1+2.f*i/W,w=half(z),e=.01f;float y=rise(z)+(s?0:.017f*(1-.55f*sst(.3f,.95f,fabsf(z))))+.016f;V N=nrm({s?0:.35f*powf(fabsf(u),5.f)*(u<0?-1:1),1,-(rise(z+e)-rise(z-e))/(2*e)});m.p.push_back({X0+u*w,y,z});m.n.push_back(s?N*-1.f:N);m.ao.push_back(1);m.mat.push_back(s?12:9);m.w.push_back(w0);}}
    auto id=[&](int s,int j,int i){return base+(s*(L+1)+j)*(W+1)+i;};auto q=[&](int a,int b,int c,int d){int k[6]={a,b,c,a,c,d};m.t.insert(m.t.end(),k,k+6);};for(int j=0;j<L;j++)for(int i=0;i<W;i++){q(id(0,j,i),id(0,j+1,i),id(0,j+1,i+1),id(0,j,i+1));q(id(1,j,i),id(1,j,i+1),id(1,j+1,i+1),id(1,j+1,i));}for(int j=0;j<L;j++){q(id(0,j,0),id(1,j,0),id(1,j+1,0),id(0,j+1,0));q(id(0,j,W),id(0,j+1,W),id(1,j+1,W),id(1,j,W));}
    V H=f?WR:WL,E=f?ER:EL,g=H+nrm(H-E)*.082f+V{0,-.022f,0},d=nrm(V{(f?-1:1)*.10f,-.70f,-.62f});tube(m,g-d*.105f,g+d*.075f,.0165f,.0145f,13,f?HAR:HAL);tube(m,g+d*.07f,g+d*1.02f,.0085f,.0058f,14,f?HAR:HAL);tube(m,g+d*.935f,g+d*.955f,.030f,.046f,13,f?HAR:HAL);}}
#else
static void board(Out&m){int base=m.p.size();const int L=120,W=14;const float H=.78f;auto half=[&](float z){float a=fabsf(z);float w=.126f+.017f*powf(min(1.f,a/.60f),2.f);if(a>.60f){float u=(a-.60f)/(H-.60f);w*=powf(max(0.f,1-powf(u,2.3f)),.5f);}return w;};auto rise=[&](float z){float a=fabsf(z);return .004f*(1-min(1.f,a/.5f))+(a>.56f?.42f*powf(a-.56f,1.55f):0.f);};
  for(int s=0;s<2;s++)for(int j=0;j<=L;j++){float z=-H+2*H*j/L;z=copysignf(H*(1-powf(1-fabsf(z)/H,1.35f)),z);if(j==0)z=-H;if(j==L)z=H;for(int i=0;i<=W;i++){float u=-1+2.f*i/W;float w=half(z);float x=u*w,y=rise(z)+(s?0:.0135f)-(s?0:.004f*powf(fabsf(u),6.f))+.014f;float e=.01f;V N=nrm({s?0:.25f*powf(fabsf(u),5.f)*(u<0?-1:1),1,-(rise(z+e)-rise(z-e))/(2*e)});m.p.push_back({x,y,z});m.n.push_back(s?N*-1.f:N);m.ao.push_back(1);m.mat.push_back(s?12:9);std::array<float,NBONE>w0;w0.fill(0);w0[BOARD]=1;m.w.push_back(w0);}}
  auto id=[&](int s,int j,int i){return base+(s*(L+1)+j)*(W+1)+i;};auto q=[&](int a,int b,int c,int d){int k[6]={a,b,c,a,c,d};m.t.insert(m.t.end(),k,k+6);};for(int j=0;j<L;j++)for(int i=0;i<W;i++){q(id(0,j,i),id(0,j+1,i),id(0,j+1,i+1),id(0,j,i+1));q(id(1,j,i),id(1,j,i+1),id(1,j+1,i+1),id(1,j+1,i));}for(int j=0;j<L;j++){q(id(0,j,0),id(1,j,0),id(1,j+1,0),id(0,j+1,0));q(id(0,j,W),id(0,j+1,W),id(1,j+1,W),id(1,j,W));}
  #pragma omp parallel for
  for(int i=base;i<(int)m.p.size();i++){if(m.n[i].y<0)continue;Rng R(i);float o=0;for(int q=0;q<48;q++){float g=R.f()*2*PI,z=1-2*R.f(),r=sqrtf(max(0.f,1-z*z));V d=nrm(V{r*cosf(g),z,r*sinf(g)}+V{0,1.02f,0});float t=.03f,v=1;while(t<.5f){float h=allOf(m.p[i]+d*t);if(h<-.001f){v=0;break;}t+=max(.009f,h*.8f);}o+=v;}m.ao[i]=o/48;}}
#endif
#ifdef SKI
static const int GEAR=13;
#else
static const int GEAR=8;
#endif
int main(int c,char**v){string o=v[1];bones();UG.resize((size_t)UX*UY*UZ);
  #pragma omp parallel for schedule(dynamic,1)
  for(int k=0;k<UZ;k++)for(int j=0;j<UY;j++)for(int i=0;i<UX;i++){V p=UO+V{(float)i,(float)j,(float)k}*UC;
#ifdef YETI
    UG[((size_t)k*UY+j)*UX+i]=min(pelt(p),mug(p));continue;
#endif
    float d=min(min(jacket(p),pants(p)),min(pack(p),min(helmet(p),mask(p))));for(int s=0;s<2;s++)d=min(d,min(bootS(p,s),min(glove(p,s),bindS(p,s))));UG[((size_t)k*UY+j)*UX+i]=d;}
  
#ifdef SKI
  const V JA{-.46f,.55f,-.42f},JB{.46f,1.52f,.66f},PA{-.32f,.08f,-.38f},PB{.32f,.98f,.42f},KA{-.36f,.75f,-.52f},KB{.36f,1.60f,.36f};
#ifdef YETI
  const string NAME="/yeti";
#else
  const string NAME="/skier";
#endif

#else
  const V JA{-.50f,.55f,-.72f},JB{.34f,1.46f,.76f},PA{-.36f,.08f,-.46f},PB{.30f,.88f,.50f},KA{-.35f,.75f,-.42f},KB{.52f,1.52f,.30f};const string NAME="/rider";
#endif
  Out m;float C=c>2?atof(v[2]):.0052f;
#ifdef YETI
  sew(m,pelt,{-.74f,-.02f,-.58f},{.74f,1.78f,1.08f},C*1.35f,0,{PELVIS,SPINE,CHEST,HEAD,UAL,FAL,UAR,FAR_,THL,SHL,FTL,THR,SHR,FTR},.02f);{V a=HD-V{.21f,.21f,.21f},b=HD+V{.21f,.21f,.24f};sew(m,mug,a,b,C*.7f,10,{HEAD},.01f);sew(m,eyes,a,b,C*.45f,6,{HEAD},.01f);}
#else
  sew(m,jacket,JA,JB,C,0,{PELVIS,SPINE,CHEST,UAL,FAL,UAR,FAR_},.012f);
  sew(m,pants,PA,PB,C,1,{PELVIS,THL,SHL,THR,SHR},.012f);
  for(int s=0;s<2;s++){int F=s?FTR:FTL,S=s?SHR:SHL;V A=s?AR:AL;(void)S;sew(m,[s](V p){return bootS(p,s);},A+V{-.30f,-.14f,-.22f},A+V{.18f,.34f,.30f},C,2,{F},.01f);sew(m,[s](V p){return bindS(p,s);},A+V{-.30f,-.14f,-.27f},A+V{.18f,.34f,.30f},C*.62f,GEAR,{F},.01f);
    V W=s?WR:WL;sew(m,[s](V p){return glove(p,s);},W-V{.17f,.17f,.19f},W+V{.17f,.17f,.19f},C*.72f,3,{s?HAR:HAL},.01f);}
  V a=HD-V{.21f,.21f,.21f},b=HD+V{.21f,.21f,.21f};sew(m,helmet,a,b,C*.8f,4,{HEAD},.01f);sew(m,strapH,a,b,C*.55f,5,{HEAD},.01f);sew(m,[](V p){return gogS(p,false);},a,b,C*.55f,5,{HEAD},.01f);sew(m,[](V p){return gogS(p,true);},a,b,C*.6f,6,{HEAD},.01f);sew(m,mask,a,b,C*.9f,10,{HEAD,CHEST},.01f);
  sew(m,pack,KA,KB,C,7,{CHEST},.01f);sew(m,straps,KA,KB,C*.62f,8,{CHEST},.01f);board(m);
#endif

  FILE*f=fopen((o+NAME+".mesh").c_str(),"wb");int n=m.p.size(),t=m.t.size();fwrite(&n,4,1,f);fwrite(&t,4,1,f);fwrite(m.p.data(),12,n,f);fwrite(m.n.data(),12,n,f);fwrite(m.ao.data(),4,n,f);vector<uint8_t>bw(n*8);for(int i=0;i<n;i++){auto w=m.w[i];float s=0;int id[4];float q[4];for(int k=0;k<4;k++){int b=std::max_element(w.begin(),w.end())-w.begin();id[k]=b;q[k]=w[b];s+=w[b];w[b]=-1;}int r=255;for(int k=3;k>=0;k--){int x=k?(int)(max(0.f,q[k])/s*255+.5f):r;r-=x;bw[i*8+k]=max(0.f,q[k])>0||k==0?id[k]:0;bw[i*8+4+k]=x;}}fwrite(bw.data(),1,bw.size(),f);fwrite(m.mat.data(),1,n,f);fwrite(m.t.data(),4,t,f);fclose(f);
  f=fopen((o+NAME+".json").c_str(),"w");fprintf(f,"{\"bones\":[");for(int i=0;i<NBONE;i++)fprintf(f,"%s[[%f,%f,%f],[%f,%f,%f]]",i?",":"",BONE[i][0].x,BONE[i][0].y,BONE[i][0].z,BONE[i][1].x,BONE[i][1].y,BONE[i][1].z);fprintf(f,"]}\n");fclose(f);printf("%d points %d triangles\n",n,t/3);}
