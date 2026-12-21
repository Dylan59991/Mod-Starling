const fs=require("fs"),{createCanvas,GlobalFonts}=require("@napi-rs/canvas"),dir="src/main/resources/assets/starling/textures/gui/gold/"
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
const names=['Commune','Rare','Épique','Légendaire','Mythique','Divine','Noël','Halloween']
const hues=['#a09da6','#339dfc','#be4dfd','#ffba26','#ff4836','#41f5ff','#ff365e','#ffa831']
for(let i=0;i<8;i++){
 asset("title"+i,410,62,(c,p,t,g,b,f)=>{g(210,30,120,'#ff8b133a');t('Crate '+names[i],205,26,32,true,f(['#fff9b2','#fffce4','#ffe1a0','#d5781c'],8,48),undefined,366);b(15,54,380)})
 asset('cell'+i,90,90,(c,p,t,g)=>p(5,5,80,80,false,hues[i]))
}
for(let [id,w,h] of [['panel',238,160],['wide',420,60],['key',144,50],['side',160,40],['tile',92,92],['tiny',37,38]])for(let on of [0,1])asset(id+on,w+12,h+12,(c,p)=>p(6,6,w,h,on))
asset('halo',300,300,(c,p,t,g)=>{g(150,150,149,'#ffa40abb');g(150,160,91,'#ffbd12ca')})
asset('light',340,200,(c,p,t,g)=>{for(let j=0;j<90;j++){let x=170+Math.sin(j*3532)*150,y=99+Math.cos(j*312)*91,r=j%5+1;g(x,y,r*2,'#ff930065');if(j%6==0){c.fillStyle='#ffda65';c.fillRect(x-r,y,2*r,.7);c.fillRect(x,y-r*.9,.7,r*2)}else{c.fillStyle='#ffb92a';c.fillRect(x,y,1,1.8)}}})
asset('brand',193,54,(c,p,t,g,b,f)=>{t('STARLING',111,19,24,true,f(['#fffac5','#ffd869','#b16c23'],9,32));t('C R A T E S',112,40,12,true,'#ffc858','Plain');b(41,40,28);b(153,40,27)})
for(let [n,v] of Object.entries({open:'Ouverture de crate',all:'Récompenses disponibles',loot:'Récompenses possibles',rates:'Probabilités d’obtention',guide:'Informations',set:'Collection',done:'Récompenses reçues'}))asset(n,440,55,(c,p,t,g,b,f)=>{t(v,220,25,32,true,f(['#fff6b8','#fffde8','#ffce6f'],6,46),'Roman',425)})
asset('base',960,540,(c,p,t,g,b,f)=>{
 c.fillStyle=f(['#090707c6','#14101605','#00000000','#100c07be','#070508'],0,530);c.fillRect(0,0,960,540)
 c.fillStyle='#080709f5';c.fillRect(0,0,183,540);c.fillStyle='#94703b';c.fillRect(182,59,1,481)
 c.beginPath();c.moveTo(0,0);c.lineTo(260,0);c.lineTo(211,61);c.lineTo(0,61);c.closePath();c.fillStyle='#100d0b';c.fill();c.strokeStyle='#c69041';c.stroke()
 p(189,70,145,374);p(695,73,253,180);p(695,266,253,150);p(193,447,755,76)
 b(6,293,168);g(275,518,185,'#ffbf3117');g(892,504,145,'#ffd16415')
 t('Objets découverts',261,503,12,false,'#dad2cb','Plain')
})
asset('left',184,540,(c,p,t,g,b,f)=>{c.fillStyle='#09090bf7';c.fillRect(0,0,184,540);c.fillStyle='#987339';c.fillRect(182,0,1,540);g(19,498,150,'#bf751a56');b(6,60,172)})
asset('book',960,540,(c,p,t,g,b,f)=>{c.fillStyle='#0c090ece';c.fillRect(0,0,960,540);c.fillStyle='#09090bec';c.fillRect(0,0,960,58);b(0,57,960);c.fillStyle='#916838';c.fillRect(150,58,1,482);p(161,143,562,377);p(734,69,216,451);g(834,212,105,'#7523c683');b(9,196,131);g(0,534,152,'#e9981878');g(936,535,95,'#e87e193a');t('Aperçu de toutes les récompenses obtenables dans cette crate.',273,44,12,false,'#ddd7d2','Plain')})
asset('reel',960,540,(c,p,t,g,b,f)=>{c.fillStyle=f(['#0b080bd9','#09050466','#09070909','#08040654','#090608ff'],0,540);c.fillRect(0,0,960,540);c.fillStyle=f(['#0c090d20','#130d0ae6','#100a0df3','#0b070c64'],334,493);c.fillRect(0,334,960,159);b(96,351,768);b(96,468,768);g(480,390,165,'#ffb6104a');b(294,94,372)})
asset('arrow',46,28,(c,p,t,g)=>{g(23,12,24,'#ffb000fa');c.beginPath();c.moveTo(7,3);c.lineTo(39,3);c.lineTo(23,26);c.closePath();c.fillStyle='#fff4c4';c.fill();c.strokeStyle='#ffbe30';c.stroke()})
for(let i=0;i<2;i++)asset('season'+i,164,63,(c,p,t,g,b,f)=>{p(2,2,160,59);c.fillStyle=f(i?['#1c1028','#4b204a','#241131']:['#171929','#123056','#7898b3'],3,60);c.fillRect(6,6,152,51);g(112,29,25,i?'#ff912e95':'#62c6ff8b');for(let k=0;k<39;k++){c.fillStyle=i?'#ffa75588':'#fff9';c.fillRect(7+(k*31)%150,7+(k*19)%48,1,1)}t('Crate',13,17,11,false,'#fff','Plain');t('saisonnière',13,31,11,false,'#fff','Plain');t(names[6+i],13,45,13,false,i?'#ffca50':'#fff')})
const labels=['Crates','Collection','Statistiques','Historique','Boutique','Contrats','Aperçu','Récompenses','Probabilités','Garantie','Toutes','Devises','Œufs','Clés','Objets','Ouvrir ×1','Ouvrir ×5','Ouvrir ×10','Ouvrir ×50','Passer l’animation','Retour aux crates',...names]
labels.forEach((v,i)=>asset("label"+i,160,29,(c,p,t)=>t(v,80,14,18,true,'#fffaef','Plain',155)))
