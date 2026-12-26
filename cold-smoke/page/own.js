// A character of your own: on the graphics card, in the light of the mountain, in the shoes of the rider. People move by his bones,
// four-legged friends trot, and everything else hops along like a toy. Also: who can be played, and what is kept for next time.
import {add,sub,mul,dot,cross,nrm,len,clamp,sat,mix,qrot,qaxis,qmul,qslerp,m4of,m4mul} from './gl.js';
import {HEAD,SHADOW} from './shaders.js';import {B,Body} from './rider.js';import {rig,fit} from './rig.js';import {read,Unreadable} from './model.js';import {KIND} from './props.js';
const VS=`layout(location=0)in vec3 aP;layout(location=1)in vec3 aN;layout(location=2)in uvec4 aB;layout(location=3)in vec4 aW;layout(location=4)in vec2 aU;layout(location=5)in vec4 aC;uniform mat4 uB[17],uVP;uniform float uBig,uTall;out vec3 vP,vN,vR;out vec2 vU;out vec4 vC;
void main(){mat4 M=uB[aB.x]*aW.x+uB[aB.y]*aW.y+uB[aB.z]*aW.z+uB[aB.w]*aW.w;vP=(M*vec4(aP,1.)).xyz*uBig;vN=mat3(M)*aN;vU=aU;vC=aC;vR=aP/uTall;gl_Position=uVP*vec4(vP,1.);}`;
const DFS=`in vec3 vP,vN,vR;in vec2 vU;in vec4 vC;uniform sampler2D tBase;uniform float uCut;void main(){if(uCut>0.&&texture(tBase,vU).a*vC.a<uCut)discard;}`;
const FS=HEAD+SHADOW+`in vec3 vP,vN,vR;in vec2 vU;in vec4 vC;out vec4 o;uniform sampler2D tBase,tNor,tOrm,tEmi,tRb;uniform vec4 uBase,uMat;uniform vec3 uEm;uniform float uDust,uSunG,uSkyG;
void main(){vec4 t=texture(tBase,vU)*uBase*vC;if(t.a<uMat.z)discard;vec3 V=uCam-vP;float d=length(V);V/=d;vec3 g=normalize(vN);if(!gl_FrontFacing)g=-g;vec3 n=g;
  {vec3 m=texture(tNor,vU).xyz*2.-1.,p1=dFdx(vP),p2=dFdy(vP);vec2 u1=dFdx(vU),u2=dFdy(vU);if(abs(m.x)+abs(m.y)>.015){vec3 q1=cross(p2,g),q2=cross(g,p1),T=q1*u1.x+q2*u2.x,W=q1*u1.y+q2*u2.y;float k=max(dot(T,T),dot(W,W));if(k>1e-18){k=inversesqrt(k)*(gl_FrontFacing?1.:-1.);n=normalize(T*k*m.x-W*k*m.y+g*max(m.z,.1));}}}
  vec3 orm=texture(tOrm,vU).rgb,a=min(t.rgb,vec3(.88));float ro=clamp(uMat.x*orm.g,.16,1.),me=uMat.y*orm.b;vec3 F=mix(vec3(.04),a,me);a*=1.-me*.92;
  // powder that has stuck to him, on the feet most of all
  float sn=0.;if(uDust>0.){float dn=texture(tRb,(vR.xy+vR.zx)*3.7).r*.8+texture(tRb,vR.zy*1.3+.2).g*.55;sn=smoothstep(1.02,1.22,dn+smoothstep(.34,.0,vR.y)*.56*uDust+.14*g.y-.10);a=mix(a,vec3(.86,.89,.93),sn);ro=mix(ro,.7,sn);F=mix(F,vec3(.035),sn);n=normalize(mix(n,g,sn*.3));}
  vec2 sh=near(vP,g);float nl=dot(n,uSun),sun=uSunG*sh.x*smoothstep(-.08,.12,dot(g,uSun));vec3 E=around(n);
  vec3 c=a/PI*(uSunC*sat(nl)*sun+E*uSkyG+a*uSunC*.10*uSunG+lamps(vP,n))+a*uSunC*sun*.05*sat(.35+nl*.5)*pow(1.-sat(dot(n,V)),3.);
  c+=uSunC*sun*min(ggx(n,V,uSun,ro,.04),9.)*(F/.04);vec3 R=reflect(-V,n);float fr=pow(1.-sat(dot(n,V)),5.)*(1.-ro*.75);if(ro<.55||me>.3){vec3 e=skyAt(R,ro*9.);if(R.y<.0)e=mix(e,uSunC*.115*uSunG+E*.25,smoothstep(.02,-.12,R.y));c+=e*(F+(1.-F)*fr)*mix(uSkyG,1.,.4);}else c+=around(R)*(F+(1.-F)*fr)*.30*uSkyG;
  c+=uEm*texture(tEmi,vU).rgb*1.4;o=keep(haze(c,vP));}`;
const T4=(p,q=[0,0,0,1])=>m4of(q,p),rx=a=>qaxis([1,0,0],a),ry=a=>qaxis([0,1,0],a),rz=a=>qaxis([0,0,1],a),about=(c,q)=>m4mul(m4of(q,c),T4(mul(c,-1))),{sin,cos}=Math;
// ---- what all of them can do. base: where the ground is under him, from the pose that has just been struck
class Doll{
  get person(){return this.kind==='person'}
  base(b){const M=b.M.subarray(0,16);return b.st?.foot?m4mul(M,T4([0,0,-.6])):M}
  // how a toy moves: it hops, leans, squashes and stretches
  stance(b,s){const S=b.st||{},t=b.t||0,go=S.sit>.5||S.fly>.5?0:S.foot?S.go||0:0,run=S.run||0,h=Math.abs(sin(S.ph||0)),land=1-h,air=S.air||0,q=1+go*(.10*h-.12*land*land)+.05*air-.10*(S.crouch||0)+(1-go)*.008*sin(t*2.2),y=(S.foot?0:.075)+go*h*(.10+.10*run)+(S.sit||0)*.67+(S.fly||0)*.30,z=-(S.sit||0)*.36,turn=go*cos(S.ph||0)*.13*(1-.4*run)-(S.lean||0)*(S.foot?.10:.34)+air*.10*sin(t*7),pitch=go*run*.14+(S.fly||0)*.12*sin(t*1.1);
    const M=m4mul(this.base(b),m4of(qmul(rz(turn),rx(pitch)),[0,y,z])),w=1/Math.sqrt(q);for(let r=0;r<3;r++){M[r]*=s*w;M[4+r]*=s*q;M[8+r]*=s*w}return M}
}
export class Own extends Doll{
  constructor(d,o){super();this.d=d;this.o=o;this.kind=o.kind;const L=d.gl,g=d.g,n=o.n;const q=d.ownP||(d.ownP=[L.prog('own',VS,FS),L.prog('ownD',VS,DFS)]);this.P=q[0];this.D=q[1];const N=new Int8Array(n*4),C=new Uint8Array(n*4).fill(255);for(let i=0;i<n;i++){for(let k=0;k<3;k++)N[i*4+k]=clamp(Math.round(o.N[i*3+k]*127),-127,127);if(o.C)for(let k=0;k<4;k++){let c=clamp(o.C[i*4+k],0,1);C[i*4+k]=Math.round(c*255)}}
    this.bufs=[new Float32Array(o.P),N,o.J,o.W,new Float32Array(o.U),C].map(a=>L.buf(a));const[p,nn,j,w,u,c]=this.bufs;this.bufs.push(L.buf(o.I,g.ELEMENT_ARRAY_BUFFER));this.v=L.arr([[0,p,3,g.FLOAT],[1,nn,3,g.BYTE,true,4,0],[2,j,4,g.UNSIGNED_BYTE,'int',4,0],[3,w,4,g.UNSIGNED_BYTE,true,4,0],[4,u,2,g.FLOAT],[5,c,4,g.UNSIGNED_BYTE,true,4,0]],this.bufs[6]);
    this.tex=new Map();this.dot=c=>{const k=c.join();if(!this.tex.has(k))this.tex.set(k,L.tex(1,1,'rgba8',{data:new Uint8Array(c)}));return this.tex.get(k)};const pic=(i,s)=>{const b=o.pics?.[i];if(i<0||!b)return null;const k=i+(s?'s':'');if(!this.tex.has(k))this.tex.set(k,upload(L,b,s));return this.tex.get(k)};
    this.G=o.groups.map(q=>{const m=o.mats[q.m]||o.mats[0],nor=pic(m.nor),orm=pic(m.orm),emi=pic(m.emi,true),bright=m.em.some(v=>v>0);return{o:q.o*4,n:q.n,two:m.two,cut:m.cut,U:{tBase:pic(m.map,true)||this.dot([255,255,255,255]),tNor:nor||this.dot([128,128,255,255]),tOrm:orm||this.dot([255,255,255,255]),tEmi:emi||this.dot([255,255,255,255]),uBase:m.base.map((v,i)=>i<3?v:Math.max(v,m.cut?0:1)),uMat:[m.flat?.85:m.rough,m.flat?0:orm?m.metal:m.metal>.9&&m.rough>.9?0:m.metal,m.cut,0],uEm:bright?m.em:[0,0,0]}}});
    this.tris=o.I.length/3;this.I=new Float32Array(17*16)}
  free(){const g=this.d.g;for(const b of this.bufs)g.deleteBuffer(b);g.deleteVertexArray(this.v);for(const t of this.tex.values())g.deleteTexture(t.t);this.tex.clear()}
  // the bones as they are this moment
  bones(b){const I=this.I;if(this.kind==='person'){const A=b.fitted?.A;if(!A)return null;for(let i=0;i<17;i++)I.set(m4mul(b.M.subarray(i*16,i*16+16),A[i]),i*16);return I}
    const R=this.stance(b,this.o.scale);if(this.kind==='toy'){for(let i=0;i<17;i++)I.set(R,i*16);return I}
    const S=b.st||{},go=S.foot&&!(S.sit>.5)&&!(S.fly>.5)?S.go||0:0,run=S.run||0,ph=S.ph||0,t=b.t||0,P=this.o.parts,put=(i,M)=>I.set(M,i*16);put(0,R);if(P[1])put(1,m4mul(R,about(P[1],qmul(rx(.06*sin(t*1.7)+go*.09*sin(ph*2)),ry(clamp(S.look||0,-.8,.8)*.8)))));put(2,m4mul(R,about(P[2],qmul(ry(.35*sin(t*(3+4*go))),rx(-.10*go)))));
    const A=mix(.42,.78,run)*go,F=S.air||0;[0,Math.PI,Math.PI,0].forEach((f,k)=>{const c=P[3+k],e=P[7+k],h=P[11+k],front=k<2;if(!c){for(const j of[3,7,11])put(j+k,R);return}const u=ph+f+(run>.5?(front?.5:0):0),a=-A*sin(u)+F*(front?-.5:.5)-(S.sit||0)*(front?.2:.9),b1=A*1.15*Math.max(0,cos(u))*(front?1:-1)*-1+(S.sit||0)*(front?0:1.3),U=m4mul(R,about(c,rx(a))),W=e?m4mul(U,about(e,rx(b1))):U;put(3+k,U);put(7+k,W);put(11+k,h?m4mul(W,about(h,rx(-(a+b1)*.6))):W)});for(let i=15;i<17;i++)put(i,R);return I}
  crown(b){if(this.kind==='person')return null;const k=this.o.skull,s=this.o.scale,K=clamp(k.w*s/.10,.5,3),M=this.bones(b)?.slice(this.kind==='animal'?16:0,this.kind==='animal'?32:16);if(!M)return null;const n=1/len([M[4],M[5],M[6]]);return m4mul(M,m4of([0,0,0,1],[this.o.parts?.[1]?.[0]||0,k.top-.06/s,this.o.parts?.[1]?.[2]||0],K*n))}
  uni(b,I){return{uB:I,uBig:b.big||1,uTall:this.kind==='person'?this.o.H/1.78:1/this.o.scale}}
  shadow(d,m,b){const I=this.bones(b);if(!I)return;const g=d.g;d.gl.use(this.D,{...this.uni(b,I),uVP:m});g.disable(g.CULL_FACE);g.bindVertexArray(this.v);for(const q of this.G){d.gl.set({tBase:q.U.tBase,uCut:q.cut});g.drawElements(g.TRIANGLES,q.n,g.UNSIGNED_INT,q.o)}}
  late(d,b){const I=this.bones(b);if(!I)return;const g=d.g;d.gl.use(this.P,{...d.U,...this.uni(b,I),uDust:b.inside?0:b.dust,uSunG:b.sun,uSkyG:b.sky});g.bindVertexArray(this.v);g.cullFace(g.BACK);for(const q of this.G){d.gl.set(q.U);q.two?g.disable(g.CULL_FACE):g.enable(g.CULL_FACE);g.drawElements(g.TRIANGLES,q.n,g.UNSIGNED_INT,q.o)}g.disable(g.CULL_FACE)}
}
function upload(L,img,srgb){const g=L.g,t=g.createTexture(),w=img.naturalWidth||img.width,h=img.naturalHeight||img.height;g.activeTexture(g.TEXTURE0);g.bindTexture(g.TEXTURE_2D,t);g.pixelStorei(g.UNPACK_ALIGNMENT,1);g.pixelStorei(g.UNPACK_COLORSPACE_CONVERSION_WEBGL,g.NONE);g.pixelStorei(g.UNPACK_PREMULTIPLY_ALPHA_WEBGL,false);g.pixelStorei(g.UNPACK_FLIP_Y_WEBGL,false);g.texImage2D(g.TEXTURE_2D,0,srgb?g.SRGB8_ALPHA8:g.RGBA8,g.RGBA,g.UNSIGNED_BYTE,img);for(const k of[g.TEXTURE_WRAP_S,g.TEXTURE_WRAP_T])g.texParameteri(g.TEXTURE_2D,k,g.REPEAT);g.texParameteri(g.TEXTURE_2D,g.TEXTURE_MAG_FILTER,g.LINEAR);g.texParameteri(g.TEXTURE_2D,g.TEXTURE_MIN_FILTER,g.LINEAR_MIPMAP_LINEAR);g.generateMipmap(g.TEXTURE_2D);if(L.an)g.texParameterf(g.TEXTURE_2D,L.an.TEXTURE_MAX_ANISOTROPY_EXT,4);return{t,w,h}}
// the yeti, drawn as he is drawn in the wood, but doing what the player does
class Beast extends Doll{
  constructor(y){super();this.y=y;this.kind='person';this.ape=1;const r=y.rest.map(j=>j[0]),e=y.rest.map(j=>j[1]),c={neck:r[B.HEAD],head:r[B.HEAD],top:[0,1.70,.21],H:1.70};for(const k of['UAL','FAL','HAL','UAR','FAR','HAR','THL','SHL','FTL','THR','SHR','FTR'])c[k]=r[B[k]];c.endL=e[B.HAL];c.endR=e[B.HAR];const L=(a,b)=>len(sub(r[a],r[b]));this.o={c,H:1.70,grow:1.22,leg:(L(B.THL,B.SHL)+L(B.SHL,B.FTL)),ankle:.13,skull:{w:.135,d:.25,top:1.68,z:.235}};this.I=new Float32Array(17*16)}
  bones(b){const A=b.fitted?.A;if(!A)return null;for(let i=0;i<17;i++)this.I.set(m4mul(b.M.subarray(i*16,i*16+16),A[i]),i*16);return this.I}
  crown(){return null}
  as(b,f){const y=this.y,k={M:y.M,big:y.big,on:y.on,inside:y.inside,at:y.at,sun:y.sun,sky:y.sky,dust:y.dust,wind:y.wind,t:y.t,far:y.far,hat:y.hat},I=this.bones(b);if(!I)return;Object.assign(y,{M:I,big:b.big,on:true,inside:b.inside,at:null,sun:b.sun,sky:b.sky,dust:.3,wind:b.wind,t:b.t,far:0});f(y);Object.assign(y,k)}
  shadow(d,m,b,i,c,r){this.as(b,y=>y.shadow(d,m,i,c,r))}late(d,b){this.as(b,y=>y.late(d))}free(){}
}
// the snowman: one of the things of the camp, let loose
class Snow extends Doll{constructor(P){super();this.kind='toy';this.o={scale:.92,skull:{w:.19,top:1.62,z:0,d:.2}};this.t=P.add(KIND.SNOWMAN,[0,-99,0],[0,0,0,1],{paint:[.75,.25,.03],show:false,lk:1,dust:0})}
  crown(b){const M=this.stance(b,this.o.scale);return m4mul(M,m4of([0,0,0,1],[0,1.58,0],1.25))}
  // once a picture: where he is now
  place(b,on){const t=this.t;t.show=!!on;if(!on)return;const M=this.stance(b,this.o.scale),S=b.big||1;for(let i=0;i<16;i++)if(i%4<3)M[i]*=S;for(let k=0;k<5;k++)t.G.set(M,k*16);t.p=[M[12],M[13]+.8,M[14]];t.inside=!!b.inside;t.sun=b.sun;t.sky=b.sky;t.lk=1}
  shadow(){}late(){}free(){this.t.show=false}}
// ---- into the body of the game, and out again
export function become(b,own){if(!b.rest0)b.rest0=b.rest;if(b.own===own)return;b.own=own;b.headQ=b.capeF=b.fitted=null;b.rest=b.rest0;b.tall=1;b.neck=1;if(!b.spine0)b.spine0=b.spine;b.spine=b.spine0;b.ape=own?.ape||0;if(own?.kind==='person'){const f=b.fitted=fit(own.o,b.rest0,!!b.ski);b.rest=f.rest;b.tall=f.tall*(own.o.grow||1);if(own instanceof Own){const k=around(own.o,f);b.neck=k.neck;b.spine=k.spine}else{b.neck=1.5;const s=b.spine0;b.spine=(p,x,y)=>s(false,x,y)+.07}}}
// how thick his neck is, and how far his back stands out, for a scarf and a cape
function around(o,f){const{P,J,W,n,c}=o,s=f.s,NR=[],ny=c.neck[1];for(let i=0;i<n;i++){const y=P[i*3+1];if(Math.abs(y-ny)<.03*o.H&&Math.abs(P[i*3]-c.neck[0])<.10*o.H&&(J[i*4]===B.HEAD||J[i*4]===B.CHEST))NR.push(Math.hypot(P[i*3]-c.neck[0],P[i*3+2]-c.neck[2]))}NR.sort((a,b)=>a-b);const neck=clamp((NR.length?NR[NR.length*.55|0]*s:.075)/.082,.6,2.2);
  const R=f.rest,C=R[B.CHEST][0],SL=R[B.UAL][0],SR=R[B.UAR][0],l=nrm(sub(SL,SR)),u0=nrm(sub(R[B.CHEST][1],C)),u=nrm(sub(u0,mul(l,dot(u0,l)))),fr=cross(l,u),NX=15,NU=22,F=new Float32Array(NX*NU).fill(-9);const V=new Float32Array(n*3).fill(NaN),put=(x,y,z)=>{const v=sub([x,y,z],C),i=Math.round((dot(v,l)+.28)/.04),k=Math.round((dot(v,u)+.50)/.04);if(i>=0&&i<NX&&k>=0&&k<NU)F[k*NX+i]=Math.max(F[k*NX+i],-dot(v,fr))};for(let i=0;i<n;i++){const j=J[i*4];if(j<1||j>3)continue;const A=f.A[j],a=P[i*3],b=P[i*3+1],e=P[i*3+2];for(let k=0;k<3;k++)V[i*3+k]=A[k]*a+A[4+k]*b+A[8+k]*e+A[12+k]}
  // not only the corners: big triangles stand out between them too
  for(let t=0;t<o.I.length;t+=3){const a=o.I[t]*3,b=o.I[t+1]*3,c=o.I[t+2]*3,q=[a,b,c].filter(i=>V[i]===V[i]);if(q.length<2)continue;for(let i=0;i<q.length;i++){const x=q[i],y=q[(i+1)%q.length];for(const w of[0,.25,.5,.75])put(V[x]+(V[y]-V[x])*w,V[x+1]+(V[y+1]-V[x+1])*w,V[x+2]+(V[y+2]-V[x+2])*w)}if(q.length===3)put((V[a]+V[b]+V[c])/3,(V[a+1]+V[b+1]+V[c+1])/3,(V[a+2]+V[b+2]+V[c+2])/3)}
  for(let r=0;r<4;r++){const q=F.slice();for(let y=0;y<NU;y++)for(let x=0;x<NX;x++)if(q[y*NX+x]<-8){let m=-9;for(const[e,t]of[[1,0],[-1,0],[0,1],[0,-1]]){const X=x+e,Y=y+t;if(X>=0&&X<NX&&Y>=0&&Y<NU)m=Math.max(m,q[Y*NX+X]-.03)}if(m>-8)F[y*NX+x]=m}}
  return{neck,spine:(_,x,y)=>{const a=(x+.28)/.04,c=(y+.50)/.04,i=Math.floor(a),j=Math.floor(c);if(i<0||j<0||i>NX-2||j>NU-2)return-9;const s=a-i,t=c-j,q=j*NX+i,g=(e,r)=>Math.max(-.3,F[q+e+r*NX]);return Math.max(g(0,0),g(1,0),g(0,1),g(1,1))*.5+((g(0,0)*(1-s)+g(1,0)*s)*(1-t)+(g(0,1)*(1-s)+g(1,1)*s)*t)*.5+.012}}}
// ---- a shelf in this browser for the files somebody has brought
const shelf={mem:new Map(),async db(){return this.d||(this.d=await new Promise((ok,no)=>{const r=indexedDB.open('coldsmoke',1);r.onupgradeneeded=()=>r.result.createObjectStore('models',{keyPath:'id'});r.onsuccess=()=>ok(r.result);r.onerror=()=>no(r.error);r.onblocked=()=>no(new Error('blocked'))}))},
  async run(how,f){const D=await this.db();return new Promise((ok,no)=>{const t=D.transaction('models',how),r=f(t.objectStore('models'));t.oncomplete=()=>ok(r?.result);t.onerror=t.onabort=()=>no(t.error||new Error('full'))})},
  async all(){let L=[];try{L=await this.run('readonly',s=>s.getAll())}catch(e){console.warn('nothing kept here:',e?.message)}return[...L,...this.mem.values()]},async put(o){try{await this.run('readwrite',s=>s.put(o));return true}catch(e){console.warn('not kept:',e?.message);this.mem.set(o.id,o);return false}},async del(id){this.mem.delete(id);try{await this.run('readwrite',s=>s.delete(id))}catch{}}};
export const READY=[['rider','Rider'],['yeti','Yeti'],['snowman','Snowman']];
export class Cast{
  constructor(d,k){this.d=d;Object.assign(this,k);this.list=[];this.cur=null;this.who='rider';this.note='';this.load=shelf.all().then(L=>{this.list=L.map(({id,name,opt})=>({id,name,opt:opt||{}}))}).catch(()=>{})}
  names(){return[...READY,...this.list.map(o=>['m:'+o.id,o.name])]}
  item(w=this.who){return this.list.find(o=>'m:'+o.id===w)}
  // files from the button or dropped on the page
  async add(files){const L=[...files];if(!L.length)return null;const m=await read(L,{side:this.side}),id=Date.now().toString(36)+Math.random().toString(36).slice(2,6),opt={},keep={id,name:m.name,opt,files:await Promise.all(L.map(async f=>({name:f.name,data:f.data||await f.arrayBuffer()})))};this.plain={id,m};const kept=await shelf.put(keep);this.list.push({id,name:m.name,opt});this.kept=kept;return'm:'+id}
  async drop(w){const o=this.item(w);if(!o)return;this.list.splice(this.list.indexOf(o),1);await shelf.del(o.id)}
  async set(w,opt){const o=this.item(w);if(!o)return;Object.assign(o.opt,opt);const all=await shelf.all(),r=all.find(q=>q.id===o.id);if(r){r.opt=o.opt;await shelf.put(r)}}
  // makes the wanted one ready; the last wish counts
  async want(w){const turn=this.turn=(this.turn||0)+1;await this.load;let own=null,say='';if(w==='yeti')own=new Beast(await this.yeti());else if(w==='snowman')own=this.snow||(this.snow=new Snow(this.props));else if(w!=='rider'){const o=this.item(w);if(!o){this.who='rider';this.cur=null;return{gone:true}}if(this.plain?.id!==o.id){const r=(await shelf.all()).find(q=>q.id===o.id);if(!r)return{gone:true};this.plain={id:o.id,m:await read(r.files,{side:this.side})}}if(turn!==this.turn)return null;const R=rig(this.plain.m,o.opt);own=new Own(this.d,R);say=tale(R);while(!own.P.ready()||!own.D.ready())await new Promise(f=>setTimeout(f,40))}
    if(turn!==this.turn){own?.free();return null}const old=this.cur;this.cur=own;this.who=w;this.note=say;if(old&&old!==own)setTimeout(()=>old.free(),0);return{own}}
}
const tale=o=>{const t=o.kind==='person'?o.how==='made'?'This one had no skeleton, so I made one from its shape. If an arm or a leg looks wrong, a model with a skeleton will move better.':o.how==='guessed'?'I found its skeleton, though its bones have no names I know.':'I found its skeleton. It walks, rides, skis, flies and drives.':o.kind==='animal'?'An animal: it trots on its four legs.':'Not a person, so it hops along like a toy.',n=o.I.length/3,w=[...new Set(o.lost)];return t+(w.length?` Its colours are in ${w.length>1?'other files':'another file'}: pick the model and ${w.slice(0,3).join(', ')} together.`:'')+(n>220000?` It is very detailed (${Math.round(n/1000)} thousand triangles), which may slow the game down.`:'')};
export {Unreadable};
