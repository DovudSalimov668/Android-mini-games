// Everything the graphics card runs. Light comes from the baked sky (dome, sky), the baked maps of sun and open sky on the ground, and two shadow maps near the rider.
const HEAD=`
uniform vec3 uCam,uSun,uSunC,uSH[9];uniform float uExpo,uK,uTime;uniform vec2 uElev;uniform vec4 uAir;uniform sampler2D tDome,tSky;   // uAir: thickness of falling snow, haze, disc of the sun, its glow
const float PI=3.14159265;
float sat(float x){return clamp(x,0.,1.);}
vec3 open(vec3 s){s=min(s,vec3(.9985));s*=s;return uK*s/(1.-s);}
vec2 domeUV(vec3 d){return vec2(atan(d.x,d.z)/(2.*PI)+.5,.5-asin(clamp(d.y,-1.,1.))/PI);}
vec3 dome(vec3 d){return open(textureLod(tDome,domeUV(d),0.).rgb);}
vec3 skyAt(vec3 d,float lod){float e=asin(clamp(d.y,-1.,1.));vec3 far=dome(d);if(e>uElev.y)return far;vec3 s=open(textureLod(tSky,vec2(atan(d.x,d.z)/(2.*PI)+.5,(uElev.y-max(e,uElev.x+.002))/(uElev.y-uElev.x)),lod).rgb);return mix(s,far,smoothstep(uElev.y-.09,uElev.y-.002,e));}
// light from the whole sky, and from the snow below, on a surface that faces n
vec3 around(vec3 n){return max(vec3(0),uSH[0]*.282095+uSH[1]*(.488603*n.y)+uSH[2]*(.488603*n.z)+uSH[3]*(.488603*n.x)+uSH[4]*(1.092548*n.x*n.y)+uSH[5]*(1.092548*n.y*n.z)+uSH[6]*(.315392*(3.*n.z*n.z-1.))+uSH[7]*(1.092548*n.x*n.z)+uSH[8]*(.546274*(n.x*n.x-n.y*n.y)));}
// air between here and there, and the cloud that lies in the valleys
vec3 mist(vec3 v){return(uSunC*.26+around(vec3(0,1,0)))/PI*mix(.80,1.12,sat(v.y*1.4+.25));}
vec3 haze(vec3 c,vec3 p){vec3 v=p-uCam;float d=length(v);v/=d;vec3 ex=exp(-(vec3(5.8,13.56,33.1)*1e-6*.80+.9e-6)*d*1.15*uAir.y);vec3 air=dome(normalize(vec3(v.x,max(v.y,.015),v.z)));c=c*ex+air*(1.-ex);if(uAir.x>0.)c=mix(dome(normalize(vec3(v.x,max(v.y,0.)+.05,v.z))),c,exp(-uAir.x*d));
  float H=46.,top=1935.+38.*sin(p.x*.0021+1.)*sin(p.z*.0017)+22.*sin(p.x*.0063-p.z*.0051),mx=mix(6.,-.25,smoothstep(top+60.,top-70.,uCam.y)),a=exp(clamp((top-uCam.y)/H,-30.,mx)),b=exp(clamp((top-p.y)/H,-30.,mx)),dy=p.y-uCam.y,k=abs(dy)>.5&&mx>5.9?H*(a-b)/dy:mix(a,b,.5);float f=1.-exp(-.0042*max(k,0.)*d);
  vec3 q=skyAt(vec3(v.x,min(v.y,-.03),v.z)/length(vec3(v.x,min(v.y,-.03),v.z)),2.5);if(mx<5.9)q=mix(q,mist(v),smoothstep(5.9,2.5,mx));return mix(c,q,sat(f));}
// lamps: place and reach, way and width, colour
uniform vec4 uLp[4],uLd[4];uniform vec3 uLc[4];uniform int uLn;
vec3 lamps(vec3 p,vec3 n){vec3 r=vec3(0);if(uLn>0)for(int i=0;i<4;i++){vec3 v=uLp[i].xyz-p;float d=length(v)+.001;v/=d;float f=sat(1.-pow(d/uLp[i].w,4.));r+=uLc[i]*(f*f/(1.+d*d*.35)*smoothstep(uLd[i].w,min(uLd[i].w+.30,1.),dot(-v,uLd[i].xyz))*sat(dot(n,v)*.88+.12));}return r;}
// the picture is kept squeezed, so that edges against the bright sky stay smooth
vec4 keep(vec3 c){c*=uExpo;return vec4(c/(1.+max(c.r,max(c.g,c.b))),1.);}
float hash(vec2 p){vec3 q=fract(vec3(p.xyx)*.1031);q+=dot(q,q.yzx+33.33);return fract((q.x+q.y)*q.z);}
vec3 hash3(vec2 p){vec3 q=fract(vec3(p.xyx)*vec3(.1031,.1030,.0973));q+=dot(q,q.yxz+33.33);return fract((q.xxy+q.yzz)*q.zyx);}
float vn(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}
float ggx(vec3 n,vec3 v,vec3 l,float r,float f0){vec3 h=normalize(v+l);float a=r*r,nh=sat(dot(n,h)),nl=sat(dot(n,l)),nv=sat(dot(n,v))+1e-4,d=nh*nh*(a*a-1.)+1.;d=a*a/(PI*d*d);float k=a*.5,g=1./((nl*(1.-k)+k)*(nv*(1.-k)+k)*4.),f=f0+(1.-f0)*pow(1.-sat(dot(v,h)),5.);return d*g*f*nl;}
`;
const SHADOW=`
uniform highp sampler2DShadow tSh0,tSh1;uniform mat4 uSh0,uSh1;uniform vec4 uShC;   // uShC: middle of the near one, its reach
float pcf(highp sampler2DShadow t,vec3 p,float s){vec2 e=vec2(s/2048.);return(textureLod(t,p+vec3(-1.5*e.x,-.5*e.y,0),0.)+textureLod(t,p+vec3(.5*e.x,-1.5*e.y,0),0.)+textureLod(t,p+vec3(1.5*e.x,.5*e.y,0),0.)+textureLod(t,p+vec3(-.5*e.x,1.5*e.y,0),0.)+textureLod(t,p,0.))*.2;}
// x: light that gets past rocks and riders close by, y: how far that is known
vec2 near(vec3 p,vec3 n){vec3 a=(uSh0*vec4(p+n*.022+uSun*.01,1.)).xyz*.5+.5,b=(uSh1*vec4(p+n*.16+uSun*.08,1.)).xyz*.5+.5;float ea=max(abs(a.x-.5),abs(a.y-.5))*2.,eb=max(abs(b.x-.5),abs(b.y-.5))*2.;float kb=1.-smoothstep(.86,.98,eb),ka=1.-smoothstep(.80,.97,ea);if(b.z>1.||b.z<0.)kb=0.;float s=1.;if(kb>0.)s=pcf(tSh1,vec3(b.xy,b.z),1.4);if(ka>0.&&a.z<1.&&a.z>0.)s=min(s,mix(1.,pcf(tSh0,vec3(a.xy,a.z),1.5),ka));return vec2(s,kb);}
`;
export const ROCK=`
uniform sampler2D tRa,tRan,tRb,tRbn;
// grey, layered stone, laid on from three sides. gives the colour and turns the normal
void face(vec2 u,vec2 a,vec2 b,float w,inout vec3 c,inout vec3 C,inout vec3 F,inout vec2 ao,out vec2 t){t=vec2(0);if(w<.012)return;const float s1=1./5.3,s2=1./17.,s3=1./71.;
  c+=textureGrad(tRb,u*s1,a*s1,b*s1).rgb*w;C+=textureGrad(tRa,u*s2+.3,a*s2,b*s2).rgb*w;F+=textureGrad(tRb,u*s3+.6,a*s3,b*s3).rgb*w;vec3 x=textureGrad(tRbn,u*s1,a*s1,b*s1).rgb,y=textureGrad(tRan,u*s2+.3,a*s2,b*s2).rgb;vec2 z=textureGrad(tRbn,u*s3+.6,a*s3,b*s3).rg;t=(x.xy-.5)*1.7+(y.xy-.5)*1.9+(z-.5)*2.2;ao+=vec2(x.z,y.z)*w;}
vec3 stone(vec3 p,vec3 dx,vec3 dy,inout vec3 n,out float ao){vec3 w=pow(abs(n),vec3(5.));w/=w.x+w.y+w.z;w=max(w-.012,0.);w/=w.x+w.y+w.z;vec3 c=vec3(0),C=vec3(0),F=vec3(0);vec2 k=vec2(0),tx,ty,tz;
  face(p.zy,dx.zy,dy.zy,w.x,c,C,F,k,tx);face(p.xz,dx.xz,dy.xz,w.y,c,C,F,k,ty);face(p.xy,dx.xy,dy.xy,w.z,c,C,F,k,tz);
  n=normalize(n+(vec3(0,tx.y,tx.x)*w.x+vec3(ty.x,0,ty.y)*w.y+vec3(tz.x,tz.y,0)*w.z));ao=mix(1.,k.x,.8)*mix(1.,k.y,.7);
  float bed=p.y+.32*p.x-.18*p.z+3.*vn(p.xz*.06),st=vn(vec2(bed*.55+vn(p.zx*.07)*1.3,p.x*.013+p.z*.017)),band=vn(vec2(bed*.16,3.));
  vec3 col=c*C*F*8.;float l=dot(col,vec3(.33));col=mix(vec3(l),col,.30)*mix(vec3(.196,.200,.210),vec3(.290,.282,.272),band);col*=.70+.55*st;col*=mix(.72,1.12,vn(p.xz*.11+p.y*.07));
  // rust in the wet places, pale lichen in the dry ones
  float ru=smoothstep(.62,.9,vn(vec2(p.x*.23+p.z*.19,p.y*.09)));col=mix(col,col*vec3(1.28,1.02,.80),ru*.42);return col;}
`;
export const SNOW=`
uniform sampler2D tSa,tSb;
struct Snow{vec3 n;float h;};
// wind-worked snow: two scans at sizes that never line up, stronger in some places than in others. slope: dh/dx, dh/dz of the ground under it
Snow snowy(vec2 p,vec2 slope,float keepOut){float w=vn(p*.031),q=vn(p*.0083+7.);mat2 R=mat2(.94,.34,-.34,.94);vec2 a=R*p/6.1,b=p.yx/2.35+.37,c=R*p/27.+.2,d=p/.83;
  vec4 A=texture(tSb,a),B=texture(tSa,b),C=texture(tSb,c),D=texture(tSa,d);vec2 g=vec2(0);vec2 t=(C.xy-.5);g+=t*R*(2.1*(.45+.9*q));t=(A.xy-.5);g+=t*R*(1.9*(.25+1.1*w));t=(B.yx-.5);g+=t*(1.9*(.15+1.3*w*q+.25*q));g+=(D.xy-.5)*.75;
  Snow s;s.n=normalize(vec3(-slope.x+g.x*keepOut,1.,-slope.y+g.y*keepOut));s.h=mix(.5,A.z*.45+C.z*.35+B.z*.2,keepOut);return s;}
// single grains that catch the sun
float glint(vec3 p,vec3 v,vec3 n,float d){float s=max(1.,d*.0016/.0026),l=log2(s),L=floor(l),f=l-L;float r=0.;for(int i=0;i<2;i++){float c=.0050*exp2(L+float(i));vec2 g=p.xz/c,k=floor(g);vec3 h=hash3(k+17.*float(i));vec2 o=fract(g)-.5-(h.xy-.5)*.5;vec3 m=normalize(n*1.1+(hash3(k*1.7+3.1)-.5)*2.1);float a=dot(m,normalize(uSun+v));r+=(i==0?1.-f:f)*smoothstep(.9962,.9998,a)*smoothstep(.34,.05,length(o));}return r;}
vec3 snowLight(vec3 n,vec3 g,vec3 v,vec3 p,float sun,float sky,float cave,float d){
  float nl=dot(n,uSun),wrap=sat((nl+.10)/1.10);wrap*=mix(1.,wrap,.35);vec3 alb=vec3(.900,.930,.965);
  float vis=sky*mix(.72,1.,cave);vec3 amb=around(n)*vis+(uSunC*.20+around(vec3(0,1,0))*.9)*(1.-vis)*.62*vec3(.86,.94,1.05);
  vec3 c=alb/PI*(uSunC*wrap*sun*mix(.90,1.,cave)+amb);
  if(uLn>0)c+=alb/PI*lamps(p,n);
  // light that has gone in and comes out again nearby: warm edges to the shade, blue in the hollows
  c+=uSunC*vec3(.020,.030,.040)*sun*sat(.4-nl)*sat(nl+.6)*1.2;c=mix(c,c*vec3(.93,.98,1.045),(1.-cave)*.55);
  // the crust shines towards a low sun
  float nv=sat(dot(n,v));c+=uSunC*sun*(ggx(n,v,uSun,.52,.035)*.9+ggx(n,v,uSun,.30,.02)*.25);c+=skyAt(reflect(-v,mix(n,g,.5)),6.)*pow(1.-nv,5.)*.22*vis;
  if(d<70.)c+=uSunC*sun*glint(p,v,n,d)*(2.6*(1.-smoothstep(30.,70.,d)))*sat(nl*3.);return c;}
`;
// ---------- the ground
// two finely drawn squares may lie in one picture, the second under the first
const GRID='const vec2 N0=vec2(-2048.,-300.),N1=vec2(-900.,3760.),F0=vec2(-10240.,-8240.);uniform float uTwo;';
export const TERR_VS=GRID+`
in vec2 aP;uniform mat4 uVP;uniform vec4 uRing;uniform vec3 uEye;uniform sampler2D tH,tF;uniform float uHalf;out vec3 vP;
vec4 cw(float t){float u=t*t,v=u*t;return vec4(1.-3.*t+3.*u-v,4.-6.*u+3.*v,1.+3.*t+3.*u-3.*v,v)/6.;}
float row(sampler2D t,ivec2 i,vec4 a){return dot(a,vec4(texelFetch(t,ivec2(clamp(i.x-1,0,2047),i.y),0).r,texelFetch(t,ivec2(clamp(i.x,0,2047),i.y),0).r,texelFetch(t,ivec2(clamp(i.x+1,0,2047),i.y),0).r,texelFetch(t,ivec2(clamp(i.x+2,0,2047),i.y),0).r));}
float bs(sampler2D t,vec2 u,int o){ivec2 i=ivec2(floor(u));vec2 f=fract(u);vec4 a=cw(f.x),y=vec4(clamp(ivec4(i.y-1,i.y,i.y+1,i.y+2),0,2047)+o);return dot(cw(f.y),vec4(row(t,ivec2(i.x,y.x),a),row(t,ivec2(i.x,y.y),a),row(t,ivec2(i.x,y.z),a),row(t,ivec2(i.x,y.w),a)));}
float ground(vec2 p){vec2 u=(p-N0)/2.;if(u.x>2.&&u.y>2.&&u.x<2044.&&u.y<2044.)return bs(tH,u,0);if(uTwo>.5){u=(p-N1)/2.;if(u.x>2.&&u.y>2.&&u.x<2044.&&u.y<2044.)return bs(tH,u,2048);}return bs(tF,(p-F0)/10.,0);}
void main(){float c=uRing.z;vec2 g=uRing.xy+aP*c,q=(g-uEye.xz);float r=max(abs(q.x),abs(q.y))/(uHalf*c),k=smoothstep(.82,.97,r);vec2 o=floor(g/c+.5);g-=mod(o,2.)*c*k;
  float y=ground(g);if(c>40.)y-=c*.05;vP=vec3(g.x,y,g.y);gl_Position=uVP*vec4(vP,1.);}`;
export const TERR_FS=HEAD+SHADOW+ROCK+SNOW+GRID+`
in vec3 vP;out vec4 o;uniform sampler2D tN,tFN,tL,tFL,tDef,tOld;uniform vec4 uDef,uOld,uFoot;uniform float uDetail;
void main(){vec3 px=dFdx(vP),py=dFdy(vP);vec2 u=(vP.xz-N0)/4096.+.5/2048.;vec2 e=min(u,1.-u);bool nr=min(e.x,e.y)>.004;if(uTwo>.5){u.y*=.5;if(!nr){vec2 w=(vP.xz-N1)/4096.+.5/2048.;e=min(w,1.-w);if(min(e.x,e.y)>.004){nr=true;u=vec2(w.x,w.y*.5+.5);}}}vec2 sl;vec3 L;float ter;
  if(nr){sl=texture(tN,u).xy;vec4 M=texture(tL,u);L=M.rgb;ter=M.a;}else{vec2 f=(vP.xz-F0)/20480.+.5/2048.;sl=texture(tFN,f).xy;L=texture(tFL,f).rgb;ter=L.r;}
  vec3 V=uCam-vP;float d=length(V);V/=d;vec3 g=normalize(vec3(-sl.x,1.,-sl.y));
  // what riders have pressed into it
  float cut=0.,crumb=0.;vec2 ds=vec2(0);vec2 t=(vP.xz-uDef.xy)/uDef.z+.5;float in0=uDef.w*(1.-smoothstep(.44,.495,max(abs(t.x-.5),abs(t.y-.5))));
  if(in0>0.){float e1=1./2048.,m=uDef.z*e1;float a=textureLod(tDef,t+vec2(e1,0),0.).r,b=textureLod(tDef,t-vec2(e1,0),0.).r,c=textureLod(tDef,t+vec2(0,e1),0.).r,q=textureLod(tDef,t-vec2(0,e1),0.).r;ds+=vec2(a-b,c-q)/(2.*m)*in0;cut=textureLod(tDef,t,0.).r*in0;}
  vec2 t1=(vP.xz-uOld.xy)/uOld.z+.5;float in1=uOld.w*(1.-smoothstep(.42,.49,max(abs(t1.x-.5),abs(t1.y-.5))));
  if(in1>0.){float e1=1./2048.,m=uOld.z*e1;ds+=vec2(textureLod(tOld,t1+vec2(e1,0),0.).r-textureLod(tOld,t1-vec2(e1,0),0.).r,textureLod(tOld,t1+vec2(0,e1),0.).r-textureLod(tOld,t1-vec2(0,e1),0.).r)/(2.*m)*in1;cut+=textureLod(tOld,t1,0.).r*in1;}
  Snow s=snowy(vP.xz,sl+ds*.85,uDetail*mix(1.,.45,sat(length(ds)*2.)));
  // near rocks and the rider the shade is worked out afresh, further off it is taken from the map
  vec2 nh=near(vP,g);float sun=mix(L.r,min(ter,nh.x),nr?nh.y:0.),sky=L.g;
  vec2 ft=vP.xz-uFoot.xy;float fo=uFoot.z*exp(-dot(ft,ft)*1.6)*uFoot.w;sky*=1.-.55*fo;
  // snow or bare rock
  float ny=g.y,brk=texture(tRa,vP.xz/9.).r+texture(tRb,vec2(vP.x+vP.z,vP.y*1.6)/23.).r-1.;float dep=L.b+brk*.55*smoothstep(.95,.6,ny);float m=smoothstep(.16,.36,dep);vec3 c=vec3(0);
  float cave=sat(.35+s.h*.9+cut*5.);
  if(m<.999){vec3 n=g;float ao;vec3 p=vP;vec3 a=stone(p,px,py,n,ao);float led=smoothstep(.70,.86,n.y+brk*.12);float nl=sat(dot(n,uSun));vec3 R=a/PI*(lamps(vP,n)*ao+uSunC*nl*sun+(around(n)*sky+(uSunC*.10+around(-n)*.3)*(1.-.5*sky))*ao)+uSunC*sun*ggx(n,V,uSun,.62,.04)*.7*ao;
    vec3 W=led>0.?snowLight(normalize(mix(n,g,.5)),g,V,vP,sun,sky,.8,1e3):vec3(0);c=mix(R,W,led*.92);}
  if(m>.001)c=mix(c,snowLight(s.n,g,V,vP,sun,sky,cave,d),m);
  o=keep(haze(c,vP));}`;
export const JOIN_FS='in vec2 q;out vec4 o;uniform sampler2D tL,tS;void main(){ivec2 i=ivec2(gl_FragCoord.xy);o=vec4(texelFetch(tL,i,0).rgb,texelFetch(tS,i,0).r);}';
// slopes of the height map, worked out once
export const SLOPE_FS=`in vec2 q;out vec2 o;uniform sampler2D tH;uniform float uC;
vec4 cw(float t){return vec4(1.,4.,1.,0.)/6.;}
void main(){ivec2 i=ivec2(gl_FragCoord.xy);
#define H(a,b) texelFetch(tH,clamp(i+ivec2(a,b),ivec2(0),ivec2(2047)),0).r
 vec2 g=vec2((H(1,-1)-H(-1,-1))+4.*(H(1,0)-H(-1,0))+(H(1,1)-H(-1,1)),(H(-1,1)-H(-1,-1))+4.*(H(0,1)-H(0,-1))+(H(1,1)-H(1,-1)))/12.;o=g/uC;}`;
export const SKY_VS='uniform mat4 uIVP;out vec3 vD;void main(){vec2 q=vec2((gl_VertexID<<1)&2,gl_VertexID&2)*2.-1.;gl_Position=vec4(q,1.,1.);vec4 a=uIVP*vec4(q,1.,1.),b=uIVP*vec4(q,-1.,1.);vD=a.xyz/a.w-b.xyz/b.w;}';
export const SKY_FS=HEAD+`in vec3 vD;out vec4 o;void main(){vec3 d=normalize(vD);vec3 c=skyAt(d,0.);float a=acos(clamp(dot(d,uSun),-1.,1.));float inn=smoothstep(1975.,1880.,uCam.y);if(inn>0.)c=mix(c,mist(d),inn);if(inn<.9)c+=uSunC*(260.*uAir.z*smoothstep(.0074,.0060,a)+(.55*exp(-a*26.)+.085*exp(-a*7.))*uAir.w);o=keep(c);}`;
// ---------- stones that stand in the snow
export const STONE_VS=`
layout(location=0)in vec4 aP;layout(location=1)in vec4 aN;layout(location=2)in vec2 aL;uniform mat4 uVP;uniform vec4 uPos,uTurn;uniform vec3 uBox;   // place and size, turn
out vec3 vP,vN;out vec3 vA;vec3 rot(vec4 q,vec3 v){return v+2.*cross(q.xyz,cross(q.xyz,v)+q.w*v);}
#ifdef TREE
out float vT;
#endif
void main(){
#ifdef TREE
vT=(aP.y*2.-1.)*uBox.y*uPos.w;
#endif
vP=uPos.xyz+rot(uTurn,(aP.xyz*2.-1.)*uBox*uPos.w);vN=rot(uTurn,aN.xyz*2.-1.);vA=vec3(aN.w,aL);gl_Position=uVP*vec4(vP,1.);}`;
export const STONE_FS=HEAD+SHADOW+ROCK+SNOW+`
in vec3 vP,vN;in vec3 vA;out vec4 o;
#ifdef TREE
const float uTree=1.;uniform float uThin,uTrim;in float vT;
#else
const float uTree=0.;
#endif
void main(){vec3 V=uCam-vP;float d=length(V);
#ifdef TREE
  // a tree that the eye is about to enter fades away as a whole
  if(vT<uTrim+.18*sin(vP.x*9.+vP.z*7.))discard;   // limbs that have been cut off
  if(uThin<1.&&fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))>=uThin)discard;
#endif
V/=d;vec3 g=normalize(vN),n=g;float ao;vec3 px=dFdx(vP),py=dFdy(vP),a;if(uTree>.5){ // needles: dark, with a little life at the tips
    float f=vn(vP.xz*9.+vP.y*5.),h=vn(vP.xy*31.+vP.z*17.);a=mix(vec3(.018,.034,.021),vec3(.052,.074,.036),f*.6+h*.4)*mix(.55,1.1,vA.x);n=normalize(n+(vec3(h,vn(vP.yz*29.),f)-.5)*.9);ao=1.;}else a=stone(vP,px,py,n,ao);vec2 nh=near(vP,g);float sun=min(vA.y,1.);sun=mix(sun,min(nh.x,mix(1.,sun,.0)+0.)*smoothstep(-.02,.10,dot(g,uSun)),nh.y);float sky=vA.z*mix(1.,vA.x,.6);
  float brk=texture(tRa,vP.xz/7.).r+texture(tRb,vP.zx/2.9).r-1.;float lie=uTree>.5?smoothstep(.22,.50,g.y*.9+brk*.75+(vA.x-.5)*.45-.10*vn(vP.xz*6.+vP.y*4.)):smoothstep(.62,.80,g.y*.62+n.y*.38+brk*.22);float nl=sat(dot(n,uSun));
  vec3 c=a/PI*(lamps(vP,n)*ao+uSunC*nl*sun+(around(n)*sky+(uSunC*.13+around(-n)*.25)*(1.-.6*sky))*ao*mix(.55,1.,vA.x))+uSunC*sun*ggx(n,V,uSun,.60,.04)*.6*ao;
  Snow s=snowy(vP.xz+vP.y*.7,vec2(-g.x,-g.z)/max(g.y,.35),uTree>.5?.45:.8);if(lie>0.){c=mix(c,snowLight(normalize(mix(s.n,n,.25)),g,V,vP,sun,sky,.85,d),lie);}
  o=keep(haze(c,vP));}`;
export const DEPTH_FS='void main(){}';
// ---------- marks pressed into the snow: a strip with a groove and what it has thrown up on both sides
export const MARK_VS='layout(location=0)in vec2 aP;layout(location=1)in vec4 aM;uniform vec4 uWin;out vec4 vM;out vec2 vW;void main(){vM=aM;vW=aP;gl_Position=vec4((aP-uWin.xy)/uWin.z*2.,0.,1.);}';
export const MARK_FS=`in vec4 vM;in vec2 vW;out vec4 o;float hash(vec2 p){vec3 q=fract(vec3(p.xyx)*.1031);q+=dot(q,q.yzx+33.33);return fract((q.x+q.y)*q.z);}float vn(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}
// vM: across (-1..1), depth in metres, lean (-1..1), strength
void main(){float u=vM.x,a=abs(u),lean=vM.z;float gro=-vM.y*(1.-smoothstep(.36,.50,a))*(.75+.45*lean*u*2.);float side=u*lean>0.?1.:0.;float b=smoothstep(.40,.54,a)*(1.-smoothstep(.54,1.,a)),n=vn(vW*17.)*.6+vn(vW*41.)*.4;
  float up=vM.y*b*(.30+.85*abs(lean)*(1.-side))*(.35+1.3*n);gro+=vM.y*.10*(n-.5)*(1.-smoothstep(.3,.5,a));o=vec4((gro+up)*vM.w,0,0,1);}`;
// ---------- after the picture is drawn
export const DOWN_FS='in vec2 q;out vec4 o;uniform sampler2D tA;uniform vec2 uPx;uniform float uFirst;vec3 g(vec2 d){vec3 c=texture(tA,q+d*uPx).rgb;if(uFirst>0.){c=c/(1.0015-min(max(c.r,max(c.g,c.b)),1.));c=min(c,vec3(40.));}return c;}void main(){vec3 a=g(vec2(-1))+g(vec2(1,-1))+g(vec2(-1,1))+g(vec2(1)),b=g(vec2(-2,0))+g(vec2(2,0))+g(vec2(0,-2))+g(vec2(0,2)),c=g(vec2(0));o=vec4(a*.15+b*.075+c*.1,1.);}';
export const UP_FS='in vec2 q;out vec4 o;uniform sampler2D tA;uniform vec2 uPx;uniform float uW;void main(){vec3 c=texture(tA,q).rgb*4.;c+=(texture(tA,q+vec2(uPx.x,0)).rgb+texture(tA,q-vec2(uPx.x,0)).rgb+texture(tA,q+vec2(0,uPx.y)).rgb+texture(tA,q-vec2(0,uPx.y)).rgb)*2.;c+=texture(tA,q+uPx).rgb+texture(tA,q-uPx).rgb+texture(tA,q+uPx*vec2(1,-1)).rgb+texture(tA,q+uPx*vec2(-1,1)).rgb;o=vec4(c/16.*uW,1.);}';
export const POST_FS=`in vec2 q;out vec4 o;uniform sampler2D tA,tB,tD;uniform mat4 uIVP,uPrev;uniform vec4 uKeep;uniform vec3 uCam;uniform vec2 uRes;uniform vec2 uSunS;uniform float uBlur,uTime,uFade,uSunV,uAsp,uSharp,uSat;uniform vec3 uWB,uGlare,uVeil;
vec3 un(vec3 c){return c/(1.0015-min(max(c.r,max(c.g,c.b)),1.));}
float hash(vec2 p){vec3 a=fract(vec3(p.xyx)*.1031);a+=dot(a,a.yzx+33.33);return fract((a.x+a.y)*a.z);}
// film: a soft shoulder that lets the snow keep its shape where it is brightest
vec3 film(vec3 x){const mat3 A=mat3(.842479,.0423282,.0423757,.0784336,.8784686,.0784336,.0792237,.0791661,.879143),B=mat3(1.196879,-.0528969,-.0529716,-.0980209,1.1519031,-.0980435,-.0990297,-.0989612,1.1510737);
  x=A*max(x,vec3(1e-7));x=clamp((log2(x)+10.2)/14.1,0.,1.);vec3 a=x*x,b=a*a;x=15.5*b*a-40.14*b*x+31.96*b-6.868*a*x+.4298*a+.1191*x-.00232;x=pow(max(x,vec3(0)),vec3(1.22));float l=dot(x,vec3(.2126,.7152,.0722));x=l+(x-l)*1.22;x=B*x;return pow(max(x,vec3(0)),vec3(2.2));}
void main(){float z=textureLod(tD,q,0.).r;vec4 w=uIVP*vec4(q*2.-1.,z*2.-1.,1.);vec3 p=w.xyz/w.w;vec4 h=uPrev*vec4(p,1.);vec2 v=(q-(h.xy/h.w*.5+.5))*uBlur;float l=length(v*vec2(uAsp,1.));v*=min(1.,.045/max(l,1e-5));vec3 k=p-uKeep.xyz;float still=smoothstep(uKeep.w*.8,uKeep.w*1.5,length(k));v*=still;
  vec3 c;float px=length(v*uRes);if(px>1.2){float j=hash(gl_FragCoord.xy+fract(uTime)*61.);vec3 s=vec3(0);float n=0.;for(int i=0;i<9;i++){float t=(float(i)+j)/9.-.5;vec2 r=q+v*t;float zz=textureLod(tD,r,0.).r;vec4 ww=uIVP*vec4(r*2.-1.,zz*2.-1.,1.);float g=smoothstep(uKeep.w*.6,uKeep.w*1.2,length(ww.xyz/ww.w-uKeep.xyz))+.001;s+=textureLod(tA,r,0.).rgb*g;n+=g;}c=s/n;}
  else{c=textureLod(tA,q,0.).rgb;vec2 e=1./uRes;vec3 b=(textureLod(tA,q+vec2(e.x,0),0.).rgb+textureLod(tA,q-vec2(e.x,0),0.).rgb+textureLod(tA,q+vec2(0,e.y),0.).rgb+textureLod(tA,q-vec2(0,e.y),0.).rgb)*.25;c=max(c+(c-b)*uSharp,vec3(0));}
  c=un(min(c,vec3(.999)));vec3 bl=textureLod(tB,q,0.).rgb;c=mix(c,bl,.036)+bl*.008;
  // the glare of the sun in the glass
  vec2 r=(q-uSunS)*vec2(uAsp,1.);float a=length(r);c+=uGlare*uSunV*(.16*exp(-a*3.2)+.05*exp(-a*1.1));
  vec2 m=q-.5;c*=1.-.42*dot(m,m)*1.15;c=film(c*uWB);
  // a little more colour in the shade, warmth in the light
  float y=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(y),c,uSat);c*=mix(vec3(.965,.992,1.045),vec3(1.022,1.004,.972),smoothstep(.12,.75,y));
  c=pow(max(c,vec3(0)),vec3(1./2.2));c+=(hash(gl_FragCoord.xy+fract(uTime*7.13)*97.)-.5)*.016;o=vec4(mix(c,uVeil,uFade),1.);}`;
export {HEAD,SHADOW};
// what can be printed on cloth. p: metres along and up, t: how far from the hem to the top, A and B: its two colours
export const PATTERN=`
float heart(vec2 p){p.x=abs(p.x);p.y=p.y*.95+.32-p.x*.55;return length(p)-.42;}
float star(vec2 p,float r){float a=atan(p.x,p.y)/6.2831853*5.;a=abs(fract(a+.5)-.5)*6.2831853/5.;return length(p)*cos(a-.0)+length(p)*sin(a)*.95-r;}
vec3 pattern(int k,vec2 p,float t,vec3 A,vec3 B,float fw){float e=max(fw*1.1,.0006);if(k==1)return mix(A,B,smoothstep(.25+e/.10,.25-e/.10,abs(fract(p.y/.10)-.5)));
  if(k==2){vec2 q=abs(fract(p/.105)-.5),w=smoothstep(vec2(.25+e/.105),vec2(.25-e/.105),q);vec3 c=mix(A,B,(w.x+w.y)*.5);vec2 l=smoothstep(vec2(.02+e/.105),vec2(.02),abs(fract(p/.105+.25)-.5));return mix(c,vec3(.75),max(l.x,l.y)*.35);}
  if(k==3){float n=vn(p*13.)*.62+vn(p*31.+7.)*.38,f=.02+fw*14.;vec3 c=mix(A,mix(A,B,.5)*.55,smoothstep(.42-f,.42+f,n));return mix(c,B,smoothstep(.58-f,.58+f,n));}
  if(k==4){vec2 g=p/.075;g.x+=.5*mod(floor(g.y),2.);return mix(A,B,smoothstep(.23+e/.075,.23-e/.075,length(fract(g)-.5)));}
  if(k==5){float z=abs(fract(p.x/.085)-.5)*.085,y=fract((p.y+z)/.125),w=e/.125;return mix(A,B,max(smoothstep(.16+w,.16-w,abs(y-.32)),smoothstep(.045+w,.045-w,abs(y-.66))));}
  if(k==6)return mix(B,A,smoothstep(.12,.88,t));
  if(k==7){vec2 g=p/.115;g.x+=.5*mod(floor(g.y),2.);return mix(A,B,smoothstep(e/.115,-e/.115,heart((fract(g)-.5)*1.9)));}
  if(k==8){vec2 g=p/.120;g.x+=.5*mod(floor(g.y),2.);return mix(A,B,smoothstep(e/.12,-e/.12,star(fract(g)-.5,.21)));}
  if(k==9){float n=vn(p*5.)*.6+vn(p*12.+3.)*.4;vec3 c=mix(A*.35,B,smoothstep(.35,.95,n));vec2 g=p/.022,i=floor(g);float h=hash(i);float s=smoothstep(.30,.0,length(fract(g)-.5-(hash3(i).xy-.5)*.6))*step(.90,h);return c+vec3(.9,.92,1.)*s*smoothstep(.02,.004,fw);}
  if(k==10){float n=vn(vec2(p.x*21.,p.y*7.-1.))*.55+vn(vec2(p.x*47.,p.y*13.))*.25,y=t*1.75-n;float w=.03+fw*4.;return mix(mix(vec3(.95,.62,.10),B,smoothstep(.02-w,.02+w,y)),A,smoothstep(.36-w,.36+w,y));}
  if(k==11){float n=sin(p.y*62.+vn(p*vec2(9.,4.))*9.+sin(p.x*17.)*1.4),w=.12+fw*30.;return mix(A,B,smoothstep(.55-w,.55+w,n)*smoothstep(.0,.25,vn(p*7.+2.)));}
  return A;}
`;
