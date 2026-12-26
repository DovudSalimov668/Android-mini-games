# Packs what the bakers made into files a page can carry. Binary data travels inside PNG pictures (rows of plain bytes), pictures as WebP or JPEG.
# python3 pack.py scratch-out page/data [what ...]      what: land light south sky tex
import sys, json, zlib, struct, os, numpy as np
from PIL import Image
S,D=sys.argv[1],sys.argv[2]; what=set(sys.argv[3:] or ['land','light','sky','tex']); os.makedirs(D,exist_ok=True)
def png(path,b):
    b=bytes(b); n=len(b); w=min(4096,max(1,(n+2)//3)); row=w*3; h=(n+row-1)//row; b=b+bytes(h*row-n)
    a=np.frombuffer(b,'u1').reshape(h,row); raw=np.concatenate([np.zeros((h,1),'u1'),a],1).tobytes()
    ch=lambda t,d: struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d))
    open(path,'wb').write(b'\x89PNG\r\n\x1a\n'+ch(b'IHDR',struct.pack('>IIBBBBB',w,h,8,2,0,0,0))+ch(b'IDAT',zlib.compress(raw,9))+ch(b'IEND',b'')); print(path,n,'->',os.path.getsize(path))
def heights(name,n,q,low):
    H=(np.fromfile(f'{S}/{name}_h.f32','f4')+np.fromfile(f'{S}/{name}_s.f32','f4')).reshape(n,n); H=np.maximum(H,low); I=np.round((H-low)/q).astype('i8')
    P=np.zeros_like(I); P[1:,1:]=I[:-1,1:]+I[1:,:-1]-I[:-1,:-1]; P[0,1:]=I[0,:-1]; P[1:,0]=I[:-1,0]   # each point from its three neighbours
    r=(I-P); r[0,0]=0; r=((r+32768)%65536-32768).astype('i4'); z=((r<<1)^(r>>31)).astype('u4'); lo=(z&255).astype('u1'); hi=(z>>8).astype('u1')
    png(f'{D}/{name}.png',lo.tobytes()+hi.tobytes()); return {'n':n,'q':q,'low':low,'first':int(I[0,0])}
meta=json.load(open(f'{D}/world.json')) if os.path.exists(f'{D}/world.json') else {}
if 'land' in what:
    meta['near']=heights('near',2048,.01,1700.); meta['far']=heights('far',2048,.06,1700.)
if 'south' in what: meta['south']=heights('south',2048,.01,1700.)
if 'light' in what or 'nearlight' in what or 'south' in what:
    for n in (['south'] if 'south' in what else ['near','far'] if 'light' in what else ['near']):
        a=np.fromfile(f'{S}/{n}_l.rgba','u1').reshape(2048,2048,4); q=lambda x,k:(np.round(x/255*k)/k*255).astype('u1')
        Image.fromarray(np.stack([q(a[...,1],63),q(a[...,2],31),q(a[...,3],31)],-1)).save(f'{D}/{n}_l.webp',lossless=True,quality=int(os.environ.get('WEBPQ','30')),method=3)
        if n!='far': Image.fromarray(q(a[...,0],63)).convert('RGB').save(f'{D}/{n}_s.webp',lossless=True,quality=int(os.environ.get('WEBPQ','30')),method=3)
        print(n,os.path.getsize(f'{D}/{n}_l.webp'))
for K in [w[4:] for w in what if w.startswith('sky-')]:   # sky-clear, sky-evening ... : a picture, a small one, a dome, and the numbers of its light
    j=json.load(open(f'{S}/light-{K}.json')); W,H=j['W'],j['H']; a=np.fromfile(f'{S}/sky-{K}.f32','f4').reshape(H,W,3); k=.55 if K in('clear','evening') else .22
    b=np.sqrt(a/(a+k)); b=np.clip(b*255+np.random.default_rng(1).uniform(-.5,.5,b.shape[:2])[...,None],0,255); im=Image.fromarray(np.round(b).astype('u1'))
    if K=='snowfall': im=im.resize((2048,H*2048//W),Image.LANCZOS)
    im.save(f'{D}/sky-{K}.webp',quality=92,method=5); im.resize((min(4096,im.width),im.height*min(4096,im.width)//im.width),Image.LANCZOS).save(f'{D}/sky-{K}-small.webp',quality=90,method=5)
    d=np.fromfile(f'{S}/dome-{K}.f32','f4').reshape(128,256,3); c=np.sqrt(d/(d+k)); Image.fromarray(np.round(np.clip(c*255,0,255)).astype('u1')).save(f'{D}/dome-{K}.png'); j['k']=k; json.dump(j,open(f'{D}/light-{K}.json','w')); print(K,os.path.getsize(f'{D}/sky-{K}.webp'))
if 'tex' in what:
    P=sys.argv[0].replace('pack.py','')+'../../'; A=os.environ['PACKS']+'/b/package/asset/'
    op=lambda p: Image.open(A+p)
    # snow: two scans, slopes in r g, height in b
    def slope(nor,dis,size,out):
        n=np.asarray(op(nor).convert('RGB').resize((size,size),Image.LANCZOS)).astype('f4')/255; h=np.asarray(op(dis).convert('L').resize((size,size),Image.LANCZOS)).astype('f4'); n[...,2]=h/255
        Image.fromarray((np.clip(n,0,1)*255+.5).astype('u1')).save(D+'/'+out,quality=92,method=6,exact=True); print(out,os.path.getsize(D+'/'+out))
    slope('Snow003_2K-JPG/Snow003_2K_Normal.jpg','Snow003_2K-JPG/Snow003_2K_Displacement.jpg',1024,'snow-a.webp')
    slope('Snow004_2K-JPG/Snow004_2K_Normal.jpg','Snow004_2K-JPG/Snow004_2K_Displacement.jpg',1024,'snow-b.webp')
    # rock: colour made grey, its own light taken out
    def rock(d,n,ao,out,size,grey):
        c=np.asarray(op(d).convert('RGB').resize((size,size),Image.LANCZOS)).astype('f4')/255; l=c.mean(-1,keepdims=True); blur=np.asarray(Image.fromarray((l[...,0]*255).astype('u1')).resize((24,24),Image.BOX).resize((size,size),Image.BICUBIC)).astype('f4')[...,None]/255
        c=c*(1-grey)+l*grey; c=c/np.maximum(blur,.05)*.5; Image.fromarray((np.clip(c,0,1)*255+.5).astype('u1')).save(f'{D}/{out}-c.webp',quality=90,method=6)
        m=np.asarray(op(n).convert('RGB').resize((size,size),Image.LANCZOS)).astype('f4'); m[...,2]=np.asarray(op(ao).convert('L').resize((size,size),Image.LANCZOS)); Image.fromarray(m.astype('u1')).save(f'{D}/{out}-n.webp',quality=92,method=6); print(out,os.path.getsize(f'{D}/{out}-c.webp'),os.path.getsize(f'{D}/{out}-n.webp'))
    rock('rock_05_2k_jpg/rock_05_diff_2k.jpg','rock_05_2k_jpg/rock_05_nor_2k.jpg','rock_05_2k_jpg/rock_05_ao_2k.jpg','rock-a',1024,.55)
    rock('sandstone_cracks_2k_jpg/sandstone_cracks_diff_2k.jpg','sandstone_cracks_2k_jpg/sandstone_cracks_nor_2k.jpg','sandstone_cracks_2k_jpg/sandstone_cracks_AO_2k.jpg','rock-b',1024,.75)
if 'wood' in what:
    A=os.environ['PACKS']+'/b/package/asset/Wood027_2K-JPG/Wood027_2K_'; c=np.asarray(Image.open(A+'Color.jpg').convert('L').resize((1024,1024),Image.LANCZOS)).astype('f4'); n=np.asarray(Image.open(A+'Normal.jpg').convert('RGB').resize((1024,1024),Image.LANCZOS)).astype('f4'); print('wood mean',c.mean(),c.std())
    n[...,2]=np.clip((c-c.mean())/max(c.std(),1)*42+128,0,255); Image.fromarray(n.astype('u1')).save(f'{D}/wood.webp',quality=88,method=5); print('wood',os.path.getsize(f'{D}/wood.webp'))   # slopes in r g, tone in b
if what-{'none'}: json.dump(meta,open(f'{D}/world.json','w'))
