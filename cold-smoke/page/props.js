// Houses, snowmobiles and small things, columns of light over places that matter, and bodies that share one shape.
import {Files,len,sub,m4of,m4mul,qaxis,qrot} from './gl.js';import {B,headOf} from './rider.js';
import {HEAD,SHADOW,SNOW,DEPTH_FS} from './shaders.js';
export const KIND={LODGE:0,HUT:1,SLED:2,BARREL:3,CRATE:4,LAMP:5,FENCE:6,SNOWMAN:7,PORTAL:8,BUNKER:9,PIT:10,TARGET:11,SCOPE:12,LODGEIN:13,WALL:14,WINWALL:15,DOORWALL:16,DECK:17,ROOF:18,RAMP:19,JUMP:20,STAIRS:21,LOGP:22,STUMP:23,BLOCK:24,HALF:25,AXE:26,BENCH:27,FLAG:28,PILE:29,TRUNK:30,HAT:30,FLATS:41,CONTAINER:42,LATTICE:43,CABIN:44,STATION:45,BALLOON:46,BASKET:47,PLANKS:48,TOWER:49};
// how far away each of them is still drawn, and from where on it is drawn more simply
const FAR={41:3200,42:1100,43:3200,44:2600,45:2600,46:6000,47:1500,48:1200,49:2600},NEAR={41:90,42:60,43:70,44:45,45:80,46:140,47:30,48:26,49:80};
const VS=`layout(location=0)in uvec4 aP;layout(location=1)in vec4 aN;uniform mat4 uVP;
#ifdef INST
layout(location=4)in mat4 aG;layout(location=8)in vec4 aI;layout(location=9)in vec3 aL;flat out vec4 vI;flat out vec3 vL;
#else
uniform mat4 uG[5];
#endif
uniform vec3 uLo,uHi;uniform float uHide;out vec3 vP,vN,vR,vO;out float vAo;flat out int vM,vX;
void main(){vec3 r=mix(uLo,uHi,vec3(aP.xyz)/65535.),n=normalize(aN.xyz*2.-1.);int m=int(aP.w&31u),g=int((aP.w>>5)&7u);vX=int((aP.w>>8)&3u);vM=m;
#ifdef INST
mat4 G=aG;vI=aI;vL=aL;
#else
mat4 G=uG[g];
#endif
vP=(G*vec4(r,1.)).xyz;vN=mat3(G)*n;vO=n;vR=r;vAo=aN.w;gl_Position=uVP*vec4(vP,1.);if(g==4&&uHide>.5)gl_Position=vec4(2.,2.,2.,1.);}`;
const FS=HEAD+SHADOW+SNOW+`in vec3 vP,vN,vR,vO;in float vAo;flat in int vM,vX;out vec4 o;uniform sampler2D tWo;
#ifdef INST
flat in vec4 vI;flat in vec3 vL;uniform vec4 uGlow;const float uRun=0.,uGhost=0.;
#define uPaint vI.rgb
#define uDust vI.a
#define uSunG vL.x
#define uSkyG vL.y
#else
uniform vec3 uPaint;uniform vec4 uGlow;uniform float uSunG,uSkyG,uRun,uDust,uGhost;
#endif
// uGlow: windows, headlamp, tail, flash (-1..1)
void main(){vec3 V=uCam-vP;float d=length(V);V/=d;vec3 g=normalize(vN);if(!gl_FrontFacing)g=-g;vec3 n=g,r=vR;float ao=vAo;vec3 a=vec3(.5),em=vec3(0);float ro=.75,f0=.04;
  vec2 wu=vX==0?vec2(r.x,r.y*1.0+r.z*.83):vX==1?vec2(r.y,r.x+r.z*.83):vec2(r.z,r.y+r.x*.83);wu=vec2(wu.y*.55+float(vX)*.31,wu.x*.23);vec3 w=texture(tWo,wu).rgb,w2=texture(tWo,wu*3.1+.4).rgb;float tone=(w.b-.5)*1.2+(w2.b-.5)*.5;
  bool wood=vM==0||vM==1;if(wood){a=vM==0?vec3(.245,.145,.078):vec3(.135,.083,.052);float own=hash(floor(vec2(dot(r,vec3(3.7,3.7,3.1)),0.)+.5));a*=(.92+.75*tone)*(.86+.28*own);a=mix(a,vec3(dot(a,vec3(.34)))*vec3(1.05,1.,.93),.32);n=normalize(n+vec3((w.r-.5)*.5,(w.g-.5)*.5,(w2.r-.5)*.4));ro=.72;}
  else if(vM==3){a=mix(vec3(.17,.165,.16),vec3(.30,.285,.265),vn(floor(r.xz*3.6+r.y*4.4)*1.7))*(.75+.5*vn(r.xy*23.+r.z*19.));ro=.85;}
  else if(vM==4){a=vec3(.62,.75,.86);ro=.12;f0=.05;}
  else if(vM==5){a=vec3(.012);ro=.05;f0=.08;float cur=smoothstep(.10,.30,abs(fract(r.x*.9+r.z*.9)-.5));em=vec3(1.,.56,.22)*uGlow.x*(.55+.45*cur)*(.75+.5*vn(r.xy*2.3+r.z));}
  else if(vM==6){a=vec3(.8,.7,.5);em=vec3(1.,.60,.26)*uGlow.x*3.2;}
  else if(vM==7){a=uPaint*(.90+.2*vn(r.xz*5.));ro=.26;f0=.05;}
  else if(vM==8){a=vec3(.022,.023,.026);ro=.45;}
  else if(vM==9){a=vec3(.030,.029,.031);ro=.55;}
  else if(vM==10){a=vec3(.020);ro=.7;float s=r.z+(abs(r.y-.215)>.1?0.:0.);a*=.6+.8*step(.5,fract((s*sign(r.y-.215)+uRun)*11.8));}
  else if(vM==11){a=vec3(.55);ro=.08;f0=.08;em=vec3(1.,.93,.80)*uGlow.y;}
  else if(vM==12){a=vec3(.30,.012,.010);ro=.2;em=vec3(1.,.04,.02)*uGlow.z;}
  else if(vM==13){a=vec3(.30,.012,.010);ro=.2;em=vec3(1.,.05,.03)*max(0.,uGlow.w)*2.6;}
  else if(vM==14){a=vec3(.010,.03,.30);ro=.2;em=vec3(.06,.22,1.)*max(0.,-uGlow.w)*3.2;}
  else if(vM==15){a=vec3(.02,.022,.025);ro=.06;f0=.10;}
  else if(vM==16){a=vec3(.30,.31,.33);ro=.38;f0=.35;}
  else if(vM==17){a=vec3(.27,.275,.27)*(.80+.30*vn(vP.xz*2.1+vP.y*1.7)+.12*vn(vP.xy*17.+vP.z*13.));vec2 q=abs(fract(vec2(r.x+r.z,r.y)/vec2(1.25,.95))-.5);a*=1.-.40*smoothstep(.488,.497,max(q.x,q.y));a*=mix(.62,1.,smoothstep(.0,.55,r.y));ro=.85;}
  else if(vM==18){a=vec3(.01);ro=.10;f0=.06;vec2 q=vec2(abs(vO.x)>.5?r.z:r.x,r.y);float id=floor(q.x*.71+7.)+floor(r.z*.5)*3.,k=mod(id,3.),T=floor(uTime*2.+id);vec3 h=k<1.?vec3(.25,1.,.45):k<2.?vec3(.35,.75,1.):vec3(1.,.68,.22);vec2 u=q*vec2(46.,34.);float row=floor(u.y),on=0.;if(k<1.5){on=step(.42,hash(vec2(floor(u.x),row+T)))*step(hash(vec2(row+T,3.)),.75)*step(.25,fract(u.y));}else on=smoothstep(.10,.0,abs(fract(q.y*3.)-.5-.28*sin(q.x*31.+uTime*5.)*sin(q.x*7.+uTime)));on+=.10+.05*sin(q.y*900.);em=h*on*uGlow.y*.55;}
  else if(vM==19){a=vec3(.8);em=vec3(.86,.96,1.)*uGlow.x*2.2;}
  else if(vM==20){a=vec3(.35,.02,.015);ro=.2;em=vec3(1.,.05,.03)*uGlow.z*(.35+.65*step(0.,sin(uTime*5.)))*1.8;}
  else if(vM==21){vec2 c=floor(vec2(r.x+r.z,r.y)*vec2(38.,30.));float b=hash(c),t=step(.45,hash(c+floor(uTime*(1.+4.*b))));em=(b<.6?vec3(.1,1.,.3):b<.85?vec3(.2,.5,1.):vec3(1.,.45,.05))*t*uGlow.y*.9;a=vec3(.02);}
  else if(vM==22){a=vec3(.1);float b=fract((r.x+r.y*.6)*4.-uTime*.35);em=(b<.33?vec3(1.,.12,.30):b<.66?vec3(1.,.75,.12):vec3(.12,.65,1.))*uGlow.y*.8;}
  else if(vM==23){a=mix(vec3(.025),vec3(.62,.40,.02),step(.5,fract((r.x+r.y+r.z)*3.6)))*(.75+.4*vn(vP.xy*9.));ro=.5;}
  else if(vM==24){a=vec3(.115,.125,.125)*(.75+.45*vn(r.xz*1.3)+.12*vn(r.xz*11.));vec2 q=abs(fract(r.xz/.8)-.5);a*=1.-.35*smoothstep(.490,.497,max(q.x,q.y));ro=.34+.25*vn(r.xz*3.1);f0=.05;}
  else if(vM==25){a=vec3(.02);ro=.08;f0=.06;em=mix(vec3(.85,.93,1.),vec3(.45,.65,1.),sat(r.y-1.2))*uGlow.w*(.75+.35*vn(r.xz*3.+r.y*2.));}
  else if(vM==26){float q=length(vec2(vn(r.yz*9.)-.5,vn(r.xy*9.)-.5));a=mix(vec3(.50,.33,.17),vec3(.34,.20,.09),smoothstep(.35,.8,.5+.5*sin(q*46.+vn(r.xz*14.)*5.)))*(.85+.3*vn(r.yz*60.));ro=.7;}
  else if(vM==27){a=uPaint*(.82+.30*vn(r.xy*210.+r.z*130.));ro=.9;n=normalize(n+(vec3(vn(r.xy*160.),vn(r.yz*160.),vn(r.zx*160.))-.5)*.55);}
  else if(vM==28){a=vec3(.80,.79,.76)*(.72+.42*vn(r.xy*95.+r.z*60.));ro=.95;}
  else if(vM==29){a=vec3(.70,.36,.030);ro=.30;f0=.22;}
  else if(vM==30){a=vec3(.20,.115,.060)*(.70+.6*vn(vec2(r.x*90.+r.z*60.,r.y*22.)));ro=.6;}
  else if(vM==31){float q=atan(r.x,r.z)/6.2831853*16.,k=floor(q),z=smoothstep(.055,.03,abs(fract(q+.5)-.5)),t=r.y/17.;bool b=mod(k,2.)<.5;vec3 c1=uPaint,c2=mix(vec3(.80,.77,.70),uPaint.gbr,.18);a=b?c1:c2;float w=abs(t-.46+.035*sin(q*3.14159265));a=mix(a,c1*.45,smoothstep(.045,.040,w));a*=1.-.22*z;a*=1.-.06*step(.93,fract(r.y*1.6));ro=.55;float th=sat(dot(-g,uSun));em=pow(a,vec3(1.2))*uSunC*uSunG*th*.20+a*vec3(1.,.55,.20)*uGlow.y*3.*smoothstep(.75,.0,t);}
  vec2 sh=near(vP,g);float sun=uSunG*sh.x*smoothstep(-.04,.10,dot(g,uSun)),sky=ao*uSkyG;Snow s=snowy(vP.xz+vP.y*.6,vec2(-g.x,-g.z)/max(g.y,.4),.55);vec3 c;
  // snow lies on everything that faces up and is left alone
  float lie=vM==2?1.:(vM==5||vM==6||vM>=11&&vM<=14||vM>=18)?0.:smoothstep(.66,.84,g.y+(s.h-.5)*.55)*uDust*(wood?.95:.8);
  if(lie<.99){float nl=sat(dot(n,uSun));c=a/PI*(uSunC*nl*sun+(around(n)*sky+uSunC*.12*(1.-.5*sky)*uSunG)+lamps(vP,n)*ao)+uSunC*min(sun*ggx(n,V,uSun,ro,f0),6.);if(ro<.6){vec3 R=reflect(-V,n);float fr=f0+(1.-f0)*pow(1.-sat(dot(n,V)),5.)*(1.-ro);vec3 e=skyAt(R,ro*9.);if(R.y<0.)e=mix(e,uSunC*.11*uSunG+around(vec3(0,1,0))*.22,smoothstep(.02,-.15,R.y));c+=e*fr*mix(sky,1.,.35);}c+=em;}
  if(lie>.01)c=mix(c,snowLight(normalize(mix(s.n,g,.25)),g,V,vP,sun,sky,.85,d),lie);
#ifndef INST
  if(uGhost>.5){if(fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))>.66)discard;c=mix(c,(uGhost>1.5?vec3(1.,.07,.03):vec3(.16,1.,.42))*(1.1/uExpo),.55);}
#endif
  o=keep(haze(c,vP));}`;
const I4=new Float32Array([1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]);
export class Props{
  static async load(d){const[J,B,wood]=await Promise.all([Files.json('props.json'),Files.raw('props.png'),Files.pic('wood.webp')]),s=new Props(),L=d.gl,g=d.g,un=(o,n,w)=>{const r=new Uint8Array(n*w);for(let k=0;k<w;k++)for(let i=0;i<n;i++)r[i*w+k]=B[o+k*n+i];return r};
    s.kinds=J.map(k=>{const I=[],ix=k.i.map(l=>{const z=new Int32Array(un(l.o,l.n,4).buffer),o=I.length;let v=0;for(const x of z){v+=(x>>>1)^-(x&1);I.push(v)}return{o:o*4,n:l.n}});const v=g.createVertexArray();g.bindVertexArray(v);const p=L.buf(new Uint16Array(un(k.p,k.n,8).buffer)),q=L.buf(un(k.q,k.n,4));g.bindBuffer(g.ARRAY_BUFFER,p);g.enableVertexAttribArray(0);g.vertexAttribIPointer(0,4,g.UNSIGNED_SHORT,8,0);g.bindBuffer(g.ARRAY_BUFFER,q);g.enableVertexAttribArray(1);g.vertexAttribPointer(1,4,g.UNSIGNED_BYTE,true,4,0);g.bindVertexArray(null);const ib=L.buf(new Uint32Array(I),g.ELEMENT_ARRAY_BUFFER);g.bindVertexArray(v);g.bindBuffer(g.ELEMENT_ARRAY_BUFFER,ib);const v2=g.createVertexArray();g.bindVertexArray(v2);g.bindBuffer(g.ARRAY_BUFFER,p);g.enableVertexAttribArray(0);g.vertexAttribIPointer(0,4,g.UNSIGNED_SHORT,8,0);g.bindBuffer(g.ARRAY_BUFFER,q);g.enableVertexAttribArray(1);g.vertexAttribPointer(1,4,g.UNSIGNED_BYTE,true,4,0);for(let i=4;i<10;i++){g.enableVertexAttribArray(i);g.vertexAttribDivisor(i,1)}g.bindBuffer(g.ELEMENT_ARRAY_BUFFER,ib);g.bindVertexArray(null);return{v,v2,ix,lo:k.lo,hi:k.hi,r:Math.hypot(...k.hi.map((h,i)=>Math.max(h,-k.lo[i])))}});
    s.wood=L.tex(0,0,'rgba8',{data:wood,wrap:true,mip:true,aniso:8});s.P=L.prog('prop',VS,FS);s.D=L.prog('propD',VS,DEPTH_FS);s.PI=L.prog('propI',VS,FS,'#define INST\n');s.DI=L.prog('propID',VS,DEPTH_FS,'#define INST\n');s.ibuf=g.createBuffer();s.ia=new Float32Array(23*256);s.list=[];s.on=true;return s}
  // one thing: kind, place, turn, paint
  add(kind,p,q,o={}){const t={kind,K:this.kinds[kind],G:new Float32Array(80),paint:[.32,.05,.04],glow:[1,0,0,0],hide:1,run:0,dust:1,sun:1,sky:1,show:true,s:1,...o};this.place(t,p,q);this.list.push(t);return t}
  drop(t){const i=this.list.indexOf(t);if(i>=0)this.list.splice(i,1)}
  // all that are alike go to the card together
  batch(d,P,U,B){const g=d.g;let first=true;for(const[key,L]of B){const n=L.length;if(this.ia.length<n*23)this.ia=new Float32Array(23*n*2);const a=this.ia;L.forEach((t,i)=>{a.set(t.G.subarray(0,16),i*23);a.set(t.paint,i*23+16);a[i*23+19]=t.dust;a[i*23+20]=t.sun;a[i*23+21]=t.sky;a[i*23+22]=0});if(first){d.gl.use(P,U);first=false}const K=this.kinds[key>>2],l=K.ix[key&3];d.gl.set({uLo:K.lo,uHi:K.hi,uHide:1});g.bindVertexArray(K.v2);g.bindBuffer(g.ARRAY_BUFFER,this.ibuf);g.bufferData(g.ARRAY_BUFFER,a.subarray(0,n*23),g.DYNAMIC_DRAW);for(let i=0;i<4;i++)g.vertexAttribPointer(4+i,4,g.FLOAT,false,92,i*16);g.vertexAttribPointer(8,4,g.FLOAT,false,92,64);g.vertexAttribPointer(9,3,g.FLOAT,false,92,80);g.drawElementsInstanced(g.TRIANGLES,l.n,g.UNSIGNED_INT,l.o,n)}}
  place(t,p,q){t.p=p;t.q=q;const m=m4of(q,p,t.s);for(let i=0;i<5;i++)t.G.set(m,i*16)}
  shadow(d,m,i,c,r){if(!this.on)return;d.g.disable(d.g.CULL_FACE);d.gl.use(this.D,{uVP:m});const B=new Map();for(const t of this.list){if(!t.show||t.inside||t.ghost||Math.hypot(t.p[0]-c[0],t.p[2]-c[2])>r*1.5+t.K.r)continue;if(t.inst){const k=t.kind*4+1;(B.get(k)||B.set(k,[]).get(k)).push(t);continue}d.gl.set({uG:t.G,uLo:t.K.lo,uHi:t.K.hi,uHide:t.hide});d.g.bindVertexArray(t.K.v);const l=t.K.ix[1];d.g.drawElements(d.g.TRIANGLES,l.n,d.g.UNSIGNED_INT,l.o)}if(B.size)this.batch(d,this.DI,{uVP:m},B)}
  late(d){if(!this.on)return;let first=true;const B=new Map();for(const t of this.list){if(!t.show||!!t.inside!==!!d.indoor)continue;const e=len(sub(t.p,d.cam.e));if(e>(FAR[t.kind]||(t.kind<3||t.kind===8?1800:t.kind>13&&t.kind<22||t.kind===28?1100:260))||!(t.inside?d.seen(t.p,t.K.r+1):d.show(t.p,t.K.r+1)))continue;if(t.inst){const k=t.kind*4+(e>(NEAR[t.kind]||(t.kind===18?22:34))?1:0);(B.get(k)||B.set(k,[]).get(k)).push(t);continue}if(first){d.gl.use(this.P,{...d.U,tWo:this.wood});first=false}const n=d.look.lamp;d.gl.set({uG:t.G,uLo:t.K.lo,uHi:t.K.hi,uHide:t.hide,uPaint:t.paint,uGlow:t.raw?t.glow:[t.glow[0]*n*.62,t.glow[1]*(.25+n),t.glow[2]*(.12+.3*n),t.glow[3]*(.35+.5*n)],uRun:t.run,uDust:t.dust,uGhost:t.ghost||0,uSunG:t.sun,uSkyG:t.sky});d.g.bindVertexArray(t.K.v);const l=t.K.ix[e>(NEAR[t.kind]||(t.kind===2?9:t.kind<2?42:t.kind>7?60:20))?1:0];d.g.drawElements(d.g.TRIANGLES,l.n,d.g.UNSIGNED_INT,l.o)}if(B.size){const n=d.look.lamp;this.batch(d,this.PI,{...d.U,tWo:this.wood,uGlow:[n*.62,.25+n,.12,.35]},B)}}
}
// a column of light that says: here
const BV=`uniform mat4 uVP;uniform vec4 uAt;out vec2 q;out vec3 vP;void main(){float a=float(gl_VertexID>>1)*6.2831853/24.;q=vec2(a,float(gl_VertexID&1));vP=uAt.xyz+vec3(cos(a)*uAt.w,q.y*uAt.w*3.4-.6,sin(a)*uAt.w);gl_Position=uVP*vec4(vP,1.);}`;
const BF=HEAD+`in vec2 q;in vec3 vP;out vec4 o;uniform vec3 uHue;uniform vec4 uAt;void main(){float a=pow(1.-q.y,1.7)*(.60+.18*sin(q.x*8.+uTime*2.))*mix(.10,1.,smoothstep(3.5,16.,length(uAt.xyz-uCam)))*smoothstep(.8,2.5,length(vP-uCam));vec3 c=uHue*.16*(9./uExpo)*uExpo;c=c/(1.+max(c.r,max(c.g,c.b)));o=vec4(c*a,a*.55);}`;
export class Beams{constructor(d){this.P=d.gl.prog('beam',BV,BF);this.list=[]}mist(d){if(!this.list.length||d.indoor)return;const g=d.g;g.enable(g.DEPTH_TEST);d.gl.use(this.P,d.U);g.bindVertexArray(d.gl.vao);for(const b of this.list){d.gl.set({uAt:[...b.p,b.r||1.6],uHue:b.hue||[1,.72,.16]});g.drawArrays(g.TRIANGLE_STRIP,0,50)}}}
// a fire: tongues that lick upwards
const LV=`uniform mat4 uVP;uniform vec3 uRight;uniform vec4 uAt;out vec2 q;void main(){q=vec2(gl_VertexID&1,gl_VertexID>>1);vec3 p=uAt.xyz+uRight*(q.x-.5)*uAt.w+vec3(0,q.y*uAt.w*1.35,0);gl_Position=uVP*vec4(p,1.);}`;
const LF=HEAD+`in vec2 q;out vec4 o;void main(){float x=(q.x-.5)*2.,t=uTime*2.1,n=vn(vec2(q.x*4.,q.y*3.2-t*1.6))*.6+vn(vec2(q.x*9.+3.,q.y*7.-t*3.1))*.4,w=(1.-q.y)*(.72+.2*sin(t*3.))*smoothstep(0.,.12,q.y+.06);float f=smoothstep(.0,.55,w-abs(x)*1.05+(n-.55)*1.05*(.3+q.y));vec3 c=mix(vec3(1.,.16,.01),vec3(1.,.80,.30),f*f)*f*2.6;c=c/(1.+max(c.r,max(c.g,c.b)));o=vec4(c,f*.35);}`;
export class Fires{constructor(d){this.P=d.gl.prog('fire',LV,LF);this.list=[]}mist(d){const g=d.g,V=d.V,In=!!d.indoor;if(!this.list.some(f=>!!f.inside===In))return;g.enable(g.DEPTH_TEST);d.gl.use(this.P,{...d.U,uRight:[V[0],V[4],V[8]]});g.bindVertexArray(d.gl.vao);for(const f of this.list){if(!!f.inside!==In||f.off)continue;d.gl.set({uAt:[...f.p,f.s]});g.drawArrays(g.TRIANGLE_STRIP,0,4)}}}
// rockets: sparks with colours of their own that fall and go out
const SV=`layout(location=0)in vec4 aP;layout(location=1)in vec4 aC;uniform mat4 uVP;uniform vec3 uRight,uUpv;out vec2 q;out vec4 vC;void main(){q=vec2(gl_VertexID&1,gl_VertexID>>1)*2.-1.;vC=aC;vec3 p=aP.xyz+(uRight*q.x+uUpv*q.y)*aP.w;gl_Position=uVP*vec4(p,1.);}`;
const SF=`in vec2 q;in vec4 vC;out vec4 o;void main(){float r=length(q),a=(smoothstep(1.,0.,r)*.55+smoothstep(.35,0.,r)*1.6)*vC.a;vec3 c=vC.rgb*a*2.4;c=c/(1.+max(c.r,max(c.g,c.b)));o=vec4(c,a*.12);}`;
export class Rockets{constructor(d){this.d=d;const L=d.gl,g=d.g;this.P=L.prog('sparks',SV,SF);this.n=1500;this.a=new Float32Array(this.n*8);this.l=[];this.up=[];this.b=g.createBuffer();g.bindBuffer(g.ARRAY_BUFFER,this.b);g.bufferData(g.ARRAY_BUFFER,this.a.byteLength,g.DYNAMIC_DRAW);this.v=L.arr([[0,this.b,4,g.FLOAT,false,32,0,1],[1,this.b,4,g.FLOAT,false,32,16,1]]);this.flash=[]}
  fire(p){const r=Math.random;this.up.push({p:[...p],v:[(r()-.5)*5,33+r()*7,(r()-.5)*5],t:1.55+r()*.35})}
  step(dt,bang){const r=Math.random;for(const u of this.up){u.t-=dt;u.v[1]-=9*dt;for(let i=0;i<3;i++)u.p[i]+=u.v[i]*dt;this.l.push({p:[...u.p],v:[(r()-.5)*2,-3,(r()-.5)*2],c:[1,.7,.3],t:0,m:.5,s:.16});if(u.t<=0){const H=[[1,.25,.18],[.25,.7,1],[1,.8,.25],[.45,1,.45],[1,.35,.85]],c=H[r()*5|0],c2=H[r()*5|0],n=190,S=15+r()*9;for(let i=0;i<n;i++){const z=1-2*(i+.5)/n,a=i*2.39996,q=Math.sqrt(1-z*z),v=S*(.86+.2*r());this.l.push({p:[...u.p],v:[Math.cos(a)*q*v,z*v+2,Math.sin(a)*q*v],c:i%3?c:c2,t:0,m:1.7+r()*.9,s:.34})}this.flash.push({p:[...u.p],c,t:.5});bang?.(u.p)}}this.up=this.up.filter(u=>u.t>0);for(const s of this.l){s.t+=dt;const k=Math.exp(-1.35*dt);for(let i=0;i<3;i++){s.v[i]*=k;s.p[i]+=s.v[i]*dt}s.v[1]-=4.2*dt}this.l=this.l.filter(s=>s.t<s.m).slice(-this.n);for(const f of this.flash)f.t-=dt;this.flash=this.flash.filter(f=>f.t>0)}
  mist(d){if(d.indoor||!this.l.length)return;const g=d.g,V=d.V,a=this.a;let n=0;for(const s of this.l){const q=n*8,k=1-s.t/s.m;a[q]=s.p[0];a[q+1]=s.p[1];a[q+2]=s.p[2];a[q+3]=s.s*(.5+k);a[q+4]=s.c[0];a[q+5]=s.c[1];a[q+6]=s.c[2];a[q+7]=k*(k<.35?.5+.5*Math.sin(s.t*60+n):1);n++}g.bindBuffer(g.ARRAY_BUFFER,this.b);g.bufferSubData(g.ARRAY_BUFFER,0,a.subarray(0,n*8));g.enable(g.DEPTH_TEST);d.gl.use(this.P,{uVP:d.VP,uRight:[V[0],V[4],V[8]],uUpv:[V[1],V[5],V[9]]});g.bindVertexArray(this.v);g.drawArraysInstanced(g.TRIANGLE_STRIP,0,4,n)}}
// another person with the same body: own bones, own colours
export const twin=(b,hues={})=>{const o=Object.create(b);o.M=b.M.slice();o.colours=(b.base||b.colours).slice();Object.assign(o,{big:1,pat:0,pat2:0,deck:0,fat:0,hide:0,hat:0,slim:0,hatP:null,headQ:null,cloth:null,own:null,fitted:null,rest:b.rest0||b.rest,tall:1,ape:0,st:null});for(const k in hues)o.colours.set(hues[k],k*3);o.far=2;o.on=true;return o};
export const attire=(P,d,L)=>{for(const b of L){if(!b)continue;if(!b.hat){if(b.hatP)b.hatP.show=false;continue}const t=b.hatP&&Object.prototype.hasOwnProperty.call(b,'hatP')&&b.hatP||(b.hatP=P.add(KIND.HAT+b.hat,[0,-99,0],[0,0,0,1],{inst:true,dust:0}));t.kind=KIND.HAT+b.hat;t.K=P.kinds[t.kind];t.show=!!b.on&&!b.eyes;t.inside=!!b.inside;if(!t.show)continue;const h=headOf(b),S=b.big||1,k=h.k||1,cr=b.own?.crown(b),m=cr?m4mul(cr,m4of([0,0,0,1],[0,-1,0])):m4mul(b.M.slice(B.HEAD*16,B.HEAD*16+16),m4of(h.q,sub(h.p,qrot(h.q,[0,k,0])),k));for(let i=0;i<16;i++)if(i%4<3)m[i]*=S;t.G.set(m,0);const o=[m[4]+m[12],m[5]+m[13],m[6]+m[14]];t.p=o;t.lk=1;t.sun=b.sun;t.sky=b.sky;t.paint=b.hatC||[.36,.03,.03]}};
