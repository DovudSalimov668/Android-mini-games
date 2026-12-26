# All the pictures of cards.js on one sheet: python3 cards.py folder ../page/data
import sys,glob
from PIL import Image
F=sorted(glob.glob(sys.argv[1]+'/[0-9][0-9].png'));W,H,C=160,200,8;S=Image.new('RGB',(C*W,-(-len(F)//C)*H))
for i,f in enumerate(F): S.paste(Image.open(f).convert('RGB').resize((W,H),Image.LANCZOS),((i%C)*W,(i//C)*H))
S.save(sys.argv[2]+'/cards.webp',quality=82,method=6);print(len(F),S.size)
