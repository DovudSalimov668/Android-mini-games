// Draws a frame: shadows, marks in the snow, the mountain, whatever stands or moves on it, the sky, spray, and then the film.
import {GL,FULL,Files,clamp,mix,sat,add,sub,mul,dot,cross,nrm,len,m4mul,persp,ortho,look,inv4} from './gl.js';
import * as S from './shaders.js';
const DEF=52,OLD=230,MARKS=9000;
export class Draw{
  constructor(cv,quality){this.gl=new GL(cv);this.g=this.gl.g;this.cv=cv;this.q=quality;this.scale=1;this.things=[];this.t=0;
    const L=this.gl,P=this.P={};const Q=quality.low?'#define LOW\n':'';
    P.land=L.prog('land',S.TERR_VS,S.TERR_FS,Q);P.sky=L.prog('sky',S.SKY_VS,S.SKY_FS,Q);P.stone=L.prog('stone',S.STONE_VS,S.STONE_FS,Q);P.stoneD=L.prog('stoneD',S.STONE_VS,S.DEPTH_FS);P.slope=L.prog('slope',FULL,S.SLOPE_FS);P.join=L.prog('join',FULL,S.JOIN_FS);P.mark=L.prog('mark',S.MARK_VS,S.MARK_FS);P.down=L.prog('down',FULL,S.DOWN_FS);P.up=L.prog('up',FULL,S.UP_FS);P.post=L.prog('post',FULL,S.POST_FS)}
  async load(world){const L=this.gl,g=this.g,big=L.maxT>=8192&&!this.q.low,W=this.world=world,li=world.meta.light,P=this.P;this.li=li;
    const[sky,dome,nl,ns,fl,sa,sb,ra,ran,rb,rbn]=await Promise.all(['sky'+(big?'':'-small')+'.webp','dome.png','near_l.webp','near_s.webp','far_l.webp','snow-a.webp','snow-b.webp','rock-a-c.webp','rock-a-n.webp','rock-b-c.webp','rock-b-n.webp'].map(n=>Files.pic(n)));
    const T=this.T={},D=(d,o)=>L.tex(0,0,'rgba8',{data:d,...o}),det={wrap:true,mip:true,aniso:this.q.low?4:8};
    T.tSky=D(sky,{mip:true,wrap:'x'});T.tDome=D(dome,{wrap:'x'});{const a=D(nl,{near:true}),b=D(ns,{near:true}),t=L.tex(2048,2048,'rgba8',{mip:true}),f=L.fbo(t);L.to(f);g.disable(g.DEPTH_TEST);g.disable(g.BLEND);L.use(P.join,{tL:a,tS:b});L.tri();g.activeTexture(g.TEXTURE0);g.bindTexture(g.TEXTURE_2D,t.t);g.generateMipmap(g.TEXTURE_2D);for(const x of[a,b])g.deleteTexture(x.t);g.deleteFramebuffer(f.f);T.tL=t}T.tFL=D(fl,{mip:true});T.tSa=D(sa,det);T.tSb=D(sb,det);T.tRa=D(ra,det);T.tRan=D(ran,det);T.tRb=D(rb,det);T.tRbn=D(rbn,det);
    T.tH=L.tex(2048,2048,'r32f',{data:W.H,near:true});T.tF=L.tex(2048,2048,'r32f',{data:W.F,near:true});
    for(const[k,h,c]of[['tN','tH',2],['tFN','tF',10]]){const t=L.tex(2048,2048,'rg16f'),f=L.fbo(t);L.to(f);L.use(this.P.slope,{tH:T[h],uC:c});L.tri();g.activeTexture(g.TEXTURE0);g.bindTexture(g.TEXTURE_2D,t.t);g.generateMipmap(g.TEXTURE_2D);g.texParameteri(g.TEXTURE_2D,g.TEXTURE_MIN_FILTER,g.LINEAR_MIPMAP_LINEAR);if(L.an)g.texParameterf(g.TEXTURE_2D,L.an.TEXTURE_MAX_ANISOTROPY_EXT,8);T[k]=t}
    // the same maps for him and his spray, who are lit by hand: x sun, y sky
    this.lightAt=(()=>{const N=1024;let a=null,b=null;try{const c=document.createElement('canvas');c.width=c.height=N;const k=c.getContext('2d',{willReadFrequently:true}),get=(i,o)=>{k.drawImage(i,0,0,N,N);const d=k.getImageData(0,0,N,N).data,r=new Uint8Array(N*N);for(let j=0;j<N*N;j++)r[j]=d[j*4+o];return r};a=get(ns,0);b=get(nl,1)}catch{}const f=(m,x,z)=>{if(!m)return 1;const u=clamp((x+2048)/4-.5,0,N-1.01),v=clamp((z+300)/4-.5,0,N-1.01),i=u|0,j=v|0,s=u-i,t=v-j,q=j*N+i;return mix(mix(m[q],m[q+1],s),mix(m[q+N],m[q+N+1],s),t)/255};return(x,z)=>[f(a,x,z),f(b,x,z)]})();
    // blocks of ground: sixteen to a ring, each a little too large, so that no seam opens
    const half=this.half=this.q.low?64:128,n=half/2,A=[],I=[],w=n+5;for(let j=-2;j<=n+2;j++)for(let i=-2;i<=n+2;i++)A.push(i,j);for(let j=0;j<w-1;j++)for(let i=0;i<w-1;i++){const a=j*w+i;I.push(a,a+w,a+1,a+1,a+w,a+w+1)}this.block={v:L.arr([[0,L.buf(new Float32Array(A)),2,g.FLOAT]],L.buf(new Uint16Array(I),g.ELEMENT_ARRAY_BUFFER)),n:I.length,s:n};
    this.sh=[0,1].map(()=>{const t=L.tex(2048,2048,'d24',{cmp:true});return{...L.fbo(null,t),t,m:new Float32Array(16),c:null}});
    const mk=()=>{const t=L.tex(2048,2048,'r16f',{mip:false});return{...L.fbo(t),t,x:1e9,z:1e9}};this.def=mk();this.old=mk();
    this.mb=g.createBuffer();g.bindBuffer(g.ARRAY_BUFFER,this.mb);g.bufferData(g.ARRAY_BUFFER,MARKS*24,g.DYNAMIC_DRAW);this.mv=L.arr([[0,this.mb,2,g.FLOAT,false,24,0],[1,this.mb,4,g.FLOAT,false,24,8]]);this.lines=[];this.size(true)}
  // old tracks, there before anybody came: [[x,z,depth,lean,strength],...] each
  oldTracks(list){const a=[];for(const l of list)this.strip(l,a,.17);this.oldN=a.length/6;this.ov=this.gl.arr([[0,this.ob=this.gl.buf(new Float32Array(a)),2,this.g.FLOAT,false,24,0],[1,this.ob,4,this.g.FLOAT,false,24,8]])}
  strip(l,a,w){const n=l.length;if(n<2)return;for(let i=0;i<n;i++){const p=l[Math.max(0,i-1)],q=l[Math.min(n-1,i+1)],c=l[i];let dx=q[0]-p[0],dz=q[1]-p[1];const m=Math.hypot(dx,dz)||1;dx/=m;dz/=m;const W=(c[5]||w)*2.1,X=-dz*W,Z=dx*W;const L=[c[0]-X,c[1]-Z,-1,c[2],c[3],c[4]],R=[c[0]+X,c[1]+Z,1,c[2],c[3],c[4]];if(i===0&&a.length)a.push(...a.slice(-6),...L);a.push(...L,...R);if(i===n-1)a.push(...R)}
    }
  size(force){const cv=this.cv,g=this.g,d=Math.min(window.devicePixelRatio||1,this.q.dpr),w=Math.max(2,Math.round(cv.clientWidth*d)),h=Math.max(2,Math.round(cv.clientHeight*d));const k=Math.min(1,Math.sqrt(this.q.pixels/(w*h)))*this.scale,W=Math.max(2,Math.round(w*k/2)*2),H=Math.max(2,Math.round(h*k/2)*2);if(!force&&this.W===W&&this.H===H&&cv.width===w&&cv.height===h)return;if(cv.width!==w||cv.height!==h){cv.width=w;cv.height=h}
    if(this.W===W&&this.H===H&&!force)return;this.W=W;this.H=H;const L=this.gl;if(this.col){for(const t of[this.col.t,this.dep.t,...this.bl.map(b=>b.col.t)])g.deleteTexture(t);for(const f of[this.main.f,this.res.f,...this.bl.map(b=>b.f)])g.deleteFramebuffer(f);if(this.main.c){g.deleteRenderbuffer(this.main.c);g.deleteRenderbuffer(this.main.d)}}
    this.col=L.tex(W,H,'rgba16f');this.dep=L.tex(W,H,'d24',{near:true});this.res=L.fbo(this.col,this.dep);const most=g.getInternalformatParameter(g.RENDERBUFFER,g.RGBA16F,g.SAMPLES);this.msn=Math.min(this.q.msaa,most.length?most[0]:0);this.main=this.msn>1?L.ms(W,H,this.msn,g.RGBA16F):this.res;
    this.bl=[];let bw=W,bh=H;for(let i=0;i<6;i++){bw=Math.max(2,bw>>1);bh=Math.max(2,bh>>1);this.bl.push(L.fbo(L.tex(bw,bh,'r11')))}}
  lightUniforms(){const l=this.li;return{uCam:this.cam.e,uSun:l.dir,uSunC:l.sun,uSH:this._sh||(this._sh=new Float32Array(l.sh.flat())),uExpo:this.expo||13.5,uK:l.k,uElev:[l.E0,l.E1],uTime:this.t,tDome:this.T.tDome,tSky:this.T.tSky,tSh0:this.sh[0].t,tSh1:this.sh[1].t,uSh0:this.sh[0].m,uSh1:this.sh[1].m}}
  stoneUniforms(){const T=this.T;return{tRa:T.tRa,tRan:T.tRan,tRb:T.tRb,tRbn:T.tRbn,tSa:T.tSa,tSb:T.tSb}}
  seen(c,r){for(const p of this.fr)if(p[0]*c[0]+p[1]*c[1]+p[2]*c[2]+p[3]<-r)return false;return true}
  // cam: {e: eye, at, up, fov}; focus: what the near shadow follows; marks: strips of fresh track
  frame(cam,{focus,dt=.016,marks=[],foot=[0,0,1,0],fade=0,keep=[0,0,0,1.3],still=false}={}){const g=this.g,L=this.gl,T=this.T,P=this.P;this.t+=dt;this.cam=cam;const asp=this.W/this.H;
    const V=look(cam.e,cam.at,cam.up||[0,1,0]),Pm=persp(cam.fov,asp,.22,42000),VP=m4mul(Pm,V);this.VP=VP;this.V=V;const IVP=inv4(VP);const v0=V.slice();v0[12]=v0[13]=v0[14]=0;this.IVR=inv4(m4mul(Pm,v0));
    this.fr=[0,1,2,3].map(i=>{const s=i&1?-1:1,r=i>>1,a=[0,1,2,3].map(k=>VP[k*4+3]+s*VP[k*4+r]),l=Math.hypot(a[0],a[1],a[2]);return a.map(x=>x/l)});
    // shadows
    g.enable(g.DEPTH_TEST);g.depthMask(true);g.disable(g.BLEND);const sun=this.li.dir;
    const shade=(i,c,r,deep)=>{const s=this.sh[i],V=look(add(c,mul(sun,deep)),c,[0,1,0]);const px=2*r/2048;V[12]=Math.round(V[12]/px)*px;V[13]=Math.round(V[13]/px)*px;s.m=m4mul(ortho(-r,r,-r,r,1,deep*2),V);L.to(s);g.clear(g.DEPTH_BUFFER_BIT);g.enable(g.POLYGON_OFFSET_FILL);g.polygonOffset(1.6,3);for(const t of this.things)t.shadow&&t.shadow(this,s.m,i,c,r);g.disable(g.POLYGON_OFFSET_FILL)};
    shade(0,focus,11,120);const s1=this.sh[1],ahead=add(focus,mul(nrm(sub(cam.at,cam.e)),70));if(!s1.c||len(sub(s1.c,ahead))>14||this.fresh){s1.c=ahead;shade(1,ahead,135,420);this.fresh=false}
    // marks
    g.disable(g.DEPTH_TEST);if(marks.length){const d=this.def,px=DEF/2048;d.x=Math.round(focus[0]/px)*px;d.z=Math.round((focus[2]-6)/px)*px;const a=[];for(const l of marks)this.strip(l,a,.15);const n=Math.min(a.length/6,MARKS);g.bindBuffer(g.ARRAY_BUFFER,this.mb);g.bufferSubData(g.ARRAY_BUFFER,0,new Float32Array(a.length/6>MARKS?a.slice(-MARKS*6):a));L.to(d);g.clearColor(0,0,0,0);g.clear(g.COLOR_BUFFER_BIT);L.use(P.mark,{uWin:[d.x,d.z,DEF,0]});g.bindVertexArray(this.mv);g.enable(g.BLEND);g.blendEquation(g.FUNC_ADD);g.blendFunc(g.ONE,g.ONE);g.drawArrays(g.TRIANGLE_STRIP,0,n);g.disable(g.BLEND);d.on=1}else this.def.on=0;
    if(this.oldN){const d=this.old,c=add(cam.e,mul(nrm(sub(cam.at,cam.e)),85));if(Math.hypot(d.x-c[0],d.z-c[2])>12){const px=OLD/2048;d.x=Math.round(c[0]/px)*px;d.z=Math.round(c[2]/px)*px;L.to(d);g.clearColor(0,0,0,0);g.clear(g.COLOR_BUFFER_BIT);L.use(P.mark,{uWin:[d.x,d.z,OLD,0]});g.bindVertexArray(this.ov);g.enable(g.BLEND);g.blendFunc(g.ONE,g.ONE);g.drawArrays(g.TRIANGLE_STRIP,0,this.oldN);g.disable(g.BLEND);d.on=1}}
    // the picture
    L.to(this.main);g.enable(g.DEPTH_TEST);g.depthFunc(g.LEQUAL);g.clear(g.DEPTH_BUFFER_BIT);const U=this.U={...this.lightUniforms(),...this.stoneUniforms(),uVP:VP,uDef:[this.def.x,this.def.z,DEF,this.def.on||0],uOld:[this.old.x,this.old.z,OLD,this.old.on||0],tDef:this.def.t,tOld:this.old.t,uFoot:foot};
    g.enable(g.CULL_FACE);g.cullFace(g.BACK);for(const t of this.things)t.draw&&t.draw(this);
    L.use(P.land,{...U,tH:T.tH,tF:T.tF,tN:T.tN,tFN:T.tFN,tL:T.tL,tFL:T.tFL,uEye:cam.e,uHalf:this.half,uDetail:1});g.bindVertexArray(this.block.v);const s=this.block.s,W=this.world;let c=.25*(this.q.low?2:1);this.tris=0;
    for(let l=0;l<10;l++,c*=2){const cx=Math.round(cam.e[0]/(2*c))*2*c,cz=Math.round(cam.e[2]/(2*c))*2*c;for(let j=0;j<4;j++)for(let i=0;i<4;i++){if(l&&i>0&&i<3&&j>0&&j<3)continue;const x=cx+(i-2)*s*c,z=cz+(j-2)*s*c,mx=x+s*c/2,mz=z+s*c/2;const y=W.h(mx,mz),r=s*c*.72*(1+Math.min(1.1,s*c/160));if(!this.seen([mx,y,mz],r))continue;g.uniform4f(this.gl.cur.u.uRing.l,x,z,c,l);g.drawElements(g.TRIANGLES,this.block.n,g.UNSIGNED_SHORT,0);this.tris+=this.block.n/3}}
    g.disable(g.CULL_FACE);for(const t of this.things)t.late&&t.late(this);
    g.depthMask(false);L.use(P.sky,{...U,uIVP:this.IVR});L.tri();
    const both=(mask)=>{if(this.main!==this.res){g.bindFramebuffer(g.READ_FRAMEBUFFER,this.main.f);g.bindFramebuffer(g.DRAW_FRAMEBUFFER,this.res.f);g.blitFramebuffer(0,0,this.W,this.H,0,0,this.W,this.H,mask,g.NEAREST)}};
    both(g.DEPTH_BUFFER_BIT);
    L.to(this.main);g.enable(g.BLEND);g.blendFunc(g.ONE,g.ONE_MINUS_SRC_ALPHA);for(const t of this.things)t.mist&&t.mist(this);g.disable(g.BLEND);g.depthMask(true);both(g.COLOR_BUFFER_BIT);g.disable(g.DEPTH_TEST);
    // glow
    let src=this.col;for(let i=0;i<6;i++){const b=this.bl[i];L.to(b);L.use(P.down,{tA:src,uPx:[1/src.w,1/src.h],uFirst:i?0:1});L.tri();src=b.col}g.enable(g.BLEND);g.blendFunc(g.ONE,g.ONE);for(let i=5;i>0;i--){const a=this.bl[i],b=this.bl[i-1];L.to(b);L.use(P.up,{tA:a.col,uPx:[1/a.w,1/a.h],uW:.95});L.tri()}g.disable(g.BLEND);
    const sp=m4mul(VP,new Float32Array([1,0,0,0,0,1,0,0,0,0,1,0,cam.e[0]+sun[0]*2e4,cam.e[1]+sun[1]*2e4,cam.e[2]+sun[2]*2e4,1])),w=sp[15],sx=sp[12]/w*.5+.5,sy=sp[13]/w*.5+.5;
    const off=Math.max(Math.abs(sx-.5),Math.abs(sy-.5)),sv=w>0?1-sat((off-.42)/.45):0;
    L.to(null);L.use(P.post,{tA:this.col,tB:this.bl[0].col,tD:this.dep,uIVP:IVP,uPrev:still||!this.pv?VP:this.pv,uKeep:keep,uCam:cam.e,uRes:[this.W,this.H],uSunS:[sx,sy],uBlur:this.q.blur?clamp(.0083/Math.max(dt,.004),.2,.6):0,uTime:this.t,uFade:fade,uSunV:sv*(this.sunSeen??1),uAsp:asp,uSharp:.22});L.tri();this.pv=VP}
}
