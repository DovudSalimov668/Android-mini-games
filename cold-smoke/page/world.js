// The mountain as numbers: how high it is anywhere, which way it leans, and where the run goes.
import {clamp,mix,sat,sst,nrm,Files} from './gl.js';
export const NEAR={x:-2048,z:-300,c:2,n:2048},FAR={x:-10240,z:-8240,c:10,n:2048},SOUTH={x:-900,z:3760,c:2,n:2048};
const unpack=(b,{n,q,low,first})=>{const N=n*n,I=new Int32Array(N),H=new Float32Array(N);for(let j=0,k=0;j<n;j++)for(let i=0;i<n;i++,k++){const z=b[k]|b[k+N]<<8,r=(z>>>1)^-(z&1);let p=0;if(i&&j)p=I[k-n]+I[k-1]-I[k-n-1];else if(i)p=I[k-1];else if(j)p=I[k-n];else{I[0]=first;H[0]=first*q+low;continue}
    // the packer kept sixteen bits of the difference
    I[k]=p+r;H[k]=I[k]*q+low}return H};
const cub=(a,b,c,d,t)=>{const u=t*t,v=u*t;return(a*(1-3*t+3*u-v)+b*(4-6*u+3*v)+c*(1+3*t+3*u-3*v)+d*v)/6},dcub=(a,b,c,d,t)=>{const u=t*t;return(a*(-1+2*t-u)+b*(-4*t+3*u)+c*(1+2*t-3*u)+d*u)/2};
const pyr=(H,f)=>{const L=[H];for(let n=2048;n>1;n/=2){const a=L[L.length-1],m=n/2,b=new Float32Array(m*m);for(let j=0;j<m;j++)for(let i=0;i<m;i++){const q=(j*2)*n+i*2;b[j*m+i]=f(a[q],a[q+1],a[q+n],a[q+n+1])}L.push(b)}return L},holds=(m,x0,z0,x1,z1)=>x0>=m.x+4&&z0>=m.z+4&&x1<=m.x+m.c*(m.n-3)&&z1<=m.z+m.c*(m.n-3);
export class World{
  async load(meta){this.meta=meta;const[a,b,c]=await Promise.all([Files.raw('near.png'),Files.raw('far.png'),Files.json('course.json')]);this.H=unpack(a,meta.near);this.F=unpack(b,meta.far);this.c=c;this.top=[this.H,this.F].map(H=>pyr(H,Math.max));this.low=[this.H,this.F].map(H=>pyr(H,Math.min));return this}
  // the mountain beyond the clouds, for those who go there on foot
  async more(){if(this.S)return;const a=await Files.raw('south.png');this.S=unpack(a,this.meta.south);this.top[2]=pyr(this.S,Math.max);this.low[2]=pyr(this.S,Math.min)}
  // the highest ground between two corners; the lowest it can be mistaken is upwards
  most(x0,z0,x1,z1,low){let m=NEAR,k=0;if(!holds(m,x0,z0,x1,z1)){if(this.S&&holds(SOUTH,x0,z0,x1,z1)){m=SOUTH;k=2}else{m=FAR;k=1}}const w=Math.max(x1-x0,z1-z0)/m.c;let l=Math.max(0,Math.ceil(Math.log2(Math.max(1,w))));l=Math.min(l,10);const n=m.n>>l,c=m.c*(1<<l),a=(low?this.low:this.top)[k][l],i0=clamp(Math.floor((x0-m.x)/c-.01),0,n-1),i1=clamp(Math.floor((x1-m.x)/c+.01),0,n-1),j0=clamp(Math.floor((z0-m.z)/c-.01),0,n-1),j1=clamp(Math.floor((z1-m.z)/c+.01),0,n-1);let h=low?1e9:-1e9;for(let j=j0;j<=j1;j++)for(let i=i0;i<=i1;i++)h=low?Math.min(h,a[j*n+i]):Math.max(h,a[j*n+i]);return h}
  // the ground at a point, without smoothing
  raw(x,z){let u=(x-NEAR.x)/2+.5|0,v=(z-NEAR.z)/2+.5|0;if(u>1&&v>1&&u<2046&&v<2046)return this.H[v*2048+u];if(this.S){u=(x-SOUTH.x)/2+.5|0;v=(z-SOUTH.z)/2+.5|0;if(u>1&&v>1&&u<2046&&v<2046)return this.S[v*2048+u]}u=clamp((x-FAR.x)/10+.5|0,0,2047);v=clamp((z-FAR.z)/10+.5|0,0,2047);return this.F[v*2048+u]}
  // height, and the slope along x and z, of the smooth surface that the shaders draw as well
  at(x,z,o=[0,0,0]){let m=NEAR,H=this.H,u=(x-m.x)/m.c,v=(z-m.z)/m.c;if(u<2||v<2||u>m.n-4||v>m.n-4){m=SOUTH;H=this.S;u=(x-m.x)/m.c;v=(z-m.z)/m.c}if(!H||u<2||v<2||u>m.n-4||v>m.n-4){m=FAR;H=this.F;u=clamp((x-m.x)/m.c,2,m.n-4);v=clamp((z-m.z)/m.c,2,m.n-4)}const i=Math.floor(u),j=Math.floor(v),s=u-i,t=v-j,r=this._r||(this._r=new Float64Array(4)),d=this._d||(this._d=new Float64Array(4));
    for(let k=0;k<4;k++){const p=(j-1+k)*m.n+i-1;r[k]=cub(H[p],H[p+1],H[p+2],H[p+3],s);d[k]=dcub(H[p],H[p+1],H[p+2],H[p+3],s)}o[0]=cub(r[0],r[1],r[2],r[3],t);o[1]=cub(d[0],d[1],d[2],d[3],t)/m.c;o[2]=dcub(r[0],r[1],r[2],r[3],t)/m.c;return o}
  // from: how high the feet are that ask. floors and ramps above them do not count, and nobody asks for them by default
  from=-1e9;
  h(x,z){const g=this.at(x,z,this._o||(this._o=[0,0,0]))[0];if(this.from<-1e8||!this.deck)return g;return Math.max(g,this.deck(x,z,this.from))}
  n(x,z){const o=this.at(x,z),n=nrm([-o[1],1,-o[2]]);if(this.from<-1e8||!this.deck||this.deck(x,z,this.from)<=o[0])return n;return this.up()}
  // the run: middle, half width, at a distance z down the mountain
  lane(z){const{z0,dz,x,w}=this.c,u=clamp((z-z0)/dz,0,x.length-1.001),i=Math.floor(u),t=u-i;return{x:mix(x[i],x[i+1],t),w:mix(w[i],w[i+1],t),k:(x[i+1]-x[i])/dz}}
  side(x,z){const l=this.lane(z);return(x-l.x)/Math.hypot(1,l.k)}
}
