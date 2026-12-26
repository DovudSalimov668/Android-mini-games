# Slims characters made by other people for the page: no animations, no face shapes, only pictures that are used, and those smaller.
# python3 cast.py scratch page/data      reads SRC below from scratch, writes data/cast/NAME.png (a GLB inside a PNG) and data/cast.json
import sys,json,struct,io,os
from PIL import Image
sys.argv[1:1]=[] ; S,D=sys.argv[1],sys.argv[2]
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'pack.py')).read().split('def heights')[0].replace("S,D=sys.argv[1],sys.argv[2]; what","what"))
L='npm/a/package/library/lowpoly/';T='models/t/'
QUAT='Quaternius, CC0';KEN='Kenney, CC0'
# name, file, what it is called, group, by whom, options
SRC=[('suit',T+'female.glb','Woman in a suit','People','Microsoft Rocketbox, MIT',{}),('boss',T+'male.glb','Man in a suit','People','Microsoft Rocketbox, MIT',{}),('ren',T+'guy.vrm','Ren','People','made with VRoid Studio, free to share',{}),
('scout',L+'adventurer.glb','Scout','People',QUAT,{}),('ranger',L+'hooded_adventurer.glb','Ranger','People',QUAT,{}),('king',L+'monarch.glb','King','People',QUAT,{}),('hero',L+'rogue.glb','Hero','People',QUAT,{}),('pirate',L+'pirate.glb','Pirate','People',QUAT,{}),('archer',T+'archer/archer.glb','Archer','People',KEN,{}),
('fox',T+'fox.glb','Fox','Animals','PixelMannen, tomkranis, AsoboStudio and scurest, CC BY 4.0',{}),('wolf',L+'wolf.glb','Wolf','Animals',QUAT,{}),('husky',L+'husky.glb','Husky','Animals',QUAT,{}),('shiba',L+'shiba.glb','Shiba','Animals',QUAT,{}),('pug',L+'pug.glb','Pug','Animals',QUAT,{}),('stag',L+'stag.glb','Stag','Animals',QUAT,{}),('deer',L+'deer.glb','Deer','Animals',QUAT,{}),('frog',L+'frog.glb','Frog','Animals',QUAT,{'as':'toy'}),
('ninja',L+'ninja_brute.glb','Ninja','Creatures',QUAT,{}),('bones',L+'skeleton_crew.glb','Bones','Creatures',QUAT,{}),('zombie',L+'zombie.glb','Zombie','Creatures',QUAT,{}),('frognaut',L+'astronaut.glb','Space frog','Creatures',QUAT,{}),('dragon',L+'dragon.glb','Dragon','Creatures',QUAT,{}),('dino',L+'dino.glb','Dino','Creatures',QUAT,{}),('trex',L+'trex.glb','T-Rex','Creatures',QUAT,{}),('demon',L+'demon.glb','Demon','Creatures',QUAT,{}),('mushroom',L+'mushroom_king.glb','Mushroom king','Creatures',QUAT,{}),('alien',L+'alien_big.glb','Alien','Creatures',QUAT,{}),('robot',L+'robot_large.glb','Robot','Creatures',QUAT,{}),('dummy',T+'mannequin.glb','Dummy','Creatures',QUAT,{}),('car',T+'car/car.glb','Little car','Creatures',KEN,{})]
def slim(path,side):
    b=open(path,'rb').read();n=struct.unpack('<I',b[12:16])[0];j=json.loads(b[20:20+n]);B=b[20+n+8:];j.pop('animations',None);A,V=j['accessors'],j['bufferViews'];use={};views={};out=bytearray();NV=[];NA=[]
    def view(i):
        if i in views:return views[i]
        v=dict(V[i]);x=(v.get('extensions')or{});k=next((k for k in x if k.endswith('meshopt_compression')),None)
        while len(out)%4:out.append(0)
        if k:
            e=dict(x[k]);o=e.get('byteOffset',0);d=B[o:o+e['byteLength']];e['byteOffset']=len(out);e['buffer']=0;v['extensions']={k:e};v['buffer']=1;v['byteOffset']=0
        else:
            o=v.get('byteOffset',0);d=B[o:o+v['byteLength']];v['byteOffset']=len(out)
        out.extend(d);NV.append(v);views[i]=len(NV)-1;return views[i]
    def acc(i):
        if i in use:return use[i]
        a=dict(A[i])
        if 'bufferView' in a:a['bufferView']=view(a['bufferView'])
        if 'sparse' in a:
            s=json.loads(json.dumps(a['sparse']));s['indices']['bufferView']=view(s['indices']['bufferView']);s['values']['bufferView']=view(s['values']['bufferView']);a['sparse']=s
        NA.append(a);use[i]=len(NA)-1;return use[i]
    for m in j['meshes']:
        m.pop('weights',None);m.pop('extras',None)
        for p in m['primitives']:
            p.pop('targets',None);p.pop('extras',None);p['attributes']={k:acc(v) for k,v in p['attributes'].items() if k in('POSITION','NORMAL','TEXCOORD_0','COLOR_0','JOINTS_0','WEIGHTS_0','JOINTS_1','WEIGHTS_1')}
            if 'indices' in p:p['indices']=acc(p['indices'])
    for s in j.get('skins',[]):
        if 'inverseBindMatrices' in s:s['inverseBindMatrices']=acc(s['inverseBindMatrices'])
    for nd in j['nodes']:
        nd.pop('extras',None);nd.pop('weights',None)
    tex=j.get('textures',[]);im=j.get('images',[]);keep={};NI=[];NT=[]
    def pic(t,s):
        x=tex[t['index']];i=((x.get('extensions')or{}).get('EXT_texture_webp')or{}).get('source',x.get('source'));key=(i,s)
        if key not in keep:
            v=V[im[i]['bufferView']] if 'bufferView' in im[i] else None;p=Image.open(io.BytesIO(B[v.get('byteOffset',0):v.get('byteOffset',0)+v['byteLength']]) if v else os.path.join(os.path.dirname(path),os.path.basename(im[i]['uri'])));p.load();p=p.convert('RGBA' if 'A' in p.getbands() or p.mode=='P' and 'transparency' in p.info else 'RGB');k=min(1,s/max(p.size))
            if k<1:p=p.resize((max(1,round(p.width*k)),max(1,round(p.height*k))),Image.LANCZOS)
            f=io.BytesIO();small=max(p.size)<=256 and len(p.getcolors(4096) or range(5000))<4000;p.save(f,'WEBP',**({'lossless':True,'exact':True} if small else {'quality':84,'method':6,'alpha_quality':90}))
            while len(out)%4:out.append(0)
            NV.append({'buffer':0,'byteOffset':len(out),'byteLength':len(f.getvalue())});out.extend(f.getvalue());NI.append({'mimeType':'image/webp','bufferView':len(NV)-1});NT.append({'source':len(NI)-1});keep[key]=len(NT)-1
        return {**{k:v for k,v in t.items() if k!='index'},'index':keep[key]}
    for m in j.get('materials',[]):
        m.pop('extras',None);m.pop('occlusionTexture',None);p=m.get('pbrMetallicRoughness',{});g=(m.get('extensions')or{}).get('KHR_materials_pbrSpecularGlossiness')
        if g:
            g.pop('specularGlossinessTexture',None)
            if 'diffuseTexture' in g:g['diffuseTexture']=pic(g['diffuseTexture'],side)
        for k,s in(('baseColorTexture',side),('metallicRoughnessTexture',side//2)):
            if k in p:p[k]=pic(p[k],s)
        for k in('normalTexture','emissiveTexture'):
            if k in m:m[k]=pic(m[k],side//2)
    j['accessors']=NA;j['bufferViews']=NV
    if NI:j['images']=NI;j['textures']=NT
    else:j.pop('images',None);j.pop('textures',None)
    j.pop('samplers',None);j.pop('extras',None);x=(j.get('extensions')or{}).get('VRM')
    if x:
        for k in('blendShapeMaster','secondaryAnimation','firstPerson'):x.pop(k,None)
        for q in x.get('materialProperties',[]):q['textureProperties']={}
        x.get('meta',{}).pop('texture',None)
    while len(out)%4:out.append(0)
    j['buffers']=[{'byteLength':len(out)}]+([{'byteLength':1<<30,'extensions':{'EXT_meshopt_compression':{'fallback':True}}}] if any((v.get('extensions')) for v in NV) else [])
    J=json.dumps(j,separators=(',',':'),ensure_ascii=False).encode();J+=b' '*(-len(J)%4);return struct.pack('<4sII',b'glTF',2,12+8+len(J)+8+len(out))+struct.pack('<I4s',len(J),b'JSON')+J+struct.pack('<I4s',len(out),b'BIN\0')+bytes(out)
os.makedirs(D+'/cast',exist_ok=True);C=[];total=0
for name,f,title,group,by,opt in SRC:
    g=slim(os.path.join(S,f),1024 if name in('suit','boss','ren') else 512);png(f'{D}/cast/{name}.png',g);total+=os.path.getsize(f'{D}/cast/{name}.png');open(f'{S}/cast_{name}.glb','wb').write(g);C.append({'id':name,'name':title,'group':group,'by':by,'n':len(g),**({'opt':opt} if opt else {})})
json.dump(C,open(D+'/cast.json','w'),separators=(',',':'),ensure_ascii=False);print(len(C),'characters',round(total/1e6,2),'MB')
