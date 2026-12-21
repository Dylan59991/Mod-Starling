const {createCanvas}=require('@napi-rs/canvas'),fs=require('fs')
let seed=241
function rnd(){return(seed=seed*16807%2147483647)/2147483647}
const can=createCanvas(1500,740),g=can.getContext('2d')
function save(n){fs.writeFileSync('src/main/resources/assets/starling/textures/gui/pets/'+n+'.png',can.toBuffer('image/png'))}
function rect(x,y,w,h,c){g.fillStyle=c;g.fillRect(x,y,w,h)}
function grad(x,y,w,h,...cols){let v=g.createLinearGradient(x,y,x+w,y+h);cols.forEach((s,i)=>v.addColorStop(i/(cols.length-1),s));return v}
function glow(x,y,r,c){let v=g.createRadialGradient(x,y,0,x,y,r);v.addColorStop(0,c);v.addColorStop(1,c.slice(0,7)+'00');rect(x-r,y-r,2*r,2*r,v)}
function ellipse(x,y,w,h,c){g.fillStyle=c;g.beginPath();g.ellipse(x,y,w,h,0,0,7);g.fill()}
function sparkle(x,y,c){glow(x,y,14,c);rect(x-1,y-4,2,8,'#ffecff');rect(x-3,y-1,6,2,'#fff')}
rect(0,0,1500,740,grad(0,0,0,740,'#100921','#271947','#6552a4','#17102e'))
for(let i=0;i<6;i++){
 let x=i*285+40;glow(x,242,250,'#852aff80')
 for(let j=0;j<3;j++)for(let y=0;y<6;y++)rect(x+j*51,52+y*86,46,79,grad(x,0,0,590,'#110e2a','#7f44d780','#cdb2ff'))
 rect(x-65,0,70,615,grad(x-65,0,70,0,'#1c1029','#372544','#130e22'))
 for(let y of [65,477,562])rect(x-73,y,85,12,'#523556')
}
for(let i=0;i<750;i++){let x=rnd()*1500,y=rnd()**2*(100+Math.cos(x/70)*70);rect(x,y,rnd()*32+12,rnd()*25+7,['#47255a','#321740','#180f2b','#613581'][i%4])}
for(let x of [70,1410]){rect(x,0,5,170,'#2b1539');rect(x-23,115,49,82,'#a46737');rect(x-17,124,36,64,'#ffd651');glow(x,153,167,'#ffae43c0');glow(x,153,48,'#fffece')}
rect(0,548,1500,192,grad(0,548,0,192,'#201026','#7b577e','#181028'))
for(let i=0;i<600;i++)rect(rnd()*1500,550+rnd()*190,10+rnd()*70,1+rnd()*4,'#e0b0ff1c')
for(let i=0;i<96;i++)sparkle(rnd()*1500,rnd()*702,'#b377ff')
rect(0,0,1500,200,grad(0,0,0,200,'#10091ef9','#130e2300'))
save('salon')
for(let j=0;j<4;j++){
 let x=197+j*366,c=['#ffbf57','#dc69ff','#48caff','#b792ff'][j]
 const metal=grad(x-155,0,310,0,'#17101c','#553656','#dca676','#48243e','#2a1b37','#9b6b72','#110c20')
 const glass=grad(x-140,0,280,0,'#fefaff80','#b096fc33','#140c2577','#200e3688','#bdabff29','#fbeaff88')
 glow(x,477,248,c+'64');ellipse(x,676,176,35,'#130d26bf')
 rect(x-139,237,278,363,glass)
 rect(x-126,250,6,318,'#f2e7ff60');rect(x-112,270,11,101,'#ffeaff27');rect(x+117,255,4,311,'#ffeaff6c')
 glow(x,457,190,c+'ac')
 for(let k=0;k<34;k++)sparkle(x+rnd()*224-112,287+rnd()*295,c)
 for(let y of [234,620]){
 let top=y<400
 ellipse(x,y,156,top?60:77,metal)
 for(let d of [-23,-14,0,12,25])ellipse(x,y+d,top?138+d*.6:157+d*.12,28,d===0?c:metal)
 ellipse(x,y+24,148,19,'#21152f');ellipse(x,y+25,144,14,c+'ca')
 glow(x,y+9,69,c+'ab')
 }
 rect(x-139,479,278,113,'#0b061fcc')
 g.save();g.translate(x,655);g.rotate(.785);rect(-26,-26,52,52,'#d7a564');rect(-21,-21,42,42,'#2a1839');rect(-12,-12,24,24,c);g.restore()
 glow(x,655,44,c+'80')
}
save('lab')
