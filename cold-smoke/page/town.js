// The camp at the foot of the mountain and the huts higher up: what stands where.
import {qaxis,qmul,qfrom,nrm,cross,sub,mul,dot,chance} from './gl.js';
import {KIND} from './props.js';
const Y=[0,1,0];
export const lieOn=(W,x,z,yaw)=>{const n=W.n(x,z),f0=[Math.sin(yaw),0,Math.cos(yaw)],f=nrm(sub(f0,mul(n,dot(f0,n))));return qfrom(cross(n,f),n,f)};
export const HALF=[[5.75,5.6,4.0],[3.15,4.2,2.6]];
export function build(P,W,T){const at=(x,z)=>[x,W.h(x,z),z],[bx,bz]=T.sites[0],PAINT=[[.36,.045,.035],[.035,.085,.26],[.05,.17,.13],[.42,.21,.035],[.30,.05,.05],[.05,.12,.20],[.36,.05,.04],[.05,.16,.12],[.40,.22,.04],[.06,.10,.24]];
  const t={houses:[],lamps:[],solid:[],base:[bx,W.h(bx,bz),bz],sites:T.sites,sleds:[]};
  T.houses.forEach(([k,x,y,z,yaw,site],i)=>{P.add(k,[x,y,z],qaxis(Y,yaw),{paint:PAINT[i%10],house:true});const h={k,p:[x,y,z],yaw,half:HALF[k],site,i};h.door=[x+Math.sin(yaw)*(HALF[k][2]+(k?2.6:3.4)),0,z+Math.cos(yaw)*(HALF[k][2]+(k?2.6:3.4))];h.door[1]=W.h(h.door[0],h.door[2]);t.houses.push(h);t.solid.push({x,z,y,a:yaw,hx:HALF[k][0],hz:HALF[k][2],top:y+HALF[k][1]});t.lamps.push([x+Math.sin(yaw)*(HALF[k][2]+.4)+Math.cos(yaw)*.9,y+1.8,z+Math.cos(yaw)*(HALF[k][2]+.4)-Math.sin(yaw)*.9])});
  const put=(k,dx,dz,yaw=0,o={})=>{const p=at(bx+dx,bz+dz);p[1]-=o.sink??.06;const m=P.add(k,p,qaxis(Y,yaw),o);if(o.r)t.solid.push({x:p[0],z:p[2],y:p[1],a:0,hx:o.r,hz:o.r,top:p[1]+(o.h||1)});return m};
  for(const[x,z,a]of[[-11,-13,.4],[11,-15,2.4],[-10,13,-.5],[9,19,3.4],[-4,-37,1.2],[4,-37,1.9],[-22,-2,0],[24,-13,2.8]]){put(KIND.LAMP,x,z,a,{r:.12,h:3,sink:.1});t.lamps.push([bx+x+Math.cos(a)*.48,W.h(bx+x,bz+z)+2.42,bz+z-Math.sin(a)*.48])}
  const r=chance(5);for(const[x,z]of[[-27,-11],[-26,-10.1],[-27.4,-9.6],[19,-25],[20,-24.2],[24,25],[33,14],[33.9,14.4]])put(KIND.CRATE,x,z,r()*3,{r:.45,h:.9,s:.85+r()*.25});for(const[x,z]of[[-29,-22],[-28.2,-22.4],[-28.7,-21.2],[34,-2],[34.6,-1.3],[-14,24]])put(KIND.BARREL,x,z,r()*6,{r:.3,h:.95,paint:r()<.5?[.42,.05,.03]:[.05,.10,.24]});
  for(const[x,z,a]of[[-10,-44,0],[-13.3,-44,0],[10,-44,0],[13.3,-44,0],[-38,-34,-.7],[-40.3,-31.2,-.9],[38,-30,.9],[40.2,-27.4,.9],[-8.4,-41,1.57],[8.4,-41,1.57]]){const p=at(bx+x,bz+z);P.add(KIND.FENCE,p,qmul(lieOn(W,p[0],p[2],a),[0,0,0,1]),{})}
  t.men=[[-7,3,.4],[14,9,2.2],[-18,-24,1]].map(([x,z,a])=>put(KIND.SNOWMAN,x,z,a,{paint:[.75,.25,.03],man:true}));
  // machines: whose they are decides what happens when somebody else drives off on one
  const s=(x,z,a,paint,own)=>{const X=bx+x,Z=bz+z;t.sleds.push({x:X,z:Z,a,paint,own})};
  s(-12,-3,.9,[.40,.035,.025],'camp');s(-10.6,-5.2,.9,[.42,.24,.02],'camp');s(6,-22,-2.6,[.03,.20,.15],'camp');s(17,15,-1.2,[.70,.71,.72],'patrol');s(18.6,-3.2,-1.5,[.70,.71,.72],'patrol');s(-1,-30,3.14,[.05,.06,.07],'yours');
  T.sites.slice(1,5).forEach(([x,z],i)=>{const h=t.houses[6+i];t.sleds.push({x:h.door[0]+2.4*Math.cos(h.yaw)+1.2*Math.sin(h.yaw),z:h.door[2]-2.4*Math.sin(h.yaw)+1.2*Math.cos(h.yaw),a:h.yaw+1.2,paint:[[.38,.04,.03],[.04,.10,.26],[.40,.22,.02],[.04,.18,.13]][i],own:'hut'})});
  return t}
// how far a point is from the nearest wall, and which way out
export function wall(t,x,z,y,r){for(const b of t.solid){const dx=x-b.x,dz=z-b.z;if(Math.abs(dx)>11||Math.abs(dz)>11||y>b.top||y<(b.low??b.y-3)||b.f&&y>b.f(x,z)-.04)continue;const c=Math.cos(b.a),s=Math.sin(b.a),u=c*dx-s*dz,w=s*dx+c*dz,ou=Math.abs(u)-b.hx-r,ow=Math.abs(w)-b.hz-r;if(ou>0||ow>0)continue;let nu=0,nw=0,d;if(ou>ow){nu=Math.sign(u)||1;d=-ou}else{nw=Math.sign(w)||1;d=-ow}return{d,n:[c*nu+s*nw,0,-s*nu+c*nw]}}return null}
