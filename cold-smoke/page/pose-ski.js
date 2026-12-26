// The skier: two feet that go their own ways, hips over them, hands in front with the poles.
import {add,sub,mul,dot,cross,nrm,len,mix,clamp,ease,qrot,qmul,qarc,qaxis,qnrm,qslerp,qfrom} from './gl.js';
import {B} from './rider.js';import {Pose} from './pose.js';
const X=[1,0,0],Y=[0,1,0],Z=[0,0,1];
export class SkiPose extends Pose{
  put(t,dt){const s=this.s,r=this.r,k=(n,rate)=>s[n]=ease(s[n],t[n]||0,rate,dt);this.soft('lean',t.lean||0,13,.78,dt);this.soft('crouch',t.crouch||0,15,.52,dt);k('twist',7);k('air',9);k('grab',10);k('tuck',6);k('look',8);k('brake',8);s.fly=ease(s.fly||0,t.fly||0,7,dt);const T=(this.T=(this.T||0)+dt);
    const bq=t.q,q0=t.q0||bq,bp=t.p,bu=qrot(bq,Y),X0=qrot(q0,X),Z0=qrot(q0,Z),n0=qrot(q0,Y),L=s.lean,al=Math.abs(L);
    // each new turn begins with a pole on that side
    const side=L>.22?0:L<-.22?1:-1;if(side>=0&&side!==this.sideWas){this.sideWas=side;this.pl=[0,0];if(!s.air)this.pl[side]=1}this.pl=(this.pl||[0,0]).map(v=>v*Math.exp(-3.4*dt));
    let up=nrm(add(mul(bu,mix(.34,.8,s.air)),mul(t.up,mix(.66,.2,s.air))));const fw=qrot(bq,Z),f=nrm(sub(fw,mul(up,dot(fw,up)))),bodyQ=qfrom(cross(up,f),up,f),low=clamp(s.crouch*.20+s.tuck*.15+s.grab*.24+s.air*.05+s.brake*.06+al*.03,-.05,.38);
    let pel=add(bp,qrot(bodyQ,[L*.09,r[B.PELVIS][1]-low+Math.sin(T*2.1)*.004,r[B.PELVIS][2]-low*.24+.05*s.air-s.brake*.04]));
    const pq=qnrm(qmul(bodyQ,qmul(qaxis(Y,s.twist*.12-L*.10),qmul(qaxis(Z,L*.10),qaxis(X,low*.55+s.tuck*.12))))),R=(q,o,i,j)=>add(o,qrot(q,sub(r[j],r[i])));
    // the skis: the one inside the turn goes ahead, both lie on their edges, and cross a little when he grabs one
    const F=[B.FTL,B.FTR].map((a,i)=>{const sg=i?-1:1,inside=(i?-L:L),o=r[a][0]+sg*(.018*al+.05*s.air*(1-s.grab)+.03*s.brake),z=inside*.085+.03*Math.sin(T*1.9+i*3)*s.air,p=add(add(bp,mul(X0,o)),add(mul(Z0,z),mul(n0,.030*al+(inside>0?.02*inside:0)))),q=qmul(bq,qmul(qaxis(Y,sg*(s.grab*-.20+s.air*.05*(1-s.grab))),qaxis(X,-(i?1:-1)*.10*s.air*(1-s.grab)-.12*s.grab)));return{a,q,A:add(p,qrot(q,[0,r[a][1],r[a][2]]))}});
    for(let it=0;it<2;it++)for(const[h,i]of[[B.THL,0],[B.THR,1]]){const H=R(pq,pel,B.PELVIS,h),d=sub(H,F[i].A),l=len(d),m=(this.L.th[i]+this.L.sh[i])*.985;if(l>m)pel=sub(pel,mul(d,(l-m)/l))}
    this.set(B.BOARD,bq,add(bp,qrot(bq,r[B.BOARD])));this.set(B.PELVIS,pq,pel);
    for(const[h,n,i]of[[B.THL,B.SHL,0],[B.THR,B.SHR,1]]){const{a,q,A}=F[i],H=R(pq,pel,B.PELVIS,h),rk=sub(r[n],mul(add(r[h],r[a]),.5)),pole=qrot(qslerp(q,pq,.35),rk),K=this.bend(H,A,this.L.th[i],this.L.sh[i],pole),q1=qmul(qarc(qrot(pq,nrm(sub(r[n],r[h]))),nrm(sub(K,H))),pq),q2=qmul(qarc(qrot(q,nrm(sub(r[a],r[n]))),nrm(sub(A,K))),q);this.set(h,q1,H);this.set(n,q2,K);this.set(a,q,A)}
    // his chest stays over the valley while his legs go from side to side
    const sq=qnrm(qmul(pq,qmul(qaxis(Y,-L*.12+s.twist*.2),qmul(qaxis(Z,L*.13),qaxis(X,s.crouch*.08+s.tuck*.30+s.grab*.34-low*.25))))),sp=R(pq,pel,B.PELVIS,B.SPINE);this.set(B.SPINE,sq,sp);
    const cq=qnrm(qmul(sq,qmul(qaxis(Y,-L*.10+s.twist*.25),qmul(qaxis(Z,L*.10),qaxis(X,s.tuck*.26+s.grab*.26))))),cp=R(sq,sp,B.SPINE,B.CHEST);this.set(B.CHEST,cq,cp);
    const hp=R(cq,cp,B.CHEST,B.HEAD),want=nrm(add(qrot(qaxis(up,clamp(s.look,-1.5,1.5)),f),mul(up,-.10))),now=qrot(cq,nrm([0,-.10,1])),hq=qmul(qslerp([0,0,0,1],qarc(now,want),.85),cq),hu=qrot(hq,Y),fix=qarc(hu,nrm(add(mul(hu,.55),mul(up,.45))));this.set(B.HEAD,qnrm(qmul(fix,hq)),hp);
    const acc=t.acc||[0,0,0],lat=cross(up,f);for(const[u,fa,ha,i,A,Vv]of[[B.UAL,B.FAL,B.HAL,0,'armL','vL'],[B.UAR,B.FAR,B.HAR,1,'armR','vR']]){const S=R(cq,cp,B.CHEST,u),l1=this.L.ua[i],l2=this.L.fa[i],sg=i?-1:1,own=(x,y,z)=>add(add(mul(lat,x),mul(up,y)),mul(f,z));let h=qrot(cq,sub(r[ha],r[u]));const pl=this.pl[i];
      h=add(h,own(sg*(.10*s.air-.07*s.tuck),.012*Math.sin(T*1.7+i*2)+s.air*.17*(1-s.grab)+s.tuck*.10-pl*.09+(sg*L<0?.05*al:0),-.06*s.air+.03*s.tuck+pl*.10));
      const o=s[A],v=s[Vv];for(let q=0;q<3;q++){v[q]+=((-acc[q]*.012)-o[q])*95*dt-v[q]*9*dt;o[q]=clamp(o[q]+v[q]*dt,-.18,.18)}h=add(h,o);let H=add(S,h);
      if(s.grab>.01){const g=i===1?add(F[1].A,qrot(F[1].q,[-.075,-.085,-.06])):add(S,own(.40,.26,.02));H=add(mul(H,1-s.grab),mul(g,s.grab))}
      if(s.fly>.01&&t.hold)H=add(mul(H,1-s.fly),mul(t.hold(i,S),s.fly));
      const pole=add(add(mul(up,-.60),mul(lat,sg*.62)),mul(f,-.35)),E=this.bend(S,H,l1,l2,pole),D=mul(nrm(sub(H,E)),l2),W=add(E,D),q1=qmul(qarc(qrot(cq,nrm(sub(r[fa],r[u]))),nrm(sub(E,S))),cq),q2=qmul(qarc(qrot(q1,nrm(sub(r[ha],r[fa]))),nrm(D)),q1);this.set(u,q1,S);this.set(fa,q2,E);
      // the wrist lets the pole swing back when he flies or tucks
      this.set(ha,qnrm(qmul(qaxis(lat,.42*s.tuck+.25*s.air-pl*.75),q2)),W)}
    return this.J}
}
