const fs=require('fs'),{createCanvas,loadImage}=require('@napi-rs/canvas')
const assets='src/main/resources/assets/starling/',path=assets+'textures/',gui=path+'gui/pets/'
const roster=fs.readFileSync('roster.txt','utf8').trim().split('\n').map(l=>l.split('|'))
const rgb=c=>[c>>16&255,c>>8&255,c&255]
const tint=(c,v)=>rgb(c).reduce((a,b)=>a*256+Math.min(255,Math.round(v*b)),0)
let seed=984
function rand(){seed=seed*16807%2147483647;return seed/2147483647}
function model(index){
 const [name,f,r,k,...cols]=roster[index], [A,B,C]=cols.map(c=>parseInt(c,16)),N=0x1b1530,W=0xfffaff,G=0xffc239,L=tint(A,1.14),D=tint(A,.75),ice=0x9fe5ff
 let boxes=[],b=(x,y,z,w,h,d,c,part=0)=>boxes.push([x,y,z,w,h,d,c,part]),both=fn=>{fn(-1);fn(1)},one=(...args)=>args.includes(f)
 let h=8,head=8,hw=8,hd=7,z=-4
 function jewel(y,Z,c=C){b(0,y,Z,2,2,.75,c);b(-.45,y+.42,Z-.44,.72,.72,.22,W)}
 function legs(len=4,x=2.6,Z=-3,Z2=3,col=A,toes=B){
  both(s=>{for(let zz of [Z,Z2]){let i=s*(zz<0?1:-1)<0?1:2;b(s*x,len/2+.5,zz,2.4,len,2.65,col,i);b(s*x,1,zz-.4,2.55,1.6,3,toes,i)}})
 }
 function eyes(y,Z,x=2.38,col=N,w=1.45,t=1.85){
  both(s=>{b(s*x,y,Z,w,t,.45,col);b(s*x-.22,y+t*.29,Z-.26,.55,.55,.16,W)})
 }
 function wings(Y,Z,col=B,feather=A,dragon=false){
  both(s=>{let p=s<0?3:4
   for(let j=0;j<7;j++){
    let length=dragon?[3,5,7,9,10,8,7][j]:[6,7,7,6,6,5,4][j],top=Y+j*(dragon?1.12:.9)
    b(s*(3+j*1.52),top-length/2,Z+j*.5,1.65,length,1.2,tint(feather,.8+.065*j),p)
    b(s*(3+j*1.52),top-.98,Z+j*.5-.4,1.7,dragon?1.6:2.55,1.36,col,p)
    if(dragon&&j%3===0)b(s*(3+j*1.52),top-length/2,Z+j*.5-.69,.8,length+.45,.82,A,p)
    if(!dragon)b(s*(3+j*1.52),top-length+.55,Z+j*.5-.16,1.5,1.4,1.16,tint(feather,.64),p)
   }
   if(dragon)b(s*12.3,Y+6.6,Z+3,1,2.55,1,C,p)
  })
 }
 if(one('golem')){
  b(0,8,0,8.85,9,4.9,A);b(0,11,0,9,4,5.9,B)
  both(s=>{b(s*2.7,2.45,0,4.35,5,4.5,A,s<0?1:2);b(s*2.7,1,-.8,4.55,2,5.2,B);b(s*7,8,0,4.3,9,5,A);b(s*7,11,0,4.9,4,5.6,B);b(s*7,4.2,-.25,4.6,3.8,5.5,tint(D,.75));b(s*7,13.4,0,2.8,1,3.7,C)})
  b(0,15,0,7,6.6,6,A);b(0,16.3,-.6,7.6,1.3,6.7,B);b(-1,18.65,0,4.8,1.1,4,C)
  both(s=>{b(s*1.75,15.2,-3.18,2.3,.96,.46,N);b(s*1.5,15.2,-3.53,1.25,1,.25,index===6?0xffef9c:C)})
  b(0,9,-3.2,4,4,1.4,tint(C,.7));b(0,9.5,-4,3.3,3,1,C);jewel(9.8,-4.45,tint(C,1.18));head=18.9
 }else if(one('bird','griffin','bat')){
  b(0,7,0,5.8,7,5,A);b(0,6,-1.7,4.6,5,2,tint(A,1.21));b(0,11,-1.6,6.7,6,6,one('bat')?A:B)
  if(one('griffin'))legs(4,2,-1,4)
  else both(s=>{b(s*1.65,2.4,0,1.1,4,1.2,C);b(s*1.65,.8,-1,2.4,1,3.6,C)})
  eyes(11,-4.7,1.94,one('bat')?C:N)
  b(0,9.9,-5.7,2.2,1.8,2.6,one('bat')?D:index===1?G:C)
  b(0,9.2,-6.8,2,1,1.3,one('bat')?N:0xf19622)
  wings(10,0,one('bat')?A:tint(A,1.22),one('bat')?B:A,one('bat'))
  if(one('bat'))both(s=>b(2.5*s,15,-1.5,2,4,2,A))
  else for(let j=-1;j<2;j++)b(j*1.8,5,4.8,1.8,1.75,7-Math.abs(j)*2,B)
  if(index===1||index===57)for(let s of [-1,0,1])b(s*1.65,14.6,-1,1.55,4-Math.abs(s)*1.5,2,A)
  head=14
 }else if(one('ghost','squid','bee','pumpkin','owl','duck')){
  let bee=one('bee'),duck=one('duck'),owl=one('owl')
  head=duck?11:12
  b(0,7,0,10,9,bee?12:9,A);if(bee)for(let j of [-1,3])b(0,7,j,10.2,9.3,2,B)
  if(duck||owl){b(0,4,1,9,6,10,A);b(0,5,-4.4,6,5,1,B)
  both(s=>{b(s*2.4,.75,-.4,2.8,1.25,4,0xf59029);b(s*5,5,.9,2,5,5,D);if(owl){b(s*2.5,8,-4.57,4.1,4.5,1,B);b(s*3,11.8,0,3,2.2,4,A)}})
  b(0,6.6,-5.6,duck?4.6:2,2,2.8,0xff9827);if(duck)b(0,12,0,2,2,3,L)}
  if(bee)both(s=>{b(s*4,12,0,6,1,5,ice,3+(s>0?1:0));b(s*2.4,12,-4,.8,3,1,B);b(s*2.4,13.5,-4,2,1.4,1.5,C);for(let z of [-3,0,3])b(s*3.1,2,z,1.3,2.7,1.4,B)})
  if(one('squid','ghost'))for(let j=0;j<8;j++){let v=j*Math.PI/4;b(3.5*Math.cos(v),1.9,3.5*Math.sin(v),2.1,j%2?4:2.7,2,tint(A,.84+.06*(j%3)),j%2+1)}
  if(one('pumpkin')){for(let j=-4;j<=4;j+=2)b(j,7,-4.6,1.7,8.5,.65,L);b(0,11.9,0,14,1.4,12,N);b(0,14,0,8,4,7,B);b(0,13,0,8.3,1,7.3,G);b(1,16,0,5,2.8,5,B);b(3,18,0,3.2,2.1,3,B);b(0,5,-5.15,6,1,.55,N);both(s=>b(s*2.5,5.9,-5.15,1,1,.55,N))}
  eyes(8.35,bee?-6.08:owl?-5.25:-5.05,2.68,N,1.7,2.35)
  if(!duck&&!owl)both(s=>b(s*3.38,6.7,bee?-6.1:-4.95,1.7,.64,.65,0xfe93af))
 }else if(one('snake')){
  b(0,2,1,10,3.8,9,A);b(-1,4,2,7,3,6,B);b(0,7,1,4,6,3.8,A);b(0,11,-1,8,6,7,A);b(0,9,-4,7,2,4,B);b(0,8.5,-7,.6,.45,3,0xfc4465);eyes(11,-4.55,2.6,N);jewel(12.8,-4.6);head=14
  both(s=>b(4*s,9,1,2.5,8,2,B))
 }else if(one('turtle','frog','axolotl','spider','hog')){
   let frog=one('frog'),spider=one('spider'),axo=one('axolotl')
   b(0,4,1,10,5,10,one('hog')?D:B);b(0,6.4,1,8,3,8,B);b(0,5,-5,9,5,5,A)
   if(!spider)legs(2.5,4,-3,4,A,A)
   else both(s=>{for(let j=0;j<4;j++){b(s*6,5,j*2.6-4,5,1.4,1.6,A);b(s*8,3,j*2.6-4,1.35,5,1.55,D,(j%2)+1)}})
   if(frog)both(s=>b(s*3,8,-5.5,3.3,3,4,A))
   eyes(frog?8:5.5,-7.6,2.8,spider?C:N)
   if(spider)eyes(5.5,-7.6,1,C,1,1.4)
   if(axo){both(s=>{for(let j=-1;j<=1;j++){b(s*5.7,5+j*2,-5.3,3,1,1,C);b(s*7,5+j*2.6,-5.3,1.5,1.6,1.4,L)}});b(0,4,9,2,4,8,A)}
   else if(one('hog')){for(let i=-1;i<=1;i++)for(let j=-1;j<=1;j++)b(i*2.7,8,j*3+1,2.1,3.8,2.5,C);b(0,4.2,-8,2,1.6,1.7,N)}
   else if(!frog&&!spider)for(let j=-1;j<=1;j++){b(j*2.7,8.3,j,2.8,1.5,3,C);b(j*2.7,9,j,1.25,1,1,0xffefbc)}
   else b(0,4.35,-7.8,3,.6,.4,D)
   head=8
 }else{
   let dragon=one('dragon'),rabbit=one('rabbit'),cat=one('cat'),horse=one('pegasus','deer'),wool=one('sheep')
   head=horse?15:13
   let mid=head-4
   legs(horse?6:4,2.45,-2.4,4,A,one('cow','deer')?D:B)
   b(0,mid-3,1,7,6,10,A);b(0,mid-3,-2.8,5.4,5.5,3,one('panda')?A:B)
   if(wool)b(0,6,1,9.5,8,11,A)
   b(0,mid,-4,8.6,8,7,wool?B:A)
   both(s=>{
    if(one('panda')){b(s*2.55,mid,-7.54,2.9,3.2,.7,index===13?C:B);b(s*3.3,head,-4,2.7,2.8,2.7,B)}
    else if(one('dog','pig','cow','sheep'))b(s*4.5,head-2,-3.5,2,one('dog')?4.7:2.6,3,wool?B:D)
    else {
     const len=rabbit?6.6:3.5
     b(s*2.9,head+len/2-.65,-4.6,2.24,len,2,dragon?B:A)
     b(s*2.9,head+len/2,-5.65,1.15,len-1,.36,dragon?C:one('fox','wolf')?B:0xff9faa)
     if(dragon||rabbit)b(s*3.35,head+len-.6,-3.92,1.65,1.9,2,dragon?C:L)
    }
    if(one('deer','cow')){b(s*3.9,head+1,-2,1.2,5,1.35,0x854224);b(s*5.3,head+2,-2,3.4,1.25,1.35,0xc17b3a);if(horse)b(s*6.5,head+3.1,-2,1.2,3,1.2,0xf9cb79)}
    if(one('wolf','fox','kitsune')){b(s*3.22,mid-2.25,-7.56,2,2.63,.65,B);b(s*2.5,mid+1.4,-7.6,1.8,.52,.45,L)}
   })
   let Z=one('panda')?-8:-7.68
   eyes(mid+.22,Z,2.46,dragon||cat?C:N,1.34,1.82)
   b(0,mid-2,-8.25,cat?3.5:4.7,2.6,horse||dragon?4:2.45,one('pig','cow')?C:dragon?D:one('panda')?W:B)
   b(0,mid-1.42,horse||dragon?-10.36:-9.55,rabbit?1.1:1.75,.91,.66,index===50?C:cat||rabbit?0xf78e9c:N)
   if(one('wolf','fox','kitsune','dragon'))jewel(head-1,-7.72)
   if(one('wolf','dog','cat','dragon')){b(0,mid-4,-3,6.7,1.3,5.3,C);b(0,mid-4.7,-5.75,1.75,1.65,1,G)}
   if(one('kitsune','fox','wolf','dragon','cat','dog','pegasus')){
    for(let i=one('kitsune')?-2:0;i<=(one('kitsune')?2:0);i++)for(let j=0;j<4;j++){
     let size=cat||dragon?1.95:j===3?2.45:3.6
     b(i*(j+1)*1.25,mid-3+j*1.74-Math.abs(i),6+j*1.9,size,size+.55,2.86,j===3?B:j===2?L:A,5)
    }
   }else b(0,mid-2,6,3,3,2,B)
   if(dragon||one('pegasus'))wings(mid+.3,1,dragon?D:B,dragon?B:A,dragon)
 }
 if(index>=50&&index<60){b(0,head-7.5,-4,9.2,1.4,7.85,0xc52c41);b(-2,head-9,-8.32,2.5,4,1,0xc52c41);b(-2,head-10.75,-8.34,2.5,1.3,1,W)
 if([51,52,53,56].includes(index)){b(0,head+.35,-2,9.3,1.7,8.1,W);b(0,head+2,-2,7,3,6,0xe9314a);b(2,head+4,-2,4,1.8,3,0xe9314a);b(4,head+4,-2,2,2,2,W)}}
 if(index>=70||index===10){let y=head,x=-2.7;for(let s of [-1,1]){b(x+s*1.5,y,-6,1.8,1.8,1.6,0xff73ab);b(x,y+1.5*s,-6,1.8,1.8,1.6,0xff9ad6)}b(x,y,-6.35,2,2,2,0xffeb69)}
 if(+r>=4&&index!==59){b(0,head+.2,-5.7,4.6,.8,1,G);for(let j=-1;j<2;j++)b(j*1.95,head+.8,-5.7,1.02,j===0?2.55:1.65,1,G);jewel(head+.5,-6.4,C)}
 return boxes
}
const all=roster.map((_,i)=>model(i))
fs.writeFileSync(assets+'companions.json',JSON.stringify(all))
function png(canvas,file){fs.writeFileSync(file,canvas.toBuffer('image/png'))}
const u=.54,v=Math.sqrt(1-u*u),m=.34,n=Math.sqrt(1-m*m)
function portrait(boxes){
 const size=256,can=createCanvas(size,size),ctx=can.getContext('2d')
 let im=ctx.createImageData(size,size),depth=new Float32Array(size**2).fill(-1e5)
 const proj=(x,y,z)=>[x*v+z*u,-n*y+m*(x*u-z*v),n*(x*u-z*v)+m*y]
 const pts=boxes.flatMap(([x,y,z,w,h,d])=>[proj(x-w/2,y,z-d/2),proj(x+w/2,y,z+d/2),proj(x+w/2,y-h/2,z-d/2),proj(x-w/2,y+h/2,z+d/2)])
 let min=k=>Math.min(...pts.map(p=>p[k])),max=k=>Math.max(...pts.map(p=>p[k]))
 const S=236/Math.max(max(0)-min(0),max(1)-min(1)),X=128-S*(max(0)+min(0))/2,Y=128-S*(max(1)+min(1))/2
 for(let [x,y,z,w,h,d,c] of boxes){
  const center=proj(x,y,z),xx=X+S*center[0],yy=Y+S*center[1],r=Math.max(w+h+d,1)*S*.6
  for(let j=Math.max(0,Math.floor(yy-r));j<=Math.min(255,yy+r);j++)for(let i=Math.max(0,Math.floor(xx-r));i<=Math.min(255,xx+r);i++){
   const a=(i-xx)/S,b=(j-yy)/S,ox=a*v+b*m*u,oy=-n*b,oz=u*a-b*m*v
   const tx=(w/2-ox)/(n*u),ty=(h/2-oy)/m,tz=(d/2+oz)/(n*v),t=Math.min(tx,ty,tz),l=i+size*j
   if(t+center[2]<=depth[l]||t<Math.max((-w/2-ox)/(n*u),(-h/2-oy)/m,(oz-d/2)/(n*v)))continue
   depth[l]=t+center[2]
   const f=Math.floor((ox+t*n*u+w/2)*1.5),g=Math.floor((oy+t*m+h/2)*1.5),k=Math.floor((oz-t*n*v+d/2)*1.5)
   let shade=(t===ty?1.13:t===tx?.78:.97)*(.95+.099*Math.abs(Math.sin(23*f+143*g+87*k+328.2)*7891%1))
   let col=tint(c,shade)
   im.data[l*4]=col>>16;im.data[l*4+1]=(col>>8)&255;im.data[l*4+2]=col&255;im.data[l*4+3]=255
  }
 }
 ctx.putImageData(im,0,0);return can
}
let sheet=createCanvas(1280,1024),g=sheet.getContext('2d')
g.fillStyle='#100d21';g.fillRect(0,0,1280,1024)
for(let i=0;i<80;i++){
 let image=portrait(all[i]);png(image,gui+i+'.png')
 const x=i%10*128,y=Math.floor(i/10)*128
 g.fillStyle=['#282442','#17263c','#2b1f37','#231a42'][Math.max(0,Math.floor(i/10)-4)];g.fillRect(x+2,y+2,124,124)
 g.drawImage(image,x+5,y+5,118,118)
}
png(sheet,'../gallery12.png')
function noise(){
 let t=createCanvas(16,16),ctx=t.getContext('2d')
 for(let x=0;x<16;x++)for(let y=0;y<16;y++){let k=226+Math.floor(rand()*30);ctx.fillStyle='rgb('+k+','+k+','+k+')';ctx.fillRect(x,y,1,1)}
 png(t,path+'entity/fur.png')
}
noise()
const ids=['mystery_egg','christmas_egg','haunted_egg','spring_egg','mythic_egg','boss_egg','divine_egg','berry_bite']
const titles=['Mystère','Noël','Halloween','Pâques','Mythique','Boss','Divin','Bouchée de baies']
const languages=['fr_fr','en_us'].map(lang=>JSON.parse(fs.readFileSync(assets+'lang/'+lang+'.json','utf8')))
for(let k=0;k<8;k++){
 const [deep,main,high,accent]=[['402583','934bf0','debeff','ffd669'],['184840','139367','71efce','ff3c4d'],['341252','7837b0','e369ff','ff9a11'],['377491','48d1ac','c0ffe8','ff76b3'],['841c63','f24e91','ffb0ca','ffe683'],['3d192a','b92544','ff6458','ffb52e'],['9d5916','ffb721','fff397','78fafa'],['6f3420','c46c21','ffbb4b','fa2861']][k].map(c=>'#'+c)
 let q=createCanvas(32,32),c=q.getContext('2d')
 function dot(x,y,col,w=1,h=1){c.fillStyle=col;c.fillRect(x,y,w,h)}
 const ink='#150b2b'
 if(k===7){
  for(let y=2;y<30;y++)for(let x=2;x<30;x++){
   let d=Math.hypot((x-15.5)*.95,(y-17)*1.12)
   if(d<13)dot(x,y,d>11.8?ink:d>9.9?deep:d>8.3?main:rand()>.63?'#e59637':high)
  }
  for(let [x,y] of [[11,15],[17,12],[18,19],[9,21]]){
   dot(x-2,y-2,'#841846',5,5);dot(x-2,y-2,accent,4,3);dot(x-1,y-2,'#ffc6aa')
  }
  dot(13,5,'#208255',5,5);dot(10,4,'#87de50',5,3);dot(17,3,'#34c462',6,4);dot(20,2,'#bcff90',3,2)
 }else{
  for(let y=0;y<32;y++)for(let x=0;x<32;x++){
   let u=(x-15.5)/(11.4+(y-15)*.196),v=(y-16)/14.15,d=Math.hypot(u,v)
   if(d>1)continue
   let f=Math.hypot(u+.38,v+.45),s=Math.abs(15.5-x),z=Math.abs(y-18+Math.floor(s*.52))
   let col=d>.91?ink:f<.24?'#fff':f<.47?high:f<.93?main:deep
   if(z<=2&&d<.93)col=z<1?high:z<2?accent:ink
   if(Math.abs(y-18)+s<6)col=Math.abs(y-18)+s>4?ink:s<1.6&&y<18?'#fff':accent
   if(y==25&&s<6||y===8&&(s==4.5||s===3.5))col=accent
   dot(x,y,col)
  }
  if(k===0){for(let [x,y,w,h] of [[13,11,6,2],[12,12,2,3],[18,12,2,4],[16,15,3,2],[15,16,2,3],[15,20,2,2]])dot(x,y,'#fffdec',w,h)}
  if(k===2||k===5){for(let x of [9,18]){dot(x,11,ink,5,4);dot(x+1,12,accent,3,2)}}
  if(k===1||k===6)for(let i=-3;i<=3;i++){dot(16+i,9,'white');dot(16,9+i,'white');dot(i+16,9+i,'white');dot(i+16,9-i,'white')}
 }
 png(q,path+'item/'+ids[k]+'.png')
 fs.writeFileSync(assets+'models/item/'+ids[k]+'.json',JSON.stringify({parent:'minecraft:item/generated',textures:{layer0:'starling:item/'+ids[k]}}))
 languages.forEach(l=>l['item.starling.'+ids[k]]=(k===7?'':'Œuf de familier • ')+titles[k])
}
;['fr_fr','en_us'].forEach((l,i)=>fs.writeFileSync(assets+'lang/'+l+'.json',JSON.stringify(languages[i],null,2)))
function scene(){
 const c=createCanvas(420,540),g=c.getContext('2d')
 function grad(y,h,cols){let v=g.createLinearGradient(0,y,0,y+h);cols.forEach((s,i)=>v.addColorStop(i/(cols.length-1),s));g.fillStyle=v;g.fillRect(0,y,420,h)}
 function glow(x,y,r,c){let v=g.createRadialGradient(x,y,0,x,y,r);v.addColorStop(0,c);v.addColorStop(1,'#28156400');g.fillStyle=v;g.fillRect(x-r,y-r,2*r,2*r)}
 function dot(x,y,w,h,c){g.fillStyle=c;g.fillRect(Math.floor(x),Math.floor(y),w,h)}
 grad(0,540,['#121026','#1d2550','#484094','#353f6c','#1c1934','#161124'])
 for(let i=0;i<130;i++){let x=420*rand(),y=355*rand();glow(x,y,9,'#8188ff60');dot(x,y,1+rand()*2,2,'#dfecff')}
 glow(297,98,150,'#81ceffbb')
 for(let x=-38;x<=38;x+=4)for(let y=-38;y<=38;y+=4)if(x*x+y*y<1450)dot(297+x,98+y,4,4,['#b1d6ff','#cbefff','#cceaff','#e9ffff'][rand()*4|0])
 for(let l=0;l<3;l++)for(let i=0;i<20;i++){
  const x=rand()*420,y=245+rand()*50+l*44
  dot(x,y-35,8,105,['#28265d','#201c4d','#141734'][l]);for(let k=0;k<26;k++)dot(x-40+rand()*60,y-56+rand()*43,28,21,['#383373','#282859','#151633'][l])
 }
 function tree(x,y,s){
  for(let k=0;k<33;k++)dot(x+Math.sin(k/9)*24*s,y+k*10,20,12,'#17132e')
  for(let k=0;k<150;k++){let dx=rand()*2-1,dy=rand()*2-1;if(dx*dx+dy*dy<1)dot(x+dx*s*105-13,y+dy*84-10,15+rand()*24|0,11+rand()*19|0,['#442069','#592376','#802d8d','#b645ad','#e681d7'][Math.max(0,Math.min(4,Math.floor(1.7-dy*1.6+rand()*2-1)))])}
 }
 tree(0,191,1);tree(417,263,.78)
 for(let i=0;i<140;i++)dot(rand()*420,410+rand()*77,3+rand()*5,4+rand()*7,['#472593','#412864','#773989','#365968'][i%4])
 glow(207,408,231,'#7643ffad')
 for(let k=0;k<8;k++){g.fillStyle=['#121338','#262058','#4948a3','#9989f3','#5b55d3','#ada5ff','#e1eaff','#7964fe'][k];g.beginPath();g.ellipse(210,469-k*3,181-k*4,38-k*1.7,0,0,Math.PI*2);g.fill()}
 for(let j=0;j<68;j++){let x=420*rand(),y=230+rand()*245;glow(x,y,14,'#897aff');dot(x,y,3,5,'#b7baff')}
 grad(0,90,['#141128','#14112800']);grad(460,80,['#14112800','#141128']);png(c,gui+'grove.png')
}
scene()
