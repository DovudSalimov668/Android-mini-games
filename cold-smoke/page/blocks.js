// What can be stood on and run into besides the snow: roofs, balconies, containers, boulders, and things that move and carry one along.
import {clamp,sat,add,sub,mul,nrm,len,qaxis,qmul,qrot,m4of} from './gl.js';
import {KIND} from './props.js';
const Y=[0,1,0];
// boxes of each kind, seen from its middle: x, z, half as wide, half as deep, from how low, to how high, and what it is: 1 one can stand on it, 2 a ladder, 0 only a wall
export const SHAPE={
  [KIND.FLATS]:[[0,0,7.02,4.52,-4,9,1],[-6.9,0,.13,4.5,9,9.56,1],[6.9,0,.13,4.5,9,9.56,1],[0,-4.4,6.8,.13,9,9.56,1],[0,4.4,6.8,.13,9,9.56,1],[3.9,-2.1,1.45,1.3,9,11.33,1],[-4.6,-1.8,.54,.44,9,9.86,1],[-2.2,-1.8,.54,.44,9,9.86,1],[0,5.25,1.35,.75,2.62,2.74,1],...[1,2].flatMap(f=>[-1,1].flatMap(b=>[[b*4.5,5.22,1.75,.74,f*3-.08,f*3+.12,1],[b*4.5,5.92,1.77,.05,f*3+.12,f*3+1.12,1],[b*4.5-1.72,5.22,.05,.7,f*3+.12,f*3+1.12,1],[b*4.5+1.72,5.22,.05,.7,f*3+.12,f*3+1.12,1]]))],
  [KIND.CONTAINER]:[[0,0,3.05,1.23,-.3,2.6,1]],
  [KIND.LATTICE]:[[0,0,.72,.72,-.5,6,2]],
  [KIND.CABIN]:[[0,0,1.36,1.72,-.10,.06,1],[0,0,1.40,1.76,2.20,2.35,1],[-1.32,0,.06,1.7,.06,2.2,0],[1.32,0,.06,1.7,.06,2.2,0],...[-1,1].flatMap(a=>[-1,1].map(b=>[a*.99,b*1.67,.36,.05,.06,2.2,0])),[-.98,0,.31,1.15,.06,.5,1]],
  [KIND.STATION]:[[0,0,3.6,5,-4,2.6,1],...[-1,1].flatMap(a=>[-1,1].map(b=>[a*3.3,b*4.6,.18,.18,2.6,7.9,0])),[0,0,4.2,6,7.9,8.28,1],[-3.55,-.2,.05,3.6,2.6,3.7,1],[3.55,-.2,.05,3.6,2.6,3.7,1],[-2.4,-3.6,.56,.46,2.6,4.1,1]],
  [KIND.BASKET]:[[0,0,1,.8,-.1,.1,1],[-.97,0,.06,.8,.1,1.18,1],[.97,0,.06,.8,.1,1.18,1],[0,-.77,1,.06,.1,1.18,1],[0,.77,1,.06,.1,1.18,1]],
  [KIND.PLANKS]:[[0,0,1.02,.78,-.25,.02,1],[-1,0,.05,.78,.02,1.04,0],[1,0,.05,.78,.02,1.04,0]],
  [KIND.TOWER]:[[0,0,2.35,2.35,6.92,7.12,1],[0,0,1.78,1.78,7.12,9.9,1],[0,1.80,.42,.22,-.6,7.0,2]],
  [KIND.STAIRS]:[[0,0,.80,1.55,0,2.62,1,(x,z)=>2.62*sat((z+1.5)/3)]],
};
const roof=(h,k,X,Z,low)=>[0,0,X,Z,low,h,1,(x,z)=>Math.min(h,h+.25-Math.abs(z)*k)];
export const GABLE=[roof(6.25,.83,6.25,4.72,2.35),roof(4.6,.79,3.78,3.45,1.95)];
export class Blocks{
  constructor(P,solid){this.P=P;this.solid=solid;this.cells=new Map();this.movers=[];this.last=null;this.up=Y;this.step=.46}
  // a thing with everything that is hard about it. returns the prop
  put(kind,p,yaw,o={}){const t=this.P.add(kind,p,o.q||qaxis(Y,yaw),{inst:true,house:true,dust:.8,...o});this.hard(kind,p,yaw,o.boxes);return t}
  hard(kind,p,yaw,boxes=SHAPE[kind]||[]){const c=Math.cos(yaw),s=Math.sin(yaw);for(const[x,z,hx,hz,lo,hi,t,f]of boxes){const b={x:p[0]+c*x+s*z,z:p[2]-s*x+c*z,y:p[1],a:yaw,c,s,hx,hz,low:p[1]+lo,top:p[1]+hi,kind:t,f:f&&((u,w)=>p[1]+f(u,w)),block:true};this.box(b)}}
  // a slab between two points, for roofs of bridges, arms of cranes
  beam(a,b,w,h=.1,t=1){const d=sub(b,a),l=Math.hypot(d[0],d[2]),yaw=Math.atan2(d[0],d[2]),m=mul(add(a,b),.5),k=(b[1]-a[1])/l;const o={x:m[0],z:m[2],y:m[1],a:yaw,c:Math.cos(yaw),s:Math.sin(yaw),hx:w,hz:l/2,low:Math.min(a[1],b[1])-h,top:Math.max(a[1],b[1]),kind:t,f:Math.abs(k)>.002?(u,v)=>m[1]+k*v:null,block:true};this.box(o);return o}
  box(b){b.r=Math.hypot(b.hx,b.hz);const R=b.r+.6;for(let i=Math.floor((b.x-R)/8);i<=Math.floor((b.x+R)/8);i++)for(let j=Math.floor((b.z-R)/8);j<=Math.floor((b.z+R)/8);j++){const k=i*100003+j;(this.cells.get(k)||this.cells.set(k,[]).get(k)).push(b)}}
  near(x,z){return this.cells.get(Math.floor(x/8)*100003+Math.floor(z/8))||[]}
  // something that moves: the same boxes, wherever it is now
  mover(kind,p,yaw,o={}){const m={kind,p:[...p],yaw,d:[0,0,0],r:3,boxes:SHAPE[kind],t:this.P.add(kind,[...p],qaxis(Y,yaw),{house:true,dust:.5,...o})};this.movers.push(m);return m}
  move(m,p,yaw=m.yaw,q=null){m.d=sub(p,m.p);m.p=p;m.yaw=yaw;this.P.place(m.t,p,q||qaxis(Y,yaw))}
  static loc(b,x,z){const dx=x-b.x,dz=z-b.z;return[b.c*dx-b.s*dz,b.s*dx+b.c*dz]}
  // the highest thing under his feet that he can step on to. m: also what moves
  top(x,z,y,step=.5,far=1e9){let h=-1e9;this.last=null;this.lastB=null;for(const b of this.near(x,z)){if(b.kind!==1)continue;const[u,w]=Blocks.loc(b,x,z);if(Math.abs(u)>b.hx||Math.abs(w)>b.hz)continue;const t=b.f?b.f(u,w):b.top;if(t<=y+step&&t>h&&t>y-far){h=t;this.lastB=b;if(b.f){const g=(b.f(u,w+.05)-b.f(u,w-.05))/.1;this.up=nrm([-g*b.s,1,-g*b.c])}else this.up=Y}}
    for(const m of this.movers){const dx=x-m.p[0],dz=z-m.p[2];if(Math.abs(dx)>m.r||Math.abs(dz)>m.r)continue;const c=Math.cos(m.yaw),s=Math.sin(m.yaw),u=c*dx-s*dz,w=s*dx+c*dz;for(const[bx,bz,hx,hz,,hi,k]of m.boxes){if(k!==1||Math.abs(u-bx)>hx||Math.abs(w-bz)>hz)continue;const t=m.p[1]+hi;if(t<=y+step&&t>h){h=t;this.up=Y;this.last=m;this.lastB=null}}}return h}
  // how deep he stands in a wall, and which way out. from the feet up to the chest
  wall(x,z,y,r,skip){let best=null;const see=(b,u,w,lo,hi,c,s)=>{if(y>=hi-(b.kind===1?this.step:.04)||y+1.5<lo)return;const ou=Math.abs(u)-b.hx-r,ow=Math.abs(w)-b.hz-r;if(ou>0||ow>0)return;let nu=0,nw=0,d;if(ou>ow){nu=Math.sign(u)||1;d=-ou}else{nw=Math.sign(w)||1;d=-ow}if(!best||d>best.d)best={d,n:[c*nu+s*nw,0,-s*nu+c*nw],top:hi,low:lo,kind:b.kind,b}};
    for(const b of this.near(x,z)){if(b===skip)continue;const[u,w]=Blocks.loc(b,x,z),hi=b.f?b.f(clamp(u,-b.hx,b.hx),clamp(w,-b.hz,b.hz)):b.top;see(b,u,w,b.low,hi,b.c,b.s)}
    for(const m of this.movers){const dx=x-m.p[0],dz=z-m.p[2];if(Math.abs(dx)>m.r||Math.abs(dz)>m.r)continue;const c=Math.cos(m.yaw),s=Math.sin(m.yaw),u=c*dx-s*dz,w=s*dx+c*dz;for(const[bx,bz,hx,hz,lo,hi,kind]of m.boxes)see({hx,hz,kind,m},u-bx,w-bz,m.p[1]+lo,m.p[1]+hi,c,s)}return best}
  // is there something hard at a point; for the eye, the rope and the hands
  at(p,r=0){for(const b of this.near(p[0],p[2])){const[u,w]=Blocks.loc(b,p[0],p[2]);if(Math.abs(u)<b.hx+r&&Math.abs(w)<b.hz+r&&p[1]>b.low-r&&p[1]<(b.f?b.f(u,w):b.top)+r)return b}for(const m of this.movers){const dx=p[0]-m.p[0],dz=p[2]-m.p[2];if(Math.abs(dx)>m.r+r||Math.abs(dz)>m.r+r)continue;const c=Math.cos(m.yaw),s=Math.sin(m.yaw),u=c*dx-s*dz,w=s*dx+c*dz,y=p[1]-m.p[1];for(const[bx,bz,hx,hz,lo,hi]of m.boxes)if(Math.abs(u-bx)<hx+r&&Math.abs(w-bz)<hz+r&&y>lo-r&&y<hi+r)return{m,kind:1}}return null}
  // the top of a boulder under a point
  stone(x,z,y){const S=this.solid;let q=y+.55;for(let i=0;i<14;i++){const d=S.at([x,q,z]);if(!S.hit||S.hit.k>6||d>4)return-1e9;if(d<.02)return i?q-d:-1e9;q-=Math.max(d,.02);if(q<y-3)return-1e9}return-1e9}
}
