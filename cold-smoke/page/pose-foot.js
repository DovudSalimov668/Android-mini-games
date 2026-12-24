// On his feet: standing, walking, running, jumping, throwing, and sitting on a machine.
import {add,sub,mul,dot,cross,nrm,len,mix,clamp,sat,ease,qrot,qmul,qarc,qaxis,qnrm,qslerp,qfrom} from './gl.js';
import {B} from './rider.js';import {Pose} from './pose.js';
const X=[1,0,0],Y=[0,1,0],Z=[0,0,1],SOLE=.050;
export class FootPose extends Pose{
  // t: {p: ground under him, yaw, speed (forwards), up, air 0..1, throw 0..1, lean, sit: {q, p, steer} or null, look, wave, h: height of the ground}
  put(t,dt){const s=this.s,r=this.r,T=this.T=(this.T||Math.random()*9)+dt,k=(n,v,rate)=>s[n]=ease(s[n]||0,v,rate,dt);const sit=k('sit',t.sit?1:0,9),v=k('v',t.speed||0,9),air=k('air',t.air||0,12),lean=k('lean',t.lean||0,7),look=k('look',t.look||0,7),wave=k('wave',t.wave?1:0,6);const run=sat((Math.abs(v)-2)/2.6),go=sat(Math.abs(v)/.7);
    const q0=t.sit?t.sit.q:qmul(t.tilt||[0,0,0,1],qaxis(Y,t.yaw)),P=t.sit?t.sit.p:t.p,f=qrot(q0,Z),lat=qrot(q0,X),up=qrot(q0,Y),own=(x,y,z)=>add(add(mul(lat,x),mul(up,y)),mul(f,z)),stride=mix(.62,1.25,run)*(.35+.65*go);
    this.ph=(this.ph||0)+dt*Math.PI*2*(v/(stride*2))*(1+.25*run);const ph=this.ph;
    // feet: down and back while they carry him, up and forward while they do not
    const st=mix(.60,.42,run),feet=[0,1].map(i=>{const sg=i?-1:1;let u=((ph/(Math.PI*2)+i*.5)%1+1)%1,z,y,pt;if(u<st){const e=u/st;z=mix(.5,-.5,e);y=0;pt=e>.72?(e-.72)/.28*.55:e<.12?-(1-e/.12)*.28:0}else{const e=(u-st)/(1-st),m=e*e*(3-2*e);z=mix(-.5,.5,m);y=Math.sin(Math.PI*e)*mix(.10,.27,run)+run*.05*Math.sin(Math.PI*e*2);pt=mix(.75+.5*run,-.28,m)}z*=stride*go;y*=go;pt*=go;const idle=(1-go);
      let g=own(sg*mix(.105,.075,run)+sg*.02*idle,0,z+(i?-.05:.05)*idle);let F=add(P,g);if(!t.sit){const h=t.h?t.h(F[0],F[2]):P[1];F[1]=mix(clamp(h,P[1]-.35,P[1]+.35),P[1],air)+y}
      const af=own(sg*.11,.10+(i?.10:.0),i?-.12:.16);F=add(mul(F,1-air),mul(add(P,af),air));let q=qmul(q0,qaxis(X,mix(pt,.45,air)));q=qmul(q,qaxis(Y,sg*.10));
      if(sit>.001){const a=add(P,own(sg*.30,.36,.16-i*0)),qs=qmul(q0,qaxis(Y,sg*.05));F=add(mul(F,1-sit),mul(a,sit));q=qslerp(q,qs,sit)}return{F,q,A:add(F,qrot(q,[0,r[B.FTL][1]-SOLE,0]))}});
    const bob=go*(Math.abs(Math.sin(ph))*mix(.030,.065,run)-mix(.02,.05,run)),stand=.945-.035*go-.06*run-(t.crouch||0)*.22-air*.04;let pel=add(P,own(Math.sin(ph)*-.018*go,stand+bob+Math.sin(T*1.8)*.003,-.03+.05*run));if(sit>.001)pel=add(mul(pel,1-sit),mul(add(P,own(lean*.10,.955,-.40)),sit));
    const pitch=mix(.05+.16*run+.02*go,.12,sit),pq=qnrm(qmul(q0,qmul(qaxis(Y,Math.sin(ph)*-.10*go*(1-sit)),qmul(qaxis(Z,Math.cos(ph)*.03*go-lean*.18*(1-sit)-lean*.24*sit),qaxis(X,pitch*.5-.10*(1-sit)))))),R=(q,o,i,j)=>add(o,qrot(q,sub(r[j],r[i])));
    for(let it=0;it<2;it++)for(const[h,i]of[[B.THL,0],[B.THR,1]]){const H=R(pq,pel,B.PELVIS,h),d=sub(H,feet[i].A),l=len(d),m=(this.L.th[i]+this.L.sh[i])*.992;if(l>m)pel=sub(pel,mul(d,(l-m)/l))}
    this.set(B.BOARD,q0,P);this.set(B.PELVIS,pq,pel);
    for(const[h,n,a,i]of[[B.THL,B.SHL,B.FTL,0],[B.THR,B.SHR,B.FTR,1]]){const{q,A}=feet[i],H=R(pq,pel,B.PELVIS,h),pole=add(own((i?-1:1)*mix(.10,.42,sit),.05+.75*sit,1),[0,0,0]),K=this.bend(H,A,this.L.th[i],this.L.sh[i],pole),q1=qmul(qarc(qrot(pq,nrm(sub(r[n],r[h]))),nrm(sub(K,H))),pq),q2=qmul(qarc(qrot(q,nrm(sub(r[a],r[n]))),nrm(sub(A,K))),q);this.set(h,q1,H);this.set(n,q2,K);this.set(a,q,A)}
    const th=t.throw||0,wind=th>0?Math.sin(Math.min(1,th*1.6)*Math.PI):0,sq=qnrm(qmul(pq,qmul(qaxis(Y,Math.sin(ph)*.10*go*(1-sit)-wind*.35),qaxis(X,-.24+pitch+.10*run+sit*.20+wind*.10)))),sp=R(pq,pel,B.PELVIS,B.SPINE);this.set(B.SPINE,sq,sp);
    const cq=qnrm(qmul(sq,qmul(qaxis(Y,Math.sin(ph)*.12*go*(1-sit)-wind*.30),qaxis(X,-.12+.10*run+sit*.12)))),cp=R(sq,sp,B.SPINE,B.CHEST);this.set(B.CHEST,cq,cp);
    const hp=R(cq,cp,B.CHEST,B.HEAD),want=nrm(add(qrot(qaxis(up,clamp(look,-1.2,1.2)),f),mul(up,-.03))),hq=qmul(qslerp([0,0,0,1],qarc(qrot(cq,nrm([0,-.10,1])),want),.92),cq),fix=qarc(qrot(hq,Y),nrm(add(mul(qrot(hq,Y),.4),mul(up,.6))));this.set(B.HEAD,qnrm(qmul(fix,hq)),hp);
    for(const[u,fa,ha,i]of[[B.UAL,B.FAL,B.HAL,0],[B.UAR,B.FAR,B.HAR,1]]){const sg=i?-1:1,S=R(cq,cp,B.CHEST,u),l1=this.L.ua[i],l2=this.L.fa[i],sw=-Math.sin(ph+i*Math.PI)*go;
      let H=add(S,own(sg*mix(.09,.03,run)+sg*.02,mix(-.50,-.27,run)+Math.abs(sw)*.06,.06+.10*run+sw*mix(.20,.27,run)));H=add(mul(H,1-air),mul(add(S,own(sg*.40,-.02,.10)),air));
      if(sit>.001){const st=t.sit?.steer||0;H=add(mul(H,1-sit),mul(add(P,own(sg*.335-st*.02,1.075,.115+sg*-st*.10)),sit))}
      if(i===1&&th>0){const e=Math.min(1,th*1.6),a=mix(-2.4,.9,e*e);H=add(mul(H,.05),mul(add(S,own(-.12,.20+.28*Math.cos(a),.42*Math.sin(a)+.05)),.95))}
      if(i===1&&wave>.01)H=add(mul(H,1-wave),mul(add(S,own(-.22+.13*Math.sin(T*9),.44,.10)),wave));
      const pole=add(own(sg*mix(.35,.75,sit),-.55,-.75),[0,0,0]),E=this.bend(S,H,l1,l2,pole),D=mul(nrm(sub(H,E)),l2),W=add(E,D),q1=qmul(qarc(qrot(cq,nrm(sub(r[fa],r[u]))),nrm(sub(E,S))),cq),q2=qmul(qarc(qrot(q1,nrm(sub(r[ha],r[fa]))),nrm(D)),q1);this.set(u,q1,S);this.set(fa,q2,E);this.set(ha,q2,W)}
    return this.J}
  // knocked over: the whole of him turns about his middle, limbs loose
  tumble(p,q,dt){const T=this.T=(this.T||0)+dt,c=add(p,[0,.35,0]);this.put({p:sub(c,qrot(q,[0,.9,0])),yaw:0,tilt:q,speed:0,air:1,lean:Math.sin(T*7)*.4},dt)}
}
