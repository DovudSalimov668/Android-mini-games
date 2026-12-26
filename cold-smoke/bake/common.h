// Shared bits of the bakers: vectors, noise, the line of the run.
#pragma once
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <cstring>
#include <vector>
#include <string>
#include <algorithm>
#include <queue>
#include <functional>
#include <omp.h>
using std::vector; using std::string; using std::min; using std::max;
typedef float f32;
const float PI=3.14159265f;
struct V{float x,y,z;};
static inline V operator+(V a,V b){return{a.x+b.x,a.y+b.y,a.z+b.z};}
static inline V operator-(V a,V b){return{a.x-b.x,a.y-b.y,a.z-b.z};}
static inline V operator*(V a,float s){return{a.x*s,a.y*s,a.z*s};}
static inline V operator*(V a,V b){return{a.x*b.x,a.y*b.y,a.z*b.z};}
static inline float dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}
static inline V cross(V a,V b){return{a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};}
static inline float len(V a){return sqrtf(dot(a,a));}
static inline V nrm(V a){float l=len(a);return l>1e-20f?a*(1/l):V{0,1,0};}
static inline float clampf(float x,float a,float b){return x<a?a:x>b?b:x;}
static inline float sat(float x){return clampf(x,0,1);}
static inline float mixf(float a,float b,float t){return a+(b-a)*t;}
static inline V mixv(V a,V b,float t){return a+(b-a)*t;}
static inline float sst(float a,float b,float x){float t=sat((x-a)/(b-a));return t*t*(3-2*t);}
static inline uint32_t hsh(uint32_t x){x^=x>>16;x*=0x7feb352dU;x^=x>>15;x*=0x846ca68bU;x^=x>>16;return x;}
static inline uint32_t hsh3(int x,int y,int z){return hsh((uint32_t)x*73856093u^hsh((uint32_t)y*19349663u^hsh((uint32_t)z*83492791u)));}
static inline float h01(uint32_t h){return (h&0xffffff)/16777216.f;}
struct Rng{uint32_t s;Rng(uint32_t a):s(hsh(a+1)){}uint32_t u(){s=s*1664525u+1013904223u;return hsh(s);}float f(){return h01(u());}float f(float a,float b){return a+(b-a)*f();}};
static inline float fade(float t){return t*t*t*(t*(t*6-15)+10);}
static inline float g2(uint32_t h,float x,float y){float a=(h&1023)*(2*PI/1024);return cosf(a)*x+sinf(a)*y;}
static inline float noise2(float x,float y,int s=0){int i=(int)floorf(x),j=(int)floorf(y);float u=x-i,v=y-j,U=fade(u),W=fade(v);
  return 1.45f*mixf(mixf(g2(hsh3(i,j,s),u,v),g2(hsh3(i+1,j,s),u-1,v),U),mixf(g2(hsh3(i,j+1,s),u,v-1),g2(hsh3(i+1,j+1,s),u-1,v-1),U),W);}
static inline float g3(uint32_t h,float x,float y,float z){static const float G[16][3]={{1,1,0},{-1,1,0},{1,-1,0},{-1,-1,0},{1,0,1},{-1,0,1},{1,0,-1},{-1,0,-1},{0,1,1},{0,-1,1},{0,1,-1},{0,-1,-1},{1,1,0},{-1,1,0},{0,-1,1},{0,-1,-1}};const float*g=G[h&15];return g[0]*x+g[1]*y+g[2]*z;}
static inline float noise3(V p,int s=0){int i=(int)floorf(p.x),j=(int)floorf(p.y),k=(int)floorf(p.z);float x=p.x-i,y=p.y-j,z=p.z-k,u=fade(x),v=fade(y),w=fade(z);int S=s*131;
  auto G=[&](int a,int b,int c){return g3(hsh3(i+a+S,j+b,k+c),x-a,y-b,z-c);};
  return mixf(mixf(mixf(G(0,0,0),G(1,0,0),u),mixf(G(0,1,0),G(1,1,0),u),v),mixf(mixf(G(0,0,1),G(1,0,1),u),mixf(G(0,1,1),G(1,1,1),u),v),w);}
static inline float fbm2(float x,float y,int o,int s=0,float g=.5f){float a=1,r=0;for(int i=0;i<o;i++){r+=a*noise2(x,y,s+i);float X=.8f*x-.6f*y,Y=.6f*x+.8f*y;x=X*2.03f+7.1f;y=Y*2.03f-3.3f;a*=g;}return r;}
static inline float ridge2(float x,float y,int o,int s=0,float g=.5f){float a=1,r=0,w=1;for(int i=0;i<o;i++){float n=1-fabsf(noise2(x,y,s+i));n*=n;r+=a*n*w;w=sat(n*1.6f);float X=.8f*x-.6f*y,Y=.6f*x+.8f*y;x=X*2.07f+5.3f;y=Y*2.07f+1.7f;a*=g;}return r;}
static inline float fbm3(V p,int o,int s=0,float g=.5f){float a=1,r=0;for(int i=0;i<o;i++){r+=a*noise3(p,s+i);p=V{p.x*.8f-p.z*.6f,p.y,p.x*.6f+p.z*.8f}*2.03f+V{1.7f,9.2f,3.1f};a*=g;}return r;}
// distance to the nearest and second nearest point of a jittered lattice
static inline void voro3(V p,float&f1,float&f2,uint32_t&id,int s=0){int i=(int)floorf(p.x),j=(int)floorf(p.y),k=(int)floorf(p.z);f1=f2=1e9;for(int a=-1;a<2;a++)for(int b=-1;b<2;b++)for(int c=-1;c<2;c++){uint32_t h=hsh3(i+a+s*977,j+b,k+c);V q{i+a+h01(h),j+b+h01(hsh(h)),k+c+h01(hsh(h^77))};float d=len(q-p);if(d<f1){f2=f1;f1=d;id=h;}else if(d<f2)f2=d;}}
struct Grid{int n=0;float c=1,x0=0,z0=0;vector<f32>a;Grid(){}Grid(int n,float c,float x0,float z0,float v=0):n(n),c(c),x0(x0),z0(z0),a((size_t)n*n,v){}
  f32&at(int i,int j){return a[(size_t)j*n+i];}float at(int i,int j)const{i=clampf(i,0,n-1);j=clampf(j,0,n-1);return a[(size_t)j*n+i];}
  float lin(float x,float z)const{float u=(x-x0)/c,v=(z-z0)/c;int i=floorf(u),j=floorf(v);float s=u-i,t=v-j;return mixf(mixf(at(i,j),at(i+1,j),s),mixf(at(i,j+1),at(i+1,j+1),s),t);}
  static float cub(float a,float b,float c,float d,float t){float t2=t*t,t3=t2*t;return(a*(1-3*t+3*t2-t3)+b*(4-6*t2+3*t3)+c*(1+3*t+3*t2-3*t3)+d*t3)/6;}
  float smooth(float x,float z)const{float u=(x-x0)/c,v=(z-z0)/c;int i=floorf(u),j=floorf(v);float s=u-i,t=v-j,r[4];for(int k=0;k<4;k++)r[k]=cub(at(i-1,j-1+k),at(i,j-1+k),at(i+1,j-1+k),at(i+2,j-1+k),s);return cub(r[0],r[1],r[2],r[3],t);}
  void save(string f)const{FILE*o=fopen(f.c_str(),"wb");fwrite(a.data(),4,a.size(),o);fclose(o);}
  bool load(string f){FILE*o=fopen(f.c_str(),"rb");if(!o)return false;size_t k=fread(a.data(),4,a.size(),o);fclose(o);return k==a.size();}};
const int NN=2048;const float NC=2,NX0=-2048,NZ0=-300;        // the near map: 4 km a side, 2 m apart
const float SX0=-900,SZ0=3760;                                   // the south map: just as fine, the mountain beyond the clouds
const int FN=2048;const float FC=10,FX0=-10240,FZ0=-8240;     // the far map: 20 km a side, 10 m apart
const float CLOUD=1960;                                      // the top of the cloud sea
// where the sun stands: ahead and to the left, low over the clouds
const float SUN_AZ=-74*PI/180,SUN_EL=16.5f*PI/180;
static inline V sunDir(){return{sinf(SUN_AZ)*cosf(SUN_EL),sinf(SUN_EL),cosf(SUN_AZ)*cosf(SUN_EL)};}
// ---- the line of the run: it always goes towards +z
struct Key{float z,w,L,R,s;};   // half width, left side, right side (+1 a wall, -1 a drop), steepness
static const Key KEYS[]={{-300,60,-.5,.3,.03},{0,46,-.6,.35,.12},{70,46,-.7,.45,.36},{330,42,-.9,.6,.44},{520,26,.5,.9,.37},{640,17,1.0,1.0,.33},{980,17,1.0,1.0,.33},{1130,40,.2,.7,.27},{1330,52,-.4,.6,.40},{1640,48,-.7,.7,.32},{1800,34,.4,.8,.25},{2050,30,.8,.8,.25},{2240,30,.2,.5,.30},{2380,21,-1,-.55,.36},{2680,21,-1,-.8,.42},{2860,40,-.6,.3,.38},{3080,62,-.3,.6,.32},{3380,70,-.4,.5,.20},{3560,80,-.3,.5,.07},{4000,90,-.3,.5,.05}};
static inline Key keyAt(float z){const int n=sizeof(KEYS)/sizeof(Key);if(z<=KEYS[0].z)return KEYS[0];for(int i=1;i<n;i++)if(z<KEYS[i].z){float t=(z-KEYS[i-1].z)/(KEYS[i].z-KEYS[i-1].z);t=t*t*(3-2*t);const Key&a=KEYS[i-1],&b=KEYS[i];return{z,mixf(a.w,b.w,t),mixf(a.L,b.L,t),mixf(a.R,b.R,t),mixf(a.s,b.s,t)};}return KEYS[n-1];}
static inline float courseX(float z){auto f=[](float z){return 135*sinf(z*2*PI/1750)+34*sinf(z*2*PI/640+.8f);};return f(z)-f(0);}
static inline float courseDX(float z){return(courseX(z+1)-courseX(z-1))/2;}
// natural lips to fly from: where, how far to the side, how high, how wide
struct Lip{float z,d,h,w;};
static const Lip LIPS[]={{235,-8,2.2,13},{430,10,3.0,15},{735,-3,2.0,10},{930,4,2.4,10},{1235,-14,3.4,16},{1235,20,2.2,12},{1480,8,3.8,18},{1600,-22,2.6,13},{1905,0,3.2,16},{2120,-7,2.8,14},{2470,3,2.6,11},{2650,-3,3.0,11},{2910,12,4.2,20},{3110,-16,3.4,18},{3230,14,3.6,18}};
struct Course{vector<float>y;float z0=-300;int n=0;Course(){n=4400;y.resize(n);float h=3300+0;int o=300;y[o]=h;for(int i=o+1;i<n;i++)y[i]=y[i-1]-keyAt(z0+i-.5f).s;for(int i=o-1;i>=0;i--)y[i]=y[i+1]+keyAt(z0+i+.5f).s;}
  float at(float z)const{float u=clampf(z-z0,0,n-1.001f);int i=u;return mixf(y[i],y[i+1],u-i);}};
// ---- places where people live: levelled ground, and the houses on it
struct Site{float z,d,r,blend;};static const Site SITES[]={{3505,4,46,40},{6,31,9,12},{1122,29,8,12},{1806,-25,8,12},{2932,-37,9,14},{3296,63,7,9}};static const int NSITE=6;   // the last one is where the bunker is
struct House{int site,kind;float dx,dz;};static const House HOUSES[]={{0,0,-24,17},{0,0,27,5},{0,1,-33,-17},{0,1,14,-31},{0,1,29,31},{0,1,-6,40},{1,1,0,0},{2,1,0,0},{3,1,0,0},{4,1,0,0}};static const int NHOUSE=10;
static const V HALF[2]={{5.6f,5.6f,3.9f},{3.0f,4.2f,2.5f}};
static inline V siteAt(int i){const Site&s=SITES[i];float q=courseDX(s.z);return{courseX(s.z)+s.d*sqrtf(1+q*q),0,s.z};}
static inline V houseAt(int i){V p=siteAt(HOUSES[i].site);p.x+=HOUSES[i].dx;p.z+=HOUSES[i].dz;return p;}
// every door looks at the middle of its place; the lonely huts look down the mountain
static inline float houseYaw(int i){const House&h=HOUSES[i];return h.dx==0&&h.dz==0?(SITES[h.site].d>0?-1.1f:1.1f):atan2f(-h.dx,-h.dz);}
// ---- the south: a terrace for a town, a lake that froze flat, the very top, a field above the town. y 0: as high as the ground lies there
struct Flat{float x,z,r,blend,y;};static const Flat FLATS[]={{1625,5180,84,64,0},{1450,5910,78,40,0},{1710,7010,9,16,0},{1640,4710,46,46,0}};static const int NFLAT=4;
