// Everything of the paraglider that is seen: the cloth, its lines, the rings to fly through, the target in the snow, the birds in the rising air.
import {sub,len,qrot,qinv,mul,add} from './gl.js';
import {HEAD,SHADOW,DEPTH_FS,SNOW} from './shaders.js';
// the cloth is worked out on the card: u from tip to tip, v from the front edge to the back, seen from the shoulders of the pilot
const SHAPE=`
uniform mat4 uVP;uniform vec4 uQ;uniform vec3 uO;uniform vec4 uW;uniform float uClock;   // uW: how far it is open, left brake, right brake, how it flutters
vec3 rot(vec4 q,vec3 v){return v+2.*cross(q.xyz,cross(q.xyz,v)+q.w*v);}
vec3 wing(float u,float v,float side){float k=uW.x,a=u*.98,c=1.95*sqrt(1.-.72*u*u);vec3 n=normalize(vec3(sin(a)*.93,cos(a),0.));float s=fract((u*.5+.5)*30.),b=sqrt(max(0.,1.-(2.*s-1.)*(2.*s-1.)));v=clamp(v,0.,1.);
  float t=2.969*sqrt(v)-1.26*v-3.516*v*v+2.843*v*v*v-1.036*v*v*v*v,h=(side>0.?.135*mix(.80,1.,b):.050*mix(.45,1.,b))*c*t*mix(.12,1.,k);
  float f=(sin(u*37.+uClock*23.)+sin(u*61.-uClock*31.))*.007*v*v*uW.w+(1.-k)*.34*sin(u*13.+v*5.+uClock*9.),d=mix(uW.z,uW.y,smoothstep(-.25,.25,u))*.30*c*pow(smoothstep(.45,1.,v),1.4);
  vec3 p=vec3(3.79*sin(a)*mix(.40,1.,k),4.3-(1.-cos(a))*2.6,.72-.38*u*u-v*c)+n*(side*h+f-d);float g=(1.-k)*1.35;return vec3(p.x,p.y*cos(g)+p.z*sin(g),p.z*cos(g)-p.y*sin(g));}`;
const CVS=SHAPE+`layout(location=0)in vec3 aU;out vec3 vP,vN,vU;
void main(){const float e=.004;vec3 p=wing(aU.x,aU.y,aU.z),a=wing(min(aU.x+e,1.),aU.y,aU.z)-wing(max(aU.x-e,-1.),aU.y,aU.z),b=wing(aU.x,aU.y+e,aU.z)-wing(aU.x,aU.y-e,aU.z);vN=rot(uQ,normalize(cross(a,b)*aU.z+vec3(0,1e-5,0)));vP=uO+rot(uQ,p);vU=aU;gl_Position=uVP*vec4(vP,1.);}`;
const CFS=HEAD+`in vec3 vP,vN,vU;out vec4 o;uniform vec3 uC[3];uniform float uSunG,uSkyG;
void main(){vec3 V=uCam-vP;float d=length(V);V/=d;vec3 n=normalize(vN);bool top=vU.z>0.;float k=abs(vU.x),v=vU.y,w=fwidth(vU.x)*1.2+.001,q=k-.20*v;
  // three colours and a pale band, sewn in a chevron
  vec3 a=mix(uC[0],vec3(.80,.79,.75),smoothstep(-w,w,q-.24));a=mix(a,uC[1],smoothstep(-w,w,q-.30));a=mix(a,uC[2],smoothstep(-w,w,k-.80+.10*v));
  float s=fract((vU.x*.5+.5)*30.),e=min(s,1.-s),seam=smoothstep(.10,.0,e)*smoothstep(26.,7.,d);a*=1.-.38*seam;float gr=smoothstep(14.,5.,d)*.05*(sin(vU.x*900.)*sin(v*500.));a*=1.+gr;
  if(!top&&v<.050)a=mix(vec3(.006),a,smoothstep(.10,.03,e));   // the mouths the wind blows into
  // nylon: the sun comes through it, ribs and all
  float nl=dot(n,uSun),lit=sat(nl),thru=sat(-nl);vec3 E=around(n)*uSkyG,B=around(-n)*uSkyG;vec3 c=a/PI*(uSunC*lit*uSunG+E+B*.30)+pow(a,vec3(1.25))*uSunC*uSunG*thru*.20*(1.-.55*seam)*(top?1.:mix(.75,1.,v));
  c+=uSunC*uSunG*ggx(n,V,uSun,.42,.045)*.7;c+=a*lamps(vP,n)/PI;o=keep(haze(c,vP));}`;
const LVS=SHAPE+`layout(location=0)in vec4 aA;layout(location=1)in vec4 aK;uniform vec3 uHand[2],uEye;out vec3 vP;out float vB;
void main(){vec3 base=aK.x>1.5?uHand[aK.w>0.?0:1]:vec3(.20*aK.w,.10,.02),J=mix(base,wing(aA.x,aA.y,-1.),.66);bool up=mod(aK.x,2.)>.5;vec3 p0=up?J:base,p1=up?wing(aA.z,aA.w,-1.):J;p0=uO+rot(uQ,p0);p1=uO+rot(uQ,p1);vec3 p=aK.y>.5?p1:p0,l=normalize(p1-p0),e=uEye-p;float d=length(e);p+=normalize(cross(l,e))*aK.z*max(up?.0016:.0028,d*.00062);vP=p;vB=aK.x>1.5?1.:0.;gl_Position=uVP*vec4(p,1.);}`;
const LFS=HEAD+`in vec3 vP;in float vB;out vec4 o;uniform float uSunG,uSkyG;void main(){vec3 a=mix(vec3(.05,.055,.07),vec3(.55,.20,.04),vB);o=keep(haze(a/PI*(uSunC*.55*uSunG+around(vec3(0,1,0))*uSkyG),vP));}`;
const RVS=`layout(location=0)in vec2 aT;uniform mat4 uVP;uniform vec4 uAt,uQ;uniform vec3 uEye;out vec3 vP,vN;out float vA;vec3 rot(vec4 q,vec3 v){return v+2.*cross(q.xyz,cross(q.xyz,v)+q.w*v);}
void main(){vec3 r=vec3(cos(aT.x),sin(aT.x),0.),n=r*cos(aT.y)+vec3(0,0,sin(aT.y));vN=rot(uQ,n);vP=uAt.xyz+rot(uQ,r*uAt.w+n*max(uAt.w*.045,distance(uAt.xyz,uEye)*.0021));vA=aT.x;gl_Position=uVP*vec4(vP,1.);}`;
const RFS=HEAD+`in vec3 vP,vN;in float vA;out vec4 o;uniform vec4 uHue;void main(){vec3 V=normalize(uCam-vP);float f=pow(1.-abs(dot(normalize(vN),V)),2.),r=smoothstep(.55,1.,sin(vA*2.-uTime*3.4));vec3 c=uHue.rgb*(uHue.a*(.75+1.5*r)+.9*f)+f*.25;o=vec4(c/(1.+max(c.r,max(c.g,c.b))),1.);}`;
const TVS=`layout(location=0)in vec4 aP;uniform mat4 uVP;uniform vec3 uEye;out vec3 vP;out float vR;void main(){vP=aP.xyz;vR=aP.w;gl_Position=uVP*vec4(mix(aP.xyz,uEye,.015),1.);}`;
const TFS=HEAD+SHADOW+`in vec3 vP;in float vR;out vec4 o;uniform float uSunG;void main(){float r=vR+.10*(vn(vP.xz*3.)-.5)+.05*(vn(vP.xz*13.)-.5),w=fwidth(r)+.03;float k=1.-smoothstep(1.2-w,1.2+w,r);k=max(k,smoothstep(3.6-w,3.6+w,r)-smoothstep(5.6-w,5.6+w,r));k=max(k,smoothstep(8.2-w,8.2+w,r)-smoothstep(9.6-w,9.6+w,r));k*=.62+.5*vn(vP.xz*5.);if(k<.04)discard;
  vec3 n=normalize(cross(dFdx(vP),dFdy(vP)));if(n.y<0.)n=-n;vec3 a=mix(vec3(.82,.85,.90),vec3(.62,.045,.030),sat(k));vec3 c=a/PI*(uSunC*sat(dot(n,uSun))*uSunG*near(vP,n).x+around(n));c+=a*lamps(vP,n)/PI;o=keep(haze(c,vP));}`;
const BVS=`layout(location=0)in vec4 aP;layout(location=1)in vec4 aF;uniform mat4 uVP;out vec3 vP;   // birds: a body and two wings that beat now and then
void main(){int i=gl_VertexID;vec3 q[12]=vec3[12](vec3(0,0,.20),vec3(.035,0,-.16),vec3(-.035,0,-.16),vec3(.02,0,.10),vec3(.42,1,-.03),vec3(.02,0,-.08),vec3(-.02,0,.10),vec3(-.42,1,-.03),vec3(-.02,0,-.08),vec3(0,0,.20),vec3(0,9,.02),vec3(0,-9,-.02));vec3 v=q[i];v.y=abs(v.y)>5.?sign(v.y)*.035:v.y*aF.y;float c=cos(aF.z),s=sin(aF.z);v.xy=vec2(v.x*c-v.y*s,v.x*s+v.y*c);c=cos(aF.x);s=sin(aF.x);v.xz=vec2(v.x*c+v.z*s,v.z*c-v.x*s);vP=aP.xyz+v*aP.w;gl_Position=uVP*vec4(vP,1.);}`;
const BFS=HEAD+`in vec3 vP;out vec4 o;void main(){o=keep(haze(vec3(.012,.012,.015)*(uSunC*.3+around(vec3(0,1,0))),vP));}`;
export class Wings{
  constructor(d){const L=d.gl,g=d.g;this.d=d;this.C=L.prog('wing',CVS,CFS);this.D=L.prog('wingD',CVS,DEPTH_FS);this.L=L.prog('lines',LVS,LFS);this.R=L.prog('ring',RVS,RFS);this.T=L.prog('target',TVS,TFS);this.B=L.prog('birds',BVS,BFS);this.list=[];this.rings=[];this.show=false;this.birds=[];
    {const A=[],I=[],N=120,M=15;for(const s of[1,-1]){const b=A.length/3;for(let i=0;i<=N;i++)for(let j=0;j<=M;j++)A.push(i/N*2-1,(1-Math.cos(Math.PI/2*Math.pow(j/M,1.15))),s);for(let i=0;i<N;i++)for(let j=0;j<M;j++){const a=b+i*(M+1)+j;I.push(a,a+1,a+M+1,a+1,a+M+2,a+M+1)}}this.c={v:L.arr([[0,L.buf(new Float32Array(A)),3,g.FLOAT]],L.buf(new Uint16Array(I),g.ELEMENT_ARRAY_BUFFER)),n:I.length}}
    {const V=[],seg=(uj,vj,u,v,k,s)=>{const P=[[0,-1],[0,1],[1,-1],[1,-1],[0,1],[1,1]];for(const[e,q]of P)V.push(uj,vj,u,v,k,e,q,s)};for(const s of[1,-1]){for(const v of[.07,.33,.62])for(const[j,...U]of[[.20,.05,.20,.34],[.60,.46,.60,.73],[.88,.84,.95]]){seg(s*j,v,0,0,0,s);for(const u of U)seg(s*j,v,s*u,v,1,s)}for(const[j,...U]of[[.34,.16,.34,.50],[.76,.64,.78,.90]]){seg(s*j,.99,0,0,2,s);for(const u of U)seg(s*j,.99,s*u,.99,3,s)}}const b=L.buf(new Float32Array(V));this.l={v:L.arr([[0,b,4,g.FLOAT,false,32,0],[1,b,4,g.FLOAT,false,32,16]]),n:V.length/8}}
    {const A=[],I=[],N=64,M=10;for(let i=0;i<=N;i++)for(let j=0;j<=M;j++)A.push(i/N*Math.PI*2,j/M*Math.PI*2);for(let i=0;i<N;i++)for(let j=0;j<M;j++){const a=i*(M+1)+j;I.push(a,a+1,a+M+1,a+1,a+M+2,a+M+1)}this.r={v:L.arr([[0,L.buf(new Float32Array(A)),2,g.FLOAT]],L.buf(new Uint16Array(I),g.ELEMENT_ARRAY_BUFFER)),n:I.length}}
    this.ba=new Float32Array(48*8);this.bb=g.createBuffer();g.bindBuffer(g.ARRAY_BUFFER,this.bb);g.bufferData(g.ARRAY_BUFFER,this.ba.byteLength,g.DYNAMIC_DRAW);this.bv=L.arr([[0,this.bb,4,g.FLOAT,false,32,0,1],[1,this.bb,4,g.FLOAT,false,32,16,1]])}
  programs(){return[this.C,this.D,this.L,this.R,this.T,this.B]}
  paint(W,p){const L=this.d.gl,g=this.d.g,A=[],I=[],N=72,M=16;for(let j=0;j<=M;j++)for(let i=0;i<=N;i++){const a=i/N*Math.PI*2,r=j/M*10,x=p[0]+Math.cos(a)*r,z=p[2]+Math.sin(a)*r;A.push(x,W.h(x,z)+.05,z,r)}for(let j=0;j<M;j++)for(let i=0;i<N;i++){const a=j*(N+1)+i;I.push(a,a+1,a+N+1,a+1,a+N+2,a+N+1)}this.t={p,v:L.arr([[0,L.buf(new Float32Array(A)),4,g.FLOAT]],L.buf(new Uint16Array(I),g.ELEMENT_ARRAY_BUFFER)),n:I.length}}
  uni(w){return{uQ:w.q,uO:w.o,uW:w.w,uClock:this.d.t%600}}
  shadow(d,m,i,c,r){if(!this.show||i)return;const g=d.g;for(const w of this.list){if(!w.on||len(sub(w.o,c))>r*4)continue;d.gl.use(this.D,{...this.uni(w),uVP:m});g.disable(g.CULL_FACE);g.bindVertexArray(this.c.v);g.drawElements(g.TRIANGLES,this.c.n,g.UNSIGNED_SHORT,0)}}
  late(d){if(!this.show||d.indoor)return;const g=d.g,E=d.cam.e;for(const w of this.list){if(!w.on)continue;const at=add(w.o,qrot(w.q,[0,3,0]));if(len(sub(at,E))>1500||!d.show(at,5))continue;const U={...d.U,...this.uni(w),uC:w.c,uSunG:w.sun,uSkyG:w.sky};d.gl.use(this.C,U);g.bindVertexArray(this.c.v);g.drawElements(g.TRIANGLES,this.c.n,g.UNSIGNED_SHORT,0);if(len(sub(w.o,E))<130&&w.w[0]>.25){d.gl.use(this.L,{...U,uHand:w.hands,uEye:E});g.bindVertexArray(this.l.v);g.drawArrays(g.TRIANGLES,0,this.l.n)}}
    if(this.rings.length){d.gl.use(this.R,{...d.U,uEye:E});g.bindVertexArray(this.r.v);for(const r of this.rings)if(d.show(r.p,r.r+1)){d.gl.set({uAt:[...r.p,r.r],uQ:r.q,uHue:r.c});g.drawElements(g.TRIANGLES,this.r.n,g.UNSIGNED_SHORT,0)}}
    if(this.t&&len(sub(this.t.p,E))<1400&&d.show(this.t.p,11)){d.gl.use(this.T,{...d.U,uEye:E,uSunG:d.lightAt(this.t.p[0],this.t.p[2])[0]});g.bindVertexArray(this.t.v);g.drawElements(g.TRIANGLES,this.t.n,g.UNSIGNED_SHORT,0)}
    let n=0;for(const b of this.birds){if(n>=48||len(sub(b.p,E))>1400)continue;this.ba.set([...b.p,2.9,b.a,b.f,b.b,0],n++*8)}if(n){g.bindBuffer(g.ARRAY_BUFFER,this.bb);g.bufferSubData(g.ARRAY_BUFFER,0,this.ba.subarray(0,n*8));d.gl.use(this.B,d.U);g.bindVertexArray(this.bv);g.drawArraysInstanced(g.TRIANGLES,0,12,n)}}
}
