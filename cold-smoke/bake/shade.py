# A quick look at a height map from above: python3 shade.py in.f32 n cell out.png [snow.f32]
import sys, numpy as np
from PIL import Image
f,n,c,o=sys.argv[1],int(sys.argv[2]),float(sys.argv[3]),sys.argv[4]
h=np.fromfile(f,'f4').reshape(n,n)
s=np.fromfile(sys.argv[5],'f4').reshape(n,n) if len(sys.argv)>5 else None
H=h+s if s is not None else h
gz,gx=np.gradient(H,c); l=np.sqrt(gx**2+gz**2+1)
az,el=np.radians(-52),np.radians(30)
S=(np.sin(az)*np.cos(el),np.sin(el),np.cos(az)*np.cos(el))
d=np.clip((-gx*S[0]+S[1]-gz*S[2])/l,0,1)
col=np.stack([d*235+15,d*225+25,d*205+48],-1)
if s is not None:
    r=np.clip(1-s/0.35,0,1)[...,None]; col=col*(1-r)+np.stack([d*120+20,d*110+20,d*100+22],-1)*r
if '--cloud' in sys.argv: pass
low=np.clip((1960-H)/60,0,1)[...,None]*0.55; col=col*(1-low)+np.array([150,175,215])*low
im=Image.fromarray(np.clip(col,0,255).astype('u1')); 
if n>1100: im=im.resize((1024,1024),Image.LANCZOS)
im.save(o); print('min',H.min(),'max',H.max())
