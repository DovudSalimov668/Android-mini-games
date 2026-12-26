// Makes the mountain. Ridges are cut by running water over geological time, crags are broken out of them, and snow is let fall
// and slide until it lies still. Writes near_h, near_s (depth of snow), far_h, far_s as raw floats.
#include "common.h"
Course C;
static float side(float x,float z){float k=courseDX(z);return(x-courseX(z))/sqrtf(1+k*k);}
// how high the run stands above its own middle, d metres to the side
static float profile(float d,const Key&k){float a=fabsf(d),s=d<0?k.L:k.R,in=min(a,k.w),bowl=(s>0?1.1f:.35f)*3.2f*(in/k.w)*(in/k.w);float o=max(0.f,a-k.w);
  if(s>=0){float up=1.05f*s,b=18;return bowl+(o<b?up*o*o/(2*b):up*(o-b/2));}
  float up=.9f*s,b=26;return bowl+(o<b?up*o*o/(2*b):up*(o-b/2));}
static void flood(Grid&h,vector<int>&rcv,vector<int>&stack,vector<uint8_t>&pin){ // drains every cell to a pinned one, over pits if need be
  int n=h.n;typedef std::pair<float,int>P;std::priority_queue<P,vector<P>,std::greater<P>>q;vector<uint8_t>seen((size_t)n*n,0);rcv.assign((size_t)n*n,-1);stack.clear();stack.reserve((size_t)n*n);
  for(int i=0;i<n*n;i++)if(pin[i]){seen[i]=1;rcv[i]=i;q.push({h.a[i],i});}
  const int dx[8]={1,-1,0,0,1,1,-1,-1},dy[8]={0,0,1,-1,1,-1,1,-1};
  while(!q.empty()){auto[e,i]=q.top();q.pop();stack.push_back(i);int x=i%n,y=i/n;for(int k=0;k<8;k++){int X=x+dx[k],Y=y+dy[k];if(X<0||Y<0||X>=n||Y>=n)continue;int j=Y*n+X;if(seen[j])continue;seen[j]=1;rcv[j]=i;q.push({max(e+1e-4f,h.a[j]),j});}}
  // then the steepest way down where there is one
  #pragma omp parallel for
  for(int i=0;i<n*n;i++){if(pin[i])continue;int x=i%n,y=i/n;float best=0;int b=-1;for(int k=0;k<8;k++){int X=x+dx[k],Y=y+dy[k];if(X<0||Y<0||X>=n||Y>=n)continue;int j=Y*n+X;float s=(h.a[i]-h.a[j])/(k<4?1.f:1.4142f);if(s>best){best=s;b=j;}}if(b>=0)rcv[i]=b;}
}
static void rivers(Grid&h,const Grid&U,const Grid&T,vector<uint8_t>&pin,int steps,float dt,float K,float m){int n=h.n;vector<int>r,st;vector<float>A((size_t)n*n);
  for(int s=0;s<steps;s++){flood(h,r,st,pin);
    // order by height, so that givers come after takers
    std::sort(st.begin(),st.end(),[&](int a,int b){return h.a[a]<h.a[b];});
    std::fill(A.begin(),A.end(),h.c*h.c);for(int k=(int)st.size()-1;k>=0;k--){int i=st[k];if(r[i]!=i&&h.a[r[i]]<=h.a[i])A[r[i]]+=A[i];}
    for(int i:st){if(pin[i])continue;int j=r[i];float L=h.c*((i%n!=j%n&&i/n!=j/n)?1.4142f:1);float f=K*powf(A[i],m)*dt/L,v=h.a[i]+U.a[i]*dt;if(h.a[j]<v)v=(v+f*h.a[j])/(1+f);
      float most=h.a[j]+L*T.a[i];h.a[i]=min(v,most);}
    }}
static void thermal(Grid&h,float tanA,int it,const vector<float>*keep=nullptr){int n=h.n;vector<f32>d(h.a.size());for(int t=0;t<it;t++){
    #pragma omp parallel for
    for(int y=1;y<n-1;y++)for(int x=1;x<n-1;x++){int i=y*n+x;float s=0;const int o[4]={1,-1,n,-n};for(int k=0;k<4;k++){float e=h.a[i+o[k]]-h.a[i],l=tanA*h.c;if(e>l)s+=(e-l);else if(e<-l)s+=(e+l);}d[i]=s*.18f*(keep?1-(*keep)[i]:1);}
    #pragma omp parallel for
    for(int y=1;y<n-1;y++)for(int x=1;x<n-1;x++)h.a[y*n+x]+=d[y*n+x];}}
static void droplets(Grid&h,int count,const vector<float>&keep,uint32_t seed,float ero,float dep){int n=h.n;
  #pragma omp parallel for schedule(dynamic,4096)
  for(int k=0;k<count;k++){Rng R(seed+k);float x=R.f(2,n-3),y=R.f(2,n-3),dx=0,dy=0,v=1,w=1,s=0;for(int t=0;t<56;t++){int i=x,j=y;float u=x-i,q=y-j;int c=j*n+i;float a=h.a[c],b=h.a[c+1],e=h.a[c+n],f=h.a[c+n+1];float gx=(b-a)*(1-q)+(f-e)*q,gy=(e-a)*(1-u)+(f-b)*u,H=a*(1-u)*(1-q)+b*u*(1-q)+e*(1-u)*q+f*u*q;
      dx=dx*.08f-gx*.92f;dy=dy*.08f-gy*.92f;float l=sqrtf(dx*dx+dy*dy);if(l<1e-5f)break;dx/=l;dy/=l;float X=x+dx,Y=y+dy;if(X<2||Y<2||X>n-3||Y>n-3)break;
      int I=X,J=Y;float U=X-I,Q=Y-J;int D=J*n+I;float H2=h.a[D]*(1-U)*(1-Q)+h.a[D+1]*U*(1-Q)+h.a[D+n]*(1-U)*Q+h.a[D+n+1]*U*Q,dh=H2-H;
      float cap=max(-dh,.01f)*v*w*3.f/h.c;float am;if(s>cap||dh>0){am=dh>0?min(dh,s):(s-cap)*dep;s-=am;}else{am=-min((cap-s)*ero,-dh);s-=am;}
      am*=1-keep[c];h.a[c]+=am*(1-u)*(1-q);h.a[c+1]+=am*u*(1-q);h.a[c+n]+=am*(1-u)*q;h.a[c+n+1]+=am*u*q;
      v=sqrtf(max(0.f,v*v-dh*.6f));v=min(v,6.f);w*=.975f;x=X;y=Y;}}}
// snow: b the ground, s how deep it lies. what is steeper than it can hold slides down, what lies in hollows is smoothed by the wind
static void snowfall(const Grid&b,Grid&s,float hold,float wind,int it){int n=b.n;vector<f32>H(b.a.size()),d(b.a.size());for(int t=0;t<it;t++){
    #pragma omp parallel for
    for(size_t i=0;i<H.size();i++)H[i]=b.a[i]+s.a[i];
    std::fill(d.begin(),d.end(),0.f);
    #pragma omp parallel for
    for(int y=1;y<n-1;y++)for(int x=1;x<n-1;x++){int i=y*n+x;const int o[8]={1,-1,n,-n,n+1,n-1,-n+1,-n-1};float g=0;for(int k=0;k<8;k++){int j=i+o[k];float L=b.c*(k<4?1:1.4142f),e=H[j]-H[i],l=hold*L;
        if(e>l)g+=min(e-l,s.a[j]*1.2f)*.10f;else if(e<-l)g-=min(-e-l,s.a[i]*1.2f)*.10f;
        float m=min(s.a[i],s.a[j]);g+=e*wind*sat(m/1.2f)*(k<4?1:.5f);}
      d[i]=g;}
    #pragma omp parallel for
    for(size_t i=0;i<H.size();i++)s.a[i]=max(0.f,s.a[i]+d[i]);}}
static float crags(float x,float z,float h,float steep){ // broken rock: ribs, ledges, and beds that dip to one side
  float w1=fbm2(x*.013f,z*.013f,3,40)*14,w2=fbm2(x*.013f+9,z*.013f,3,50)*14;float r=ridge2((x+w1)*.017f,(z+w2)*.017f,5,60,.55f)-.9f;
  float bed=(h+.32f*x-.18f*z+fbm2(x*.02f,z*.02f,4,70)*9)/11.f,f=bed-floorf(bed),st=sst(.0f,.75f,f)-f;
  float bed2=(h+.30f*x-.20f*z+fbm2(x*.05f,z*.05f,3,75)*4)/3.7f,f2=bed2-floorf(bed2),st2=sst(0,.7f,f2)-f2;
  return steep*(r*13+st*7.5f+st2*2.4f);}
static void big(string out){ // ---------- 1. the big shapes, 20 m apart
  const int N=1024;const float c=20;Grid h(N,c,FX0,FZ0),U(N,c,FX0,FZ0),T(N,c,FX0,FZ0);vector<uint8_t>pin((size_t)N*N,0);
  #pragma omp parallel for
  for(int j=0;j<N;j++)for(int i=0;i<N;i++){float x=FX0+i*c,z=FZ0+j*c;int q=j*N+i;float zc=clampf(z,-250,3700),d=side(x,zc),dz=z-zc,far=sst(200,1500,fabsf(d)+fabsf(dz)),wx=fbm2(x*.00045f,z*.00045f,3,1)*600*far,wz=fbm2(x*.00045f+4,z*.00045f,3,5)*600*far,X=x+wx,Z=z+wz;
    // the run lies on the flank of a ridge: to the right the ground climbs to a crest of peaks, to the left it falls into the clouds
    float crest=880+260*fbm2(z*.0011f,3.3f,3,11),D=d+wx*.35f,up=620+430*(ridge2(z*.00105f,1.7f,3,12)-.75f)+sst(2300,3700,z)*520,y=C.at(zc);
    float flank=D<0?y+.60f*D:D<crest?y+up*powf(D/crest,1.25f):y+up-.62f*(D-crest);
    flank-=(dz<0?.30f*-dz:.34f*dz);
    auto peak=[&](float px,float pz,float r,float a){float e=sqrtf((X-px)*(X-px)+(Z-pz)*(Z-pz))/r;return 950+a*max(0.f,1-e)*(1+.0f*e);};
    float m=max(max(max(peak(1500,6900,4300,2850),peak(-1500,9000,3200,2500)),max(peak(-5400,5400,3300,2650),peak(-6900,1700,3000,2350))),max(max(peak(-5200,10200,3300,2500),peak(4700,9300,4300,2700)),max(peak(400,-2700,3300,2750),peak(-6200,-3600,4200,2300))));m=max(m,peak(-3100,7100,1500,1750));
    float t=max(m,max(flank,950.f));t=950+(t-950)*(.90f+.26f*fbm2(x*.0012f,z*.0012f,4,20));
    U.a[q]=58*powf(sat((t-950)/2700),1.15f);T.a[q]=1.2f+.55f*fbm2(x*.004f,z*.004f,4,33);h.a[q]=t+30*fbm2(x*.004f,z*.004f,5,9);
    if(fabsf(d)<26&&fabsf(dz)<1){pin[q]=1;h.a[q]=y;}
    if(i<2||j<2||i>N-3||j>N-3){pin[q]=1;h.a[q]=900;}}
  rivers(h,U,T,pin,24,1.f,.27f,.46f);
  vector<f32>t=h.a;std::nth_element(t.begin(),t.begin()+t.size()*999/1000,t.end());fprintf(stderr,"tops at %f\n",t[t.size()*999/1000]);h.save(out+"/big.f32");}
static void slopeOf(const Grid&h,vector<f32>&s){int n=h.n;s.assign(h.a.size(),0);
  #pragma omp parallel for
  for(int j=1;j<n-1;j++)for(int i=1;i<n-1;i++){float a=(h.a[j*n+i+1]-h.a[j*n+i-1]),b=(h.a[j*n+n+i]-h.a[j*n-n+i]);s[j*n+i]=sqrtf(a*a+b*b)/(2*h.c);}}
static void farMap(string out){Grid b(1024,20,FX0,FZ0);b.load(out+"/big.f32");Grid h(FN,FC,FX0,FZ0),s(FN,FC,FX0,FZ0);vector<f32>none(h.a.size(),0),sl;
  #pragma omp parallel for
  for(int j=0;j<FN;j++)for(int i=0;i<FN;i++){float x=FX0+i*FC,z=FZ0+j*FC;h.at(i,j)=b.smooth(x,z)+10*fbm2(x*.006f,z*.006f,4,80);}
  droplets(h,1500000,none,99,.35f,.25f);slopeOf(h,sl);
  #pragma omp parallel for
  for(int j=0;j<FN;j++)for(int i=0;i<FN;i++){size_t q=(size_t)j*FN+i;float x=FX0+i*FC,z=FZ0+j*FC;h.a[q]+=2.2f*crags(x*.5f,z*.5f,h.a[q]*.5f,sst(.65f,1.25f,sl[q]));s.a[q]=9*sst(1500,2100,h.a[q])+1;}
  thermal(h,1.9f,6);snowfall(h,s,.92f,.035f,130);h.save(out+"/far_h.f32");s.save(out+"/far_s.f32");}
static float lips(float x,float z,float d){float r=0;for(const Lip&l:LIPS){float u=z-l.z,v=fabsf(d-l.d);if(u<-34||u>9||v>l.w)continue;float up=sat((u+34)/34);up=up*up*(1.6f-.6f*up);float dn=1-sst(0,6.5f,u);r=max(r,l.h*up*dn*(1-sst(l.w*.55f,l.w,v)));}return r;}
static void nearMap(string out){Grid b(1024,20,FX0,FZ0);b.load(out+"/big.f32");Grid h(NN,NC,NX0,NZ0),s(NN,NC,NX0,NZ0);vector<f32>keep(h.a.size()),sl;
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;float x=NX0+i*NC,z=NZ0+j*NC,d=side(x,z);Key k=keyAt(z);float wob=k.w*(.22f*noise2(z*.011f,d<0?3.f:8.f,90)),a=fabsf(d)-k.w-wob;
    float nat=b.smooth(x,z)+9*fbm2(x*.012f,z*.012f,5,81)+22*(ridge2(x*.0035f,z*.0035f,4,85)-.8f)*sst(60,260,a),run=C.at(z)+profile(d,k);float reach=d<0?430+560*sat(.5f+1.1f*noise2(z*.0045f,2.2f,88)+.25f*noise2(z*.017f,5.1f,89)):150,t=sst(12,reach,a);if(d<0&&a>0)run-=(26*(ridge2(x*.0075f,z*.0075f,4,87)-.7f)*sst(8,120,a)+.10f*a);h.a[q]=mixf(run,nat,t);keep[q]=1-sst(-4,30,a);}
  droplets(h,1500000,keep,7,.28f,.25f);slopeOf(h,sl);
  // broken rock where it is steep, none on the run itself
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;float x=NX0+i*NC,z=NZ0+j*NC;h.a[q]+=crags(x,z,h.a[q],sst(.62f,1.15f,sl[q])*(1-keep[q]));s.a[q]=2.2f+2.6f*sat(.5f+fbm2(x*.02f,z*.02f,3,95))+3*keep[q];}
  thermal(h,2.6f,4,&keep);
  snowfall(h,s,.84f,.045f,150);
  // drifts on the run, long and low, and the lips
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;float x=NX0+i*NC,z=NZ0+j*NC,d=side(x,z),on=sat(s.a[q]/2);
    float X=x*.82f+z*.57f,Z=-x*.57f+z*.82f,w=fbm2(x*.012f,z*.012f,2,110)*2;s.a[q]+=on*(.85f*fbm2(x*.022f+z*.006f,z*.034f,3,101)+.42f*(ridge2(X*.030f+w,Z*.085f,3,104)-.8f)+.20f*noise2(X*.11f,Z*.22f,106))+lips(x,z,d);if(on>.9f)s.a[q]=max(s.a[q],.6f);}
  // levelled places
  for(int k=0;k<NSITE;k++){const Site&S=SITES[k];V c=siteAt(k);float y=C.at(S.z)+profile(S.d,keyAt(S.z))+.6f;
    #pragma omp parallel for
    for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){float x=NX0+i*NC,z=NZ0+j*NC,e=hypotf(x-c.x,z-c.z),t=1-sst(S.r,S.r+S.blend,e);if(t<=0)continue;size_t q=(size_t)j*NN+i;float now=h.a[q]+s.a[q],want=mixf(now,y+.10f*noise2(x*.12f,z*.12f,120),t);s.a[q]=max(.9f,s.a[q]);h.a[q]=want-s.a[q];}}
  // towards its edges the near map turns into the far one
  Grid H(FN,FC,FX0,FZ0),S(FN,FC,FX0,FZ0);H.load(out+"/far_h.f32");S.load(out+"/far_s.f32");
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;int e=min(min(i,j),min(NN-1-i,NN-1-j));float t=sst(4,130,e);if(t<1){float x=NX0+i*NC,z=NZ0+j*NC;h.a[q]=mixf(H.smooth(x,z),h.a[q],t);s.a[q]=mixf(S.smooth(x,z),s.a[q],t);}}
  h.save(out+"/near_h.f32");s.save(out+"/near_s.f32");
  // and the far one lies under the near one, a little lower, so that it never shows through
  }
// ---------- 3. the south: the same mountain weather on the peaks that used to be only a view
static void southMap(string out){Grid b(1024,20,FX0,FZ0);b.load(out+"/big.f32");Grid h(NN,NC,SX0,SZ0),s(NN,NC,SX0,SZ0);vector<f32>none(h.a.size(),0),sl;
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){float x=SX0+i*NC,z=SZ0+j*NC;h.a[(size_t)j*NN+i]=b.smooth(x,z)+9*fbm2(x*.012f,z*.012f,5,81)+22*(ridge2(x*.0035f,z*.0035f,4,85)-.8f);}
  droplets(h,1500000,none,17,.28f,.25f);slopeOf(h,sl);
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;float x=SX0+i*NC,z=SZ0+j*NC;h.a[q]+=crags(x,z,h.a[q],sst(.62f,1.15f,sl[q]));s.a[q]=2.2f+2.6f*sat(.5f+fbm2(x*.02f,z*.02f,3,95));}
  thermal(h,2.6f,4);snowfall(h,s,.84f,.045f,150);
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;float x=SX0+i*NC,z=SZ0+j*NC,on=sat(s.a[q]/2),X=x*.82f+z*.57f,Z=-x*.57f+z*.82f,w=fbm2(x*.012f,z*.012f,2,110)*2;s.a[q]+=on*(.85f*fbm2(x*.022f+z*.006f,z*.034f,3,101)+.42f*(ridge2(X*.030f+w,Z*.085f,3,104)-.8f)+.20f*noise2(X*.11f,Z*.22f,106));if(on>.9f)s.a[q]=max(s.a[q],.6f);}
  for(int k=0;k<NFLAT;k++){const Flat&F=FLATS[k];float y=F.y;if(y==0){double t=0;int n=0;for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){float x=SX0+i*NC,z=SZ0+j*NC;if(hypotf(x-F.x,z-F.z)<F.r*.8f){t+=h.at(i,j)+s.at(i,j);n++;}}y=t/n;}if(k==2)y+=2;
    #pragma omp parallel for
    for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){float x=SX0+i*NC,z=SZ0+j*NC,e=hypotf(x-F.x,z-F.z)+(k==0?14*noise2(x*.021f,z*.021f,130)*sst(F.r*.7f,F.r*1.2f,hypotf(x-F.x,z-F.z)):0),t=1-sst(F.r,F.r+F.blend,e);if(t<=0)continue;size_t q=(size_t)j*NN+i;float now=h.a[q]+s.a[q],want=mixf(now,y+(k==1?0:.10f*noise2(x*.12f,z*.12f,120)),t);s.a[q]=max(.9f,s.a[q]);h.a[q]=want-s.a[q];}
    printf("flat %d at %.1f %.1f: %.2f\n",k,F.x,F.z,y);}
  Grid H(FN,FC,FX0,FZ0),S(FN,FC,FX0,FZ0);H.load(out+"/far_h.f32");S.load(out+"/far_s.f32");
  #pragma omp parallel for
  for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){size_t q=(size_t)j*NN+i;int e=min(min(i,j),min(NN-1-i,NN-1-j));float t=sst(4,130,e);if(t<1){float x=SX0+i*NC,z=SZ0+j*NC;h.a[q]=mixf(H.smooth(x,z),h.a[q],t);s.a[q]=mixf(S.smooth(x,z),s.a[q],t);}}
  h.save(out+"/south_h.f32");s.save(out+"/south_s.f32");}
int main(int argc,char**argv){string m=argv[1],out=argv[2];if(m=="big")big(out);if(m=="far")farMap(out);if(m=="near")nearMap(out);if(m=="south")southMap(out);if(m=="course"){FILE*f=fopen((out+"/course.json").c_str(),"w");fprintf(f,"{\"z0\":-300,\"dz\":4,\"x\":[");for(int i=0;i<1024;i++)fprintf(f,"%s%.2f",i?",":"",courseX(-300+i*4));fprintf(f,"],\"w\":[");for(int i=0;i<1024;i++)fprintf(f,"%s%.1f",i?",":"",keyAt(-300+i*4).w);fprintf(f,"],\"lips\":[");bool c=false;for(const Lip&l:LIPS){fprintf(f,"%s[%g,%g,%g,%g]",c?",":"",l.z,l.d,l.h,l.w);c=true;}fprintf(f,"]}\n");fclose(f);}return 0;}
