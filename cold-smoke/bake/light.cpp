// How much of the sun and of the sky every point of the mountain sees. ./light near|far out  (rocks.f32: optional heights of placed rocks, added for "sunAll")
#include "common.h"
int main(int c,char**v){string m=v[1],o=v[2];bool so=m=="south",nr=m=="near"||so;Grid h(nr?NN:FN,nr?NC:FC,so?SX0:nr?NX0:FX0,so?SZ0:nr?NZ0:FZ0),s=h,F(FN,FC,FX0,FZ0),G=F;h.load(o+"/"+m+"_h.f32");s.load(o+"/"+m+"_s.f32");F.load(o+"/far_h.f32");G.load(o+"/far_s.f32");
  for(size_t i=0;i<h.a.size();i++)h.a[i]+=s.a[i];for(size_t i=0;i<F.a.size();i++)F.a[i]+=G.a[i];
  Grid rk=h;std::fill(rk.a.begin(),rk.a.end(),0.f);bool rocks=nr&&!so&&rk.load(o+"/rocks.f32");float top=0;for(float x:F.a)top=max(top,x);top+=60;
  int n=h.n;vector<uint8_t>out((size_t)n*n*4);V S=sunDir();
  // height of the ground anywhere: the fine map where there is one
  auto H=[&](float x,float z,bool withRocks){if(nr){float u=(x-h.x0)/h.c,w=(z-h.z0)/h.c;if(u>1&&w>1&&u<n-2&&w<n-2)return h.lin(x,z)+(withRocks?rk.lin(x,z):0);}return F.lin(x,z);};
  #pragma omp parallel for schedule(dynamic,8)
  for(int j=0;j<n;j++)for(int i=0;i<n;i++){size_t q=(size_t)j*n+i;float x=h.x0+i*h.c,z=h.z0+j*h.c,y=h.a[q];
    float sun[2]={1,1};for(int k=0;k<(rocks?2:1);k++){float vis=1,t=h.c*1.0f;while(true){float Y=y+.25f+S.y*t;if(Y>top||t>9000)break;float e=(Y-H(x+S.x*t,z+S.z*t,k))/t;vis=min(vis,.5f+e/.034f);if(vis<=0){vis=0;break;}t+=max(h.c*.6f,t*.014f);}sun[k]=sst(0,1,vis);}if(!rocks)sun[1]=sun[0];
    // the sky, by the horizon in sixteen directions, for a surface that faces the way this one does
    float gx=(h.at(i+1,j)-h.at(i-1,j))/(2*h.c),gz=(h.at(i,j+1)-h.at(i,j-1))/(2*h.c);V N=nrm({-gx,1,-gz});float sky=0,un=0;const int D=16;for(int k=0;k<D;k++){float a=(k+.5f)*2*PI/D+h01(hsh((uint32_t)q))*.39f,cx=cosf(a),cz=sinf(a),best=0;for(float t=h.c*1.2f;t<(nr?900:2600);t*=1.42f){float e=(H(x+cx*t,z+cz*t,rocks)-y)/t;best=max(best,e);}
      float g=atanf(best);for(int e=0;e<5;e++){float E=(e+.5f)*(PI/2)/5;V d{cx*cosf(E),sinf(E),cz*cosf(E)};float w=max(0.f,dot(N,d))*cosf(E);un+=w;sky+=w*sat((E-g)/.16f+.5f);}}
    sky/=max(un,1e-4f);
    out[q*4]=255*sun[0]+.5f;out[q*4+1]=255*sun[1]+.5f;out[q*4+2]=255*sat(sky)+.5f;out[q*4+3]=255*sat(s.a[q]/1.5f)+.5f;}
  // a soft edge, so that the grid does not show in it
  {vector<uint8_t>b=out;
  #pragma omp parallel for
  for(int j=1;j<n-1;j++)for(int i=1;i<n-1;i++)for(int k=0;k<2;k++){int s=0;static const int W[3]={1,2,1};for(int a=-1;a<2;a++)for(int c=-1;c<2;c++)s+=W[a+1]*W[c+1]*b[(((size_t)j+a)*n+i+c)*4+k];out[((size_t)j*n+i)*4+k]=(s+8)>>4;}}
  FILE*f=fopen((o+"/"+m+"_l.rgba").c_str(),"wb");fwrite(out.data(),1,out.size(),f);fclose(f);}
