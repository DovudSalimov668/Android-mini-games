// On his feet: standing, walking, running, jumping, throwing, and sitting on a machine or by a fire.
import {add,sub,mul,dot,cross,nrm,len,mix,clamp,sat,sst,ease,qrot,qmul,qarc,qaxis,qnrm,qslerp,qfrom} from './gl.js';
import {B} from './rider.js';import {Pose} from './pose.js';
const X=[1,0,0],Y=[0,1,0],Z=[0,0,1],SOLE=.050,TAU=Math.PI*2;
export class FootPose extends Pose{
  // t: {p: ground under him, yaw, speed (forwards), air 0..1, throw 0..1, crouch, lean, sit: {q, p, steer} or null, look, wave, h: height of the ground}
  put(t,dt){const s=this.s,r=this.r,T=this.T=(this.T||Math.random()*9)+dt,k=(n,v,rate)=>s[n]=ease(s[n]||0,v,rate,dt),sit=k('sit',t.sit?1:0,9),air=k('air',t.air||0,10),lean=k('lean',t.lean||0,7),look=k('look',t.look||0,7),wave=k('wave',t.wave?1:0,6),sq=k('sq',t.crouch||0,16),eat=k('eat',t.eat||0,6),hug=k('hug',t.hug||0,5),fly=k('fly',t.fly||0,7),cp1=k('chop',t.chop?1:0,10),ch=t.chop||this.lastChop,ph=ch?.ph||0,up1=ch?.v;if(t.chop)this.lastChop=t.chop;const wu=ph>0?sst(0,.40,ph)*(1-sst(.44,.54,ph)):0,sk=ph>0?sst(.44,.54,ph)*(1-sst(.70,1,ph)):0;
    // turning on the spot takes small steps too
    let yr=0;if(!t.sit&&this.yw!==undefined&&dt>0)yr=Math.abs(Math.atan2(Math.sin(t.yaw-this.yw),Math.cos(t.yaw-this.yw)))/dt;this.yw=t.yaw;const v=k('v',Math.max(Math.abs(t.speed||0),Math.min(.75,yr*.16)),9),run=sst(2.3,4.4,v),go=sst(.08,.75,v),fast=sat((v-3.5)/2.8);
    const ape=this.ape||0;const q0=t.sit?t.sit.q:qmul(t.tilt||[0,0,0,1],qaxis(Y,t.yaw)),P=t.sit?t.sit.p:t.p,f=qrot(q0,Z),lat=qrot(q0,X),up=qrot(q0,Y),own=(x,y,z)=>add(add(mul(lat,x),mul(up,y)),mul(f,z));
    // a foot on the ground stays where it is: the length of the step and its time belong together
    const st=mix(mix(.62,.60,sat(v-1)),mix(.42,.33,fast),run),stride=mix(mix(.30,.78,sat(v/1.7)),mix(.92,1.06,fast),run);this.u=((this.u??Math.random())+dt*v*st/stride)%1;this.ph=(this.ph0=(this.ph0||0)+dt*v*st/stride)*TAU;const u0=this.u;
    const feet=[0,1].map(i=>{const sg=i?-1:1,u=(u0+i*.5)%1;let z,y=0,pt=0;if(u<st){const e=u/st;z=mix(.45,-.55,e);const heel=sst(.58,1,e);pt=heel*mix(.62,.80,run)-(1-sst(0,.16,e))*mix(.26,.05,run)}else{const e=(u-st)/(1-st),m=e*e*(3-2*e);z=mix(-.55,.45,m);y=Math.pow(Math.sin(Math.PI*Math.min(1,e*mix(1,1.05,run))),mix(1,.85,run))*mix(.085,mix(.24,.36,fast),run)*(1-.35*e);pt=mix(mix(.62,.80,run)+run*.55*Math.sin(Math.PI*Math.min(1,e*1.7)),-mix(.26,.05,run),sst(.15,.95,e))}
      z*=stride*go;y*=go;pt*=go;const id=1-go;
      // up on the toes: the heel rises round them
      if(pt>0){y+=Math.sin(pt)*.135*(u<st?1:.6);z+=(1-Math.cos(pt))*.13}
      let F=add(P,own(sg*(mix(.092,.060,run)+.050*ape)+sg*.022*id,0,z+(i?-.035:.055)*id));if(!t.sit){const h=t.h?t.h(F[0],F[2]):P[1];F[1]=mix(clamp(h,P[1]-.35,P[1]+.35),P[1],air)+y}
      // in the air one knee comes up and the other leg trails
      const af=i?own(-.10,.13,-.24):own(.10,.33,.17);F=add(mul(F,1-air),mul(add(P,af),air));let q=qmul(q0,qmul(qaxis(Y,sg*.11*(1-run*.6)),qaxis(X,mix(pt,i?.70:.12,air))));if(fly>.001){const a=add(P,own(sg*.105,.10+.03*Math.sin(T*1.3+i*2),.36+.05*Math.sin(T*.9+i)));F=add(mul(F,1-fly),mul(a,fly));q=qslerp(q,qmul(q0,qaxis(X,-.32)),fly)}if(sit>.001){const a=add(P,own(sg*.27,.36,.16));F=add(mul(F,1-sit),mul(a,sit));q=qslerp(q,qmul(q0,qaxis(Y,sg*.06)),sit)}return{F,q,A:add(F,qrot(q,[0,r[B.FTL][1]-SOLE,0]))}});
    const mid=2*TAU*(u0-st/2),bob=go*mix(Math.cos(mid)*.020,-Math.cos(mid)*mix(.028,.042,fast),run),c0=Math.cos(TAU*u0),side=-Math.sin(TAU*(u0+(.25-st/2)));
    let pel=add(P,own(side*.020*go*(1-run)+Math.sin(T*.55)*.014*(1-go),.955-.050*ape-.018*go-mix(0,.040,run)-sq*.24+air*.03+bob+Math.sin(T*1.7)*.0025,-.015+.03*run-sq*.10));if(sit>.001)pel=add(mul(pel,1-sit),mul(add(P,own(lean*.10,.955,-.40)),sit));
    // he was sewn bent over his skis: on foot the hips stand him up
    const fw=mix(.02+.05*go+mix(0,mix(.13,.22,fast),run)+sq*.55-air*.02,0,sit),pq=qnrm(qmul(q0,qmul(qaxis(Y,-c0*mix(.09,.15,run)*go*(1-sit)),qmul(qaxis(Z,Math.sin(TAU*u0)*.035*go*(1-sit)-lean*.24*sit),qaxis(X,mix(-.46+fw*.55+.13*ape-.16*fly,.06,sit)))))),R=(q,o,i,j)=>add(o,qrot(q,sub(r[j],r[i])));
    for(let it=0;it<2;it++)for(const[h,i]of[[B.THL,0],[B.THR,1]]){const H=R(pq,pel,B.PELVIS,h),d=sub(H,feet[i].A),l=len(d),m=(this.L.th[i]+this.L.sh[i])*.995;if(l>m)pel=sub(pel,mul(d,(l-m)/l))}
    this.set(B.BOARD,q0,P);this.set(B.PELVIS,pq,pel);
    for(const[h,n,a,i]of[[B.THL,B.SHL,B.FTL,0],[B.THR,B.SHR,B.FTR,1]]){const{q,A}=feet[i],H=R(pq,pel,B.PELVIS,h),pole=own((i?-1:1)*mix(.10,.42,sit),.05+.75*sit,1),K=this.bend(H,A,this.L.th[i],this.L.sh[i],pole),q1=qmul(qarc(qrot(pq,nrm(sub(r[n],r[h]))),nrm(sub(K,H))),pq),q2=qmul(qarc(qrot(q,nrm(sub(r[a],r[n]))),nrm(sub(A,K))),q);this.set(h,q1,H);this.set(n,q2,K);this.set(a,q,A)}
    // the throw: back, over the shoulder, through and down
    const th=t.throw||0,back=th>0?sst(0,.38,th)*(1-sst(.40,.56,th)):0,thru=th>0?sst(.42,.60,th)*(1-sst(.72,1,th)):0,tw=c0*mix(.13,.24,run)*go*(1-sit);
    const sqn=qnrm(qmul(pq,qmul(qaxis(Y,tw*.7-back*.35+thru*.30+(up1?0:cp1*(-.45*wu+.30*sk))),qaxis(X,mix(-.01+fw*.25+thru*.14-back*.10+.17*ape+cp1*(.05-.12*wu+(up1?.42:.20)*sk),.08,sit))))),sp=R(pq,pel,B.PELVIS,B.SPINE);this.set(B.SPINE,sqn,sp);
    const cq=qnrm(qmul(sqn,qmul(qaxis(Y,tw*.8-back*.40+thru*.35),qaxis(X,mix(-.03+fw*.20+Math.sin(T*1.7)*.008+.20*ape,0,sit))))),cp=R(sqn,sp,B.SPINE,B.CHEST);this.set(B.CHEST,cq,cp);
    const hp=R(cq,cp,B.CHEST,B.HEAD),want=nrm(add(qrot(qaxis(up,clamp(look+(1-go)*(1-sit)*.22*Math.sin(T*.43)*Math.sin(T*.17),-1.2,1.2)),f),mul(up,-.03))),hq=qmul(qslerp([0,0,0,1],qarc(qrot(cq,nrm([0,-.10,1])),want),.95),cq),fix=qarc(qrot(hq,Y),nrm(add(mul(qrot(hq,Y),.35),mul(up,.65))));this.set(B.HEAD,qnrm(qmul(fix,hq)),hp);
    for(const[u,fa,ha,i]of[[B.UAL,B.FAL,B.HAL,0],[B.UAR,B.FAR,B.HAR,1]]){const sg=i?-1:1,S=R(cq,cp,B.CHEST,u),l1=this.L.ua[i],l2=this.L.fa[i],full=l1+l2,sw=-Math.cos(TAU*(u0+i*.5))*go,fw1=(sw+1)/2;
      // walking they hang and swing; running they are bent, from the hip up to the chest
      const wk=own(sg*(.075+.10*ape),-full*(.955-.045*ape)+.030*Math.max(0,sw),.035+.10*ape+sw*(.21+.10*ape)),rn=own(sg*mix(.075,-.015,fw1),mix(-.345,-.185,fw1),mix(-.075,.335,fw1));let H=add(S,add(mul(wk,1-run),mul(rn,run)));H=add(mul(H,1-air),mul(add(S,own(sg*(i?.36:.31),i?-.17:-.26,i?-.12:.24)),air));
      if(sit>.001){const e=t.sit?.steer||0;H=add(mul(H,1-sit),mul(add(P,own(sg*.335-e*.02,1.075,.115+sg*-e*.10)),sit))}
      if(i===1&&th>0){const a=own(-.23,.17,-.27),b=own(-.16,.40,.10),c=own(-.02,.06,.50),e=own(.10,-.36,.27),K=[[0,null],[.36,a],[.47,b],[.58,c],[.76,e],[1,null]];const at=K.map(([q,w])=>[q,w?add(S,w):H]);for(let j=0;j<5;j++)if(th>=at[j][0]&&th<=at[j+1][0]){const m=sst(at[j][0],at[j+1][0],th);H=add(mul(at[j][1],1-m),mul(at[j+1][1],m));break}}
      if(i===1&&wave>.01)H=add(mul(H,1-wave),mul(add(S,own(-.24+.13*Math.sin(T*9),.44,.10)),wave));
      if(eat>.01)H=add(mul(H,1-eat),mul(add(S,own(-sg*(.13+.08*ape),.12-.20*ape+.045*Math.sin(T*7+i*.6),.25+.16*ape)),eat));if(hug>.01)H=add(mul(H,1-hug),mul(add(S,own(sg*(-.02+.10*Math.sin(T*3)),-.10,.44)),hug));
      if(fly>.01&&t.hold)H=add(mul(H,1-fly),mul(t.hold(i,S),fly));
      if(cp1>.01){const g=(r0,w0,s0)=>{const a=1-wu-sk;return[0,1,2].map(j=>r0[j]*a+w0[j]*wu+s0[j]*sk)},K=up1?(i?[[-.10,-.40,.30],[-.07,.33,.02],[-.05,-.40,.50]]:[[.06,-.48,.36],[.07,.27,.06],[.05,-.47,.42]]):(i?[[-.14,-.36,.30],[-.30,.05,-.02],[-.02,-.26,.56]]:[[.08,-.46,.36],[-.12,-.06,.24],[.08,-.33,.47]]),h=g(...K),mid=mul(add(R(cq,cp,B.CHEST,B.UAL),R(cq,cp,B.CHEST,B.UAR)),.5);H=add(mul(H,1-cp1),mul(add(mid,own(...h)),cp1));if(i===1){const w=wu*sk*0+(ph>.44&&ph<.54?1-Math.abs(ph-.49)/.05:0),ax=g(up1?[.0,.75,.55]:[.20,.80,.45],up1?[0,.35,-.95]:[-.35,.75,-.60],up1?[0,-.30,.95]:[.35,-.05,.95]);ax[1]+=w*(up1?1.6:.5);const bl=up1?g([0,-.3,1],[0,1,.2],[0,-1,-.2]):g([.4,-.2,.6],[.6,.1,.5],[.9,-.1,-.3]);this.axe={p:H,a:own(...ax),b:own(...bl)}}}
      const pole=own(sg*mix(mix(mix(.22,.30,run),.75,sit),1.4,fly)+(i===1?-back*.8-wave*.8:0),mix(-.30,-.55,sit)+(i===1?back*.35:0),-1+.25*sit),E=this.bend(S,H,l1,l2,pole),D=mul(nrm(sub(H,E)),l2),W=add(E,D),q1=qmul(qarc(qrot(cq,nrm(sub(r[fa],r[u]))),nrm(sub(E,S))),cq),q2=qmul(qarc(qrot(q1,nrm(sub(r[ha],r[fa]))),nrm(D)),q1);
      // palms towards the thighs, not towards the sky
      const turn=qaxis(nrm(D),(i?-1:1)*mix(.55,.15,run)*(1-sit)*(1-(i===1?wave:0)));this.set(u,q1,S);this.set(fa,qnrm(qmul(qslerp([0,0,0,1],turn,.5),q2)),E);this.set(ha,qnrm(qmul(turn,q2)),W)}
    return this.J}
  // knocked over: the whole of him turns about his middle, limbs loose
  tumble(p,q,dt){const T=this.T=(this.T||0)+dt,c=add(p,[0,.35,0]);this.put({p:sub(c,qrot(q,[0,.9,0])),yaw:0,tilt:q,speed:0,air:1,lean:Math.sin(T*7)*.4},dt)}
}
