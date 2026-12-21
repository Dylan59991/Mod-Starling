import json,math,random
from pathlib import Path
path=Path('src/main/resources/assets/starling/santa.json')
old=json.loads(path.read_text())
random.seed(26)
L=[]
R=0xbd1524;red=0xd31c2b;dark=0x8c0c1a;fold=0x9f1122;trim=0xfff1de;w=0xfff9ea;shade=0xdacdc9;k=0x2d1c24;boot=0x41232a;gold=0xffac20;hi=0xffdf70;skin=0xc16b4e;face=0xea9b77
def b(x,y,z,a,h,d,c,part=0):L.append([round(x,3),round(y,3),round(z,3),a,h,d,c,part])
def ring(x,y,z,a,h,d,c,part=0,cut=2):
 b(x,y,z,a-cut*2,h,d,c,part)
 b(x,y,z,a,h-.08,d-cut*2,c,part)
for s in [-1,1]:
 p=1 if s<0 else 2
 x=7*s
 b(x,10,0,10,18,11,boot,p);b(x,12,0,11,3,12,k,p)
 b(x,4,-2,11,6,16,boot,p);b(x,1.3,-2,11.4,2.6,16.3,0x211620,p);b(x,6,-6,10,3,7,0x512d2e,p)
 b(x,10,-6,3,2,1,0x985230,p)
# coat and flared fur tails
ring(0,39,0,30,19,19,R)
ring(0,28,0,32,14,21,dark)
for j in range(6):
 y=25-j*2.35;span=15+j*.78;gap=1+j*.94
 b(0,y,5,span*2,3,13,[R,fold,dark][j%3])
 for s in (-1,1):
  b(s*(span+gap)/2,y,-4,span-gap,3,12,fold if j%2 else R)
  b(s*gap,y,-10.25,2.6,2.8,2.3,trim if j%2 else w)
  b(s*(span-2),y,-9.9,1.8,2.7,.7,dark)
  b(s*(span-5),y,-10,2.6,2.5,.7,red)
for s in (-1,1):
 for j in range(6):
  b(s*(6.9+j*2.32),12.8-j*.4,-4,2.8,3.8,13.4,trim if j%2 else shade)
 b(s*18,10,4,4,4,14,shade)
 b(s*13,41,-9.5,2.4,11,1.7,fold)
 b(s*7.7,39,-9.6,3,14,1.5,red)
b(0,10,10,33,4,4,trim);b(0,39,-10,4,14,2,trim)
ring(0,29,0,34,6,23,0x311e21)
b(0,29,-11.8,12,7.8,1.9,0xc4791d);b(0,29,-12.9,10,6.6,1,gold);b(0,29,-13.5,7,4.2,1,k);b(2,29,-14.2,4,1.15,1,hi)
for s in [-1,1]:
 b(10*s,29,-11.7,1.8,6.4,1.4,boot)
 b(13*s,29,-11.7,1.2,1.2,.9,gold)
# arms with fur, mittens
for s in [-1,1]:
 p=3 if s==-1 else 4
 for j in range(5):
  b(s*(17+j*1.35),46-j*3.4,-j*(2.25 if s==1 else 1.15),11.2,6,13,[dark,R,red,R,fold][j],p)
 for j in range(4):
  b(s*(13+j*3),49-j*.98,-1,4,4.9,16,trim if j%2 else w,p)
 z=-12 if s==1 else -6
 ring(s*23,30,z,14,6,15,shade,p)
 for j in range(5):b(s*(17.8+j*2.6),30.5-j*.42,z-6.8,3.1,5.6,2.8,trim if j%2 else w,p)
 b(23*s,24,z-1,10,9,10,boot,p);b(18*s,25,z-4,4,6,6,0x562b23,p)
 for j in range(4):b(s*(20+j*2.3),23.5,z-6.4,2.18,5,2.6,k if j%2 else boot,p)
# candy cane comes out of the fist
for j in range(19):
 y=9+3*j
 if 20<=y<=28:continue
 x=23+(y-24)*.124
 ring(x,y,-14,5,3.12,5,w if j%2 else red,4,.65)
for j in range(1,17):
 ang=j*math.pi/16
 x=36-8*math.cos(ang);y=63+8*math.sin(ang)
 b(x,y,-14,4.45,4.45,5,[red,w][((j+2)//2)%2],4)
b(44,61,-14,4.5,3,5,w,4)
# ruff
for s in [-1,1]:
 for j in range(4):b(s*(6+j*2.9),47+j*.68,-8.6+j,4.2,6,5.8,[trim,w,shade,trim][j],0)
# cheeks, sockets, narrow red eyes, low brows
ring(0,57,-3,24,17,20,skin,5)
b(0,57,-12,20,15,3,face,5)
for s in (-1,1):
 b(11.9*s,57,-6,3,6,4,face,5);b(12*s,57,-8,2,3,1,skin,5)
 b(10*s,55,-11.8,3.3,13,5,shade,5)
 b(11*s,60,-10,3,5,5,trim,5)
 b(5*s,59,-13.6,7.3,5.7,1.6,0x60262a,5)
 b(5*s,58.4,-14.6,5.7,3.8,.7,0xff2509,6)
 b(4.5*s,58.4,-15,2.6,3.2,.3,0xff932d,6)
 b(4.5*s,58.4,-15.2,1.3,2.8,.2,0xffefa0,6)
 b(5.3*s,56.2,-14,7,1.45,2,skin,5)
 for j in range(4):
  b(s*(2.3+2*j),60.3+j*.62,-15.15,2.6,2.3,2.6,w if j%2 else trim,5)
b(0,53,-15,10,4,2,0x3d1c20,5);b(0,52,-16,5,1.3,1,0x85352a,5)
b(0,57,-15,4,6,3,skin,5);b(0,55.8,-16.8,5.7,3.9,4,face,5)
# beard narrows to a point, layered locks
for j in range(-5,6):
 t=abs(j);lo=35+t*2+random.randrange(3)
 b(j*1.92,(lo+51)/2,-14.5+t*.61,2.35,51-lo,5,[trim,shade,0xf2e5df][j%3],5)
 b(j*1.92,(lo+53)/2,-17+t*.62,1.75,49-lo,1.4,[w,trim,0xeee0db][j%3],5)
for s in [-1,1]:
 for j in range(5):b(s*(1.55+j*1.92),54.15-j*.55,-17.2+.49*j,2.9,2.55+j*.37,3.2,w,5)
# hat
ring(0,64,-3,28,5,24,shade,5)
for j in range(-5,6):b(j*2.34,64+abs(j)*.22,-14,2.7,4.6,3,trim if j%2 else w,5)
for j in range(5):ring(-j*1.45,67.5+j*1.9,-2+j*.4,25-j*3,3,21-j*2,[red,R,fold,R,red][j],5)
for j in range(5):b(-9-1.6*j,75-1.65*j,0,7-j*.6,5,9-j,fold if j%2 else R,5)
ring(-16,66,0,7,7,7,w,5,1)
# bulging sack with tiers of gifts
for j in range(9):ring(-7,19+j*4,17,44-abs(4-j)*3,5,28-abs(j-4)*2,[0x69362a,0x864826,0x804222][j%3],0,4)
for s in [-1,1]:
 b(s*12,43,9,3,17,9,0x562e20)
 for j in range(5):b(-7+s*(22-abs(2-j)*1.5),28+j*4,16,2.6,4.5,7,0x985125)
for x,y,z,d,c in [(-19,56,14,13,0x117d50),(-10,62,20,12,red),(5,54,15,12,0x15844f),(-21,62,24,9,R),(8,58,22,8,0x9844c8)]:
 b(x,y,z,d,d,d,c);b(x,y,z,2,d+.5,d+.5,gold);b(x,y,z,d+.5,d+.5,2,gold);b(x,y,z,d+.3,1.6,d+.3,gold)
 for s in [-1,1]:b(x+s*1.5,y+d/2+1,z,2.5,2,3,hi)
old[0]=L
path.write_text(json.dumps(old))
print(len(L))
