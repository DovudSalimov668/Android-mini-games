// The rider's body on the graphics card: skin, cloth and gear on a skeleton of seventeen bones.
import {Files,add,sub,mul,dot,cross,nrm,len,mix,clamp,qrot,qmul,qinv,qarc,qfrom,qnrm,m4of,m4mul} from './gl.js';
import {HEAD,SHADOW,DEPTH_FS} from './shaders.js';
export const B={BOARD:0,PELVIS:1,SPINE:2,CHEST:3,HEAD:4,UAL:5,FAL:6,HAL:7,UAR:8,FAR:9,HAR:10,THL:11,SHL:12,FTL:13,THR:14,SHR:15,FTR:16};
const VS=`
layout(location=0)in vec4 aP;layout(location=1)in vec4 aN;layout(location=2)in uvec4 aB;layout(location=3)in vec4 aW;layout(location=4)in uint aM;
uniform mat4 uB[17],uVP;uniform vec3 uLo,uHi;uniform float uTime,uWind;uniform int uBare;uniform float uBig;out vec3 vP,vN,vR;out vec3 vA;flat out int vM;
void main(){vec3 r=mix(uLo,uHi,aP.xyz),n=normalize(aN.xyz*2.-1.);vM=int(aM);
  // loose cloth trembles in the wind, most at the hem and the back
  float loose=vM==0?smoothstep(1.0,.68,r.y)*.9+.25:vM==1?.45:vM==7?.12:0.;float f=sin(r.y*31.+r.z*17.-uTime*41.)*.6+sin(r.x*43.-r.z*23.-uTime*57.)*.4;vec3 q=r+n*(f*loose*uWind*.0055);
  mat4 M=uB[aB.x]*aW.x+uB[aB.y]*aW.y+uB[aB.z]*aW.z+uB[aB.w]*aW.w;vP=(M*vec4(q,1.)).xyz*uBig;vN=mat3(M)*n;vR=r;vA=vec3(aN.w,aM==12u?1.:0.,0);vM=vM==12?9:vM;gl_Position=uVP*vec4(vP,1.);if((uBare>>int(aM)&1)==1)gl_Position=vec4(2.,2.,2.,1.);if(vM==13)vM=8;if(vM==14)vM=5;}`;
const FS=HEAD+SHADOW+`
in vec3 vP,vN,vR;in vec3 vA;flat in int vM;out vec4 o;uniform sampler2D tSa,tRb;uniform vec3 uC[13];uniform float uDust,uSunG,uSkyG,uSki;uniform vec4 uUp;
float bandy(float x,float c,float w,float e){return smoothstep(w+e,w-e,abs(x-c));}
void main(){vec3 V=uCam-vP;float d=length(V);V/=d;vec3 n=normalize(vN);if(!gl_FrontFacing)n=-n;vec3 g=n;float ao=vA.x;ao=mix(ao,1.,.06);
  vec3 a=uC[vM];float ro=.75,f0=.04,sheen=0.;vec3 r=vR;float fw=max(length(fwidth(r)),1e-4);
  vec3 w=pow(abs(n),vec3(4.));w/=w.x+w.y+w.z;
  if(vM<=1||vM==7||vM==10){ // cloth: small creases, a weave when one is close enough to see it
    vec2 t=(texture(tSa,r.zy*3.1).xy-.5)*w.x+(texture(tSa,r.xz*3.1).xy-.5)*w.y+(texture(tSa,r.xy*3.1).xy-.5)*w.z;n=normalize(n+vec3(t.y,t.x,-t.y)*(vM==7?.55:.42));float wv=sin(r.y*2400.)*sin((r.x+r.z)*2400.);a*=1.+.10*wv*smoothstep(.0012,.0003,fw);sheen=vM==10?.5:.22;ro=vM==7?.8:.62;a*=.93+.14*vn(r.zy*37.+r.x*21.);}
  if(vM==0&&uSki>1.5){ // his pelt: long hair, yellowed at the ends, darker where it parts
    float h=vn(vec2((r.x+r.z)*88.,r.y*15.)),k=vn(vec2((r.x-r.z)*210.,r.y*34.+3.)),c=vn(r.xy*9.+r.z*7.);a=mix(vec3(.27,.24,.20),vec3(.80,.77,.71),sat(.18+.55*h+.42*k+.25*(c-.5)))*mix(.55,1.,ao);n=normalize(n+vec3(h-.5,(k-.5)*.35,.5-k)*.85);ro=.92;sheen=.75;}
  if(vM==10&&uSki>1.5){a*=.70+.6*vn(r.xy*60.);ro=.50;sheen=.1;}
  if(vM==0&&uSki<1.5){ // the shell: a darker yoke across the shoulders, pale piping, taped zips
    bool k=uSki>.5;float y=k?1.300+dot(r-vec3(0,1.335,.145),vec3(0,.9078,.4194)):r.y+.10*r.x,wob=.05*abs(sin((k?r.x:r.z)*7.));float yoke=smoothstep(1.186,1.189,y-wob);a*=.86+.28*vn(r.zy*19.);float sleeve=max(smoothstep(.235,.24,r.z),smoothstep(-.215,-.22,r.z));a=mix(a,uC[11],yoke*(1.-sleeve*.0));a=mix(a,vec3(.80,.77,.70),bandy(y-wob,1.184,.0045,fw));
    float cuff=k?smoothstep(.525,.528,r.z):max(smoothstep(.610,.613,r.z),smoothstep(-.470,-.473,r.z));a=mix(a,vec3(.035),cuff);float hem=k?smoothstep(.030,.027,dot(r-vec3(0,.795,-.115),vec3(0,.8645,-.5026))):smoothstep(.700,.697,r.y+.05*r.x);a=mix(a,a*.45,hem*.8);}
  if(vM==1){float kn=smoothstep(.30,.297,r.y);a=mix(a,a*.55,kn);a=mix(a,uC[0]*.9,bandy(r.y,.302,.003,fw));}
  if(vM==2){ro=.6;a*=.8+.4*vn(r.xz*90.);if(r.y<.058)a=vec3(.012);}
  if(vM==3){ro=.7;sheen=.1;a*=.85+.3*vn(r.xy*70.);}
  if(vM==4){ro=.34;f0=.045;}
  if(vM==5){ro=.8;float s=vn(r.xz*8.);a=mix(a,uC[7],step(.0,sin((r.x+r.z)*70.))*.0);}
  if(vM==6){ro=.06;f0=.38;a=vec3(.012,.010,.014);}
  if(vM==8){ro=.42;f0=.045;}
  if(vM==9){bool base=vA.y>.5; // the board: pale wood edge to edge, a long dark wedge, and a ring at the nose
    vec2 u=vec2(r.x/.126,r.z);float wedge=step(abs(u.x+.15-u.y*.62),.17+.10*u.y);a=mix(uC[9],vec3(.015,.016,.02),smoothstep(-.004,.004,.33-abs(u.x*.33+.10*sin(u.y*3.4)-u.y*.28)));a=mix(a,uC[0]*1.1,bandy(u.x*.33+.10*sin(u.y*3.4)-u.y*.28,.34,.012,.003));float q=length(vec2(r.x,r.z-.615));a=mix(a,vec3(.82,.80,.74),bandy(q,.052,.009,.001));if(uSki>.5){float x=(abs(r.x)-.108)/.055,z=r.z+x*.045;a=mix(vec3(.80,.79,.75),vec3(.018,.019,.024),smoothstep(-.004,.004,.36-abs(z+.02)));a=mix(a,uC[0]*1.15,max(bandy(z,.60,.030,.002),bandy(z,.50,.010,.002)));a=mix(a,uC[0]*1.15,bandy(z,-.62,.05,.002));}ro=.18;f0=.05;if(base){a=mix(vec3(.02),uC[9],bandy(r.x,0.,.05,.001));ro=.25;}if(uSki<.5&&abs(r.x)>.121&&base)a=vec3(.35);}
  // powder that has stuck to him: on the legs, the boots, the top of the board, in every fold that holds it
  float dn=texture(tSa,r.zy*1.3+.2).z*.6+texture(tRb,(r.xy+r.zx)*3.7).r*.8;float low=vM==9||vM==2||(vM==8&&r.y<.42)?1.:vM==1?smoothstep(.75,.10,r.y):vM==0?smoothstep(.95,.62,r.y)*.35:vM==7?.12:0.;if(vM==9)low*=.80;float sn=smoothstep(1.02,1.22,dn+low*.52*uDust+.25*(1.-ao)+.12*g.y-.10)*step(.001,low);if(vM==6||vM==5||vM==4)sn=0.;a=mix(a,vec3(.86,.89,.93),sn);ro=mix(ro,.7,sn);f0=mix(f0,.035,sn);n=normalize(mix(n,g,sn*.3));
  vec2 sh=near(vP,g);float nl=dot(n,uSun),sun=uSunG*sh.x*smoothstep(-.08,.12,dot(g,uSun));float vis=ao*uSkyG;vec3 E=around(n);
  vec3 c=a/PI*(uSunC*sat(nl)*sun+E*vis+a*uSunC*.10*ao*ao*uSunG+lamps(vP,n)*ao);
  // cloth lets a little light round its edges, and glows where the sun is behind it
  c+=a*uSunC*sun*sheen*.25*sat(.35+nl*.5)*pow(1.-sat(dot(n,V)),3.);if(vM<=1)c+=a*uSunC*uSunG*sh.x*.030*sat(-dot(n,uSun)+.2)*sat(dot(-V,uSun)+.2);
  c+=uSunC*sun*min(ggx(n,V,uSun,ro,f0),9.);vec3 R=reflect(-V,n);float fr=f0+(1.-f0)*pow(1.-sat(dot(n,V)),5.)*(1.-ro*.75);
  if(ro<.5){vec3 e=skyAt(R,ro*9.);if(R.y<.0)e=mix(e,uSunC*.115*uSunG+E*.25,smoothstep(.02,-.12,R.y));if(vM==6)fr*=1.;c+=e*fr*mix(vis,1.,.4)*(vM==6?mix(vec3(1.35,.62,.18),vec3(.5,.55,1.25),sat(.5+R.y*1.3-dot(n,V)*.35)):vec3(1));}else c+=around(R)*fr*.30*vis;
  o=keep(haze(c,vP));}`;
export const COLOURS={0:[.36,.026,.020],1:[.050,.058,.075],2:[.030,.028,.028],3:[.028,.029,.032],4:[.70,.70,.68],5:[.020,.020,.022],6:[.01,.01,.01],7:[.50,.255,.030],8:[.022,.023,.026],9:[.62,.52,.36],10:[.055,.060,.075],11:[.155,.012,.014],12:[.02,.02,.02]};
export class Body{
  static async load(d,ski=false){const N=typeof ski==='string'?ski:ski?'skier':'rider',[J,b]=await Promise.all([Files.json(N+'.json'),Files.raw(N+'.png')]),r=new Body(),L=d.gl,g=d.g,n=J.n,un=(o,n,w)=>{const r=new Uint8Array(n*w);for(let k=0;k<w;k++)for(let i=0;i<n;i++)r[i*w+k]=b[o+k*n+i];return r};
    const p=new Uint16Array(un(J.p,n,6).buffer),P=new Uint16Array(n*4);for(let i=0;i<n;i++)for(let k=0;k<3;k++)P[i*4+k]=p[i*3+k];const I=[],ix=J.i.map(l=>{const z=new Int32Array(un(l.o,l.n,4).buffer),o=I.length;let v=0;for(const x of z){v+=(x>>>1)^-(x&1);I.push(v)}return{o:o*4,n:l.n}});
    const w=L.buf(un(J.w,n,8));r.v=L.arr([[0,L.buf(P),4,g.UNSIGNED_SHORT,true,8,0],[1,L.buf(un(J.q,n,4)),4,g.UNSIGNED_BYTE,true,4,0],[2,w,4,g.UNSIGNED_BYTE,'int',8,0],[3,w,4,g.UNSIGNED_BYTE,true,8,4],[4,L.buf(b.subarray(J.m,J.m+n)),1,g.UNSIGNED_BYTE,'int',1,0]],L.buf(new Uint32Array(I),g.ELEMENT_ARRAY_BUFFER));r.ix=ix;r.J=J;r.rest=J.bones;r.P=L.prog('rider',VS,FS);r.D=L.prog('riderD',VS,DEPTH_FS);r.M=new Float32Array(17*16);for(let i=0;i<17;i++)r.M.set(m4of([0,0,0,1],[0,0,0]),i*16);r.colours=new Float32Array(39);for(const k in COLOURS)r.colours.set(COLOURS[k],k*3);r.dust=.6;r.ski=ski;r.wind=0;r.on=true;r.sun=1;r.sky=1;return r}
  uni(){return{uB:this.M,uLo:this.J.lo,uHi:this.J.hi,uTime:this.t||0,uWind:this.wind,uBig:this.big||1,uBare:(this.bare?29184:0)|(this.light?384:0)}}
  shadow(d,m,i,c,r){if(!this.on||this.inside||this.at&&Math.hypot(this.at[0]-c[0],this.at[2]-c[2])>r*1.5+2)return;d.gl.use(this.D,{...this.uni(),uVP:m});d.g.bindVertexArray(this.v);const l=this.ix[this.far===undefined?1:Math.min(2,this.ix.length-1)];d.g.disable(d.g.CULL_FACE);d.g.drawElements(d.g.TRIANGLES,l.n,d.g.UNSIGNED_INT,l.o)}
  late(d){if(!this.on||!!this.inside!==!!d.indoor||this.at&&(len(sub(this.at,d.cam.e))>420||!(d.indoor?d.seen(this.at,2.2):d.show(this.at,2.2*(this.big||1)))))return;d.gl.use(this.P,{...d.U,...this.uni(),uC:this.colours,uDust:this.dust,uSunG:this.sun,uSkyG:this.sky,uSki:this.ski==='yeti'?2:this.ski?1:0});d.g.bindVertexArray(this.v);const l=this.ix[Math.min(+this.far||0,this.ix.length-1)];d.g.drawElements(d.g.TRIANGLES,l.n,d.g.UNSIGNED_INT,l.o)}
}
