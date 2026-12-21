const fs=require("fs"),{createCanvas,GlobalFonts}=require("@napi-rs/canvas"),dir="src/main/resources/assets/starling/textures/gui/craft/"
fs.mkdirSync(dir,{recursive:true})
GlobalFonts.registerFromPath('/usr/share/fonts/truetype/noto/NotoSerif-Bold.ttf','Roman')
GlobalFonts.registerFromPath('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf','Plain')
const warm=['#ffe9a7','#af7128','#fff5c2','#f9b843','#956025'],bright=['#fffef2','#ffde66','#ff9b0c','#ffef9f','#ffaa10']
function asset(name,w,h,fn){let can=createCanvas(w*2,h*2),c=can.getContext('2d');c.scale(2,2)
 const fade=(a,y=0,e=h,x=0)=>{let g=c.createLinearGradient(0,y,x,e);a.forEach((s,i)=>g.addColorStop(i/(a.length-1),s));return g}
 function glow(x,y,r,color){let g=c.createRadialGradient(x,y,0,x,y,r);g.addColorStop(0,color);g.addColorStop(1,color.slice(0,7)+'00');c.fillStyle=g;c.fillRect(x-r,y-r,2*r,2*r)}
 function cut(x,y,w,h,r){c.beginPath();for(let [u,v] of [[r,0],[w-r,0],[w,r],[w,h-r],[w-r,h],[r,h],[0,h-r],[0,r]])c.lineTo(x+u,y+v);c.closePath()}
 function plate(x,y,w,h,on=false,tone=null){
 let r=Math.min(w*.14,h*.17,9)
 c.save();cut(x,y,w,h,r);c.fillStyle=fade(on?['#92602e','#603818','#281604']:['#1f1b1afc','#09090efa','#121014fc'],y,y+h)
 c.shadowColor=on?'#ff9b13':'#000';c.shadowBlur=on?22:8;c.fill();c.strokeStyle=tone||fade(on?bright:['#a68b60','#473729','#c39b58','#443427'],y,y+h,w*.2);c.lineWidth=on?1.65:1;c.stroke()
 c.shadowBlur=0;cut(x+2,y+2,w-4,h-4,r-1);c.lineWidth=.6;c.strokeStyle=on?'#ffe9a89a':'#ffffff21';c.stroke();c.clip()
 if(on){glow(x+w*.46,y+h*1.6,h*1.25,'#ffb500bd');glow(x+w*.22,y,h*.66,'#ffb8335c')}
 if(tone)glow(x+w*.52,y+h*1.5,h*.95,tone+'84')
 c.restore()
 }
 function tx(t,x,y,size,center=true,clr='#fff6e2',font="Roman",max=w){c.save();c.font=size+'px '+font;c.textAlign=center?'center':'left';c.textBaseline='middle';c.shadowColor='#080401';c.shadowBlur=6;c.shadowOffsetY=3;c.fillStyle=clr;c.fillText(t,x,y,max);c.restore()}
 function bar(x,y,w){c.fillStyle=fade(['#ab761600','#fcac30','#ffe8a6','#fcac30','#ab761600'],0,0,w);c.fillRect(x,y,w,1);cut(x+w/2-3,y-3,6,6,3);c.fillStyle='#ffde81';c.fill()}
 fn(c,plate,tx,glow,bar,fade);fs.writeFileSync(dir+name+'.png',can.toBuffer('image/png'))}
const hues=['#78ff74','#ffcb5b','#ff536c','#ce86ff','#aca2c8'],dark=['#123718','#472509','#4a0d26','#211432','#222037']
for(let i=0;i<5;i++){
 let h=hues[i],d=dark[i]
 for(let [name,w,y] of [['card',296,316],['node',78,78],['btn',228,50],['side',156,40],['panel',266,448],['row',680,64]]){
 if(i<3&&['panel','row'].includes(name)||i>2&&name=='card') continue
 asset(name+i,w+20,y+20,(c,p,t,g,b,f)=>{
  let main=name=='card',r=main?16:Math.min(9,y*.15),button=['btn','side'].includes(name),node=name=='node';
  function rect(m){c.beginPath();for(let [x,z] of [[r,0],[w-r,0],[w,r],[w,y-r],[w-r,y],[r,y],[0,y-r],[0,r]])c.lineTo(10+m+x*(w-2*m)/w,10+m+z*(y-2*m)/y);c.closePath()}
  rect(0);c.shadowBlur=i==4?6:18;c.shadowColor=i==4?'#050512':h;c.fillStyle=f([d,'#100d19','#090815',d],10,y);c.fill();c.strokeStyle=f([h,'#fff6ed',h,d,h],0,y,w);c.lineWidth=main?2.8:1.55;c.stroke()
  c.shadowBlur=0;rect(1);c.clip();rect(3);c.lineWidth=.85;c.strokeStyle=h+'80';c.stroke()
  if(main||node){
    g(10+w*.5,10+y*.24,w*.56,h+'55');g(w*.3,8,w*.17,h+'66');g(w*.85,y+11,w*.23,h+'55')
    for(let k=1;k<(main?94:20);k++){let x=10+w*((k*0.68317)%1),z=10+y*((k*.34536)%1);c.fillStyle=h+(k%4==0?'9a':'38');c.fillRect(x,z,k%10==0?2:1,1.3);if(k%10==0)g(x,z,4,h+'70')}
    if(main){b(38,153,w-56); for(let yy of [15,y+4]){g(w*.5+10,yy,40,h+'66');g(w*.5+10,yy,12,'#fff9dbb5')}}
  }
  if(button){g(w/2+10,y*1.6,w*.44,h+(i==4?'35':'aa'));c.fillStyle=f(['#ffffff28','#ffffff00'],10,10+y*.6);c.fillRect(10,10,w,y)}
 })
 }
}
asset('border',960,540,(c,p,t,g,b,f)=>{
 c.fillStyle=f(['#241832','#0f0d19','#0c0b16','#181324'],0,540);c.fillRect(0,0,960,540)
 for(let x=0;x<960;x+=19)for(let y=0;y<540;y+=19){c.fillStyle='#b9a2ff09';c.fillRect(x,y,1,19);c.fillRect(x,y,19,1)}
 g(412,266,281,'#542c771f')
 c.fillStyle=f(['#362849','#14101e'],6,57);c.fillRect(8,7,944,50);b(5,57,950)
 c.strokeStyle=f(warm,0,540,960);c.lineWidth=2;c.strokeRect(5,5,950,530)
 for(let x of [6,954])for(let y of [6,534]){c.save();c.translate(x,y);c.scale(x==6?1:-1,y==6?1:-1);c.beginPath();for(let [a,v] of [[0,0],[28,0],[21,6],[11,6],[6,11],[6,21],[0,28]])c.lineTo(a,v);c.closePath();c.fillStyle=f(bright,0,20,20);c.fill();c.restore()}
})
asset('crest',630,140,(c,p,t,g,b,f)=>{
 p(13,36,604,96,false,'#d7ad60');b(61,38,507);b(50,130,530)
 g(315,36,91,'#b767ff64')
 c.beginPath();c.arc(315,33,30,0,Math.PI*2);c.fillStyle='#25132d';c.fill();c.strokeStyle=f(bright,3,65);c.lineWidth=2;c.stroke()
 function star(x,y,r){c.beginPath();for(let i=0;i<10;i++){let a=Math.PI*i/5,r1=i%2?r*.48:r;c.lineTo(x+Math.sin(a)*r1,y-Math.cos(a)*r1)}c.closePath();c.fillStyle=f(bright,y-r,y+r);c.shadowColor='#ffbf27';c.shadowBlur=8;c.fill();c.shadowBlur=0;}
 star(315,34,25);star(72,79,14);star(558,79,14);b(241,98,148)
 GlobalFonts.registerFromPath('/usr/share/fonts/truetype/dejavu/DejaVuSansCondensed-Bold.ttf','Bold')
 t('STARLING CRAFT MASTERY',315,78,28,true,f(['#fffcdf','#ffffff','#ffd790'],61,93),'Bold',438)
})
for(let i=0;i<6;i++)asset('icon'+i,40,40,c=>{
 c.strokeStyle='#e2dcfa';c.fillStyle=i==1?'#ffe39a':'#d6cce9';c.lineWidth=3.3;c.lineJoin='round';c.lineCap='round'
 function line(...arr){c.beginPath();for(let j=0;j<arr.length;j+=2)c.lineTo(arr[j],arr[j+1]);c.stroke()}
 if(i==0){for(let j=0;j<3;j++)c.fillRect(5+11*j,25-8*j,8,11+8*j)}
 if(i==1){c.beginPath();for(let j=0;j<10;j++){let a=Math.PI*j/5,r=j%2?8:18;c.lineTo(20+Math.sin(a)*r,20-Math.cos(a)*r)}c.fill()}
 if(i==2){c.beginPath();c.arc(16,16,11,0,Math.PI*2);c.stroke();line(24,24,35,35)}
 if(i==3){line(10,10,3,10,6,18,16,22,25,22,34,18,37,10,30,10);line(20,25,20,33);c.fillRect(10,5,20,16);c.fillRect(14,19,12,7);c.fillRect(10,32,20,4)}
 if(i==4){line(4,8,13,8,20,11,27,8,36,8,36,30,27,30,20,33,13,30,4,30,4,8);line(20,11,20,32)}
 if(i==5){c.beginPath();c.arc(20,15,9,Math.PI,0);c.stroke();c.fillRect(7,15,26,21);c.fillStyle='#20162d';c.fillRect(18,22,4,8)}
})
