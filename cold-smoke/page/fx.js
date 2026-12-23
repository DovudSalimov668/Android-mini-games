// Snow in the air: clouds of powder that hang and thin out, and grains that fly and fall. Lit by the sun from behind, as the rest is.
import {add,sub,mul,dot,nrm,clamp,chance} from './gl.js';
import {HEAD} from './shaders.js';
const N=2600,F=12;
const VS=`layout(location=0)in vec4 aP;layout(location=1)in vec4 aQ;layout(location=2)in vec4 aV;   // place+size, age 0..1 / opacity / turn / kind, speed + seed
uniform mat4 uVP;uniform vec3 uCam,uRight,uUpv;out vec2 q;out vec4 vI;out vec3 vP;out float vS;
void main(){vec2 c=vec2(gl_VertexID&1,gl_VertexID>>1)*2.-1.;q=c;vI=aQ;vS=aV.w;vec3 p=aP.xyz;if(aQ.w<.5){float a=aQ.z,s=sin(a),k=cos(a);c=mat2(k,s,-s,k)*c;p+=(uRight*c.x+uUpv*c.y)*aP.w;}else{vec3 v=aV.xyz;float l=length(v);v/=max(l,1e-3);vec3 t=normalize(cross(v,p-uCam)+1e-5);p+=v*c.y*(aP.w+l*.0045)+t*c.x*aP.w;}vP=p;gl_Position=uVP*vec4(p,1.);}`;
const FS=HEAD+`in vec2 q;in vec4 vI;in vec3 vP;in float vS;out vec4 o;uniform sampler2D tD,tSa,tSb;uniform vec2 uRes;uniform vec3 uRight,uUpv;uniform float uShade;
float lin(float z){return .22*42000./(42000.-z*(42000.-.22));}
void main(){float r=length(q);if(r>1.)discard;float sc=lin(texture(tD,gl_FragCoord.xy/uRes).r),me=lin(gl_FragCoord.z);vec3 V=normalize(vP-uCam);float fw=dot(V,uSun);
  if(vI.w<.5){vec2 a=q*.17+vec2(vS*7.3,vS*3.1),b=q*.41+vec2(vS*1.7,-vS*5.9);float t=texture(tSb,a).z*.62+texture(tSa,b).z*.38,e=1.-r;float body=smoothstep(.02,.50,e*1.35-(1.-t)*1.05*(.55+.75*vI.x));float al=body*vI.y*smoothstep(0.,.55,sc-me)*smoothstep(.8,3.2,me);
    vec3 n=normalize(uRight*(q.x+(t-.5)*1.4)+uUpv*(q.y+(t-.5)*.6)-V*.75);float li=.5+.5*dot(n,uSun);float ph=.30+.55*pow(sat(fw*.5+.5),3.)+1.1*pow(sat(fw),14.);float th=mix(.62,1.18,smoothstep(.25,.8,t))*mix(.74,1.12,li);vec3 c=(uSunC*(li*.80+.20)*ph*uShade*1.30+around(n)*.95)*th*.90/PI*1.62;c=c*uExpo;c=c/(1.+max(c.r,max(c.g,c.b)));o=vec4(c*al,al);}
  else{float al=smoothstep(1.,.35,r)*vI.y*smoothstep(0.,.05,sc-me);vec3 c=(uSunC*(.55+1.6*pow(sat(fw),6.))*uShade+around(vec3(0,1,0))*1.1)/PI*1.25*uExpo;c=c/(1.+max(c.r,max(c.g,c.b)));o=vec4(c*al,al);}}`;
export class Snowfx{
  constructor(d){const L=d.gl,g=d.g;this.d=d;this.P=L.prog('fx',VS,FS);this.a=new Float32Array(N*F);this.n=0;this.p=Array.from({length:N},()=>({on:false}));this.i=0;this.b=g.createBuffer();g.bindBuffer(g.ARRAY_BUFFER,this.b);g.bufferData(g.ARRAY_BUFFER,this.a.byteLength,g.DYNAMIC_DRAW);const s=F*4;this.v=L.arr([[0,this.b,4,g.FLOAT,false,s,0,1],[1,this.b,4,g.FLOAT,false,s,16,1],[2,this.b,4,g.FLOAT,false,s,32,1]]);this.r=chance(7);this.shade=1;this.wind=[.9,0,.5]}
  puff(p,v,size,life,al,grow=3.2){const o=this.p[this.i=(this.i+1)%N],r=this.r;Object.assign(o,{on:true,k:0,p:[...p],v:[...v],t:0,life:life*(.7+.6*r()),s:size*(.7+.6*r()),g:grow,al,a:r()*6.28,w:(r()-.5)*1.6,seed:r()})}
  grain(p,v,size,life){const o=this.p[this.i=(this.i+1)%N],r=this.r;Object.assign(o,{on:true,k:1,p:[...p],v:[...v],t:0,life:life*(.6+.8*r()),s:size*(.5+r()),g:0,al:.95,a:0,w:0,seed:r()})}
  clear(){for(const o of this.p)o.on=false}
  step(dt,W){const w=this.wind;for(const o of this.p){if(!o.on)continue;o.t+=dt;if(o.t>o.life){o.on=false;continue}const v=o.v,k=o.k?Math.exp(-.55*dt):Math.exp(-2.3*dt),wi=o.k?.1:1;v[0]=w[0]*wi+(v[0]-w[0]*wi)*k;v[2]=w[2]*wi+(v[2]-w[2]*wi)*k;v[1]=v[1]*k-(o.k?9.4:.9)*dt;for(let i=0;i<3;i++)o.p[i]+=v[i]*dt;if(o.k||((o.n=(o.n|0)+1)&3)===0){const h=W.h(o.p[0],o.p[2]);if(o.k&&o.p[1]<h)o.on=false;else if(!o.k&&o.p[1]<h+.06){o.p[1]=h+.06;v[1]=Math.max(0,v[1])}}o.a+=o.w*dt}}
  mist(d){const g=d.g,e=d.cam.e,f=nrm(sub(d.cam.at,e)),l=[];for(const o of this.p){if(!o.on)continue;const z=dot(sub(o.p,e),f);if(z<.3||z>260)continue;l.push([z,o])}if(!l.length)return;l.sort((a,b)=>b[0]-a[0]);let n=0;const a=this.a;for(const[,o]of l){const x=o.t/o.life,q=n*F;a[q]=o.p[0];a[q+1]=o.p[1];a[q+2]=o.p[2];a[q+3]=o.k?o.s:o.s*(1+o.g*Math.pow(x,.6));a[q+4]=x;a[q+5]=o.k?o.al*Math.min(1,(1-x)*4):o.al*Math.min(1,o.t*16)*Math.pow(1-x,1.5);a[q+6]=o.a;a[q+7]=o.k;a[q+8]=o.v[0];a[q+9]=o.v[1];a[q+10]=o.v[2];a[q+11]=o.seed;n++}
    g.bindBuffer(g.ARRAY_BUFFER,this.b);g.bufferSubData(g.ARRAY_BUFFER,0,a.subarray(0,n*F));const V=d.V;d.gl.use(this.P,{...d.U,uRight:[V[0],V[4],V[8]],uUpv:[V[1],V[5],V[9]],tD:d.dep,uRes:[d.W,d.H],uShade:this.shade});g.bindVertexArray(this.v);g.enable(g.DEPTH_TEST);g.drawArraysInstanced(g.TRIANGLE_STRIP,0,4,n)}
}
