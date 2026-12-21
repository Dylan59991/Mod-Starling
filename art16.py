import json,random,math
from pathlib import Path
from PIL import Image,ImageDraw,ImageFilter
a=Path('src/main/resources/assets/starling')
tex=a/'textures'
R=0xc62130;W=0xfff5e1;G=0xffb539;K=0x291e27;B=0x7f4428;S=0xf6a37c
shapes=[]
def b(x,y,z,w,h,d,c,p=0):L.append([x,y,z,w,h,d,c,p])
for c in [R,0x1e9044]:
 L=[];shapes.append(L)
 b(0,14,0,15,17,10,c);b(0,6,0,16,2,11,W);b(0,14,-5,2,14,1,W);b(0,13,0,16,3,11,K);b(0,13,-6,5,4,1,G);b(0,13,-6.6,3,2,1,K)
 b(0,26,0,12,10,11,S);b(0,31,0,15,3,14,W);b(0,33,0,13,3,12,c);b(1,35,0,10,2,11,c);b(4,36,0,8,2,8,c);b(8,34,0,4,4,4,W)
 b(0,25,-6.5,3,2,3,0xe57964)
 for s in [-1,1]:
  p=1 if s==1 else 2
  b(4*s,3,0,6,6,7,K,p);b(4*s,1.5,-2,6,3,7,K,p)
  b(10*s,19,0,5,5,9,W);b(10*s,15,0,5,9,7,c);b(10*s,11,0,6,3,8,W);b(10*s,9,0,5,4,6,K)
  b(3*s,27,-5.7,3,2,1,0xff280a);b(3*s,27,-6.25,1,1.5,.4,G);b(3*s,28.5,-6,5,1.3,1,W)
  if c==R:
   b(s*5,24,-5,2,6,3,W);b(s*2,24,-7,4,1.5,2,W)
   for j in range(3):b(s*(j*1.6+.8),21,-6,2,10-2*j,3,0xfff7f1-j*0x080604)
 if c==R:
  b(0,16,9,18,19,10,B)
  for x,col in [(-5,R),(0,G),(5,0x169552)]:
   b(x,27,9,5,7,6,col);b(x,27,9,1,7.3,6.3,G)
  for j in range(12):b(10,4+j*2,-4,2.4,2,2.4,[W,R][j%2])
  for j in range(6):b(13-3*math.cos(j*.63),27+3*math.sin(j*.63),-4,2.3,2.3,2.3,[W,R][j%2])
L=[];shapes.append(L);b(0,9,0,8,7,14,B);b(0,14,-6,7,6,7,B);b(0,13,-10,5,3,3,S);b(0,14,-12,2,2,2,R)
for s in [-1,1]:
 for z in [-5,5]:b(s*2.7,3.5,z,2,7,2,B,1 if s*z<0 else 2)
 b(s*2,15,-9.6,1,1.6,.5,K);b(s*3,19,-6,1,6,1,G);b(s*4,19,-6,3,1,1,G);b(s*5,20,-6,1,2,1,G)
L=[];shapes.append(L);b(0,5,0,10,10,10,R);b(0,5,0,2,10.3,10.3,G);b(0,5,0,10.3,10.3,2,G);b(0,11,0,5,2,2,G)
(a/'santa.json').write_text(json.dumps(shapes))
names=dict(zip('santa_hat santa_coat candy_cane xmas_gift xmas_essence santa_egg astral_cane'.split(),['Bonnet du Père Noël','Manteau du Père Noël','Canne de Noël','Cadeau mystère','Essence de Noël','Œuf du Père Noël','Canne astrale']))
for f in (a/'lang').glob('*.json'):
 d=json.loads(f.read_text());d.update({'item.starling.'+k:v for k,v in names.items()});d.update({'entity.starling.santa':'Père Noël','entity.starling.elf':'Lutin','entity.starling.reindeer':'Renne','entity.starling.falling_gift':'Cadeau explosif'});f.write_text(json.dumps(d,ensure_ascii=False))
for i,k in enumerate(names):
 im=Image.new('RGBA',(32,32));p=ImageDraw.Draw(im);red='#cb1f34';gold='#ffc23c';white='#fff5e3'
 def rect(x,y,u,v,col):p.rectangle((x,y,u,v),fill=col)
 if i==0:
  for j in range(17):rect(4+j//2,23-j,25-j//6,23-j,red)
  rect(4,20,25,22,'#841932');rect(2,23,27,28,white);rect(21,8,26,14,red);rect(24,13,29,18,white)
 if i==1:
  rect(2,5,29,17,red);rect(7,6,24,27,red);rect(14,6,17,28,white);rect(7,18,24,21,'#28192a');rect(13,17,18,22,gold);rect(14,18,17,21,'#401822');rect(7,26,24,28,white);rect(9,4,22,7,white)
 if i in (2,6):
  for j in range(23):rect(2+j,26-j,5+j,29-j,(white if j%6<3 else red if i==2 else '#884aff'))
  rect(23,3,28,7,white);rect(27,6,30,11,red if i==2 else gold);rect(25,11,29,14,white)
 if i==3:
  rect(4,11,27,28,red);rect(3,10,28,15,'#fe4341');rect(14,8,17,28,gold);rect(8,5,22,9,gold);rect(12,4,18,7,'#eb9022')
 if i==4:
  for j in range(6):
   z=j*math.pi/3;p.line((16,16,16+14*math.cos(z),16+14*math.sin(z)),fill='#75e6ff',width=3)
   for h in [-1,1]:p.line((16+8*math.cos(z),16+8*math.sin(z),16+12*math.cos(z+h*.4),16+12*math.sin(z+h*.4)),fill=white,width=2)
  rect(13,13,18,18,white)
 if i==5:
  for y in range(2,30):
   x=int((9+y*.12)*math.sqrt(1-((y-16)/14)**2));rect(16-x,y,16+x,y,white if y in (10,11,23,24) else red)
  rect(11,14,20,21,white);rect(14,16,17,19,gold)
 alpha=im.getchannel('A').filter(ImageFilter.MaxFilter(3));out=Image.new('RGBA',im.size,'#2b1326');out.putalpha(alpha);out.alpha_composite(im);out.save(tex/f'item/{k}.png')
 (a/f'models/item/{k}.json').write_text(json.dumps(dict(parent='minecraft:item/'+('handheld' if i in [2,6] else 'generated'),textures={'layer0':'starling:item/'+k})))
im=Image.new('RGBA',(64,32));p=ImageDraw.Draw(im)
rect(0,0,31,15,red);rect(0,8,31,10,white);rect(8,11,15,15,'#00000000');rect(16,16,55,31,red);rect(23,20,24,31,white);rect(16,27,39,29,'#25161b');rect(22,27,25,29,gold);rect(40,30,55,31,white)
im.save(tex/'models/armor/starling_160.png')
recipe=a.parent.parent/'data/starling/recipes/winter_present.json'
recipe.write_text(json.dumps(dict(type='minecraft:crafting_shaped',pattern=['EEE','ECE','EEE'],key={'E':{'item':'starling:xmas_essence'},'C':{'item':'minecraft:chest'}},result={'item':'starling:xmas_gift'})))
random.seed(17)
im=Image.new('RGB',(960,540),'#140e16');p=ImageDraw.Draw(im)
for j in range(520,1,-1):p.ellipse((520-j,300-j,520+j,300+j),fill=(int(153-j*.25),int(83-j*.13),25))
for x in [30,200,300,740,840]:
 rect(x,0,x+70,520,'#281825');rect(x+5,0,x+7,520,'#68412e');rect(x,344,x+70,359,'#6f3f21')
for i in range(140):
 x=random.randrange(960);y=random.randrange(540);rect(x,y,x+2,y+2,random.choice(['#f8ae43','#ffdb75']))
for j in range(3):p.ellipse((362-j*6,315-j*4,686+j*6,365+j*4),outline=gold,width=2)
im.filter(ImageFilter.GaussianBlur(2)).save(tex/'gui/vault.png')
for i,c in enumerate(['#c8d1de','#288bff','#bb53fc','#ffac18','#fc4920','#45f6ff','#de2632','#ff7912']):
 im=Image.new('RGBA',(128,124));p=ImageDraw.Draw(im)
 for y in range(94,8,-1):
  off=int(15*math.sqrt(max(0,1-((y-36)/27)**2))) if y<36 else 15
  rect(25-off,y,102+off,y,'#2c1923' if y%12 else '#140e15')
 rect(10,91,117,99,c);rect(10,95,117,96,white);rect(10,45,117,51,c)
 for x in [21,93]:
  rect(x,12,x+12,98,c);rect(x,12,x+2,95,white)
  for y in [22,44,82]:
   rect(x-3,y,x+15,y+12,c);rect(x+4,y+3,x+8,y+7,'#482120');rect(x+4,y+3,x+7,y+4,white)
 for r,col in [(24,c),(19,'#351c1a'),(14,c),(6,white)]:p.polygon([(64,49-r),(64+r,49),(64,49+r),(64-r,49)],fill=col)
 if i==6:rect(21,10,106,16,white)
 im.save(tex/f'gui/crate{i}.png')
from PIL import ImageColor
for i,c in enumerate(['#c8d1de','#288bff','#bb53fc','#ffac18','#fc4620','#45f6ff','#de2632','#ff7912']):
 rgb=ImageColor.getrgb(c)
 def tint(v):
  return tuple(int(min(255,k*v+max(0,(v-1)*120))) for k in rgb)
 for state in (0,1):
  im=Image.new('RGBA',(256,244));p=ImageDraw.Draw(im)
  def poly(x,col):p.polygon(x,fill=col)
  def bolt(x,y):
   rect(x-5,y-5,x+5,y+5,tint(.42));rect(x-4,y-4,x+3,y+3,tint(.94));rect(x-3,y-3,x+2,y-2,tint(1.7))
  for j in range(101,206):
   rect(22,j,200,j,tint(.18+(j%24)*.004) if i!=6 else '#6b1629')
   poly([(201,j),(237,j-23),(237,j-20),(201,j+3)],tint(.13))
  for x in [32,165]:
   rect(x,103,x+24,207,tint(.55));rect(x+3,103,x+21,207,tint(1.08));rect(x+3,116,x+5,204,white)
  for y in [103,193]:
   rect(20,y,201,y+15,tint(.87));rect(20,y,201,y+3,tint(1.45));rect(20,y+13,201,y+16,tint(.53))
   poly([(201,y),(236,y-23),(236,y-7),(201,y+16)],tint(.68))
   for x in [44,178]:bolt(x,y+8)
  for y in range(103):
   if y<40:continue
   v=round((103-y)*state*.32)
   end=y-40*state
   x=22+v
   rect(x,end,200+v,end+2,tint(.22+(103-y)*.003))
   for f in [10,143]:
    rect(x+f,end,x+f+24,end+2,tint(1.14-(y-40)*.006));rect(x+f,end,x+f+3,end+2,tint(1.54))
   poly([(201+v,end),(237+v,end-21),(237+v,end-19),(201+v,end+2)],tint(.28))
  if not state:
   poly([(22,40),(57,21),(237,21),(201,40)],tint(.55))
   for x in [32,165]:poly([(x,40),(x+34,21),(x+58,21),(x+24,40)],tint(1.3))
  else:
   rect(23,65,200,101,tint(.32));rect(23,96,200,102,white)
   gl=Image.new('RGBA',im.size);q=ImageDraw.Draw(gl)
   q.ellipse((35,35,195,135),tint(1.3));im=Image.alpha_composite(im,gl.filter(ImageFilter.GaussianBlur(26)));p=ImageDraw.Draw(im)
  rect(21,40-40*state,201+20*state,44-40*state,tint(1.5))
  for r,col in [(39,tint(.5)),(35,tint(1.32)),(29,tint(.85)),(25,'#28141f')]:poly([(111,108-r),(111+r,108),(111,108+r),(111-r,108)],col)
  poly([(111+math.sin(j*math.pi/5)*(20 if j%2==0 else 9),108-math.cos(j*math.pi/5)*(20 if j%2==0 else 9)) for j in range(10)],white if i==6 else tint(1.4))
  im.save(tex/('gui/'+('open' if state else 'crate')+str(i)+'.png'))
for k in range(1,6):
 model=a/f'models/item/prestige_egg_{k}.json'
 source=['mystery','christmas','haunted','spring','divine'][k-1]
 im=Image.open(tex/f'item/{source}_egg.png').convert('RGBA').resize((64,64),Image.Resampling.NEAREST);p=ImageDraw.Draw(im)
 p.polygon([(12,6),(23,13),(32,1),(41,13),(52,6),(48,20),(16,20)],fill='#ffc434',outline='#512317',width=2)
 for j in range(k):rect(30-(k-1)*3+j*6,14,33-(k-1)*3+j*6,17,'#6824ad')
 im.save(tex/f'item/prestige_egg_{k}.png')
 model.write_text(json.dumps(dict(parent="minecraft:item/generated",textures={"layer0":f'starling:item/prestige_egg_{k}'})))
