// The mountain lets go. A wall of powder comes down the run behind him, its arms running ahead along both sides.
import {clamp,mix,sat,ease} from './gl.js';
export class Avalanche{
  constructor(W,fx){this.W=W;this.fx=fx;this.on=false;const r=fx.r;
    // the wall itself: great billows that roll over each other, low and quick in front, high and slow behind
    this.wall=Array.from({length:210},(_,i)=>{const row=i%3,u=((i/3|0)+.5+(r()-.5)*.8)/70*2-1;return{u,row,ph:r()*6.28,sp:(1.7-.35*row)*(.8+.4*r()),R:1.1+row*.9+r(),k:0,on:true,t:.1,life:1e4,g:0,al:[.80,.78,.62][row],s:[3.1,4.3,5.4][row]*(.8+.45*r()),a:r()*6.28,seed:r(),v:[0,0,0],p:[0,0,0]}})}
  // where every billow is now
  roll(dt){const W=this.W,q=sat(this.v/9)*sat(this.t*.9+.25);this.age=(this.age||0)+dt;for(const b of this.wall){b.ph+=b.sp*dt*(.3+.7*q);b.a+=dt*(b.row&1?-.5:.6)*q;const arm=30*Math.pow(Math.abs(b.u),2.2),z=this.z+arm-b.row*5.5+Math.cos(b.ph)*b.R*1.3,l=W.lane(z),x=l.x+b.u*(l.w+26),low=1-.45*Math.abs(b.u);b.p=[x,W.h(x,z)+(.9+b.row*3.4*low+Math.sin(b.ph)*b.R*low)*(.35+.65*q),z];b.al=[.80,.78,.62][b.row]*(this.over?Math.max(0,1-(this.gone=(this.gone||0)+dt/this.wall.length)*.5):1)}this.fx.extra=this.wall}
  start(z){this.on=true;this.z=z-105;this.v=13;this.t=0;this.pv=0;this.gap=105;this.over=false;this.n=0;this.gone=0;this.roll(0)}
  stop(){this.on=false;this.fx.extra=[]}
  step(dt,g){if(!this.on)return;const W=this.W,z=g.p[2];this.t+=dt;this.pv=ease(this.pv,Math.max(0,g.v[2]),1.2,dt);let v=this.over?0:Math.min(25.5,17.5+this.t*.075);
    // it hunts: far behind it hurries, close behind it lets a good rider keep his nose in front
    if(!this.over){if(this.gap>90)v=Math.max(v,this.pv*1.16);else if(this.gap<26&&!(g.down>0))v=Math.min(v,Math.max(12,this.pv*.985+.3))}this.v=ease(this.v,v,this.over?.8:1.1,dt);this.z+=this.v*dt;this.gap=z-this.z;if(g.done)this.over=true;
    const r=this.fx.r,q=sat(this.v/12);this.n+=dt*46*q;while(this.n>1){this.n--;const u=r()*2-1,arm=30*Math.pow(Math.abs(u),2.2),zz=this.z+arm-r()*9,l=W.lane(zz),x=l.x+u*(l.w+24),h=W.h(x,zz);if(Math.abs(x-g.p[0])>95)continue;const up=r()*r();this.fx.puff([x,h+.8+up*9,zz],[l.k*this.v*.8+(r()-.5)*5,1.5+r()*5*(1-up),this.v*(.72+.35*r())],2.1+r()*2.6,1.5+r()*1.1,.46,1.3);if(r()<.55)this.fx.grain([x,h+.5+r()*3,zz+2],[l.k*this.v+(r()-.5)*9,3+r()*7,this.v*(1+.35*r())],.05+r()*r()*.20,1.5)}
    this.roll(dt);
    if(this.gap<55&&!this.over&&r()<dt*26*sat(1.3-this.gap/55)){const a=(r()-.5)*16;this.fx.puff([g.p[0]+a,g.p[1]+.4+r()*2.5,z-5-r()*7],[(r()-.5)*3,1+r()*2,this.v*1.15],.9+r(),1.5,.20,2.6)}
    return this.gap}
}
