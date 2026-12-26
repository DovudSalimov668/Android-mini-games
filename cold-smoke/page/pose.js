// How he holds himself: legs that reach for the board whatever the body does, a back that turns, arms that swing and lag behind.
import {add,sub,mul,dot,cross,nrm,len,mix,clamp,sat,ease,qrot,qmul,qinv,qarc,qaxis,qnrm,qslerp,qfrom} from './gl.js';
import {B} from './rider.js';
export class Pose{
  constructor(body){this.b=body;this.measure();this.s={lean:0,edge:0,crouch:0,twist:0,air:0,grab:0,tuck:0,nod:0,armL:[0,0,0],armR:[0,0,0],vL:[0,0,0],vR:[0,0,0],hv:0,h:0,look:0,brake:0};this.J=[]}
  measure(){const body=this.b;this.src=body.rest;const r=this.r=body.rest.map(j=>j[0]),e=body.rest.map(j=>j[1]);this.e=e;this.L={th:[len(sub(r[B.SHL],r[B.THL])),len(sub(r[B.SHR],r[B.THR]))],sh:[len(sub(r[B.FTL],r[B.SHL])),len(sub(r[B.FTR],r[B.SHR]))],ua:[len(sub(r[B.FAL],r[B.UAL])),len(sub(r[B.FAR],r[B.UAR]))],fa:[len(sub(r[B.HAL],r[B.FAL])),len(sub(r[B.HAR],r[B.FAR]))]};}
  set(i,q,p){const r=this.r[i],a=qrot(q,r),M=this.b.M,o=i*16,x=qrot(q,[1,0,0]),y=qrot(q,[0,1,0]),z=qrot(q,[0,0,1]);M.set([...x,0,...y,0,...z,0,p[0]-a[0],p[1]-a[1],p[2]-a[2],1],o);this.J[i]=p}
  // like easing, but with weight: it swings a little past its mark
  soft(n,to,w,z,dt){const s=this.s,V=this.V||(this.V={});let x=s[n]||0,v=V[n]||0;const c=Math.max(1,Math.ceil(dt/.012)),h=dt/c;for(let i=0;i<c;i++){v+=((to-x)*w*w-2*z*w*v)*h;x+=v*h}V[n]=v;s[n]=x}
  // a joint in the middle of a limb: from a to c with two lengths, bending towards pole
  bend(a,c,l1,l2,pole){let d=sub(c,a),L=len(d);const m=(l1+l2)*.998;if(L>m){d=mul(d,m/L);L=m}const u=nrm(d),x=(l1*l1-l2*l2+L*L)/(2*L),h=Math.sqrt(Math.max(0,l1*l1-x*x)),w=nrm(sub(pole,mul(u,dot(pole,u))));return add(a,add(mul(u,x),mul(w,h)))}
  // t: {p: middle of the board on the snow, q: turn of the board, up: where his weight pulls, lean -1..1, crouch 0..1, twist, air 0..1, grab 0..1, tuck 0..1, brake 0..1, look: angle to where he goes, acc: what throws his arms about}
  // and what he is doing, for those who move in their own way
  state(t){const s=this.s,b=this.b;b.st={foot:this.F?1:0,ph:this.ph||0,go:sat((this.m?.v||0)/1.2),run:sat(((this.m?.v||0)-1.9)/1.4),sit:s.sit||0,fly:s.fly||0,air:s.air||0,lean:s.lean||0,crouch:(s.crouch||0)+(this.c||0)*2,look:s.look||0}}
  put(t,dt){if(this.src!==this.b.rest)this.measure();const J=this.put1(t,dt);this.state(t);return J}
  put1(t,dt){const S=this.b.big||1;if(S===1)return this.go(t,dt);const k=1/S,o={...t,p:mul(t.p,k)};if(t.h)o.h=(x,z)=>t.h(x*S,z*S)*k;if(t.speed)o.speed=t.speed*k;if(t.hold)o.hold=(i,P,by)=>mul(t.hold(i,mul(P,S),by),k);
    // on a seat the hips stay on the seat, however long the legs are
    if(t.sit){const u=qrot(t.sit.q,[0,.955,-.40]);o.sit={...t.sit,k,p:sub(mul(add(t.sit.p,u),k),u)}}this.go(o,dt);this.J=this.J.map(p=>mul(p,S));for(const q of this.steps||[])if(!q.big){q.big=1;q.p=mul(q.p,S)}if(this.axe&&!this.axe.big){this.axe={...this.axe,p:mul(this.axe.p,S),big:1}}return this.J}
  go(t,dt){const s=this.s,r=this.r,k=(n,rate)=>s[n]=ease(s[n],t[n]||0,rate,dt);this.soft('lean',t.lean||0,13,.78,dt);this.soft('crouch',t.crouch||0,15,.52,dt);k('twist',7);k('air',9);k('grab',10);k('tuck',6);k('look',8);k('brake',8);s.fly=ease(s.fly||0,t.fly||0,7,dt);const T=(this.T=(this.T||0)+dt);
    const bq=t.q,bp=t.p,fw=qrot(bq,[0,0,1]),bu=qrot(bq,[0,1,0]);
    // his own upright: between the board's and the pull of his weight
    let up=nrm(add(mul(bu,mix(.42,.8,s.air)),mul(t.up,mix(.58,.2,s.air))));const f=nrm(sub(fw,mul(up,dot(fw,up)))),bodyQ=qfrom(cross(up,f),up,f);
    const breathe=Math.sin(T*2.1)*.004,low=clamp(s.crouch*.20+s.tuck*.11+s.grab*.17+s.air*.05+s.brake*.05,-.05,.34),side=s.lean*.10;   // over his toes, or sitting back over his heels
    let pel=add(bp,qrot(bodyQ,[r[B.PELVIS][0]+side*.9+low*.22-.02*s.air,r[B.PELVIS][1]-low+breathe,r[B.PELVIS][2]+s.tuck*.03-s.brake*.05]));
    const pq=qnrm(qmul(bodyQ,qmul(qaxis([0,1,0],s.twist*.30+s.lean*.10),qmul(qaxis([0,0,1],-s.crouch*.10+s.lean*.16-low*.55),qaxis([1,0,0],s.tuck*.10))))),R=(q,o,i,j)=>add(o,qrot(q,sub(r[j],r[i])));
    // legs: never longer than they are
    for(let it=0;it<2;it++)for(const[h,a,i]of[[B.THL,B.FTL,0],[B.THR,B.FTR,1]]){const H=R(pq,pel,B.PELVIS,h),A=add(bp,qrot(bq,r[a])),d=sub(H,A),l=len(d),m=(this.L.th[i]+this.L.sh[i])*.985;if(l>m)pel=sub(pel,mul(d,(l-m)/l))}
    this.set(B.BOARD,bq,add(bp,qrot(bq,r[B.BOARD])));this.set(B.PELVIS,pq,pel);
    for(const[h,n,a,i]of[[B.THL,B.SHL,B.FTL,0],[B.THR,B.SHR,B.FTR,1]]){const H=R(pq,pel,B.PELVIS,h),A=add(bp,qrot(bq,r[a])),rk=sub(r[n],mul(add(r[h],r[a]),.5)),pole=qrot(qslerp(bq,pq,.35),rk),K=this.bend(H,A,this.L.th[i],this.L.sh[i],pole),q1=qmul(qarc(qrot(pq,nrm(sub(r[n],r[h]))),nrm(sub(K,H))),pq),q2=qmul(qarc(qrot(bq,nrm(sub(r[a],r[n]))),nrm(sub(A,K))),bq);this.set(h,q1,H);this.set(n,q2,K);this.set(a,bq,A)}
    // back
    const sq=qnrm(qmul(pq,qmul(qaxis([0,1,0],s.twist*.28),qaxis([0,0,1],s.crouch*.09+s.tuck*.26+s.grab*.26-s.lean*.12)))),sp=R(pq,pel,B.PELVIS,B.SPINE);this.set(B.SPINE,sq,sp);
    const cq=qnrm(qmul(sq,qmul(qaxis([0,1,0],s.twist*.34+s.tuck*.12),qaxis([0,0,1],s.tuck*.20+s.grab*.24+s.crouch*.05-s.lean*.08)))),cp=R(sq,sp,B.SPINE,B.CHEST);this.set(B.CHEST,cq,cp);
    // the head looks where he is going
    const hp=R(cq,cp,B.CHEST,B.HEAD),rest=nrm([-.40,-.06,.91]),want=nrm(add(qrot(qaxis(up,s.look),f),mul(up,-.10+s.nod))),now=qrot(cq,rest);const hq=qmul(qslerp([0,0,0,1],qarc(now,want),.82),cq);const hu=qrot(hq,[0,1,0]),fix=qarc(hu,nrm(add(mul(hu,.55),mul(up,.45))));this.set(B.HEAD,qnrm(qmul(fix,hq)),hp);
    // arms: springs, thrown about by whatever happens to him
    const acc=t.acc||[0,0,0];for(const[u,fa,ha,i,A,Vv]of[[B.UAL,B.FAL,B.HAL,0,'armL','vL'],[B.UAR,B.FAR,B.HAR,1,'armR','vR']]){const S=R(cq,cp,B.CHEST,u),l1=this.L.ua[i],l2=this.L.fa[i],sg=i?-1:1;
      // where the hand would like to be, seen from the shoulder, in his own frame
      let h=qrot(cq,sub(r[ha],r[u]));const own=(x,y,z)=>add(add(mul(cross(up,f),x),mul(up,y)),mul(f,z));
      h=add(mul(h,.84),own(-.05+s.lean*(i?.05:.10)-.03*s.air,-.075+.05*Math.sin(T*1.7+i*2)*.4+s.air*(i?.19:.16)*(1-s.grab)-s.tuck*.10+Math.abs(s.lean)*(i?.08:.02)-s.crouch*.03,sg*(.05*s.air-.12*s.tuck-.03*s.brake)));
      const o=s[A],v=s[Vv];for(let q=0;q<3;q++){v[q]+=((-acc[q]*.014)-o[q])*95*dt-v[q]*9*dt;o[q]=clamp(o[q]+v[q]*dt,-.22,.22)}h=add(h,o);
      let H=add(S,h);if(s.grab>.01){const g=i===(t.hand||0)?add(bp,qrot(bq,t.spot||[-.135,.03,.02])):add(S,own(.10,.38,sg*.30));H=add(mul(H,1-s.grab),mul(g,s.grab))}
      if(s.fly>.01&&t.hold)H=add(mul(H,1-s.fly),mul(t.hold(i,S),s.fly));
      const pole=add(add(mul(up,-.62),mul(cross(up,f),.45)),mul(f,sg*.25)),E=this.bend(S,H,l1,l2,pole);let D=sub(H,E);D=mul(nrm(D),l2);const W=add(E,D),q1=qmul(qarc(qrot(cq,nrm(sub(r[fa],r[u]))),nrm(sub(E,S))),cq),q2=qmul(qarc(qrot(q1,nrm(sub(r[ha],r[fa]))),nrm(D)),q1);this.set(u,q1,S);this.set(fa,q2,E);this.set(ha,q2,W)}
    return this.J}
}
