// The big fellow. He lives among the trees below the Cloud hut, minds his own business, and never forgets a snowball or a soup.
import {clamp,sat,ease,add,sub,mul,nrm,len} from './gl.js';
import {FootPose} from './pose-foot.js';
const S=1.5,dist=(a,b)=>Math.hypot(a[0]-b[0],a[2]-b[2]),turn=(a,b)=>Math.atan2(Math.sin(b-a),Math.cos(b-a));
export class Yeti{
  constructor(R,b,save={}){this.R=R;this.b=b;b.big=S;b.far=0;b.on=false;b.dust=.5;this.f=new FootPose(b);this.f.ape=1;this.friend=!!save.friend;this.met=!!save.met;this.den=this.home();this.p=[...this.den];this.a=0;this.sp=0;this.state='idle';this.t=2;this.th=0;this.prints=[];this.trail=[];this.near=1e9;this.sore=0;this.r=R.r}
  save(){return{friend:this.friend,met:this.met}}
  // where the wood is thickest, not on the run, and not too far from Sol's soup
  home(){const R=this.R,W=R.w,T=R.draw.stones.list.filter(o=>o.k>6),d=R.t.houses[9].door;let best=[d[0]+110,0,d[2]-60],m=-1;for(const o of T){const q=dist(o.p,d),l=W.lane(o.p[2]);if(q<75||q>280||Math.abs(o.p[0]-l.x)<l.w+10)continue;let n=0;for(const e of T)if(e!==o&&dist(e.p,o.p)<26)n++;const c=[o.p[0]+3.2,0,o.p[2]+3.2];if(W.n(c[0],c[2])[1]<.84)continue;if(n>m){m=n;best=c}}best[1]=W.h(best[0],best[2]);return best}
  // footprints from a door to where he is
  lead(from){this.trail=[];const W=this.R.w,to=this.p,n=Math.floor(dist(from,to)/1.5);for(let i=2;i<n;i++){const k=i/n,x=from[0]+(to[0]-from[0])*k+Math.sin(k*9)*4*Math.sin(k*3.14),z=from[2]+(to[2]-from[2])*k+Math.cos(k*7)*3*Math.sin(k*3.14),a=Math.atan2(to[0]-from[0],to[2]-from[2]);this.trail.push(this.foot([x,0,z],a,i&1?1:-1))}this.trail=this.trail.slice(-150)}
  foot(p,a,s){const x=p[0]+Math.cos(a)*.17*s,z=p[2]-Math.sin(a)*.17*s,f=[Math.sin(a)*.24,Math.cos(a)*.24];return[[x-f[0],z-f[1],.15,0,1,.13],[x+f[0],z+f[1],.15,0,1,.13]]}
  say(t){this.R.say('Big fellow',t)}
  // what E would do
  option(){if(this.near>3.6||this.state==='eat'||this.th>0||this.sore>0)return null;const R=this.R,soup=R.soup>0||R.job?.id==='feet'&&!this.friend;return{text:this.friend?'Hug the yeti':soup?'Offer him the soup':'Say hello to the yeti',go:()=>this.meet(soup)}}
  meet(soup){const R=this.R;this.a=Math.atan2(R.p[0]-this.p[0],R.p[2]-this.p[2]);this.met=true;if(this.friend){this.state='hug';this.t=2.4;this.say('Hrrrmmm.');R.say('You',['He smells like wet dog and old soup.','Warm. Very warm. Help.','Best hug on this mountain.'][R.r()*3|0]);R.tell('growl',{soft:true})}else if(soup){if(R.job?.id!=='feet')R.soup--;this.state='eat';this.t=4.6;R.tell('growl',{soft:true})}else{this.say('Hrrm?');R.say('You','He keeps sniffing at my pockets. Bo sells soup to go.');R.tell('growl',{soft:true})}R.keep()}
  // somebody threw something at him
  hit(b){if(b.by===this||this.near>340||dist(b.p,this.p)>.75||b.p[1]<this.p[1]||b.p[1]>this.p[1]+2.7)return false;const R=this.R;this.met=true;if(this.friend){this.say('Hrr hrr hrr!');this.aim='you';this.wait=.5}else{this.say(['HRRR.','GRAAAH!'][R.r()*2|0]);this.aim='you';this.wait=.9;this.sore=6}R.tell('growl',{});this.state='throw';this.t=3;return true}
  target(){const R=this.R;if(this.aim==='you')return add(R.my?R.my.p:R.p,[0,1.1,0]);return this.aim?add(this.aim.s.p,[0,.9,0]):null}
  step(dt){const R=this.R,W=R.w;this.near=R.in?1e9:Math.hypot(dist(this.p,R.p),R.on==='fly'?R.p[1]-this.p[1]:0);if(this.near>340&&!(R.job?.id==='feet'))return;this.t-=dt;this.sore=Math.max(0,this.sore-dt);const loud=R.on!=='foot'&&R.speed>7,you=Math.atan2(R.p[0]-this.p[0],R.p[2]-this.p[2]);let want=0,a=this.a;
    // a friend in trouble
    if(this.friend&&!(this.th>0)&&this.state!=='throw'&&this.state!=='eat')for(const u of R.units)if(dist(u.s.p,this.p)<48&&!(u.stun>0)){this.aim=u;this.state='throw';this.wait=.15;this.t=3;break}
    if(this.state==='throw'){const q=this.target();if(!q||this.t<0&&!(this.th>0)){this.state='idle';this.t=2}else{a=Math.atan2(q[0]-this.p[0],q[2]-this.p[2]);this.wait-=dt;if(this.wait<0&&!(this.th>0)&&Math.abs(turn(this.a,a))<.35)this.th=.001}}
    else if(this.state==='eat'){a=you;if(this.t<0){this.state='idle';this.t=6;this.joy=5;if(!this.friend){this.friend=true;this.say('Mmmmmh.');R.tell('win');R.say('You','He dug something out of the snow for me. An old gold coin!');R.pay(200);R.tell('note','The yeti is your friend')}R.keep()}}
    else if(this.state==='hug'){a=you;if(this.t<0)this.state='idle'}
    else if(this.state==='shy'){a=Math.atan2(this.p[0]-R.p[0],this.p[2]-R.p[2]);want=5.6;if(this.t<0){this.state='go';this.to=this.den;this.t=30}}
    else if(loud&&this.near<24&&!this.friend){this.state='shy';this.t=2.6;if(!(this.told>R.T)){this.told=R.T+20;R.tell('growl',{});R.tell('note','Something large ran off between the trees')}}
    else if(this.near<17){this.met=true;a=you;if(this.friend&&!this.hello){this.hello=true;this.joy=3}}
    else if(this.state==='go'){a=Math.atan2(this.to[0]-this.p[0],this.to[2]-this.p[2]);want=1.75;if(dist(this.to,this.p)<1.2||this.t<0){this.state='idle';this.t=3+this.r()*6}}
    else if(this.t<0){const k=this.r()*6.3,q=5+this.r()*20;this.to=[this.den[0]+Math.sin(k)*q,0,this.den[2]+Math.cos(k)*q];this.state='go';this.t=22}
    if(this.near>40)this.hello=false;this.joy=Math.max(0,(this.joy||0)-dt);if(want>0)a=R.way({p:this.p},a,30,1.1);this.a+=clamp(turn(this.a,a),-3.4*dt,3.4*dt);this.sp=ease(this.sp,want,4,dt);const v=[0,0,0];this.p=[this.p[0]+Math.sin(this.a)*this.sp*dt,this.p[1],this.p[2]+Math.cos(this.a)*this.sp*dt];R.push(this.p,v,.55);this.p[1]=W.h(this.p[0],this.p[2]);
    // the ball: half a kilo, and he does not lead his throws, so whoever moves is safe
    if(this.th>0){const was=this.th;this.th+=dt/.75;if(was<.52&&this.th>=.52){const q=this.target();if(q){const o=add(this.p,[Math.sin(this.a)*.6-Math.cos(this.a)*.35,2.45,Math.cos(this.a)*.6+Math.sin(this.a)*.35]),e=this.aim==='you'?.35:.1,d=add(sub(q,o),[(this.r()-.5)*e,(this.r()-.5)*e,(this.r()-.5)*e]),t=Math.max(.12,len(d)/(this.aim==='you'?21:34));R.balls.push({p:o,v:[d[0]/t,d[1]/t+4.9*t,d[2]/t],t:0,by:this,big:true});R.tell('throw')}}if(this.th>=1){this.th=0;this.state='idle';this.t=2;this.aim=null}}
    const ph=Math.floor((this.f.ph||0)/Math.PI);if(this.sp>.5&&ph!==this.lp){this.lp=ph;this.prints.push(this.foot(this.p,this.a,ph&1?-1:1));if(this.prints.length>46)this.prints.shift();if(this.near<40)R.tell('stomp',{d:this.near})}}
  // his ball in flight: does it hit me, or the patrol
  strike(b){const R=this.R;if(!b.big)return false;for(const u of R.units)if(dist(u.s.p,b.p)<1.5&&b.p[1]<u.s.p[1]+2){u.stun=4.5;u.s.v=mul(u.s.v,.25);R.say('Patrol',['What was THAT?','Something hit me! Something big!'][R.r()*2|0]);R.tell('thud',{hit:9,p:u.s.p});return true}const p=R.my?R.my.p:R.p;if(!(R.hurt>0)&&!R.in&&dist(p,b.p)<.75&&b.p[1]>p[1]&&b.p[1]<p[1]+2){if(R.my){R.bump=1;R.my.v=mul(R.my.v,.5);R.tell('thud',{hit:8,p})}else if(R.on==='foot')R.hurtMe(mul(b.v,.22),false);R.say('Big fellow','Hrr hrr hrr.');return true}return false}
  dress(dt){const R=this.R,D=R.draw,e=D.cam?.e||R.p,n=dist(this.p,e),b=this.b;b.on=!R.in&&n<420;if(!b.on||n>260)return;b.at=this.p;if(n>20&&D.fr&&!D.show(add(this.p,[0,1.3,0]),3)){b.on=false;return}const l=D.lightAt(this.p[0],this.p[2]);b.sun=l[0];b.sky=.55+.45*l[1];b.t=(b.t||0)+dt;b.wind=.35;b.far=n>34?2:n>11?1:0;const W=R.w;
    this.f.put({p:mul(this.p,1/S),yaw:this.a,speed:this.sp/S,h:(x,z)=>W.h(x*S,z*S)/S,throw:this.th,eat:this.state==='eat'?1:0,wave:this.joy>0&&this.state!=='eat',hug:this.state==='hug'?1:0,look:0},dt)}
}
