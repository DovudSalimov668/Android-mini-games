// Building: pieces that snap to each other, stand on any slope, and carry whoever walks, drives or rides over them.
import {clamp,mix,sat,add,sub,mul,nrm,len,qaxis,qmul} from './gl.js';
import {KIND} from './props.js';import {wall} from './town.js';
const Y=[0,1,0],T15=Math.PI/12,dist=(a,b)=>Math.hypot(a[0]-b[0],a[2]-b[2]),W1={hx:1.5,hz:.17,y0:0,y1:2.6,top:()=>2.62,solid:[[0,0,1.5,.17,2.6]]};
const HUE=[[.36,.045,.035],[.035,.085,.26],[.05,.17,.13],[.42,.21,.035],[.16,.05,.22]];
export const PIECES=[
  {id:'floor',name:'Floor',k:KIND.DECK,cost:3,snap:'cell',hx:1.55,hz:1.55,y0:-.35,y1:.05,top:()=>.02},
  {id:'wall',name:'Wall',k:KIND.WALL,cost:3,snap:'edge',...W1},
  {id:'window',name:'Window',k:KIND.WINWALL,cost:3,snap:'edge',...W1},
  {id:'door',name:'Door',k:KIND.DOORWALL,cost:2,snap:'edge',...W1,solid:[[-1.06,0,.44,.17,2.6],[1.06,0,.44,.17,2.6]]},
  {id:'roof',name:'Roof',k:KIND.ROOF,cost:4,snap:'cell',hx:1.65,hz:1.72,y0:0,y1:2,top:(x,z)=>1.16+z*.5667},
  {id:'stairs',name:'Stairs',k:KIND.STAIRS,cost:3,snap:'cell',hx:.80,hz:1.55,y0:0,y1:2.6,top:(x,z)=>2.62*sat((z+1.5)/3)},
  {id:'ramp',name:'Ramp',k:KIND.RAMP,cost:4,hx:1.5,hz:2.5,y0:0,y1:1.9,far:3.2,top:(x,z)=>.03+1.9*sat((z+2.5)/5)},
  {id:'jump',name:'Big jump',k:KIND.JUMP,cost:8,hx:2,hz:3.5,y0:0,y1:2.6,far:4.4,top:(x,z)=>.03+2.6*Math.pow(sat((z+3.5)/7),1.7)},
  {id:'fence',name:'Fence',k:KIND.FENCE,cost:1,hx:1.6,hz:.1,y0:0,y1:1,solid:[[0,0,1.6,.08,1]]},
  {id:'fire',name:'Campfire',k:KIND.PIT,cost:2,hx:.65,hz:.65,y0:0,y1:.5,fire:true},
  {id:'lamp',name:'Lamp',k:KIND.LAMP,cost:1,hx:.15,hz:.15,y0:0,y1:2.9,lamp:true,solid:[[0,0,.1,.1,2.9]]},
  {id:'bench',name:'Bench',k:KIND.BENCH,cost:1,hx:.85,hz:.22,y0:0,y1:.53,solid:[[0,0,.82,.18,.5]],top:()=>.53,sit:true},
  {id:'flag',name:'Flag',k:KIND.FLAG,cost:1,hx:.15,hz:.15,y0:0,y1:5,hue:true,solid:[[0,0,.06,.06,5]]},
  {id:'crate',name:'Crate',k:KIND.CRATE,cost:1,hx:.44,hz:.44,y0:0,y1:.82,solid:[[0,0,.42,.42,.80]],top:()=>.82},
  {id:'snowman',name:'Snowman',k:KIND.SNOWMAN,cost:0,hx:.5,hz:.5,y0:0,y1:1.8,solid:[[0,0,.35,.35,1.8]]},
  {id:'sled',name:'Snowmobile',k:KIND.SLED,cost:12,hx:.6,hz:1.3,y0:0,y1:1.1,sled:true}];
export class Make{
  constructor(R,save){this.R=R;this.list=[];this.frames=[];this.cells=new Map();this.on=false;this.i=1;this.turn=0;this.hue=0;this.endless=false;this.dn=[0,1,0];R.w.deck=(x,z,y)=>this.deck(x,z,y);R.w.up=()=>[...this.dn];
    if(save?.f)this.frames=save.f.map(([x,y,z,a])=>({p:[x,y,z],yaw:a}));for(const[i,x,y,z,a,f,h]of save?.m||[])if(PIECES[i])this.add(PIECES[i],[x,y,z],a,f>=0?this.frames[f]:null,h||0,true)}
  save(){const F=this.frames.filter(f=>this.list.some(m=>m.f===f));return{f:F.map(f=>[...f.p,f.yaw].map(v=>+v.toFixed(3))),m:this.list.map(m=>[PIECES.indexOf(m.P),...m.p.map(v=>+v.toFixed(3)),+m.yaw.toFixed(4),m.f?F.indexOf(m.f):-1,m.h])}}
  keys(p,r){const L=[];for(let a=Math.floor((p[0]-r)/4);a<=Math.floor((p[0]+r)/4);a++)for(let b=Math.floor((p[2]-r)/4);b<=Math.floor((p[2]+r)/4);b++)L.push(a*4096+b);return L}
  loc(m,x,z){const dx=x-m.p[0],dz=z-m.p[2];return[m.c*dx-m.s*dz,m.s*dx+m.c*dz]}
  // the highest thing under his feet that is not above his knees
  deck(x,z,y){const L=this.cells.get(Math.floor(x/4)*4096+Math.floor(z/4));if(!L)return-1e9;let h=-1e9;for(const m of L){const P=m.P,[u,w]=this.loc(m,x,z);if(Math.abs(u)>P.hx||Math.abs(w)>P.hz)continue;const t=m.p[1]+P.top(u,w);if(t<=y+.95&&t>h){h=t;const g=(P.top(u,w+.05)-P.top(u,w-.05))/.1;this.dn=nrm([-g*m.s,1,-g*m.c])}}return h}
  add(P,p,yaw,f,h=0,quiet){const R=this.R,m={P,p:[...p],yaw,f,h,c:Math.cos(yaw),s:Math.sin(yaw)};if(P.sled){m.sl=R.sled({x:p[0],z:p[2],a:yaw,paint:HUE[h%5],own:'made'});R.sleds.push(m.sl)}else m.t=R.props.add(P.k,m.p,qaxis(Y,yaw),{inst:true,paint:HUE[h%5],house:false,dust:P.k===KIND.ROOF?1:.55});
    m.sol=(P.solid||[]).map(([x,z,hx,hz,t])=>({x:p[0]+m.c*x+m.s*z,z:p[2]-m.s*x+m.c*z,y:p[1],a:yaw,hx,hz,top:p[1]+t,low:p[1]-1.5}));R.t.solid.push(...m.sol);if(P.top)for(const k of this.keys(p,Math.hypot(P.hx,P.hz)))(this.cells.get(k)||this.cells.set(k,[]).get(k)).push(m);
    if(P.lamp){m.l=[p[0]+m.c*.48,p[1]+2.42,p[2]-m.s*.48];R.t.lamps.push(m.l)}if(P.fire){m.fire=[0,1].map(i=>({p:add(p,[i*.1,.05,i*.05]),s:i?.62:.95}));R.places.fires.list.push(...m.fire);m.l=add(p,[0,.75,0]);m.l.fire=true;R.t.lamps.push(m.l)}
    this.list.push(m);if(!quiet)R.keep();return m}
  drop(m){const R=this.R,out=(L,x)=>{const i=L.indexOf(x);if(i>=0)L.splice(i,1)};out(this.list,m);if(m.t)R.props.drop(m.t);if(m.sl){m.sl.t.show=false;out(R.sleds,m.sl);R.props.drop(m.sl.t)}for(const s of m.sol)out(R.t.solid,s);for(const L of this.cells.values())out(L,m);if(m.l)out(R.t.lamps,m.l);for(const f of m.fire||[])out(R.places.fires.list,f)}
  get P(){return PIECES[this.i]}
  toggle(v=!this.on){const R=this.R;if(v&&(R.in||R.on!=='foot')){R.tell('note',R.in?'Not in here':'Build on foot');return}this.on=v;if(v){R.wood.stop();if(!this.ghost)this.ghost=R.props.add(KIND.WALL,[0,-99,0],[0,0,0,1],{ghost:1,dust:.2});if(!this.told){this.told=true;R.tell('note',R.wood.n||this.endless?'Pick a piece and place it':'Building needs wood. Chop a tree, or switch on endless wood in the pause menu')}}if(this.ghost)this.ghost.show=v;R.tell('make')}
  pick(i){this.i=(i+PIECES.length)%PIECES.length;this.turn=0;this.R.tell('make');this.R.tell('click')}
  // what the dot in the middle points at
  ray(max=9){const R=this.R,c=R.cam,W=R.w;if(!c?.e)return null;const d=nrm(sub(c.at,c.e)),t0=len(sub(c.e,add(R.p,[0,1.4,0])))+.4;let q=null,hit=null,low=null;for(let t=t0;t<t0+max;t+=.12){const a=add(c.e,mul(d,t));for(const m of this.list){const p=m.sl?m.sl.p:m.p;if(Math.abs(p[0]-a[0])>4||Math.abs(p[2]-a[2])>4)continue;const[u,w]=m.sl?[a[0]-p[0],a[2]-p[2]]:this.loc(m,a[0],a[2]),P=m.P,y=a[1]-p[1];if(Math.abs(u)<P.hx+.06&&Math.abs(w)<P.hz+.06&&y>P.y0-.06&&y<P.y1+.06&&(!P.top||y<P.top(u,w)+.10)){hit=m;q=a;break}}if(hit)break;if(a[1]<W.h(a[0],a[2])){q=a;low=true;break}}
    if(!q){q=add(R.p,[Math.sin(R.cy)*4.5,0,Math.cos(R.cy)*4.5]);q[1]=Math.max(W.h(q[0],q[2]),this.deck(q[0],q[2],R.p[1]+.3))}return{q,hit}}
  // where the piece would stand
  spot(){const R=this.R,W=R.w,P=this.P,r=this.ray();if(!r)return null;const q=r.q,L=this.list;let p,yaw,f=null;if(P.snap){let m=5.2,b=null;for(const o of L)if(o.f){const d=Math.hypot(dist(o.p,q),(o.p[1]-q[1])*.5);if(d<m){m=d;b=o}}f=b?.f;
      if(!f){yaw=Math.round(R.cy/T15)*T15+this.turn*T15;const c=Math.cos(yaw),s=Math.sin(yaw),G=(x,z)=>W.h(q[0]+c*x+s*z,q[2]-s*x+c*z);const y=P.snap==='cell'?Math.max(G(-1.5,-1.5),G(1.5,-1.5),G(-1.5,1.5),G(1.5,1.5))+.10:(G(-1.4,0)+G(1.4,0))/2-.08;f={p:[q[0],y,q[2]],yaw};if(P.snap==='edge'){f.p[0]-=s*1.5;f.p[2]-=c*1.5}f.fresh=true;p=[q[0],y,q[2]]}
      else{const c=Math.cos(f.yaw),s=Math.sin(f.yaw),dx=q[0]-f.p[0],dz=q[2]-f.p[2],u=c*dx-s*dz,w=s*dx+c*dz,h=q[1]-f.p[1];let i=Math.round(u/3)*3,j=Math.round(w/3)*3,l;if(P.snap==='cell'){l=P.id==='roof'?Math.max(1,Math.round(h/2.6+.2)):P.id==='stairs'?Math.max(0,Math.round((h-.5)/2.6)):Math.round(h/2.6);yaw=f.yaw+this.turn*Math.PI/2}else{l=Math.max(0,Math.round((h-.95)/2.6));const du=u-i,dw=w-j;if(Math.abs(du)>Math.abs(dw)){i+=Math.sign(du)*1.5;yaw=f.yaw+Math.sign(du)*Math.PI/2}else{j+=(Math.sign(dw)||1)*1.5;yaw=f.yaw+(dw<0?Math.PI:0)}yaw+=this.turn*Math.PI}p=[f.p[0]+c*i+s*j,f.p[1]+l*2.6,f.p[2]-s*i+c*j]}}
    else{yaw=R.cy+this.turn*T15;p=[...q];if(P.far){const d=Math.max(P.far,Math.min(dist(q,R.p),7));p=[R.p[0]+Math.sin(R.cy)*d,0,R.p[2]+Math.cos(R.cy)*d]}const g=W.h(p[0],p[2]),k=this.deck(p[0],p[2],Math.max(q[1],R.p[1])+.2);p[1]=Math.max(g,k);if(P.far){const e=[p[0]-Math.sin(yaw)*P.hz,p[2]-Math.cos(yaw)*P.hz];p[1]=Math.max(W.h(...e),this.deck(e[0],e[1],R.p[1]+.3))-.04}}
    const same=L.some(o=>o.P.snap===P.snap&&P.snap&&Math.hypot(o.p[0]-p[0],o.p[1]-p[1],o.p[2]-p[2])<.3&&(P.snap==='edge'||o.P.id===P.id)),poor=!this.endless&&R.wood.n<P.cost;return{p,yaw,f,ok:!same&&!poor&&L.length<500,same,poor,hit:r.hit}}
  place(){const R=this.R,s=this.at||this.spot();if(!s)return false;if(!s.ok){R.tell('note',s.poor?`Needs ${this.P.cost} wood, you have ${R.wood.n}`:s.same?'There is one already':'That is enough for one mountain');return false}if(!this.endless&&this.P.cost)R.wood.give(-this.P.cost);if(s.f?.fresh){delete s.f.fresh;this.frames.push(s.f)}this.add(this.P,s.p,s.yaw,s.f,this.P.hue||this.P.sled||this.P.id==='window'?this.hue++%5:0);R.tell('knock1');this.at=null;return true}
  away(){const R=this.R,m=this.ray()?.hit;if(!m){R.tell('note','Point at something you built');return false}if(m.sl?.by){R.tell('note','Somebody sits on it');return false}if(!this.endless)R.wood.give(m.P.cost);this.drop(m);R.keep();R.tell('knock1');return true}
  step(dt){const R=this.R;if(!this.on)return;if(R.on!=='foot'||R.in||R.hurt>0)return this.toggle(false);const s=this.at=this.spot(),g=this.ghost;if(!s||!g)return;g.kind=this.P.k;g.K=R.props.kinds[this.P.k];g.paint=HUE[this.hue%5];g.ghost=s.ok?1:2;R.props.place(g,s.p,qaxis(Y,s.yaw));R.mouse=Math.max(R.mouse,.5)}
  // does a floor or roof lie between two points, for the eye
  between(a,b){const L=this.cells.get(Math.floor(b[0]/4)*4096+Math.floor(b[2]/4));if(L)for(const m of L){const[u,w]=this.loc(m,b[0],b[2]);if(Math.abs(u)>m.P.hx||Math.abs(w)>m.P.hz||m.P.hz<.3)continue;const t=m.p[1]+m.P.top(u,w)-.1;if(a[1]<t!==b[1]<t)return true}return false}
  // a bench of his own
  options(){const R=this.R,L=[];for(const m of this.list)if(m.P.sit&&dist(m.p,R.p)<1.35&&Math.abs(m.p[1]-R.p[1])<1)L.push([dist(m.p,R.p)*.7,{text:'Sit down',go:()=>{const p=[...m.p];R.sit={p:add(p,[0,.02,0]),yaw:m.yaw,fwd:.36};R.p=p;R.a=m.yaw;R.cy=R.a+.6}}]);return L}
}
