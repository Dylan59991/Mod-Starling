const fs=require('fs'),{createCanvas,loadImage}=require('@napi-rs/canvas')
const assets='src/main/resources/assets/starling/',path=assets+'textures/',gui=path+'gui/pets/'
const roster=fs.readFileSync('roster.txt','utf8').trim().split('\n').map(l=>l.split('|'))
const rgb=c=>[c>>16&255,c>>8&255,c&255]
const tint=(c,v)=>rgb(c).reduce((a,b)=>a*256+Math.min(255,Math.round(v*b)),0)
function png(canvas,file){fs.writeFileSync(file,canvas.toBuffer('image/png'))}
const u=.56,v=Math.sqrt(1-u*u),m=.105,n=Math.sqrt(1-m*m)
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
const models=JSON.parse(fs.readFileSync(assets+'santa.json')),canvas=createCanvas(1240,670),g=canvas.getContext('2d')
let grad=g.createLinearGradient(0,0,1240,600);grad.addColorStop(0,'#1c3556');grad.addColorStop(1,'#0c0b1c');g.fillStyle=grad;g.fillRect(0,0,1240,670)
g.fillStyle='#cee4ff'
for(let i=0;i<270;i++){g.globalAlpha=Math.abs(Math.sin(i))*.44;g.fillRect((i*773)%1240,(i*139)%670,2,2)}
g.globalAlpha=1
g.font='bold 23px sans-serif';g.fillStyle='#ffcb70';g.fillText('✦  STARLING     /     ÉVÉNEMENT DE NOËL',57,58)
g.font='bold 48px sans-serif';g.fillStyle='#fff';g.fillText('Le Père Noël',590,158)
g.font='bold 21px sans-serif';g.fillStyle='#ffb7bd';g.fillText('1 000 PV     •     4 PHASES     •     80 % DE RÉDUCTION*',592,210)
g.imageSmoothingEnabled=false
g.save();g.translate(575,0);g.scale(-1,1);g.drawImage(portrait(models[0].map(([x,...rest])=>[-x,...rest])),0,83,576,576);g.restore()
for(let i=1;i<4;i++){let x=590+(i-1)*195;g.fillStyle='#233352';g.fillRect(x,280,182,214);g.drawImage(portrait(models[i]),x+8,289,166,166);g.font='bold 16px sans-serif';g.fillStyle='white';g.textAlign='center';g.fillText(['','Lutin','Renne','Cadeau explosif'][i],x+91,476)}
g.textAlign='left';g.font='18px sans-serif';g.fillStyle='#b9cced';g.fillText('* Hors dégâts qui ignorent l’armure.',592,554);g.fillText('Aperçu des modèles du mod   •   0.17.0',592,613)
png(canvas,'../../output/Boss-017.png')
