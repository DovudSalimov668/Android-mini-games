// Paints everything that is too far away to move: the sky, the high thin cloud, the sea of cloud below and the ranges that stand in it.
// ./sky out scale [clear|evening|night|snowfall]   -> sky.f32 (rgb, W x HH, elevation E0..E1), dome.f32 (rgb 256 x 128, all directions), light.json
#include "common.h"
const V BR{5.80e-6f,13.56e-6f,33.1e-6f},BO{.65e-6f,1.88e-6f,.085e-6f};static float BM=3.4e-6f,SUNX=1;const float RG=6360e3f,RT=6440e3f,G=.77f,EYE=2850;
const float E0=-46*PI/180,E1=40*PI/180;const V SUN=sunDir();
static V vexp(V a){return{expf(-a.x),expf(-a.y),expf(-a.z)};}
static float ray(V o,V d,float R){float b=dot(o,d),c=dot(o,o)-R*R,D=b*b-c;return D<0?-1:-b+sqrtf(D);}
static V tau(V p,V d,int n){float L=ray(p,d,RT),s=L/n;V t{0,0,0};for(int i=0;i<n;i++){V q=p+d*((i+.5f)*s);float h=len(q)-RG;float r=expf(-h/8000),m=expf(-h/1200),o=max(0.f,1-fabsf(h-25e3f)/15e3f);t=t+(BR*r+V{BM*1.1f,BM*1.1f,BM*1.1f}*m+BO*o)*s;}return t;}
static float hg(float c,float g){return(1-g*g)/(4*PI*powf(1+g*g-2*g*c,1.5f));}
static V airlight(V d,float far=1e9){V o{0,RG+EYE,0};float L=ray(o,d,RT);V og=o;float b=dot(og,d),c=dot(og,og)-RG*RG,D=b*b-c;if(D>0&&-b-sqrtf(D)>0)L=min(L,-b-sqrtf(D));L=min(L,far);const int n=40;V T{0,0,0},r{0,0,0};float c0=dot(d,SUN),pr=3/(16*PI)*(1+c0*c0),pm=hg(c0,G);float a=0;for(int i=0;i<n;i++){float e=powf((i+1.f)/n,2.f)*L,s=e-a,t=a+s*.5f;a=e;V p=o+d*t;float h=max(0.f,len(p)-RG),R=expf(-h/8000),M=expf(-h/1200);V be=BR*R+V{BM,BM,BM}*(1.1f*M);T=T+be*(s*.5f);
    V Ts=vexp(tau(p,SUN,12)*SUNX+T);V ms=(BR*R+V{BM,BM,BM}*M)*(1/(4*PI));V sc=BR*(R*pr)+V{BM,BM,BM}*(M*pm);
    r=r+(sc*Ts+ms*vexp(T)*V{.17f,.20f,.24f}*(1.f))*s;T=T+be*(s*.5f);}return r;}
// a tile of cloud noise: soft lumps with round tops
const int TN=128;static vector<f32>tile;
static float worl(V p,int per,int s){int i=floorf(p.x),j=floorf(p.y),k=floorf(p.z);float b=9;for(int a=-1;a<2;a++)for(int c=-1;c<2;c++)for(int e=-1;e<2;e++){auto w=[&](int q){return((q%per)+per)%per;};uint32_t h=hsh3(w(i+a)+s*57,w(j+c),w(k+e));V q{i+a+h01(h),j+c+h01(hsh(h)),k+e+h01(hsh(h^77))};V d=q-p;b=min(b,dot(d,d));}return 1-min(1.f,sqrtf(b));}
static void makeTile(){tile.resize(TN*TN*TN);
  #pragma omp parallel for
  for(int k=0;k<TN;k++)for(int j=0;j<TN;j++)for(int i=0;i<TN;i++){V p{i/(float)TN,j/(float)TN,k/(float)TN};tile[(k*TN+j)*TN+i]=.52f*worl(p*4,4,1)+.27f*worl(p*9,9,2)+.14f*worl(p*19,19,3)+.07f*worl(p*37,37,4);}}
static float til(float x,float y,float z){x=(x-floorf(x))*TN;y=(y-floorf(y))*TN;z=(z-floorf(z))*TN;int i=x,j=y,k=z;float u=x-i,v=y-j,w=z-k;const int m=TN-1;i&=m;j&=m;k&=m;int I=(i+1)&m,J=(j+1)&m,K=(k+1)&m;auto A=[&](int a,int b,int c){return tile[(c*TN+b)*TN+a];};return mixf(mixf(mixf(A(i,j,k),A(I,j,k),u),mixf(A(i,J,k),A(I,J,k),u),v),mixf(mixf(A(i,j,K),A(I,j,K),u),mixf(A(i,J,K),A(I,J,K),u),v),w);}
static float topOf(float x,float z){float a=fbm2(x*.00011f,z*.00011f,3,200),b=fbm2(x*.0005f+a,z*.0005f,2,210);return 1890+190*a+95*b;}
static float dens(float x,float y,float z,float top,float dist){float h=(top-y)/170;if(h<-1.3f)return 0;float n=til(x/2600,y/2600,z/2600)*.72f+(dist<26000?til(x/690+.3f,y/690,z/690)*.28f:.15f);return sat((h+ (n-.46f)*3.4f)*1.1f)*.030f;}
static float range(float x,float z,int o){float m=sst(.02f,.55f,fbm2(x*.000022f+3.1f,z*.000022f+.7f,2,300)+.18f)*sst(19000,36000,sqrtf(x*x+z*z));if(m<=0)return 0;float r=ridge2(x*.000115f,z*.000115f,o,310,.47f);return 700+m*(2050*r-350);}
int main(int c,char**v){string out=v[1];float sc=c>2?atof(v[2]):1;int W=8192*sc,HH=W*(E1-E0)/(2*PI);HH=(HH+3)/4*4;string kind=c>3?v[3]:"clear";bool night=kind=="night",dusk=kind=="evening",storm=kind=="snowfall";if(dusk){SUNX=2.9f;BM=7.5e-6f;}makeTile();
  const int DW=256,DH=128;vector<V>dome(DW*DH);
  #pragma omp parallel for schedule(dynamic,2)
  for(int j=0;j<DH;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH,a=(i+.5f)*2*PI/DW-PI;dome[j*DW+i]=airlight({sinf(a)*cosf(e),sinf(max(e,-.02f)),cosf(a)*cosf(e)});}
  V o{0,RG+EYE,0};V sunT=vexp(tau(o,SUN,64)*SUNX);
  if(night){sunT=V{.56f,.72f,1.f}*.55f;for(V&x:dome){float l=(x.x+x.y+x.z)/3;x=(x*.35f+V{l*.30f,l*.52f,l*1.25f}*.65f)*.20f;}}
  if(dusk){sunT=sunT*1.25f;for(int j=0;j<DH;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH;V&x=dome[j*DW+i];float l=(x.x+x.y+x.z)/3;float a=(i+.5f)*2*PI/DW-PI,to=.5f+.5f*cosf(a-SUN_AZ),low=expf(-max(e,0.f)/.17f);x=x*V{1.f,.90f,.86f}+V{.55f,.22f,.62f}*(l*.55f*sst(.02f,.35f,e)*(1-sst(.5f,1.3f,e)))+V{1.f,.40f,.115f}*(low*(.016f+.085f*powf(to,3.f)))+V{.60f,.18f,.30f}*(expf(-powf((e-.24f)/.17f,2.f))*(.010f+.020f*to));}}
  if(storm){sunT=V{.30f,.31f,.325f};for(int j=0;j<DH;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH,a=(i+.5f)*2*PI/DW-PI;V d{sinf(a)*cosf(e),sinf(e),cosf(a)*cosf(e)};float g=.115f+.055f*sat(d.y)+.060f*powf(sat(dot(d,SUN)*.5f+.5f),5.f);dome[j*DW+i]=V{.93f,.985f,1.06f}*g;}}
  auto air=[&](V d){float e=asinf(clampf(d.y,-1,1)),a=atan2f(d.x,d.z);float x=(a+PI)/(2*PI)*DW-.5f,y=clampf((PI/2-e)/PI*DH-.5f,0,DH-1.01f);int i=floorf(x),j=y;float u=x-i,w=y-j;auto D=[&](int a,int b){return dome[b*DW+((a%DW)+DW)%DW];};return mixv(mixv(D(i,j),D(i+1,j),u),mixv(D(i,j+1),D(i+1,j+1),u),w);};
  // what the sky gives to a surface that faces up
  V up{0,0,0};for(int j=0;j<DH/2;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH;up=up+dome[j*DW+i]*(sinf(e)*cosf(e)*(PI/DH)*(2*PI/DW));}
  vector<V>im((size_t)W*HH);
  #pragma omp parallel for schedule(dynamic,2)
  for(int j=0;j<HH;j++)for(int i=0;i<W;i++){float e=E1-(j+.5f)/HH*(E1-E0),a=(i+.5f)/W*2*PI-PI;V d{sinf(a)*cosf(e),sinf(e),cosf(a)*cosf(e)};uint32_t rs=hsh3(i,j,5);float c0=dot(d,SUN);V sky=air(d);
    if(storm){float n=fbm2(d.x*2.6f/(fabsf(d.y)+.35f)+4,d.z*2.6f/(fabsf(d.y)+.35f),5,500);im[(size_t)j*W+i]=sky*(1+.16f*n*sst(-.02f,.25f,d.y));continue;}
    if(night&&d.y>0){ // stars, the band of the galaxy, and the northern lights
      const float cs=.0052f;float u=a/cs*cosf(e),w=e/cs;int iu=floorf(u),iw=floorf(w);uint32_t h=hsh3(iu,iw,71);float r=h01(h),su=iu+.2f+.6f*h01(hsh(h)),sw=iw+.2f+.6f*h01(hsh(h^9)),q=hypotf(u-su,w-sw)*cs/.00052f;float gal=expf(-powf((d.x*.62f+d.y*.55f-d.z*.42f)/.20f,2.f));float cut=.80f-.22f*gal;if(r>cut){float m=powf((r-cut)/(1-cut),9.f)*1.5f+.05f;float t=h01(hsh(h^21));sky=sky+V{mixf(1.f,.72f,t),mixf(.88f,.86f,t),mixf(.72f,1.15f,t)}*(m*expf(-q*q)*sst(0,.10f,d.y));}
      sky=sky+V{.60f,.62f,.80f}*(gal*(.010f+.012f*sat(.5f+fbm2(a*5,e*5,5,520)))*sst(.02f,.3f,d.y));
      V au{0,0,0};if(d.y>.03f)for(int k=0;k<44;k++){float hh=95+k*4.2f+4.2f*h01(rs^k),t=hh/(d.y+.03f),x=d.x*t,z=d.z*t;float w1=fbm2(x*.0021f,z*.0021f,3,530);float c1=(z-430-150*w1-.25f*x)/150,c2=(z-760-210*fbm2(x*.0016f+5,z*.0016f,3,540)+.30f*x)/190;float ray=.55f+.75f*noise2(x*.055f+w1*3,z*.012f,550)+.35f*noise2(x*.15f,z*.03f,551);float g=(expf(-c1*c1*26)+.75f*expf(-c2*c2*22))*max(0.f,ray);float y=(hh-95)/185;V co=mixv({.10f,1.f,.42f},{.55f,.20f,.95f},sst(.12f,.75f,y));au=au+co*(g*expf(-y*3.1f)*sst(0,.05f,y));}
      sky=sky+au*(.0135f*sst(-.35f,.35f,d.z)*sst(.03f,.16f,d.y));}
    // high thin cloud, combed by the wind
    if(d.y>.012f){float t=6400/(d.y+.02f),x=d.x*t,z=d.z*t,w=fbm2(x*.00003f,z*.00003f,3,400);float X=x*.000060f+z*.000032f+w*.9f,Z=z*.000235f-x*.00012f+w*1.5f;float f=fbm2(X,Z,6,410,.56f),m=sst(-.25f,.75f,fbm2(x*.000021f+2,z*.000021f,3,420)+.12f);float q=sst(.02f,1.1f,f+.12f)*m*.85f*sst(.012f,.10f,d.y);float ph=hg(c0,.72f)*.75f+.055f;V cl=sunT*(ph*1.55f)+up*(.20f);sky=mixv(sky,cl+sky*.35f,sat(q*.72f*(night?.22f:1)));}
    V col=sky,L{0,0,0};float T=1;
    if(e<.075f){float t=e<0?min(2.2e5f,(EYE-2330)/max(1e-4f,-d.y)):2.2e5f;float t0=e<-.0005f?max(1500.f,(EYE-2330)/-d.y):4000;bool hit=false;V sc{0,0,0};
      t=t0*(1+.01f*h01(rs));float wsum=0,tw=0;
      while(t<2.3e5f&&T>.012f){float x=d.x*t,z=d.z*t+1500,y=EYE+d.y*t+t*t/(2*RG);if(y>4300&&d.y>0)break;float st=max(26.f,t*.0055f);
        if(t>15000){float g=range(x,z,6);if(y<g){ // a far mountain: look at it closely
            float ta=t-st;for(int k=0;k<5;k++){float tm=(ta+t)/2,yy=EYE+d.y*tm+tm*tm/(2*RG);if(yy<range(d.x*tm,d.z*tm+1500,9))t=tm;else ta=tm;}
            x=d.x*t;z=d.z*t+1500;float q=max(30.f,t*.0012f),g0=range(x,z,9);V N=nrm({-(range(x+q,z,9)-g0)/q,1,-(range(x,z+q,9)-g0)/q});float li=max(0.f,dot(N,SUN)),sh=1;for(float s=200;s<6000;s*=1.6f)if(range(x+SUN.x*s,z+SUN.z*s,5)>g0+SUN.y*s+60)sh*=.45f;
            float bare=sst(.80f,.66f,N.y+.10f*noise2(x*.002f,z*.002f,9));V al=mixv({.90f,.92f,.95f},{.20f,.185f,.175f},bare);V lit=al*(sunT*(li*sh)+up*(.55f+.45f*N.y)*1.15f)*(1/PI);
            V ex=vexp((BR*.72f+V{BM,BM,BM}*.10f)*t);sc=sc+(lit*ex+air({d.x,max(d.y,.004f),d.z})*(V{1,1,1}-ex))*T;T=0;hit=true;break;}}
        if(y<2330){float top=topOf(x,z),D=dens(x,y,z,top,t);if(D>1e-5f){float ts=0,s=35;for(int k=0;k<6;k++){ts+=dens(x+SUN.x*s,y+SUN.y*s,z+SUN.z*s,topOf(x+SUN.x*s,z+SUN.z*s),t)*s*.75f;s*=1.75f;}
            float deep=sat((top-y)/260+.15f);V lit{0,0,0};float A=1,B=1,Cg=1;for(int k=0;k<4;k++){float ph=mixf(hg(c0,.78f*Cg),hg(c0,-.25f*Cg),.32f);lit=lit+sunT*(A*ph*expf(-ts*B)*1.35f);A*=.62f;B*=.42f;Cg*=.55f;}
            lit=lit+up*(.27f*(1.f-.70f*deep));V ex=vexp((BR*.72f+V{BM,BM,BM}*.12f)*t);lit=lit*ex+air({d.x,max(d.y,.004f),d.z})*(V{1,1,1}-ex);
            float al=1-expf(-D*st);sc=sc+lit*(T*al);T*=1-al;}
          if(y<1250){break;}}
        t+=st;}
      if(!hit&&d.y<0&&T>.02f){V ex=vexp((BR*.72f+V{BM,BM,BM}*.12f)*t);sc=sc+(up*.25f*ex+air({d.x,.004f,d.z})*(V{1,1,1}-ex))*T;T=0;}
      col=sc+sky*T;}
    im[(size_t)j*W+i]=col;}
  FILE*f=fopen((out+"/sky-"+kind+".f32").c_str(),"wb");fwrite(im.data(),12,im.size(),f);fclose(f);
  // light from all round, for whatever has no maps of its own: nine numbers a colour
  for(int j=0;j<DH;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH,a=(i+.5f)/DW;if(e<E1-.01f&&e>E0){int y=(E1-e)/(E1-E0)*HH;y=clampf(y,0,HH-1);V s{0,0,0};int n=0;for(int k=0;k<8;k++){s=s+im[(size_t)y*W+(int)((a+(k-3.5f)/8/DW)*W+W)%W];n++;}dome[j*DW+i]=s*(1.f/n);}else if(e<=E0){V s=(sunT*SUN.y+up)*(.86f/PI);dome[j*DW+i]=s;}}
  f=fopen((out+"/dome-"+kind+".f32").c_str(),"wb");fwrite(dome.data(),12,dome.size(),f);fclose(f);
  f=fopen((out+"/light-"+kind+".json").c_str(),"w");fprintf(f,"{\"W\":%d,\"H\":%d,\"E0\":%f,\"E1\":%f,\"sun\":[%f,%f,%f],\"dir\":[%f,%f,%f],\"up\":[%f,%f,%f],\"sh\":[",W,HH,E0,E1,sunT.x,sunT.y,sunT.z,SUN.x,SUN.y,SUN.z,up.x,up.y,up.z);
  for(int k=0;k<9;k++){V s{0,0,0};for(int j=0;j<DH;j++)for(int i=0;i<DW;i++){float e=PI/2-(j+.5f)*PI/DH,a=(i+.5f)/DW*2*PI-PI;V d{sinf(a)*cosf(e),sinf(e),cosf(a)*cosf(e)};float y[9]={.282095f,.488603f*d.y,.488603f*d.z,.488603f*d.x,1.092548f*d.x*d.y,1.092548f*d.y*d.z,.315392f*(3*d.z*d.z-1),1.092548f*d.x*d.z,.546274f*(d.x*d.x-d.y*d.y)};s=s+dome[j*DW+i]*(y[k]*cosf(e)*(PI/DH)*(2*PI/DW));}float A=k==0?PI:k<4?2*PI/3:PI/4;fprintf(f,"%s[%f,%f,%f]",k?",":"",s.x*A,s.y*A,s.z*A);}
  fprintf(f,"]}\n");fclose(f);}
