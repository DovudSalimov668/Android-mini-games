// The mountain as numbers: how high it is anywhere, which way it leans, and where the run goes.
import {clamp,mix,sat,sst,nrm,Files} from './gl.js';
export const NEAR={x:-2048,z:-300,c:2,n:2048},FAR={x:-10240,z:-8240,c:10,n:2048};
const unpack=(b,{n,q,low,first})=>{const N=n*n,I=new Int32Array(N),H=new Float32Array(N);for(let j=0,k=0;j<n;j++)for(let i=0;i<n;i++,k++){const z=b[k]|b[k+N]<<8,r=(z>>>1)^-(z&1);let p=0;if(i&&j)p=I[k-n]+I[k-1]-I[k-n-1];else if(i)p=I[k-1];else if(j)p=I[k-n];else{I[0]=first;H[0]=first*q+low;continue}
    // the packer kept sixteen bits of the difference
    I[k]=p+r;H[k]=I[k]*q+low}return H};
const cub=(a,b,c,d,t)=>{const u=t*t,v=u*t;return(a*(1-3*t+3*u-v)+b*(4-6*u+3*v)+c*(1+3*t+3*u-3*v)+d*v)/6},dcub=(a,b,c,d,t)=>{const u=t*t;return(a*(-1+2*t-u)+b*(-4*t+3*u)+c*(1+2*t-3*u)+d*u)/2};
export class World{
  async load(meta){this.meta=meta;const[a,b,c]=await Promise.all([Files.raw('near.png'),Files.raw('far.png'),Files.json('course.json')]);this.H=unpack(a,meta.near);this.F=unpack(b,meta.far);this.c=c;return this}
  // height, and the slope along x and z, of the smooth surface that the shaders draw as well
  at(x,z,o=[0,0,0]){let m=NEAR,H=this.H,u=(x-m.x)/m.c,v=(z-m.z)/m.c;if(u<2||v<2||u>m.n-4||v>m.n-4){m=FAR;H=this.F;u=clamp((x-m.x)/m.c,2,m.n-4);v=clamp((z-m.z)/m.c,2,m.n-4)}const i=Math.floor(u),j=Math.floor(v),s=u-i,t=v-j,r=this._r||(this._r=new Float64Array(4)),d=this._d||(this._d=new Float64Array(4));
    for(let k=0;k<4;k++){const p=(j-1+k)*m.n+i-1;r[k]=cub(H[p],H[p+1],H[p+2],H[p+3],s);d[k]=dcub(H[p],H[p+1],H[p+2],H[p+3],s)}o[0]=cub(r[0],r[1],r[2],r[3],t);o[1]=cub(d[0],d[1],d[2],d[3],t)/m.c;o[2]=dcub(r[0],r[1],r[2],r[3],t)/m.c;return o}
  h(x,z){return this.at(x,z,this._o||(this._o=[0,0,0]))[0]}
  n(x,z){const o=this.at(x,z);return nrm([-o[1],1,-o[2]])}
  // the run: middle, half width, at a distance z down the mountain
  lane(z){const{z0,dz,x,w}=this.c,u=clamp((z-z0)/dz,0,x.length-1.001),i=Math.floor(u),t=u-i;return{x:mix(x[i],x[i+1],t),w:mix(w[i],w[i+1],t),k:(x[i+1]-x[i])/dz}}
  side(x,z){const l=this.lane(z);return(x-l.x)/Math.hypot(1,l.k)}
}
