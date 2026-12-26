// Through his own eyes. The camera sits where the eyes are and looks where he looks; his head is left out of the picture, his shadow keeps it.
import {clamp,sat,ease,add,sub,mul,nrm,len,qrot} from './gl.js';import {B,headOf} from './rider.js';
const at=(M,o,v)=>[0,1,2].map(i=>M[o+i]*v[0]+M[o+4+i]*v[1]+M[o+8+i]*v[2]+M[o+12+i]);
// the same bones, but the head drawn together into the neck
export const headless=(b,M)=>{const o=B.HEAD*16,n=at(b.M,o,b.rest[B.HEAD][0]),A=(b.nh||(b.nh=new Float32Array(17*16)));A.set(M);for(let i=0;i<16;i++)A[o+i]=0;A[o+12]=n[0];A[o+13]=n[1];A[o+14]=n[2];A[o+15]=1;return A};
export class Eyes{
  constructor(){this.o=null}
  off(L){for(const b of L)if(b)b.eyes=false;this.o=null}
  // b: whose eyes, root: the ground under him, dir: {yaw, pitch} or the way another camera looks, v: speed
  see(b,root,c,dir,v,dt,asp){const S=b.big||1,h=headOf(b),own=b.own,toy=own&&!own.person;let e;if(toy){const s=own.o?.size&&own.kind==='animal'?own.o.size[1]*own.o.scale:1.45,a=dir.yaw??Math.atan2(c.at[0]-c.e[0],c.at[2]-c.e[2]);e=add(root,[Math.sin(a)*.55*S,s*.92*S,Math.cos(a)*.55*S])}else{const k=h.k||1;e=mul(at(b.M,B.HEAD*16,add(h.p,qrot(h.q,[0,.015*k,.105*k]))),S)}
    let o=sub(e,root);if(!e.every(Number.isFinite)||len(o)>4*S+2){return null}
    // the little trembling of every step stays with him
    this.o=this.o&&len(sub(this.o,o))<.9*S?ease3(this.o,o,15,dt):o;b.eyes=true;let y,p;if(dir.yaw!==undefined){y=dir.yaw;p=dir.pitch}else{const d=nrm(sub(c.at,c.e));y=Math.atan2(d[0],d[2]);p=Math.asin(clamp(d[1],-1,1))+(dir.lift||0)}p=clamp(p,-1.35,1.2);const f=[Math.sin(y)*Math.cos(p),Math.sin(p),Math.cos(y)*Math.cos(p)],E=add(root,this.o);
    // as wide as eyes see, on a tall screen as well
    const deg=Math.PI/180,fov=clamp(2*Math.atan(Math.tan(37*deg)/asp),62*deg,86*deg)+sat(v/40)*7*deg;return{...c,e:E,at:add(E,mul(f,8)),fov,near:.11,first:true}}
}
const ease3=(a,b,k,dt)=>a.map((v,i)=>ease(v,b[i],k,dt));
