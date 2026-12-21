const fs=require('fs'),{createCanvas}=require('@napi-rs/canvas')
const root='src/main/resources/assets/starling/',gui=root+'textures/gui/pets/'
const src=fs.readFileSync('art.cjs','utf8')
eval(src.slice(src.indexOf('const rgb='),src.indexOf('let sheet=' )).replace(/const all=[^]*?const u=/,'const u=')+';globalThis.paint=portrait')
const G=0xffb521,Y=0xffe675,V=0x8c36dc,P=0xd880ff,B=0x3c1b65,N=0x241d30,W=0xfff1ff,S=0xc9aee8,R=0xe23040
function build(i){
 let a=[],box=(x,y,z,w,h,d,c)=>a.push([x,y,z,w,h,d,c,0]),pair=f=>{f(-1);f(1)}
 function ring(y,h,c,w=10,d=9){pair(s=>{box(0,y,d*s/2,w,h,.7,c);box(w*s/2,y,0,.7,h,d,c)})}
 function jewel(x,y,z,c){box(x,y,z,1.8,1.85,.64,c);box(x,y,z,.95,2.77,.57,c);box(x-.32,y+.39,z-.36,.49,.59,.22,W)}
 if(i===0){
 ring(1,1.7,G);ring(.5,.4,Y)
 for(let j=-2;j<=2;j++){let h=5-Math.abs(j)*1.3;box(j*2.35,h/2+1,-4.5,1.35,h,1,G);box(j*2.35,h+1,-4.5,.87,.82,1,Y);if(j%2===0)jewel(j*2.35,1.65,-5.18,V)}
 pair(s=>box(4.85*s,2.2,3.8,1.2,4.4,1.3,G))
 }else if(i===1||i===8){
 ring(0,1,N);pair(s=>{let x=s*2.56;box(x,0,-5,4.3,3.9,1,G);box(x,0,-5.61,3.5,3.2,.47,i===1?B:N);box(x,0,-5.9,2.7,2.4,.22,i===1?V:0x15122b);box(x-.71,.55,-6.04,.89,.73,.22,i===1?P:0x69667c)})
 }else if(i===2){
 box(0,.35,0,12,1,11,N);box(0,4,0,8.5,7,8,N);box(0,2,0,8.8,1.75,8.4,V);box(0,2,-4.46,2.3,2.3,.7,G);box(0,2,-4.9,1.2,1.2,.3,B)
 }else if(i===3||i===15){
 let c=i===3?V:0x3165d8
 box(0,.5,0,10.7,2,10,c);box(0,2,0,8.5,1.55,8,c);box(0,3,0,5,1.2,6,c)
 if(i===15){ring(-.7,1.8,W,11,10);box(1.7,4.3,0,3,3,3,W);jewel(0,1,-5.2,W)}
 else{pair(s=>{box(5.1*s,-4,0,1.1,9,10,B);box(5.1*s,-4,-5.1,.94,9,.5,G)});box(0,-4,4.7,10,9,1,B);box(0,0,-5,10,.7,.5,G)}
 }else if(i===4||i===13){
 pair(s=>{for(let k=0;k<8;k++){let y=2+k*.86;box(s*(3+k*1.35),y-3,3+k*.32,1.5,6+(k%3),1.2,i===4?S:V);box(s*(3+k*1.35),y,3+k*.32,1.52,2,1.5,i===4?W:B);if(i===13&&k%3===0)box(s*(3+k*1.35),y-2,2+k*.32,.8,8,1,N)}})
 }else if(i===5||i===7||i===12||i===6){
 ring(0,i===5?2.45:1.55,i===5?R:i===12?Y:i===7?N:V)
 if(i===5){box(-2,-2.8,-5.1,3,5,1,0xc41224);box(-2,-5.5,-5.1,3,1,1,G)}
 if(i===6){pair(s=>{box(2*s,0,-5,3,3,2,V);box(3*s,0,-5,1.2,3.75,2,P);box(s*1.4,-2,-5.3,1.65,3,1,S)});box(0,0,-6,2,2,1,P);jewel(0,-2,-6.2,G)}
 if(i===7||i===12){box(0,-.8,-5,2.8,2.65,.85,G);jewel(0,-1,-5.6,V);pair(s=>box(s*3,0,-5,.94,.88,.4,Y))}
 }else if(i===9){
 ring(.45,1,0x569232);for(let k=0;k<12;k++){let x=Math.sin(k*.524)*5,z=Math.cos(k*.524)*4.7;box(x,1,z,2.1,2.1,2,k%2?0xff83c3:W);box(x,1,z,1,1,2.3,G)}
 }else if(i===10){
 box(0,1,0,11,1.1,2,V);pair(s=>{box(5*s,-1,0,1,4,2,S);box(s*5.7,-3.7,0,2.4,5,5,B);box(s*6.7,-3.7,0,1,4,4,V);box(s*7.3,-4,0,.4,2,2,W)})
 }else if(i===11){
 box(0,0,3,7,7,5,B);box(0,1,4,7.3,4,4,V);box(0,-1,5.6,6,3,2,P);pair(s=>{box(s*2,0,6,1,7,.6,B);box(s*2,-.5,6.6,1.4,1.4,.64,G);box(s*3,2,0,1,1,5,V)})
 }else{
 ring(1,1.5,S,9,8);for(let k=0;k<7;k++){box(0,1-k,4.7+k*.7,8+k*.49,1.2,2,V);pair(s=>box(s*(4+k*.24),1-k,4.7+k*.7,.6,1.32,2.1,G))}jewel(0,.6,-4.6,G)
 }
 return a
}
const shapes=Array.from({length:16},(_,i)=>build(i))
fs.writeFileSync(root+'costumes.json',JSON.stringify(shapes))
let sheet=createCanvas(800,656),g=sheet.getContext('2d')
g.fillStyle='#160f27';g.fillRect(0,0,800,656)
for(let i=0;i<16;i++){
 let x=i%4*200,y=Math.floor(i/4)*164
 let pic=paint(i===11||i===14?shapes[i].map(a=>a.map((v,k)=>k===2?-v:v)):shapes[i]);fs.writeFileSync(gui+'acc'+i+'.png',pic.toBuffer('image/png'))
 g.fillStyle='#2c1a47';g.fillRect(x+3,y+3,194,158);g.drawImage(pic,x+27,y+9,146,146)
}
fs.writeFileSync('../costumes.png',sheet.toBuffer('image/png'))
