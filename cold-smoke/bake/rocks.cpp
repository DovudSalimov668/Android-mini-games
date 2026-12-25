// Sculpts the stones, stands them along the run, and works out their light.
// ./rocks shapes out      -> stone_K.mesh (dense), stone_K.sdf
// ./rocks place out       -> places.txt, near_s.f32 with drifts round their feet, rocks.f32 (their heights, for light.cpp)
// ./rocks light out       -> stone light for every placed stone, for the thinned meshes in stone_K.thin
#include "common.h"
struct Kind{const char*n;V half;float cell;float base;};      // half the size of the box in metres, distance of the samples, how far the box reaches below the snow
static const Kind KIND[]={{"tower",{11,21,11},.30f,8},{"fin",{17,13,8},.29f,5},{"block",{5.5f,4.5f,5.f},.105f,2},{"ledge",{17,5.5f,11},.26f,3},{"arch",{25,20,10},.34f,7},{"spire",{8,27,8},.32f,9},{"boulder",{2.6f,2.2f,2.4f},.055f,.9f},{"spruce",{2.5f,4.7f,2.5f},.075f,.7f},{"slim",{1.8f,5.3f,1.8f},.075f,.7f},{"young",{1.35f,1.9f,1.35f},.042f,.4f}};const int NK=10,TREE=7;   // from TREE on they are spruces
static float box(V p,V b,float r){V q{fabsf(p.x)-b.x+r,fabsf(p.y)-b.y+r,fabsf(p.z)-b.z+r};V m{max(q.x,0.f),max(q.y,0.f),max(q.z,0.f)};return len(m)+min(max(q.x,max(q.y,q.z)),0.f)-r;}
static float uni(float a,float b,float k){float h=sat(.5f+.5f*(b-a)/k);return mixf(b,a,h)-k*h*(1-h);}
static float cone3(V p,V a,V b,float r0,float r1){V d=b-a;float t=sat(dot(p-a,d)/dot(d,d));return len(p-a-d*t)-mixf(r0,r1,t);}
static V turnY(V p,float a){float c=cosf(a),s=sinf(a);return{c*p.x+s*p.z,p.y,-s*p.x+c*p.z};}
static float body(int k,V p){ // p.y is measured from the snow
  switch(k){
  case 0:{float t=sat((p.y+8)/40),r=mixf(9.2f,3.6f,powf(t,1.25f));V q=turnY(p,.3f);float a=box(q-V{0,6,0},{r*.95f,24,r*.78f},2.2f);float b=box(turnY(p,.9f)-V{4.5f,1,2.5f},{4.2f,13,3.6f},1.5f);return uni(a,b,1.6f);}
  case 1:{float t=sat((p.y+5)/24);V q=turnY(p,.12f);q.x+=q.y*.30f;float a=box(q-V{0,2,0},{mixf(13.5f,6.5f,t),15,mixf(4.6f,1.7f,t)},1.2f);float b=box(turnY(p,-.25f)-V{-9,-1,2},{4.5f,7,3.4f},1.f);return uni(a,b,1.2f);}
  case 2:{float a=box(turnY(p,.5f)-V{0,.4f,0},{3.9f,3.1f,3.4f},.9f),b=box(turnY(p,1.2f)-V{1.9f,-.9f,1.4f},{2.4f,1.9f,2.1f},.6f);return uni(a,b,.4f);}
  case 3:{float a=box(p-V{0,-1,0},{13.5f,3.8f,7.6f},1.1f),b=box(turnY(p,.2f)-V{-4,2.2f,-1},{7.6f,1.9f,5.2f},.8f),c=box(turnY(p,-.3f)-V{6.5f,1.3f,1.6f},{5.2f,1.7f,4.4f},.7f);return uni(uni(a,b,.5f),c,.5f);}
  case 4:{float s=1.f+.08f*sinf(p.x*.3f);float out=box(p-V{0,-2,0},{20.5f,25.5f*s,6.6f},6.5f);V h=p-V{-.8f,-3.f,0};float e=sqrtf(h.x*h.x/(14.2f*14.2f)+h.y*h.y/(18.6f*18.6f));float hole=(e-1)*14.5f;float d=max(out,-hole);float b=box(turnY(p,.5f)-V{-17.5f,-2,1},{5,10,6.4f},1.6f);return uni(d,b,1.5f);}
  case 5:{float t=sat((p.y+9)/50),r=mixf(6.3f,1.3f,powf(t,.95f));V q=turnY(p,.7f);q.x+=1.6f*sinf(p.y*.10f);q.z+=1.0f*sinf(p.y*.13f+2);float a=box(q-V{0,7,0},{r,28,r*.8f},1.f);float b=box(turnY(p,-.4f)-V{-3.2f,-1,1.6f},{2.6f,12,2.4f},.9f);return uni(a,b,1.2f);}
  default:{float a=box(turnY(p,.8f),{1.85f,1.5f,1.6f},.8f);return a;}}}
// a spruce under a winter of snow. every bough is its own: they climb the trunk in a spiral, sag, and end in a ragged fan
static float spruce(int k,V p){static const float H[]={8.4f,9.8f,3.3f},RM[]={2.25f,1.50f,1.20f};static const int N[]={104,104,46};int q=k-TREE;float h=H[q],rm=RM[q];
  V w{.09f*noise3(p*.8f,k),0,.09f*noise3(p*.8f+V{5,3,1},k)};p=p+w;float rho=sqrtf(p.x*p.x+p.z*p.z),phi=atan2f(p.z,p.x),d=cone3(p,{0,-1,0},{0,h*.985f,0},.16f*h/8.4f,.030f);
  // the dark heart of the tree, so that no sky shows through the middle
  float env=rm*powf(sat(1-p.y/h),.85f)*.40f;d=min(d,max(rho-env,max(h*.10f-p.y,p.y-h*.93f))*.7f);
  for(int i=0;i<N[q];i++){float t=(i+.6f*h01(hsh(i*7+k)))/(float)N[q],y0=h*(.09f+.89f*powf(t,.90f)),L=rm*powf(1-t,.82f)*(.70f+.55f*h01(hsh(i*11+k*3)))+.13f;if(p.y>y0+.55f||p.y<y0-.95f*L-.4f||rho>L+.6f)continue;
    float da=phi-(i*2.39996f+.7f*(h01(hsh(i*13+k*5))-.5f));da-=2*PI*floorf(da/(2*PI)+.5f);if(fabsf(da)>1.5f&&rho>.35f)continue;float u=rho*cosf(da),lat=rho*sinf(da),s=sat(u/L),sag=.30f+.34f*h01(hsh(i*17+k))+.12f*(1-t);
    float yc=y0+.16f*L*s-sag*L*powf(s,1.9f)-.55f*lat*lat/max(.25f,L*.5f),fan=sinf(PI*min(1.f,.10f+s*.78f)),wd=(.07f+.24f*L*fan)*(1+.22f*sinf(u*19+i*2.f))+.03f,th=.055f+.060f*L*(1-.55f*s);
    V e{max(0.f,u-L)+max(0.f,-u),p.y-yc,lat};float dl=sqrtf((e.z/wd)*(e.z/wd)+(e.y/th)*(e.y/th)+(e.x/th)*(e.x/th));d=uni(d,(dl-1)*min(wd,th)*.75f,.045f);}
  return d+.050f*fbm3(p*3.6f,3,k*7)*sat(rho*2)+.020f*noise3(p*10.f,k);}
static float shape(int k,V p){if(k>=TREE)return spruce(k,p);float S=KIND[k].half.y/21,s=sqrtf(S);uint32_t id;float f1,f2;                       // sizes of the breaks go with the size of the stone
  V w{fbm3(p*(.09f/s),3,1),fbm3(p*(.09f/s)+V{9,2,4},3,5),fbm3(p*(.09f/s)+V{3,8,1},3,9)};V q=p+w*(1.9f*s);float d=body(k,q);if(d>5*s+1)return d;
  // blocks: every cell of the rock stands out by its own amount, and the joints between them have opened
  V c=turnY(q,.35f);c.y+=.30f*c.x-.16f*c.z;V cs{4.6f*s,3.1f*s,3.8f*s};voro3({c.x/cs.x,c.y/cs.y,c.z/cs.z},f1,f2,id,k);float e=f2-f1;d+=(h01(hsh(id^5))-.55f)*1.35f*s*sst(0,.22f,e);d+=.62f*s*(1-sst(.0f,.13f,e));
  V c2=turnY(q,1.1f);c2.y+=.30f*q.x-.16f*q.z;voro3({c2.x/(1.75f*s),c2.y/(.95f*s),c2.z/(1.5f*s)},f1,f2,id,k+20);e=f2-f1;d+=(h01(hsh(id^9))-.5f)*.30f*s*sst(0,.2f,e);d+=.12f*s*(1-sst(.0f,.14f,e));
  // beds: soft ones are eaten back
  float b=(p.y+.30f*p.x-.16f*p.z)/(1.25f*s)+1.1f*w.x;int i=floorf(b);float t=b-i,A=h01(hsh(i*7+k)),B=h01(hsh(i*7+7+k));d+=(mixf(A,B,sst(.62f,1.f,t))-.5f)*.62f*s;
  d+=.34f*s*fbm3(p*(.55f/s),4,30,.55f)+.10f*s*(1-fabsf(noise3(p*(2.3f/s),40)))*1.f;return d;}
struct Sdf{int nx,ny,nz;float c;V o;vector<f32>a;float at(int i,int j,int k)const{return a[((size_t)k*ny+j)*nx+i];}
  float s(V p)const{float x=clampf((p.x-o.x)/c,0,nx-1.001f),y=clampf((p.y-o.y)/c,0,ny-1.001f),z=clampf((p.z-o.z)/c,0,nz-1.001f);int i=x,j=y,k=z;float u=x-i,v=y-j,w=z-k;return mixf(mixf(mixf(at(i,j,k),at(i+1,j,k),u),mixf(at(i,j+1,k),at(i+1,j+1,k),u),v),mixf(mixf(at(i,j,k+1),at(i+1,j,k+1),u),mixf(at(i,j+1,k+1),at(i+1,j+1,k+1),u),v),w);}
  bool in(V p)const{return p.x>o.x&&p.y>o.y&&p.z>o.z&&p.x<o.x+(nx-1)*c&&p.y<o.y+(ny-1)*c&&p.z<o.z+(nz-1)*c;}
  void make(int k,bool fine){const Kind&K=KIND[k];c=K.cell*(fine?1:1);V h=K.half;o={-h.x-1.2f*c*4,-K.base,-h.z-1.2f*c*4};nx=(2*(h.x+4.8f*c))/c+2;nz=(2*(h.z+4.8f*c))/c+2;ny=(h.y*2-K.base+K.base+4*c)/c+2;a.resize((size_t)nx*ny*nz);
    #pragma omp parallel for schedule(dynamic,2)
    for(int z=0;z<nz;z++)for(int y=0;y<ny;y++)for(int x=0;x<nx;x++)a[((size_t)z*ny+y)*nx+x]=shape(k,o+V{x*c,y*c,z*c});}};
struct Mesh{vector<V>p,n;vector<float>ao;vector<int>t;};
static Mesh nets(const Sdf&S,int kind){Mesh m;vector<int>id(S.a.size(),-1);auto ix=[&](int i,int j,int k){return((size_t)k*S.ny+j)*S.nx+i;};
  for(int k=0;k<S.nz-1;k++)for(int j=0;j<S.ny-1;j++)for(int i=0;i<S.nx-1;i++){float v[8];int in=0;for(int q=0;q<8;q++){v[q]=S.at(i+(q&1),j+(q>>1&1),k+(q>>2));in+=v[q]<0;}if(in==0||in==8)continue;V s{0,0,0};int n=0;static const int E[12][2]={{0,1},{2,3},{4,5},{6,7},{0,2},{1,3},{4,6},{5,7},{0,4},{1,5},{2,6},{3,7}};for(auto&e:E){float a=v[e[0]],b=v[e[1]];if((a<0)==(b<0))continue;float t=a/(a-b);V A{(float)(e[0]&1),(float)(e[0]>>1&1),(float)(e[0]>>2)},B{(float)(e[1]&1),(float)(e[1]>>1&1),(float)(e[1]>>2)};s=s+mixv(A,B,t);n++;}
      id[ix(i,j,k)]=m.p.size();m.p.push_back(S.o+(V{(float)i,(float)j,(float)k}+s*(1.f/n))*S.c);}
  auto quad=[&](int a,int b,int c,int d,bool f){if(a<0||b<0||c<0||d<0)return;if(f){int q[6]={a,b,c,a,c,d};m.t.insert(m.t.end(),q,q+6);}else{int q[6]={a,c,b,a,d,c};m.t.insert(m.t.end(),q,q+6);}};
  for(int k=1;k<S.nz-1;k++)for(int j=1;j<S.ny-1;j++)for(int i=1;i<S.nx-1;i++){float a=S.at(i,j,k);bool A=a<0;if(A!=(S.at(i+1,j,k)<0))quad(id[ix(i,j-1,k-1)],id[ix(i,j,k-1)],id[ix(i,j,k)],id[ix(i,j-1,k)],A);if(A!=(S.at(i,j+1,k)<0))quad(id[ix(i-1,j,k-1)],id[ix(i-1,j,k)],id[ix(i,j,k)],id[ix(i,j,k-1)],A);if(A!=(S.at(i,j,k+1)<0))quad(id[ix(i-1,j-1,k)],id[ix(i,j-1,k)],id[ix(i,j,k)],id[ix(i-1,j,k)],A);}
  // crumbs that hang in the air are swept away
  {vector<int>u(m.p.size());for(size_t i=0;i<u.size();i++)u[i]=i;auto find=[&](int a){while(u[a]!=a){u[a]=u[u[a]];a=u[a];}return a;};for(size_t i=0;i<m.t.size();i+=3){int a=find(m.t[i]);u[find(m.t[i+1])]=a;u[find(m.t[i+2])]=a;}vector<int>c(u.size(),0);for(size_t i=0;i<u.size();i++)c[find(i)]++;int big=*std::max_element(c.begin(),c.end());vector<int>t;for(size_t i=0;i<m.t.size();i+=3)if(c[find(m.t[i])]>big/2)t.insert(t.end(),&m.t[i],&m.t[i]+3);m.t=t;}
  int n=m.p.size();m.n.resize(n);m.ao.resize(n);
  #pragma omp parallel for schedule(dynamic,512)
  for(int i=0;i<n;i++){V p=m.p[i];float e=S.c*.6f;V N=nrm({shape(kind,p+V{e,0,0})-shape(kind,p-V{e,0,0}),shape(kind,p+V{0,e,0})-shape(kind,p-V{0,e,0}),shape(kind,p+V{0,0,e})-shape(kind,p-V{0,0,e})});m.n[i]=N;Rng R(i);float open=0;const int Q=28;float reach=KIND[kind].half.y*.35f;for(int q=0;q<Q;q++){float a=R.f()*2*PI,z=1-2*R.f(),r=sqrtf(max(0.f,1-z*z));V d=nrm(N*1.02f+V{r*cosf(a),z,r*sinf(a)});float t=S.c*1.6f,v=1;while(t<reach){float h=S.s(p+d*t);if(h<-.02f*S.c){v=t/reach*.6f;break;}t+=max(S.c*.8f,h*.7f);}open+=v;}m.ao[i]=open/Q;}
  return m;}
static void saveSdf(string f,const Sdf&s){FILE*o=fopen(f.c_str(),"wb");fwrite(&s.nx,4,3,o);fwrite(&s.c,4,1,o);fwrite(&s.o,12,1,o);fwrite(s.a.data(),4,s.a.size(),o);fclose(o);}
static bool loadSdf(string f,Sdf&s){FILE*o=fopen(f.c_str(),"rb");if(!o)return false;size_t k=fread(&s.nx,4,3,o);k+=fread(&s.c,4,1,o);k+=fread(&s.o,12,1,o);s.a.resize((size_t)s.nx*s.ny*s.nz);k+=fread(s.a.data(),4,s.a.size(),o);fclose(o);return k>0;}
struct Place{int k;V p;float s,yaw,tx,tz;};
struct Q4{float x,y,z,w;};static Q4 qm(Q4 a,Q4 b){return{a.w*b.x+a.x*b.w+a.y*b.z-a.z*b.y,a.w*b.y-a.x*b.z+a.y*b.w+a.z*b.x,a.w*b.z+a.x*b.y-a.y*b.x+a.z*b.w,a.w*b.w-a.x*b.x-a.y*b.y-a.z*b.z};}
static Q4 qa(V v,float a){float s=sinf(a/2);return{v.x*s,v.y*s,v.z*s,cosf(a/2)};}static V qr(Q4 q,V v){V u{q.x,q.y,q.z},t=cross(u,v)*2;return v+t*q.w+cross(u,t);}static Q4 qc(Q4 q){return{-q.x,-q.y,-q.z,q.w};}
static Q4 turn(const Place&P){return qm(qa({1,0,0},P.tx),qm(qa({0,0,1},P.tz),qa({0,1,0},P.yaw)));}
static float cx(float z){return courseX(z);}
static vector<Place> choose(const Grid&H){vector<Place>L;Rng R(2024);auto put=[&](int k,float z,float d,float s,float yaw,float sink,float tilt=.05f){float q=courseDX(z),l=sqrtf(1+q*q),x=cx(z)+d*l;float y=H.smooth(x,z);
      // stand on the lowest ground under it
      float r=KIND[k].half.x*.55f*s;for(int i=0;i<8;i++)y=min(y,H.smooth(x+r*cosf(i*.785f),z+r*sinf(i*.785f))+r*.18f);L.push_back({k,{x,y-sink*s,z},s,yaw,R.f(-tilt,tilt),R.f(-tilt,tilt)});};
  auto clear=[&](float z,float d,float r){float q=courseDX(z),x=cx(z)+d*sqrtf(1+q*q);for(int k=0;k<NSITE;k++){V c=siteAt(k);if(hypotf(c.x-x,c.z-z)<SITES[k].r+r+6)return false;}for(auto&p:L)if(hypotf(p.p.x-x,p.p.z-z)<r+KIND[p.k].half.x*p.s*.8f)return false;return true;};
  // the ones that make the places what they are
  put(4,1392,2,1.12f,.08f,-2.6f,.01f);
  put(5,1190,-30,1.05f,.4f,2);put(0,1236,38,1.15f,1.9f,2);put(5,1285,-46,1.3f,2.2f,3);put(0,1322,33,.8f,.2f,2);put(5,1452,30,.85f,3.1f,2);put(0,1500,-36,1.25f,4.f,3);put(5,1548,-12,.7f,5.f,2);put(0,1600,40,1.0f,2.6f,2);put(5,1640,-44,1.15f,1.f,3);
  put(1,300,44,1.2f,.3f,1);put(0,405,-47,1.1f,.8f,3);put(5,436,-60,1.25f,2.f,4);put(1,520,-34,.9f,1.6f,1.5f);put(0,2330,33,1.15f,.6f,3);put(5,2372,40,1.2f,1.9f,4);put(0,2560,-34,1.0f,2.8f,4);put(5,2700,-36,1.2f,.4f,5);put(0,2780,38,1.3f,1.2f,3);put(1,2835,-46,1.3f,.2f,2);put(5,3010,-58,1.4f,1.1f,3);put(0,3190,66,1.5f,.3f,3);put(5,3260,-72,1.6f,2.3f,4);put(0,3330,-80,1.4f,.5f,4);
  put(1,860,24,.8f,1.4f,1.2f);put(1,1055,-26,.85f,1.7f,1.f);put(3,1760,-38,1.1f,.4f,1);put(1,1985,36,1.0f,1.1f,1);put(0,2190,-37,.95f,3.f,2);
  // and the many that lie about at the edges
  for(float z=90;z<3480;z+=R.f(13,31)){Key K=keyAt(z);for(int s=-1;s<2;s+=2){if(R.f()<.30f)continue;float d=s*(K.w*R.f(.92f,1.10f)+R.f(2,26)),side=s<0?K.L:K.R;int k=R.f()<.42f?3:R.f()<.55f?2:R.f()<.6f?1:2;if(side<-.4f&&k==1)k=3;float sc=k==2?R.f(.7f,1.7f):R.f(.55f,1.1f);if(clear(z,d,KIND[k].half.x*sc*.7f))put(k,z,d,sc,R.f(0,6.28f),k==2?1.f:1.3f,.12f);}}
  // boulders in the way
  const float B[][3]={{610,-7,1.2f},{790,8,1.3f},{905,-9,1.1f},{1160,12,1.6f},{1345,-20,1.5f},{1470,-14,1.7f},{1575,14,1.3f},{1720,-12,1.6f},{1735,16,1.2f},{1850,10,1.4f},{2000,-13,1.5f},{2085,13,1.3f},{2290,-9,1.4f},{2430,9,1.0f},{2610,-10,1.1f},{2880,-18,1.7f},{2960,22,1.6f},{3060,4,1.5f},{3155,26,1.7f},{3200,-28,1.5f}};
  for(auto&b:B){put(6,b[0],b[1],b[2],R.f(0,6.28f),.55f,.25f);if(R.f()<.6f)put(6,b[0]+R.f(-5,5),b[1]+R.f(4,8)*(R.f()<.5f?-1:1),b[2]*R.f(.4f,.7f),R.f(0,6.28f),.5f,.25f);}
  // the forest begins where the air grows thicker: in groups, never on the run, never on a doorstep
  int trees=0;vector<V>T;for(int i=0;i<9000&&trees<270;i++){float z,x;bool camp=trees<95;if(camp){V c=siteAt(0);float a=R.f()*6.283f,r=R.f(SITES[0].r+7,SITES[0].r+85);x=c.x+r*cosf(a);z=c.z+r*sinf(a);}else{z=R.f(2330,3620);Key K=keyAt(z);float d=(R.f()<.5f?-1:1)*(K.w+4+powf(R.f(),1.5f)*95),q=courseDX(z);x=cx(z)+d*sqrtf(1+q*q);}if(z>3690||z<2300)continue;float q=courseDX(z),side=(x-cx(z))/sqrtf(1+q*q);if(z<3440&&fabsf(side)<keyAt(z).w+3.5f)continue;float y=H.smooth(x,z);if(y>2560||y<1985)continue;float gx=(H.smooth(x+2,z)-H.smooth(x-2,z))/4,gz=(H.smooth(x,z+2)-H.smooth(x,z-2))/4;if(gx*gx+gz*gz>.62f)continue;if(fbm2(x*.021f,z*.021f,2,640)<(camp?-.22f:-.05f)+.5f*sst(2420,2560,y))continue;bool ok=true;for(int k=0;k<NSITE&&ok;k++){V c=siteAt(k);if(hypotf(c.x-x,c.z-z)<SITES[k].r+(k==0?8:5))ok=false;}for(V t:T)if(ok&&hypotf(t.x-x,t.z-z)<3.4f)ok=false;for(auto&p:L)if(ok&&p.k<TREE&&hypotf(p.p.x-x,p.p.z-z)<KIND[p.k].half.x*p.s+1.5f)ok=false;if(!ok)continue;int k=R.f()<.24f?9:R.f()<.45f?8:7;float s=k==9?R.f(.7f,1.35f):R.f(.72f,1.28f);T.push_back({x,y,z});L.push_back({k,{x,y-.12f*s,z},s,R.f(0,6.283f),R.f(-.03f,.03f),R.f(-.03f,.03f)});trees++;}
  {V c=siteAt(0);int n=0;for(V t:T)n+=hypotf(t.x-c.x,t.z-c.z)<SITES[0].r+90;printf("%d trees, %d round the camp (radius %.0f)\n",trees,n,SITES[0].r);}return L;}
int main(int c,char**v){string m=v[1],o=v[2];
  if(m=="shapes"){for(int k=0;k<NK;k++){Sdf s;s.make(k,false);Mesh g=nets(s,k);saveSdf(o+"/stone_"+std::to_string(k)+".sdf",s);FILE*f=fopen((o+"/stone_"+std::to_string(k)+".mesh").c_str(),"wb");int a=g.p.size(),b=g.t.size();fwrite(&a,4,1,f);fwrite(&b,4,1,f);fwrite(g.p.data(),12,a,f);fwrite(g.n.data(),12,a,f);fwrite(g.ao.data(),4,a,f);fwrite(g.t.data(),4,b,f);fclose(f);printf("%s %d points %d triangles\n",KIND[k].n,a,b/3);}return 0;}
  Grid h(NN,NC,NX0,NZ0),s=h;h.load(o+"/near_h.f32");Sdf S[NK];for(int k=0;k<NK;k++)loadSdf(o+"/stone_"+std::to_string(k)+".sdf",S[k]);
  if(m=="place"){if(!s.load(o+"/near_s0.f32")){s.load(o+"/near_s.f32");s.save(o+"/near_s0.f32");}Grid H=h;for(size_t i=0;i<H.a.size();i++)H.a[i]+=s.a[i];auto L=choose(H);
    // wind leaves a drift behind a stone and scours a hollow in front of it
    Grid R(NN,NC,NX0,NZ0,0);for(auto&P:L){const Kind&K=KIND[P.k];float r=(K.half.x+3)*P.s+9;int i0=(P.p.x-r-NX0)/NC,i1=(P.p.x+r-NX0)/NC,j0=(P.p.z-r-NZ0)/NC,j1=(P.p.z+r-NZ0)/NC;Q4 q=qc(turn(P));
      #pragma omp parallel for
      for(int j=max(0,j0);j<=min(NN-1,j1);j++)for(int i=max(0,i0);i<=min(NN-1,i1);i++){float x=NX0+i*NC,z=NZ0+j*NC,g=H.at(i,j);V l=qr(q,V{x,g+.4f,z}-P.p)*(1/P.s);float d=S[P.k].in(l)?S[P.k].s(l)*P.s:max(0.f,S[P.k].s(l)*P.s)+len(l-V{clampf(l.x,-K.half.x,K.half.x),clampf(l.y,-K.base,K.half.y*2),clampf(l.z,-K.half.z,K.half.z)})*P.s;
          float up=(P.k>=TREE?.8f:1.f)*min(P.k>=TREE?.45f:1.7f,.35f*K.half.x*P.s*.4f)*expf(-max(d,0.f)/(1.6f+.10f*K.half.x*P.s));s.at(i,j)+=up*(P.k==4?.4f:1);
          // how high it stands here
          float top=0;for(float y=K.half.y*2*P.s;y>0;y-=S[P.k].c*P.s*1.5f){V a=qr(q,V{x,P.p.y+y,z}-P.p)*(1/P.s);if(S[P.k].in(a)&&S[P.k].s(a)<0){top=P.p.y+y;break;}}if(top>0&&P.k!=4)R.at(i,j)=max(R.at(i,j),top-(h.at(i,j)+s.at(i,j)));}}
    // houses throw their shadow too, and the page is told where they are
    {FILE*f=fopen((o+"/town.json").c_str(),"w");fprintf(f,"{\"sites\":[");for(int k=0;k<NSITE;k++){V c=siteAt(k);fprintf(f,"%s[%.2f,%.2f,%.1f]",k?",":"",c.x,c.z,SITES[k].r);}fprintf(f,"],\"houses\":[");
     for(int k=0;k<NHOUSE;k++){V p=houseAt(k);float a=houseYaw(k),y=1e9;V b=HALF[HOUSES[k].kind];for(int e=0;e<9;e++)y=min(y,h.smooth(p.x+(e%3-1)*b.x,p.z+(e/3-1)*b.z)+s.smooth(p.x+(e%3-1)*b.x,p.z+(e/3-1)*b.z));fprintf(f,"%s[%d,%.2f,%.2f,%.2f,%.4f,%d]",k?",":"",HOUSES[k].kind,p.x,y-.05f,p.z,a,HOUSES[k].site);
      for(int j=0;j<NN;j++)for(int i=0;i<NN;i++){float x=NX0+i*NC-p.x,z=NZ0+j*NC-p.z;if(fabsf(x)>9||fabsf(z)>9)continue;float u=cosf(a)*x-sinf(a)*z,w=sinf(a)*x+cosf(a)*z;if(fabsf(u)<b.x&&fabsf(w)<b.z)R.at(i,j)=max(R.at(i,j),b.y*(1-.45f*fabsf(w)/b.z));}}
     {V b=siteAt(5);fprintf(f,"],\"bunker\":[%.2f,%.2f,%.2f,%.4f]}\n",b.x,h.smooth(b.x,b.z)+s.smooth(b.x,b.z),b.z,-PI/2);}fclose(f);}
    s.save(o+"/near_s.f32");R.save(o+"/rocks.f32");FILE*f=fopen((o+"/places.txt").c_str(),"w");for(auto&P:L){Q4 q=turn(P);fprintf(f,"%d %.3f %.3f %.3f %.3f %.5f %.5f %.5f %.5f\n",P.k,P.p.x,P.p.y,P.p.z,P.s,q.x,q.y,q.z,q.w);}fclose(f);printf("%zu stones\n",L.size());return 0;}
  // light
  s.load(o+"/near_s.f32");for(size_t i=0;i<h.a.size();i++)h.a[i]+=s.a[i];Grid F(FN,FC,FX0,FZ0),G=F;F.load(o+"/far_h.f32");G.load(o+"/far_s.f32");for(size_t i=0;i<F.a.size();i++)F.a[i]+=G.a[i];
  struct T{int k;V p;float s;Q4 q;};vector<T>L;{FILE*f=fopen((o+"/places.txt").c_str(),"r");T t;while(fscanf(f,"%d %f %f %f %f %f %f %f %f",&t.k,&t.p.x,&t.p.y,&t.p.z,&t.s,&t.q.x,&t.q.y,&t.q.z,&t.q.w)==9)L.push_back(t);fclose(f);}
  vector<V>P[NK],N[NK];for(int k=0;k<NK;k++){FILE*f=fopen((o+"/stone_"+std::to_string(k)+".thin").c_str(),"rb");int n;size_t r=fread(&n,4,1,f);P[k].resize(n);N[k].resize(n);r+=fread(P[k].data(),12,n,f);r+=fread(N[k].data(),12,n,f);fclose(f);}
  auto ground=[&](float x,float z){float u=(x-NX0)/NC,w=(z-NZ0)/NC;return u>1&&w>1&&u<NN-2&&w<NN-2?h.lin(x,z):F.lin(x,z);};V D=sunDir();FILE*f=fopen((o+"/stonelight.bin").c_str(),"wb");
  for(size_t a=0;a<L.size();a++){T&t=L[a];int n=P[t.k].size();vector<uint8_t>out(n*2);vector<int>nb;for(size_t b=0;b<L.size();b++)if(b!=a){V d=L[b].p-t.p;if(len(d)<130)nb.push_back(b);}
    #pragma omp parallel for schedule(dynamic,256)
    for(int i=0;i<n;i++){V p=t.p+qr(t.q,P[t.k][i])*t.s,w=qr(t.q,N[t.k][i]);auto hit=[&](V d,float far,float e0){float vis=1;
          {float q=e0;Q4 r=qc(t.q);V ld=qr(r,d),lp=P[t.k][i]+N[t.k][i]*(S[t.k].c*.7f);while(q<70){V x=lp+ld*q;if(!S[t.k].in(x)&&q>2)break;float g=S[t.k].s(x);vis=min(vis,sat(.5f+g/(q*.05f+S[t.k].c*.3f)));if(vis<=.02f)return 0.f;q+=max(S[t.k].c*.6f,g*.7f);}}
          for(float q=1.5f;q<far;q+=max(1.4f,q*.05f)){V x=p+d*q;float e=(x.y-ground(x.x,x.z))/q;vis=min(vis,sat(.6f+e/.03f));if(vis<=.02f)return 0.f;if(x.y>4000)break;}
          for(int b:nb){T&u=L[b];const Kind&K=KIND[u.k];float R=(K.half.y+K.half.x)*u.s;V c0=u.p+V{0,K.half.y*u.s*.6f,0}-p;float along=dot(c0,d);if(along<0||len(c0-d*along)>R||along>far)continue;Q4 r=qc(u.q);float q=max(0.f,along-R);while(q<along+R){V x=qr(r,p+d*q-u.p)*(1/u.s);float g=S[u.k].in(x)?S[u.k].s(x)*u.s:1.5f;if(g<0)return 0.f;q+=max(S[u.k].c*u.s*.8f,g*.8f);}}return vis;};
        float ndl=dot(w,D);float sun=ndl>-.1f?hit(D,2500,.15f):0;Rng R(i*31+a);float sky=0;const int Q=14;for(int q=0;q<Q;q++){float g=R.f()*2*PI,z=1-2*R.f(),rr=sqrtf(max(0.f,1-z*z));V d=nrm(w*1.02f+V{rr*cosf(g),z,rr*sinf(g)});sky+=d.y<-.02f?0.f:hit(d,60,.3f);}
        out[i*2]=255*sun+.5f;out[i*2+1]=255*(sky/Q)+.5f;}
    fwrite(out.data(),1,out.size(),f);}
  fclose(f);printf("light done\n");}
