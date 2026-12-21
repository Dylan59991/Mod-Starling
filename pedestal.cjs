const fs=require('fs'),{createCanvas}=require('@napi-rs/canvas');
const canvas=createCanvas(880,440),ctx=canvas.getContext('2d')
ctx.translate(440,220)
function light(r,color){let g=ctx.createRadialGradient(0,0,0,0,0,r);g.addColorStop(0,color);g.addColorStop(1,'#9000ff00');ctx.fillStyle=g;ctx.fillRect(-r,-r,r*2,r*2)}
light(365,'#8e14ffda')
function save(n){fs.writeFileSync('src/main/resources/assets/starling/textures/gui/'+n+'.png',canvas.toBuffer('image/png'))}
save('luck_glow')
function ring(y,r,b,color,width,fill){ctx.beginPath();ctx.ellipse(0,y,r,b,0,0,2*Math.PI);if(fill){ctx.fillStyle=fill;ctx.fill()}ctx.strokeStyle=color;ctx.lineWidth=width;ctx.stroke()}
for (let i=0;i<5;i++)ring(202-i*9,260-i*9,45,'#561764',3,i%2?'#502863':'#200d38')
ctx.shadowColor='#dd55ff';ctx.shadowBlur=22
ring(162,226,43,'#de76ff',6,'#66229c')
ring(162,192,34,'#fef4ff',3,'#c857ff')
ring(162,173,29,'#ffeede',3)
ring(74,289,61,'#ffb025',4)
ring(72,287,60,'#fff5b5',2)
for(let i=0;i<86;i++){
 let x=Math.sin(36*i)*320,y=140-((i*73)%293),s=1+(i%5);ctx.fillStyle=i%3?'#ffe9b7':'#ffc8ff';ctx.fillRect(x-s,y-1,s*2,2);ctx.fillRect(x-1,y-s*1.6,2,s*3.2)
}
save('luck_stage')
