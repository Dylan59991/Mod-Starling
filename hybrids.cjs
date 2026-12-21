const template =require('fs').readFileSync('art15.cjs','utf8').split("let sheet=createCanvas")[0]
const extra=()=>{
 const id=index-95,has=(...indices)=>indices.includes(id);
 if(index<95)return;
 if(id===16)boxes=model(87).map(o=>{if(o[1]===6&&o[2]===-7)o[2]= -7.2;o[6]=({0x2952c8:A,0xd9eeff:B,0x30eeff:C})[o[6]]??o[6];return o})
 if(id===17)wings(10,1,0x67edff,0xd880ff)
 function flower(x,y,z){b(x,y,z,3.8,1,1.3,0xff85c9);b(x,y,z,1.35,1,3.8,0xffbbd6);b(x,y+.7,z,1,1,1,G)}
 function halo(y){for(let j=0;j<20;j++){let t=Math.PI*j/10;b(Math.cos(t)*4.6,y,-1+4*Math.sin(t),1.6,.65,1.6,j%4?G:0xfff9a4)}}
 if(has(16,23))halo(16)
 if(id===13)for(let j=0;j<5;j++)b(0,15+j,-6-j*.45,2-j*.27,1.6,2-j*.27,j%2?G:W)
 both(s=>{
 if(has(0,10,14,19))for(let j=0;j<7;j++){
 let y=5+Math.sin(j*.68)*2.6
 for(let k=0;k<3;k++)b(s*(1.55+j*.40),y+k*1.35,6+j*1.36,2.2-k*.35,2.4,1.85,[0xe73122,0xff7816,0xffd84a][k],5)
 }
 if(has(0,3,12,18,19))for(let j=0;j<5;j++)b(s*(2.5+j*.7),head+j*.8,-3+j*1.1,2-j*.2,1.8,2,j===4?C:tint(B,.68+j*.08))
 if(has(1,4,6,7,11,12,18)){
  for(let j=0;j<5;j++)for(let v=0;v<=2;v++)b(s*(1.4+v*.63), (id===11?8:9)+v*1.6+Math.sin(j*1.7),j*2-1,2.5-v*.55,2.55,2.3-v*.35,[0x384ee2,id===18?0x9521e5:0x26b4fd,id===18?0xff76ff:0x96faff][v])
 }
 if(has(4,5,15))for(let j=0;j<5;j++)b(s*4.25+j*.03,7+j*1.42,-3.1,2,2.4,4.7,j%2?B:C)
 if(has(2,8,10,23))for(let j=0;j<5;j++){b(s*(1+j*.74),14+j*.56,-1+j*.85,1.4,2,2,j===4?G:B);b(s*(4+j*1.6),9+j*.88,1+j*.5,2.4,1.4,2,C,s<0?3:4)}
 if(has(2))for(let j=0;j<3;j++)b(s*2.9,6,j*2.4,.51,3.6,.8,0x713619)
 if(has(5,8,13))for(let j=0;j<9;j++)b(s*(6+j*.6+Math.sin(j*2)),6+j*.7,6+j*.4,1.9,.98,1.3,C,5)
 if(has(7,9,15))for(let j=0;j<4;j++){b(s*2.8,9.3+Math.sin(j),j*2,4,2.1,3,j%2?0x7ec337:0x548532);if(j%2)flower(s*3,11,j*2)}
 if(has(9,17))flower(s*3,head+2,-4)
 if(id===20){b(s*2,11,-5.18,3,.44,.45,G);b(s*2,9.72,-5.18,3,.44,.45,G);for(let n of [.6,3.4])b(s*n,10.36,-5.18,.4,1.6,.5,G);b(s*3.2,5,-2,2.4,3.6,2.7,0x884328);b(s*3.2,7,-2,2.6,1,2.9,G);b(s*3.2,8,-2,1.2,2.6,1.2,W)}
 if(id===21){b(s*2,13,-6.8,3.65,3,2,G);b(s*2,13,-7.95,2.6,2.2,1,C);b(s*3.5,8,1,1.5,5,4,0x68411e);b(s*4.45,7,1,1,2,1.5,G);b(s*3,12,-4,2.5,3,3,A);b(s*2,9,-7.99,1,1.5,.4,N)}
 if(id===22){b(s*2.5,8,2,4.8,3.7,8,0x127b84);b(s*2.5,10,2,4,1,7,0x21babb);b(s*2.5,9,2,5,1.5,1.2,G);for(let j=0;j<4;j++){b(s*8,4,j*2.6-4,2,2,2,G);b(s*8.95,4,j*2.6-4,.45,1.3,1.3,C);b(s*(2+j*.96),6.6+j*1.2,-7,1.3,2,1.6,j==3?C:G)}}
 })
 if(id===22){b(0,10.2,2,1.4,1.2,9,G);b(0,11.1,2,4.7,1.2,4.7,G);b(0,11.9,2,2.8,1.1,2.8,C)}
 if(id===21){b(0,9,3,7,6,5,0x804421);b(0,12,4,9,2.7,2.8,0xc58244);b(0,7,-8,3,1.7,1.8,B)}
}
eval(template.replace(' return boxes',' if(index>=95){'+extra.toString().slice(5,-1)+'}\n return boxes')+`
let sheet=createCanvas(1200,800),g=sheet.getContext('2d')
for(let i=95;i<119;i++){
 let image=portrait(all[i]);png(image,gui+i+'.png')
 let x=(i-95)%6*200,y=Math.floor((i-95)/6)*200
 let grad=g.createRadialGradient(x+100,y+100,3,x+100,y+100,124)
 grad.addColorStop(0,'#493264');grad.addColorStop(1,'#100d21');g.fillStyle=grad;g.fillRect(x,y,200,200)
 g.strokeStyle=['#a36ced','#73ccfc','#ff7843','#ffdc66'][+roster[i][2]-3];g.strokeRect(x+4,y+4,192,192);g.drawImage(image,x+19,y+6,162,162)
 g.fillStyle='#ffedda';g.font='bold 15px sans-serif';g.textAlign='center';g.fillText(roster[i][0],x+100,y+184,182)
}
png(sheet,'../../output/Starling-Familiers-022.png')`)
