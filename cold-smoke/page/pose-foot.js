// On his feet. A planted foot is nailed to its place in the world until it lifts; the hips are carried by the feet, the back
// and the head by the hips, and the arms hang from it all on springs. What this has to look like: prompts/movement.md
import {add,sub,mul,dot,cross,nrm,len,mix,mixv,clamp,sat,sst,ease,qrot,qmul,qarc,qaxis,qnrm,qslerp,qfrom} from './gl.js';
import {B} from './rider.js';import {Pose} from './pose.js';
const X=[1,0,0],Y=[0,1,0],Z=[0,0,1],ONE=[0,0,0,1],SOLE=.050,TAU=Math.PI*2,BALL=.115,HEEL=-.085,sin=Math.sin,cos=Math.cos,fr=x=>x-Math.floor(x),wrap=a=>Math.atan2(sin(a),cos(a)),smooth=s=>s*s*(3-2*s);
// from here to there: quickly up to speed, evenly on, gently down
export const MOODS={normal:{},proud:{arm:1.2,lean:-.07,head:.10,bob:1.1,quick:.96},cool:{arm:1.15,lean:-.05,hip:2.8,wide:.025,quick:.90,roll:1.8,head:.03},bouncy:{arm:1.5,bob:2.9,quick:1.04,hop:1.6,head:.06},tired:{arm:.50,lean:.17,bob:.6,quick:.86,head:-.24,low:.03,hop:.6},sneaky:{arm:.55,lean:.20,low:.12,quick:.94,hop:1.5,elbow:.8,head:.12},robot:{arm:1.0,bob:.15,hip:0,roll:0,quick:.92,elbow:1.15,stiff:1}},OF={arm:1,lean:0,hip:1,bob:1,quick:1,roll:1,hop:1,wide:0,low:0,head:0,elbow:0,stiff:0};
const swing=(s,a,b)=>{const v=1/(1-a/2-b/2);return s<=0?0:s<a?v*s*s/(2*a):s<1-b?v*(s-a/2):s<1?1-v*(1-s)*(1-s)/(2*b):1};
// something heavy on a spring: it lags, and swings a little past its mark
const spring=(o,k,to,w,z,dt)=>{let x=o[k]??to,v=o[k+'_']||0;const n=Math.max(1,Math.ceil(dt/.012)),h=dt/n;for(let i=0;i<n;i++){v+=((to-x)*w*w-2*z*w*v)*h;x+=v*h}o[k+'_']=v;return o[k]=x};
export class FootPose extends Pose{
  // t: {p: ground under him, yaw, speed (forwards), air 0..1, throw 0..1, crouch, lean, sit: {q, p, steer} or null, look, wave, h: height of the ground, climb, chop, fly, hold, eat, hug, tilt}
  go(t,dt){const s=this.s,r=this.r,T=this.T=(this.T||Math.random()*9)+dt,k=(n,v,rate)=>s[n]=ease(s[n]||0,v,rate,dt),ape=this.ape||this.b.ape||0,mb=this.mb=this.mood===this.mw?this.mb||OF:(this.mw=this.mood,{...OF,...MOODS[this.mood]}),gs=sst(.10,.8,this.m?.v||0),mo=this.mo={...mb,low:mb.low*gs,lean:mb.lean*mix(.30,1,gs),elbow:mb.elbow*mix(.25,1,gs)},free=!t.sit&&!t.fly&&!t.tilt;
    const sit=k('sit',t.sit?1:0,9),lean=k('lean',t.lean||0,7),look=k('look',t.look||0,6),wave=k('wave',t.wave?1:0,6),sq=k('sq',t.crouch||0,16),eat=k('eat',t.eat||0,6),hug=k('hug',t.hug||0,5),fly=k('fly',t.fly||0,7),air=k('air',t.air||0,13),chop=k('chop',t.chop?1:0,10),cl=k('climb',t.climb?1:0,7);
    const ch=t.chop||this.lastChop,cp=ch?.ph||0,vert=ch?.v;if(t.chop)this.lastChop=t.chop;const wu=cp>0?sst(0,.40,cp)*(1-sst(.44,.54,cp)):0,sk=cp>0?sst(.44,.54,cp)*(1-sst(.70,1,cp)):0;
    const M=this.motion(t,dt,free),v=M.v,run=sst(1.9,2.8,v),go=sst(.15,.9,v),fast=sat((v-3.5)/2.8);
    // ---- which way is up for him
    let q0=t.sit?t.sit.q:qmul(t.tilt||ONE,qaxis(Y,t.yaw));if(cl>.001&&t.h)q0=qslerp(q0,this.wall(t,dt,M),cl);
    const P=t.sit?t.sit.p:t.p,f=qrot(q0,Z),lat=qrot(q0,X),up=qrot(q0,Y),own=(x,y,z)=>add(add(mul(lat,x),mul(up,y)),mul(f,z)),R=(q,o,i,j)=>add(o,qrot(q,sub(r[j],r[i])));
    // a machine does not grow with him: where its handles and boards are, measured in his own size
    const mk=this.mk=t.sit?t.sit.k||1:this.mk||1,mat=(x,y,z)=>own(x*mk,.955*(1-mk)+y*mk,-.40*(1-mk)+z*mk);
    this.feet(t,dt,M,{run,go,fast,own,free,ape,chop});
    const u0=this.phase,duty=this.duty,ph=TAU*u0,mid=2*TAU*(u0-duty/2),over=k('ov',cos(TAU*(u0-duty/2)),34),idle=(1-go)*(1-sit)*(1-air)*(1-cl);
    // ---- standing: weight goes from one leg to the other, and hands find something to do
    const F=this.fidget(t,dt,idle),ws=F.side*idle*(1-chop);
    // ---- how far he leans: into his speed, into a hill, back when he brakes, down when he lands
    const c=spring(this,'c',0,14.5,.62,dt),down=clamp(c+sq*.05,-.05,.34),slope=M.slope*go*(1-cl),L=mix(.02+.04*go*(1-run)+mix(0,mix(.145,.235,fast),run)+M.push*(1-air)+mo.lean*(1-.55*run)+slope*mix(.26,.66,sat(slope*3+.3))+down*1.25+F.bow-air*.02,0,Math.max(sit,cl)),bank=M.bank*(1-sit)*(1-cl);
    const bob=k('bb',mix(mo.bob,1+(mo.bob-1)*.4,run)*go*(1-sat(t.air||0))*mix(cos(mid)*.017,-cos(mid)*mix(.026,.034,fast),run),34);
    let pel=add(P,own(over*mix(.026*mo.hip,.010,run)*go+ws*.056-sin(bank)*.50,.950-.05*ape-.010*go-.030*run-.045*Math.abs(slope)-.10*Math.max(0,-slope)-down-.012*Math.abs(ws)-.05*chop-mo.low*(1-air)*(1-sit)+air*.02+bob+sin(T*1.7)*.003*(1-go)-.10*cl,-.012+.028*run-down*.34-L*.05-.26*cl));pel[1]+=M.dy*(1-sit)*(1-cl);
    if(sit>.001)pel=mixv(pel,add(P,own(lean*.10,.955,-.40+clamp(mk-1,-.3,.4)*.42)),sit);
    // the hip on the side of the forward leg goes along with it, and drops on the side that is not carrying
    const turn=k('tn',-cos(ph)*mix(.085,.13,run)*go*(1-sit),34),list=over*mix(.055*mo.roll,.040,run)*go-ws*.042+(this.tip||0)*idle,pq=qnrm(qmul(q0,qmul(qaxis(Y,turn),qmul(qaxis(Z,list*(1-sit)+bank*.55-lean*.24*sit),qaxis(X,mix(-.46+L*.55+.13*ape-.16*fly+.05*cl,.06,sit))))));
    // ---- legs. a heel comes up before a leg is pulled long, and only then the hips come down
    const G=[0,1].map(i=>{const o=this.F[i],sg=i?-1:1;let q=qmul(qarc(Y,o.n),qaxis(Y,o.a)),p=o.p;return{o,q,p,sg}}),leg=i=>this.L.th[i]+this.L.sh[i],hip=i=>R(pq,pel,B.PELVIS,i?B.THR:B.THL),ank=(g,pt)=>{const z=pt>0?BALL:HEEL,q=qmul(g.q,qaxis(X,pt));return{q,A:add(add(g.p,qrot(g.q,[0,0,z])),qrot(q,[0,r[B.FTL][1]-SOLE,-z]))}};let need=0;
    for(let i=0;i<2;i++){const g=G[i],H=hip(i),m=leg(i)*.985;let pt=g.o.pt,a=ank(g,pt);if(free&&cl<.5&&dot(sub(a.A,H),f)<0&&len(sub(H,a.A))>m){let lo=pt,hi=Math.max(pt,1.05);for(let j=0;j<7;j++){const x=(lo+hi)/2;if(len(sub(H,ank(g,x).A))>m)lo=x;else hi=x}a=ank(g,hi)}
      const d=sub(H,a.A),hd=Math.hypot(d[0],d[2]);if(len(d)>m){const w=g.o.down?1:free&&!(t.air>0)?sst(1.45,1.92,g.o.c||0):0;need=Math.max(need,w*clamp(d[1]-Math.sqrt(Math.max(.02,m*m-hd*hd)),0,.24));}g.A=a.A;g.Q=a.q}
    this.drop=need>(this.drop||0)?ease(this.drop||0,need,45,dt):ease(this.drop||0,need,13,dt);if(free&&cl<.5){pel=add(pel,[0,-this.drop,0]);for(let i=0;i<2;i++)if(!G[i].o.down){const H=hip(i),d=sub(H,G[i].A),l=len(d),m=leg(i)*.985;if(l>m)G[i].A=sub(H,mul(d,m/l))}}
    // whoever stands still stands on nearly straight legs: the hips go up as far as the leg that carries allows
    const st=k('st',free&&!chop&&!(t.air>0)&&!t.eat&&!t.hug?idle*(1-.85*ape):0,8);if(st>.001){let up=9;for(let i=0;i<2;i++){const H=hip(i),A=G[i].A,m=leg(i)*(i===(F.side>0?0:1)?.9965:.9985),h=Math.hypot(H[0]-A[0],H[2]-A[2]);up=Math.min(up,A[1]+Math.sqrt(Math.max(.01,m*m-h*h))-H[1])}this.tip=ease(this.tip||0,clamp((G[0].A[1]-G[1].A[1])*1.9,-.13,.13),6,dt);const rise=this.rise=ease(this.rise??up,clamp(up,-.06,.12),14,dt);pel=add(pel,[0,(rise-down)*st,0])}else this.rise=undefined;
    if(cl>.001)for(let i=0;i<2;i++){const h=this.holds?.[i];if(!h)continue;const n=mul(f,-1),u=nrm(add(mul(up,.80),mul(n,.60))),z=nrm(sub(f,mul(u,dot(f,u)))),q=qfrom(cross(u,z),u,z),A=add(sub(h.p,qrot(q,[0,0,BALL])),qrot(q,[0,r[B.FTL][1]-SOLE,0]));G[i].A=mixv(G[i].A,A,cl);G[i].Q=qslerp(G[i].Q,q,cl)}
    for(let i=0;i<2;i++){const g=G[i],put=(p,q,w)=>{g.A=mixv(g.A,add(p,qrot(q,[0,r[B.FTL][1]-SOLE,0])),w);g.Q=qslerp(g.Q,q,w)};if(fly>.001)put(add(P,own(g.sg*.105,.10+.03*sin(T*1.3+i*2),.36+.05*sin(T*.9+i))),qmul(q0,qaxis(X,-.32)),fly);if(sit>.001)put(add(P,mk<1?mat(g.sg*.27,.36,.16):own(g.sg*.27,.36,.16)),qmul(q0,qaxis(Y,g.sg*.06)),sit)}
    for(let it=0;it<2;it++)for(let i=0;i<2;i++){const d=sub(hip(i),G[i].A),l=len(d),m=leg(i)*1.02;if(l>m)pel=sub(pel,mul(d,(l-m)/l))}
    this.set(B.BOARD,q0,P);this.set(B.PELVIS,pq,pel);
    for(const[h,n,a,i]of[[B.THL,B.SHL,B.FTL,0],[B.THR,B.SHR,B.FTR,1]]){const{Q:q,A,sg}=G[i],H=hip(i),d=sub(A,H),l=len(d),m=leg(i),e=l/m,soft=mix(e>.93?.93+.07*(1-Math.exp(-(e-.93)/.07)):e,Math.min(e,.9985),st);
      // the knee looks where the foot points, a little outwards
      const kn=add(own(sg*mix(mix(.12,.42,sit),.55,cl),.05+.75*sit,.7),mul(qrot(q,Z),.35*(1-sit)*(1-cl))),K=this.bend(H,add(H,mul(d,soft/e)),this.L.th[i],this.L.sh[i],kn),q1=qmul(qarc(qrot(pq,nrm(sub(r[n],r[h]))),nrm(sub(K,H))),pq),q2=qmul(qarc(qrot(q,nrm(sub(r[a],r[n]))),nrm(sub(A,K))),q);this.set(h,q1,H);this.set(n,q2,K);this.set(a,q,A)}
    // ---- back. the chest turns against the hips
    const th=t.throw||0,back=th>0?sst(0,.38,th)*(1-sst(.40,.56,th)):0,thru=th>0?sst(.42,.60,th)*(1-sst(.72,1,th)):0,tw=-turn*mix(1.7,1.9,run);
    const sqn=qnrm(qmul(pq,qmul(qaxis(Y,tw*.55-back*.35+thru*.30+(vert?0:chop*(-.45*wu+.30*sk))),qmul(qaxis(Z,-list*.75-bank*.16),qaxis(X,mix(-.01+L*.25+thru*.14-back*.10+.17*ape+chop*(.05-.12*wu+(vert?.42:.20)*sk),.08,sit)))))),sp=R(pq,pel,B.PELVIS,B.SPINE);this.set(B.SPINE,sqn,sp);
    const cq=qnrm(qmul(sqn,qmul(qaxis(Y,tw*.75-back*.40+thru*.35),qmul(qaxis(Z,-list*.45-bank*.10+ws*.012),qaxis(X,mix(-.03+L*.20+sin(T*1.7)*.010*(1+go)+.20*ape-F.arch,0,sit)))))),cp0=R(sqn,sp,B.SPINE,B.CHEST);this.set(B.CHEST,cq,cp0);
    // the head goes first into a turn, and stays level whatever the rest does
    const hd=k('hd',clamp(look+clamp(M.w*.17,-.5,.5)*(1-sit)*sat(go+.5)+F.look*idle,-1.25,1.25),9),hp=R(cq,cp0,B.CHEST,B.HEAD),want=nrm(add(qrot(qaxis(up,hd),f),mul(up,-.03-slope*.10+F.nod*idle+.35*cl+mo.head*(1-sit)))),hq=qmul(qslerp(ONE,qarc(qrot(cq,nrm([0,-.10,1])),want),.95),cq),level=cl>.5?up:nrm(add(Y,mul(up,.15))),fix=qarc(qrot(hq,Y),nrm(add(mul(qrot(hq,Y),.30),mul(t.tilt||t.sit?up:level,.70))));this.set(B.HEAD,qnrm(qmul(fix,hq)),hp);
    // ---- arms
    const qa=qmul(q0,qmul(qaxis(Y,(turn+tw*1.3)*.55),qaxis(X,L*.42))),A3=(x,y,z)=>qrot(qa,[x,y,z]),lead=this.lead||0,rise=sst(-3.5,1.5,M.vy);
    for(const[u,fa,ha,i]of[[B.UAL,B.FAL,B.HAL,0],[B.UAR,B.FAR,B.HAR,1]]){const sg=i?-1:1,S=R(cq,cp0,B.CHEST,u),l1=this.L.ua[i],l2=this.L.fa[i],o=(this.arm||(this.arm=[{},{}]))[i],sw=-cos(TAU*(u0+i*.5+.02)),fwd=(sw+1)/2;
      // shoulder, elbow, how far from the body
      let sh=mix(.05+.012*sin(T*1.7+i),mix(-.02+(.10+.155*Math.min(v,2))*sw*mo.arm,-.26+(.44+.062*v)*sw*(1+(mo.arm-1)*.5),run),go),el=mix(.30+.02*sin(T*1.1+i*2),mix(.20+.04*v+.17*fwd,1.42+.06*fast+.20*sw,run),go)+mo.elbow*(1-run*go*.7),ab=mix(.15,mix(.15,.21,run),go);
      const far=this.up1>1?sat(this.up1-1):0,j=i===lead?-1:1;sh=mix(sh,mix(.30,mix(.70,.12+.62*j,sat(v/2.5)),rise)+far*1.1*sin(T*8.5+i*Math.PI),air);el=mix(el,mix(.65,1.05,rise),air);ab=mix(ab,mix(1.0,mix(.88,.50,sat(v/2.5)),rise)+far*.3,air);
      ab+=down*2.3+.40*Math.max(0,-slope)+.35*Math.max(0,sg*bank)+.12*ape+.05*Math.abs(ws);sh-=down*1.1-M.push*.25;const a=spring(o,'s',sh,23,.60,dt),e=Math.max(.06,spring(o,'e',el,21,.66,dt)),b=spring(o,'b',ab,17,.62,dt),inn=run*go*.40*fwd*(1-air);
      const E0=add(S,mul(A3(sg*sin(b),-cos(b)*cos(a),cos(b)*sin(a)),l1)),fd=nrm(A3(sg*(sin(b)*(1-.6*sat(e))-inn),-cos(a+e)*cos(b*.6),sin(a+e)));let H=add(E0,mul(fd,l2)),pole=add(sub(E0,mixv(S,H,.5)),own(sg*.02,0,-.03)),bent=0;const over1=(p,w,o)=>{H=mixv(H,p,w);if(o)pole=mixv(pole,own(...o),w);bent=Math.max(bent,w)};
      if(F.w>.001){const h=F.hand(i,S,own);if(h)over1(h,F.w,[sg*.7,-.6,-.35])}
      if(cl>.001&&this.holds?.[2+i])over1(add(this.holds[2+i].p,mul(f,-.05)),cl,[sg*1.2,-.8,-.2]);
      if(sit>.001){const e=t.sit?.steer||0;over1(add(P,mat(sg*.335-e*.02,1.075,.115+sg*-e*.10)),sit,[sg*.75,-.55,-.75])}
      if(i===1&&th>0){const a=own(-.23,.17,-.27),b=own(-.16,.40,.10),c=own(-.02,.06,.50),e=own(.10,-.36,.27),K=[[0,null],[.36,a],[.47,b],[.58,c],[.76,e],[1,null]].map(([q,w])=>[q,w?add(S,w):H]);for(let j=0;j<5;j++)if(th>=K[j][0]&&th<=K[j+1][0]){H=mixv(K[j][1],K[j+1][1],sst(K[j][0],K[j+1][0],th));break}pole=mixv(pole,own(-.30-back*.8,-.30+back*.35,-1),sst(0,.2,th)*(1-sst(.8,1,th)))}
      if(i===1&&wave>.01)over1(add(S,own(-.24+.13*sin(T*9),.44,.10)),wave,[-1.05,-.30,-1]);
      if(eat>.01)over1(add(S,own(-sg*(.13+.08*ape),.12-.20*ape+.045*sin(T*7+i*.6),.25+.16*ape)),eat,[sg*.3,-.4,-1]);if(hug>.01)over1(add(S,own(sg*(-.02+.10*sin(T*3)),-.10,.44)),hug,[sg*.6,-.4,-1]);
      if(fly>.01&&t.hold)over1(t.hold(i,S),fly,[sg*1.4,-.30,-1]);
      if(chop>.01){const g=(r0,w0,s0)=>{const a=1-wu-sk;return[0,1,2].map(j=>r0[j]*a+w0[j]*wu+s0[j]*sk)},K=vert?(i?[[-.10,-.40,.30],[-.07,.33,.02],[-.05,-.40,.50]]:[[.06,-.48,.36],[.07,.27,.06],[.05,-.47,.42]]):(i?[[-.14,-.36,.30],[-.30,.05,-.02],[-.02,-.26,.56]]:[[.08,-.46,.36],[-.12,-.06,.24],[.08,-.33,.47]]),mid=mul(add(R(cq,cp0,B.CHEST,B.UAL),R(cq,cp0,B.CHEST,B.UAR)),.5);over1(add(mid,own(...g(...K))),chop,[sg*.22,-.30,-1]);if(i===1){const w=cp>.44&&cp<.54?1-Math.abs(cp-.49)/.05:0,ax=g(vert?[.0,.75,.55]:[.20,.80,.45],vert?[0,.35,-.95]:[-.35,.75,-.60],vert?[0,-.30,.95]:[.35,-.05,.95]);ax[1]+=w*(vert?1.6:.5);const bl=vert?g([0,-.3,1],[0,1,.2],[0,-1,-.2]):g([.4,-.2,.6],[.6,.1,.5],[.9,-.1,-.3]);this.axe={p:H,a:own(...ax),b:own(...bl)}}}
      else if(i===1&&cl>.4)this.axe={p:add(H,own(0,0,-.07)),a:own(.10,.96,.20),b:own(0,-.2,1)};
      const E=this.bend(S,H,l1,l2,pole),D=mul(nrm(sub(H,E)),l2),W=add(E,D),q1=qmul(qarc(qrot(cq,nrm(sub(r[fa],r[u]))),nrm(sub(E,S))),cq),q2=qmul(qarc(qrot(q1,nrm(sub(r[ha],r[fa]))),nrm(D)),q1);
      // palms towards the thighs, not towards the sky
      const tn=qaxis(nrm(D),(i?-1:1)*mix(.55,.20,run*go)*(1-sit)*(1-(i===1?wave:0)));this.set(u,q1,S);this.set(fa,qnrm(qmul(qslerp(ONE,tn,.5),q2)),E);this.set(ha,qnrm(qmul(tn,q2)),W)}
    return this.J}
  // he comes back to his feet somewhere else: no old steps
  anew(p0,yaw,v,V){const p=mul(p0,1/(this.b.big||1)),m=this.m;this.F=null;this.on=false;this.inAir=false;this.holds=null;this.drop=0;if(m){m.p=[...p];m.y=p[1];m.yaw=yaw;m.v=v;m.V=[...V];m.w=0;m.push=0;m.bank=0}}
  // what he stands on has moved, and his feet with it
  carry(d0){const d=mul(d0,1/(this.b.big||1)),m=this.m;if(m){m.p=add(m.p,d);m.y+=d[1]}for(const o of this.F||[]){o.p=add(o.p,d);o.from.p=add(o.from.p,d);if(o.goal)o.goal.p=add(o.goal.p,[d[0],0,d[2]])}for(const h of this.holds||[]){h.p=add(h.p,d);if(h.from)h.from=add(h.from,d)}}
  // ---- what he is doing, taken from where he was: speed, turning, pushing off or braking, the lie of the land
  motion(t,dt,free){const m=this.m||(this.m={v:0,w:0,push:0,bank:0,slope:0,vy:0,dy:0,V:[0,0,0],yaw:t.yaw,p:[...t.p],y:t.p[1]}),D=sub(t.p,m.p),far=Math.hypot(D[0],D[2])>1.6||Math.abs(D[1])>2.5||!this.F,sp=Math.abs(t.speed||0),dir=[sin(t.yaw),0,cos(t.yaw)];m.D=D;m.p=[...t.p];
    if(far||!(dt>0)){if(this.F&&far)for(const o of this.F){o.p=add(o.p,D);o.from.p=add(o.from.p,D);if(t.h&&free&&!t.air)o.p[1]=t.h(o.p[0],o.p[2])}m.yaw=t.yaw;m.y=t.p[1];m.dy=0;if(far)this.holds=null}
    const V=far||!(dt>0)?m.V:mul([D[0],0,D[2]],1/dt),l=Math.hypot(V[0],V[2]),ok=l<sp*1.35+.5,to=ok?V:mul(dir,sp);m.V=[0,0,0].map((_,i)=>ease(m.V[i],to[i],22,dt));const was=m.v;m.v=ease(m.v,free?sp:0,14,dt);
    const w=dt>0?clamp(wrap(t.yaw-m.yaw)/dt,-9,9):0;m.yaw=t.yaw;m.w=ease(m.w,w,11,dt);const a=dt>0?(m.v-was)/dt:0;m.push=ease(m.push,clamp(a*(a>0?.021:.017),-.20,.24),a*m.push<0?9:13,dt);m.bank=ease(m.bank,clamp(-m.v*m.w/9.4*.42,-.34,.34),8,dt);
    if(dt>0&&!far)m.vy=t.air?ease(m.vy,D[1]/dt,30,dt):0;
    // small bumps are swallowed by the knees
    if(t.air||!free)m.y=t.p[1];else m.y=ease(m.y,t.p[1],16,dt);m.y=clamp(m.y,t.p[1]-.16,t.p[1]+.16);m.dy=m.y-t.p[1];
    if(t.h&&free&&!t.air&&(m.v>.2||this.near1)){const e=.32,d=[dir[0]*e,dir[2]*e];m.slope=ease(m.slope,clamp((t.h(t.p[0]+d[0],t.p[2]+d[1])-t.h(t.p[0]-d[0],t.p[2]-d[1]))/(2*e),-.9,.9),9,dt)}else m.slope=ease(m.slope,0,6,dt);return m}
  // how the ground lies under a sole
  lie(t,x,z,y){if(!t.h)return Y;const e=.10,h=(a,b)=>clamp(t.h(a,b),y-.4,y+.4),n=nrm([h(x-e,z)-h(x+e,z),2*e,h(x,z-e)-h(x,z+e)]);return n[1]<.80?nrm(add(n,[0,(.80-n[1])*2.2,0])):n}
  // ---- the two feet
  feet(t,dt,M,{run,go,fast,own,free,ape,chop}){const P=t.p,v=M.v,g=(x,z)=>t.h?clamp(t.h(x,z),P[1]-.75,P[1]+.75):P[1],wide=.05*ape+.035*chop+this.mo.wide,S=this.steps||(this.steps=[]);
    const rest=(i,yaw=t.yaw)=>{const sg=i?-1:1,c=cos(yaw),s=sin(yaw),x=sg*(.098+wide),z=(i?-.045:.050)*(1-chop)+(i?-.17:.15)*chop;return{p:[P[0]+c*x+s*z,0,P[2]-s*x+c*z],a:yaw+sg*(.16+.12*chop)}};
    if(!this.F){this.F=[0,1].map(i=>{const q=rest(i);q.p[1]=g(q.p[0],q.p[2]);return{...q,n:Y,pt:0,down:true,s:0,from:{p:[...q.p],a:q.a,pt:0,n:Y}}});this.phase=0;this.duty=.6}
    const F=this.F,lift=(o,h,s0=0)=>{o.down=false;o.s=s0;o.s0=s0;o.goal=null;o.tn=null;o.hi=h;o.from={p:[...o.p],a:o.a,pt:o.pt,n:o.n}},land=(o,i,p,a)=>{o.down=true;o.p=[p[0],g(p[0],p[2]),p[2]];o.a=a;o.n=this.lie(t,p[0],p[2],o.p[1]);S.push({p:[...o.p],a,i,run});if(S.length>5)S.shift()};
    if(!free){for(const i of[0,1]){const q=rest(i);Object.assign(F[i],{p:[q.p[0],P[1],q.p[2]],a:q.a,n:Y,pt:0,down:true});F[i].from.p=[...F[i].p]}this.on=false;this.inAir=!!t.air;this.up1=t.air?(this.up1||0)+dt:0;return}
    // in the air: push off, one knee up, then both reach for the ground
    if(t.air>.5){if(!this.inAir){this.inAir=true;this.up1=0;this.lead=F[0].down&&F[1].down?(this.lead?0:1):F[0].down?1:0;for(const o of F)if(o.down)lift(o,0)}this.up1+=dt;const fall=sst(1.2,-3.2,M.vy),mv=sat(v/2.2);for(const i of[0,1]){const o=F[i],sg=i?-1:1,L=i===this.lead,q=mixv(mixv([sg*.105,.17,L?.13:.05],L?[sg*.090,.37,.25]:[sg*.095,.13,-.33],mv),[sg*.125,.05,L?.20:-.06],fall),to=add(P,own(...q));if(this.up1<.085){o.pt=ease(o.pt,.85,22,dt);o.p[1]=Math.max(o.p[1],P[1]-.02);continue}o.p=add(o.p,M.D);const k=1-Math.exp(-mix(9,15,fall)*dt);o.p=mixv(o.p,to,k);o.pt=ease(o.pt,mix(L?.10:mix(.45,1.0,mv),-.12,fall),12,dt);o.a+=wrap(t.yaw+sg*.08-o.a)*k;o.n=nrm(mixv(o.n,Y,k))}return}
    if(this.inAir){this.inAir=false;const hit=Math.max(0,-M.vy||-(this.vyl||0));this.c_=(this.c_||0)+clamp((this.vyl<0?-this.vyl:hit)*.94,0,5.6);this.up1=0;const ahead=o=>(o.p[0]-P[0])*sin(t.yaw)+(o.p[2]-P[2])*cos(t.yaw),a=ahead(F[0])>=ahead(F[1])?0:1;for(const i of[0,1])if(i===a||v<1.6){land(F[i],i,F[i].p,F[i].a);F[i].c=i===a?.04:.5}else{const s0=clamp((.53-this.duty)/(1-this.duty),0,.8);lift(F[i],1,s0);F[i].c=1+s0}this.on=v>.4}
    this.vyl=M.vy;
    // how long and how quick the steps are, as people have been measured
    const hill=Math.abs(M.slope),steps=mix(66+34*v,mix(146+7.4*v,170,ape),run)*(1+.22*hill+2.6*Math.max(0,M.push))*this.mo.quick,f=steps/120*(ape?.92:1),duty=this.duty=mix(clamp(.665-.032*v,.58,.66),.400-.0245*Math.min(v,7)-.011*clamp(v-7,0,6),run),U=n=>n<1?n*duty:duty+(n-1)*(1-duty);
    if(v>(this.on?.24:.34)){if(!this.on){this.on=true;const dir=[sin(t.yaw),cos(t.yaw)],a=o=>(o.p[0]-P[0])*dir[0]+(o.p[2]-P[2])*dir[1],b=F[0].down&&F[1].down?(a(F[0])<a(F[1])?0:1):F[0].down?1:0,s=F[b].down?0:Math.min(.7,F[b].s);if(s)lift(F[b],1,s);F[b].c=1+s;const w=fr(U(1+s)+.5);F[1-b].c=w<duty?w/duty:.99}
      // each foot has a clock of its own, from touching down (0) to lifting (1) to touching down again (2), and the two keep each other half a turn apart
      {const u=[U(F[0].c),U(F[1].c)],e=wrap((u[1]-u[0]-.5)*TAU)/TAU,hx=P[0]-sin(t.yaw)*.02,hz=P[2]-cos(t.yaw)*.02;F.forEach((o,i)=>{const was=o.c,rate=f*dt*(1+clamp((i?-1:1)*e*2.4,-.4,.4));o.c+=o.c<1?rate/duty:rate/(1-duty);if(was<1&&o.c>.30&&o.c<1&&Math.hypot(o.p[0]-hx,o.p[2]-hz)>mix(.60,.70,run))o.c=1;if(was<1&&o.c>=1)o.c=1+Math.min(.10,(o.c-1)*duty/(1-duty));if(o.c>=2)o.c=Math.min(.2,(o.c-2)*(1-duty)/duty)});const v0=U(F[0].c),v1=U(F[1].c)-.5;this.phase=fr(v0+wrap((v1-v0)*TAU)/TAU/2+1)}
      this.still=0;this.ph=this.phase*TAU;const T1=duty/f,p0=mix(.27,.06,run)-.18*Math.max(0,M.slope),off=mix(.62,.80,run),peak=mix(.72,1.12+.12*fast,run);
      for(const i of[0,1]){const o=F[i],sg=i?-1:1,width=mix(.080,.046,run)+wide+.02*hill,aim=(left)=>{const a=t.yaw+clamp(M.w*left,-.9,.9),half=t.yaw+clamp(M.w*left*.5,-.9,.9),l=Math.hypot(M.V[0],M.V[2]),sd=l>.3?wrap(Math.atan2(M.V[0],M.V[2])-t.yaw):0,ah=Math.min(.60,l*T1*mix(.38,.42,run))*(1-.75*Math.max(0,-M.slope)+.10*Math.max(0,M.slope)),d1=half+sd,d2=a+sd;return{ah,a:a+sg*mix(.13,.05,run),p:[P[0]+sin(d1)*l*left+sin(d2)*ah+cos(a)*sg*width,0,P[2]+cos(d1)*l*left+cos(d2)*ah-sin(a)*sg*width]}};
        if(o.c<1){const e=o.c;if(!o.down){const q=o.goal||aim(-o.c*duty/f);land(o,i,q.p,q.a)}const roll=e<.2?-p0*(1-sst(0,mix(.17,.10,run),e)):off*Math.pow(sat((e-mix(.52,.42,run))/mix(.48,.58,run)),1.7);o.pt=roll}
        else{if(o.down)lift(o,1);o.s=o.c-1;const s=sat((o.s-o.s0)/(1-o.s0)),q=s>.80&&o.goal||(o.goal=aim((1-o.s)*(1-duty)/f)),E=swing(s/.955,mix(.24,.20,run),mix(.34,.24,run)),y=g(q.p[0],q.p[2]);o.p=[mix(o.from.p[0],q.p[0],E),0,mix(o.from.p[2],q.p[2],E)];{const fw=[sin(t.yaw),cos(t.yaw)],a=(o.p[0]-P[0])*fw[0]+(o.p[2]-P[2])*fw[1],m=q.ah+mix(.10,.13,run);if(a>m){const b=(a-m)*.80;o.p[0]-=fw[0]*b;o.p[2]-=fw[1]*b}}if(s>.45&&!o.tn)o.tn=this.lie(t,q.p[0],q.p[2],y);const hop=(1-o.s0)*mix((.072+.03*hill)*this.mo.hop,mix(.225,.285,fast),run)*Math.pow(sin(Math.PI*Math.pow(s,mix(1,.80,run))),1.12);o.p[1]=Math.max(mix(o.from.p[1],y,E)+hop,g(o.p[0],o.p[2])+.6*hop);o.pt=mix(mix(o.from.pt,peak,sst(0,mix(.22,.34,run),s)),-p0,sst(mix(.18,.30,run),.97,s));o.a=o.from.a+wrap(q.a-o.from.a)*E;o.n=nrm(mixv(o.from.n,o.tn||o.from.n,E))}}}
    else{if(this.on){this.on=false;this.still=0;for(const o of F)if(!o.down){lift(o,.35);o.dur=.20}}this.still=(this.still||0)+dt;let up=0,best=-1,most=0;const quick=Math.min(1,Math.abs(M.w)*.22);
      for(const i of[0,1]){const o=F[i],q=rest(i,t.yaw+(o.down?0:M.w*(o.dur||.3)*(1-o.s)*.9));if(!o.down){up++;const s=o.s=Math.min(1,o.s+dt/(o.dur||.3)),E=smooth(Math.min(1,s/.90));if(s>=1){land(o,i,q.p,q.a);o.pt=0;this.wait=.03;continue}const y=g(q.p[0],q.p[2]);o.p=[mix(o.from.p[0],q.p[0],E),mix(o.from.p[1],y,E)+.085*Math.max(.5,o.hi)*sin(Math.PI*s),mix(o.from.p[2],q.p[2],E)];o.pt=mix(o.from.pt,0,E)+.32*o.hi*sin(Math.PI*Math.sqrt(s))*(1-s);o.a=o.from.a+wrap(q.a-o.from.a)*E;o.n=nrm(mixv(o.from.n,Y,.5*E))}
        else{o.pt=ease(o.pt,0,13,dt);const e=Math.hypot(q.p[0]-o.p[0],q.p[2]-o.p[2])+Math.abs(wrap(q.a-o.a))*.30;if(e>most){most=e;best=i}}}
      this.wait=Math.max(0,(this.wait||0)-dt);if(!up&&!(this.wait>0)&&best>=0&&(most>.155||this.still>.30&&most>.085||this.stamp>0&&this.stamp--)){const o=F[best];lift(o,1);o.dur=mix(.33,.20,quick)}}}
  // ---- a wall: three hold while one or two reach
  wall(t,dt,M){const e=.45,h=t.h,p=t.p,n=nrm([h(p[0]-e,p[2])-h(p[0]+e,p[2]),2*e,h(p[0],p[2]-e)-h(p[0],p[2]+e)]),N=this.N=this.N?nrm(mixv(this.N,n,1-Math.exp(-8*dt))):n,U=nrm(sub(Y,mul(N,N[1]))),z=mul(N,-1),x=cross(U,z),on=q=>{for(let i=0;i<3;i++)q=sub(q,mul(N,clamp((q[1]-h(q[0],q[2]))*N[1],-.5,.5)));return q},AT=[[.17,.05],[-.17,.05],[.27,1.44],[-.27,1.44]];
    this.cd=(this.cd||0)+Math.min(.3,len(M.D||[0,0,0]));if(!this.holds)this.holds=AT.map(([s,r],i)=>({p:on(add(p,add(mul(x,s),mul(U,r+(i%3?.12:-.12))))),down:true}));
    this.holds.forEach((o,i)=>{const u=fr(this.cd/1.02+(i===0||i===3?0:.5)),d=.62,[s,r]=AT[i],to=()=>on(add(p,add(mul(x,s),mul(U,r+.30*(i>1?.8:1)))));if(u<d){if(!o.down){o.down=true;o.p=to();(this.steps||(this.steps=[])).push({wall:true,p:[...o.p],i})}else if(len(sub(o.p,p))>2.2)o.p=to()}else{if(o.down){o.down=false;o.from=[...o.p]}const w=(u-d)/(1-d);o.p=add(mixv(o.from,to(),smooth(w)),mul(N,.15*sin(Math.PI*w)))}});return qfrom(x,U,z)}
  // ---- nobody stands like a post
  fidget(t,dt,idle){const o=this.fd||(this.fd={t:2+Math.random()*4,side:0,to:Math.random()<.5?-1:1,n:7+Math.random()*9,w:0,look:0,lk:0,lt:2,k:-1,a:0}),T=this.T;if((o.t-=dt)<0){o.t=3.2+Math.random()*4.2;o.to=-o.to*(.65+.35*Math.random())}o.side=ease(o.side,o.to,1.9,dt);if((o.lt-=dt)<0){o.lt=1.4+Math.random()*3.4;o.lk=Math.random()<.4?0:(Math.random()-.5)*1.25}o.look=ease(o.look,o.lk,3.2,dt);
    const quiet=idle<.8||t.chop||t.throw||t.wave||t.eat||t.hug;if(quiet){o.n=Math.max(o.n,3.5);if(o.k>=0)o.a=Math.max(o.a,o.L-.35)}if(o.k<0&&(o.n-=dt)<0&&!quiet){const L=this.ape?[1,3]:[0,0,1,2,3];o.k=L[Math.random()*L.length|0];o.a=0;o.L=[2.6,1.7,2.4,2.2][o.k];if(o.k===2)this.stamp=5}
    let bow=0,arch=0,nod=0;if(o.k>=0){o.a+=dt;const e=sst(0,.42,o.a)*(1-sst(o.L-.45,o.L,o.a));o.w=o.k===2?e*.8:e;if(o.k===0){bow=.05*e;nod=-.10*e}if(o.k===3){arch=.16*e;nod=.14*e}if(o.a>=o.L){o.k=-1;o.w=0;o.n=8+Math.random()*13;this.stamp=0}}else o.w=0;const k=o.k,a=o.a;
    // cold hands; goggles that slip; feet that freeze; a back that has carried too much
    return{side:o.side,look:o.look*(o.k===1?.2:1),w:o.w*idle,bow:bow*idle,arch:arch*idle,nod,hand:(i,S,own)=>{const s=i?-1:1;if(k===0)return add(S,own(-s*(.135+.012*sin(T*17)),-.27+s*.022*sin(T*17),.285));if(k===1)return i?add(S,own(.135,.175+.012*sin(T*8),.185)):null;if(k===2)return add(S,own(-s*(.02),-.30+.03*sin(T*11+i*3),.24));if(k===3)return add(S,own(s*(.30+.05*sst(.5,1.4,a)),-.02,-.20));return null}}}
  // knocked over: the whole of him turns about his middle, limbs loose
  tumble(p,q,dt){const T=this.T=(this.T||0)+dt,c=add(p,[0,.35,0]);this.put({p:sub(c,qrot(q,[0,.9,0])),yaw:0,tilt:q,speed:0,air:1,lean:sin(T*7)*.4},dt)}
}
