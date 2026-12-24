// What stands on the mountain: the stones, each with its own baked light.
import {Files,clamp,len,sub} from './gl.js';
export class Stones{
  static async load(d){const[J,B]=await Promise.all([Files.json('stones.json'),Files.raw('stones.png')]),s=new Stones(),L=d.gl,g=d.g;const un=(o,n,w)=>{const r=new Uint8Array(n*w);for(let k=0;k<w;k++)for(let i=0;i<n;i++)r[i*w+k]=B[o+k*n+i];return r};
    s.kinds=J.kinds.map(k=>{const p=new Uint16Array(un(k.p,k.n,6).buffer),P=new Uint16Array(k.n*4),q=un(k.q,k.n,4);for(let i=0;i<k.n;i++)for(let j=0;j<3;j++)P[i*4+j]=p[i*3+j]+(i?P[i*4-4+j]:0);for(let i=0;i<k.n;i++)P[i*4+3]=65535;
      const I=[],lod=k.i.map(l=>{const o=I.length,z=new Uint16Array(un(l.o,l.n,2).buffer);let v=0;for(const x of z){v+=(x>>>1)^-(x&1);v&=65535;I.push(v)}return{o:o*2,n:l.n}});return{...k,pb:L.buf(P),nb:L.buf(q),ib:L.buf(new Uint16Array(I),g.ELEMENT_ARRAY_BUFFER),lod}});
    s.J=J;s.B=B;let at=J.light;s.list=J.places.map(a=>{const[k,x,y,z,S,...q]=a,K=s.kinds[k],lb=L.buf(B.subarray(at,at+K.n*2));at+=K.n*2;const m=K.mid,r=(v=>{const[X,Y,Z,W]=q,t=[2*(Y*v[2]-Z*v[1]),2*(Z*v[0]-X*v[2]),2*(X*v[1]-Y*v[0])];return[v[0]+W*t[0]+Y*t[2]-Z*t[1],v[1]+W*t[1]+Z*t[0]-X*t[2],v[2]+W*t[2]+X*t[1]-Y*t[0]]})([m[0]*S,m[1]*S,m[2]*S]);
      const c=[x+r[0],y+r[1],z+r[2]];return{k,K,p:[x,y,z],s:S,q,c,r:Math.hypot(...K.box)*S,u:new Float32Array([...c,S]),t:new Float32Array(q),v:L.arr([[0,K.pb,4,g.UNSIGNED_SHORT,true,8,0],[1,K.nb,4,g.UNSIGNED_BYTE,true,4,0],[2,lb,2,g.UNSIGNED_BYTE,true,2,0]],K.ib)}});return s}
  one(d,o,lod){const g=d.g,u=d.gl.cur.u;g.uniform4fv(u.uPos.l,o.u);g.uniform4fv(u.uTurn.l,o.t);g.uniform3fv(u.uBox.l,o.K.box);g.bindVertexArray(o.v);const l=o.K.lod[lod];g.drawElements(g.TRIANGLES,l.n,g.UNSIGNED_SHORT,l.o)}
  shadow(d,m,i,c,r){d.gl.use(d.P.stoneD,{uVP:m});for(const o of this.list){const v=sub(o.c,c),s=d.li.dir,a=v[0]*s[0]+v[1]*s[1]+v[2]*s[2];if(Math.hypot(v[0]-s[0]*a,v[1]-s[1]*a,v[2]-s[2]*a)>r*1.42+o.r)continue;this.one(d,o,i?1:0)}}
  draw(d){if(d.indoor)return;d.gl.use(d.P.stone,{...d.U,uCap:0});const list=this.list.filter(o=>d.seen(o.c,o.r)).map(o=>[len(sub(o.c,d.cam.e))-o.r,o]).sort((a,b)=>a[0]-b[0]);for(const[e,o]of list){if(e>2600)break;const k=e/o.r;this.one(d,o,k<3.2?0:k<13?1:2)}}
}
export const fill=async(d,w)=>{d.things.push(d.stones=await Stones.load(d))};
