// Blockbench coordinates: Y up, face north (-Z), 16 units per block before renderer scale.
module.exports=function mesh({id,kind:k,colors:[fur,dark,cream,trim,glow],detail,palette}) {
 const bones=[], parts=[], sides=[-1,1], ink=0x1b112b, white=0xfffcf6, gold=0xffbd54;
 const is=names=>names.split(' ').includes(k);
 const bone=(name,parent,x,y,z)=>{
    const node={name,pivot:[x,y,z],cubes:[]};
    if(parent) node.parent=parent;
    bones.push(node);
    return node;
 };
 // Cuboid centred in X/Z and anchored on its lower Y face.
 function box(node,x,y,z,w,h,d,color,pattern='') {
    const cube={origin:[x-w/2,y,z-d/2],size:[w,h,d]};
    node.cubes.push(cube); parts.push({cube,color,pattern});
 }
 const root=bone('root',null,0,0,0);
 const body=bone('body','root',0,6,0);
 const flying=is('bird phoenix bee bat butterfly raven ray eagle');
 const serpent=is('snake cobra serpent slug');
 const amphibian=is('frog rabbit hamster squirrel slime mushroom star');
 const biped=is('golem robot tree monkey owl');
 const low=is('turtle croc armadillo turtlehound lizard axolotl hedgehog');
 const hoof=is('stag goat ram antelope horse unicorn giraffe yak cow');
 const large=is('bear panda ape boar yak elephant lion');
 const dragon=k==='dragon', baby=detail==='cub';
 const style=is('ghost skull sleigh')?'flight':is('pumpkin')?'hop':flying?'flight':serpent?'coil':amphibian?'hop':biped?'stride':is('axolotl croc lizard')?'swim':'walk';
 const side=s=>s<0?'right':'left';
 const ears=(h,y,z,offset,high=3)=>{
    for(let s of sides) {
       let ear=bone('ear_'+side(s),h.name,s*offset,y,z);
       box(ear,s*offset,y-.5,z,2,high,2,fur);
       box(ear,s*offset,y+.1,z-.65,1,high-1,1,detail==='fire'?cream:trim);
       box(ear,s*(offset+.45),y+high-.5,z,1,1,2,dark);
    }
 };
 function eyes(h,y,z,dx,bright=false) {
    for(let s of sides) {
       box(h,s*dx,y,z,1,2,1,bright?glow:ink);
       if(!bright) box(h,s*dx,y,z-.05,1,1,1,is('cat wolf')?glow:dark);
       box(h,s*(dx-.08),y+1.23,z-.5,1,1,1,bright?cream:white);
    }
 }
 function crest(h,y,z) {
    for(let s of sides) {
       box(h,3*s,y,z,1,3,1,cream);
       box(h,4*s,y+2,z,1,3,1,gold);
       box(h,5*s,y+3,z,2,1,1,cream);
       box(h,5.5*s,y+4,z,1,2,1,cream);
       if(k==='stag')box(h,2*s,y+1,z,1,2,1,gold);
    }
 }
 function wings(y,z,width,membrane=false) {
    for(let s of sides) {
       let w=bone('wing_'+side(s),'body',2.6*s,y,z);
       for(let i=0;i<width;i++) {
          const x=s*(3.45+i*1.93),v=y+i*.78;
          box(w,x,v,z+i*.47,2,1,3,membrane?trim:cream);
          box(w,x,v-1,z+1+i*.7,2,1,Math.max(2,width+1-i),i%2?fur:trim);
          if(membrane) box(w,x,v-2,z+2+i*.55,2,1,2,dark);
       }
       box(w,s*(2.5+width*1.94),y+width*.73,z+width*.52,1,1,2,glow);
    }
 }
 function legs(top,x,z,thick=2,paired=true) {
    for(let s of sides) for(let end of paired?[-1,1]:[1]) {
       const b=bone((end===1?'rear_':'front_')+side(s),'root',x*s,top,z*end);
       box(b,x*s,1,z*end,thick,Math.max(1,top-1),thick,large?dark:fur);
       box(b,x*s,0,z*end-.27,thick,1,thick+1,is('rabbit cat dog')?cream:dark);
       if(top>4) box(b,x*s,1,z*end,thick+1,1,thick+1,hoof?trim:dark);
    }
 }
 function plume(y,back) {
    const tail=bone('tail','body',0,y,back);
    box(tail,0,y-1,back+1,3,3,3,dark);
    box(tail,0,y,back+3,4,4,3,fur);
    const tip=bone('tip','tail',0,y+1,back+4);
    box(tip,0,y+1,back+5,5,4,3,trim);
    box(tip,0,y+3,back+6,4,4,2,detail==='fire'?glow:cream);
    box(tip,0,y+6,back+5,2,2,2,detail==='fire'?0xff8e15:trim);
    if(detail==='fire') for(let s of sides) {
       box(tip,s*2,y+3,back+4.4,1,3,2,0xffcb16);
       box(tip,s*2,y+5,back+4,1,2,1,0xff6913);
    }
 }
 function tail(y,z) {
    if(is('fox squirrel') || detail==='fire') return plume(y,z);
    const base=bone('tail','body',0,y,z);
    if(is('rabbit bear panda hamster goat sheep ram yak deer stag boar armadillo cow frog')) {
       box(base,0,y-1,z+.8,2,2,2,cream);
    } else if(dragon || is('lizard croc axolotl dino')) {
       box(base,0,y-1,z+1.5,3,3,4,fur);
       const tip=bone('tip','tail',0,y,z+3.5);
       box(tip,0,y-.2,z+5,2,2,4,trim);
       box(tip,0,y+1,z+7,1,2,2,glow);
       if(dragon || k==='axolotl') box(tip,0,y+2,z+6,1,1,3,trim);
    } else {
       box(base,0,y-1,z+1,2,2,3,fur);
       const tip=bone('tip','tail',0,y,z+2);
       box(tip,0,y,z+2.7,2,3,2,k==='raccoon'?ink:fur);
       box(tip,0,y+2.8,z+3.4,2,2,2,k==='lion'?dark:trim);
       box(tip,0,y+4.6,z+3,2,1,2,cream);
    }
 }
 const holiday=require('./holiday.cjs');
 const rig={id,k,detail,fur,dark,trim,cream,glow,body,bone,bones,box,legs,eyes,side,sides,ink,white,gold,wings};
 if(id>=150 && id<250 && holiday.build(rig)) {
    // Holiday-exclusive anatomy.
 } else if(serpent) {
    const head=bone('head','body',0,7,-2);
    box(body,0,0,0,6,3,5,dark);
    box(body,0,2,-1,4,4,4,fur);
    box(body,0,4,-2,3,4,3,trim);
    box(body,0,3,-3,2,4,2,cream);
    if(k==='cobra')box(body,0,4,-.5,8,6,2,dark);
    box(head,0,7,-3,6,4,5,fur);
    box(head,0,6.6,-5,5,1,3,cream);
    eyes(head,8,-5.45,1.8,true);
    if(k==='slug')ears(head,11,-4,2,3);
    else box(head,0,7,-7,1,1,2,0xe64278);
    tail(1,2);
 } else if(is('slime mushroom star')) {
    const head=bone('head','body',0,3,0);
    box(body,0,0,0,7,2,7,dark);
    box(head,0,1,0,8,6,8,fur);
    box(head,0,7,0,7,1,7,trim);
    eyes(head,3,-4,2);
    if(k==='mushroom') {
       box(head,0,6,0,12,2,12,cream);
       box(head,0,8,0,11,2,11,fur,'spots');
       box(head,0,10,0,7,2,7,trim,'spots');
       for(let s of sides)box(head,s*3,8,-5.5,2,2,1,white);
    } else if(k==='star') {
       box(head,0,8,0,3,3,3,trim);
       for(let s of sides)box(body,5*s,3,0,4,3,4,trim);
    } else box(head,-2,5,-4,2,1,1,cream);
    if(detail==='crown')box(head,0,8,0,3,2,3,gold);
 } else if(is('crab scorpion')) {
    box(body,0,2,0,8,4,7,fur);
    for(let s of sides) {
       for(let i=0;i<3;i++) {
          let leg=bone('leg_'+side(s)+i,'root',s*3,3,2*i-2);
          box(leg,4*s,2,i*2-2,3,1,1,trim); box(leg,5.5*s,0,i*2-2,1,3,1,dark);
       }
       let claw=bone('claw_'+side(s),'body',3*s,4,-3);
       box(claw,4*s,3,-4,2,2,4,dark);box(claw,5*s,3,-6,3,3,3,fur);
       box(claw,4*s,5,-7,2,1,2,trim);
    }
    eyes(body,3,-3.6,1.7,true);
    if(k==='crab'){
       box(body,0,6,0,3,4,3,trim);box(body,0,10,0,1,1,1,cream);
    } else plume(3,3);
 } else if(is('bee butterfly ray')) {
    box(body,0,4,0,5,4,7,fur);
    box(body,0,3.8,1,6,5,2,dark);
    box(body,0,4.7,4,2,2,2,dark);
    eyes(body,5,-3.52,1.45);
    for(let s of sides)box(body,s*1.5,8,-2,1,2,1,dark);
    wings(8,-1,k==='bee'?2:4,k==='ray');
    if(k==='ray')tail(6,4);
 } else if(is('bird phoenix owl duck eagle raven rooster')) {
    const h=bone('head','body',0,8,-2);
    const base=flying?4:3;
    box(body,0,base,0,6,5,7,fur);box(body,0,base,-3,4,4,2,cream);
    box(h,0,base+4,-2,7,6,6,fur);
    if(k==='owl')for(let s of sides)box(h,s*1.6,base+5,-5,3,3,1,cream);
    eyes(h,base+6,-5.18,1.98);
    box(h,0,base+4.8,-5.8,k==='duck'?5:2,2,3,k==='raven'?dark:gold);
    if(is('phoenix rooster')) for(let i=0;i<3;i++)box(h,0,base+10,-3+i,2,3-i,1,trim);
    if(!flying) legs(3,1.6,.1,1,false);
    wings(base+4,0,is('phoenix eagle')?4:3);
    const fan=bone('tail','body',0,base+2,3);
    for(let s=-1;s<=1;s++)box(fan,1.3*s,base+1+Math.abs(s),5,1,2,k==='phoenix'?8:4,s===0?glow:trim);
 } else if(biped) {
    const h=bone('head','body',0,9,-1);
    legs(4,2,0,3,false);
    box(body,0,3,0,7,6,5,fur,'spots');
    box(body,0,5,-2.5,4,3,1,dark);
    box(body,0,6,-3,2,1,1,glow);
    box(h,0,9,-.5,8,6,6,fur);box(h,0,10,-3.53,7,3,1,dark);
    eyes(h,10.45,-4,2,true);
    for(let s of sides){
       let arm=bone('front_'+side(s),'body',4*s,8,0);
       box(arm,5*s,4,0,3,5,4,trim);box(arm,5*s,2,-.5,3,3,4,dark);
       box(h,4*s,11,-1,2,2,2,trim);
    }
    if(k==='tree') {
       box(h,0,14,0,10,3,8,0x569b26,'spots');box(h,1,17,0,5,2,6,0x94c428);
       if(detail==='horns')crest(h,15,-1);
    }
    if(k==='robot') {box(h,0,15,0,1,2,1,dark);box(h,0,17,0,2,1,2,glow);}
    if(k==='monkey')tail(5,2);
 } else {
    const height=low?2:hoof?6:amphibian?3:4;
    const length=amphibian?6:low?10:9;
    const width=large || is('turtle armadillo')?8:6;
    const pattern=detail==='spots'||k==='giraffe'?'spots':detail==='stripes'||k==='hyena'?'stripes':'';
    const neck=k==='giraffe'?6:hoof||dragon?2:0;
    const y=height+(low?1:2)+neck, z=-length/2-.85;
    const h=bone('head','body',0,y+1,z+1.2);
    box(body,0,height,0,width,low?4:5,length,fur,pattern);
    box(body,0,height-.15,-1,width-1,2,length-1,cream);
    if(neck>0)box(body,0,height+2,z+2,4,neck+2,4,trim);
    if(is('turtle armadillo hedgehog turtlehound')) {
       box(body,0,height+3,.6,9,2,9,dark);box(body,0,height+5,.65,7,2,7,trim,'spots');
    }
    if(dragon || is('dino hedgehog turtlehound') || detail==='spikes' || detail==='crystal') {
       for(let i=0;i<4;i++)box(body,(i%2-.5)*1.5,height+(low?5:4),-2+2*i,2,2+(i%3),2,i%2?trim:glow);
    }
    if(detail==='mushroom'||detail==='flower') {
       box(body,0,8,1,2,3,2,cream);box(body,0,11,1,5,2,5,trim,'spots');
    }
    if(is('cat wolf fox dog raccoon') || dragon) {
       box(body,0,height+.5,z+2,6,5,2,cream);
       box(body,0,height+1.2,z+.8,2,2,1,gold);
       box(body,0,height+1.7,z+.32,1,1,1,glow);
    }
    legs(height+1,width/2-1.08,length/2-1.4,large?3:2);
    if(k==='lion' && !baby) box(h,0,y-.95,z+1,10,8,5,dark);
    const faceW=hoof?6:8;
    box(h,0,y,z,faceW,6,6,fur,pattern);
    for(let s of sides) {
       if(is('panda raccoon dog') || palette==='patch')box(h,2.4*s,y+1.9,z-2.95,3,3,1,dark);
       if(is('fox wolf cat dragon')) box(h,3.65*s,y+.4,z-.6,1,2,4,cream);
    }
    eyes(h,y+2,z-3.18,faceW/2-1.45,palette==='void'||palette==='night'||palette==='lava');
    if(is('croc lizard dino turtle frog axolotl')) {
       box(h,0,y,z-3,6,2,k==='croc'?7:3,cream);
       if(k==='croc')box(h,0,y+1,z-4,5,2,5,fur);
    } else {
       let snout=hoof||dragon?4:is('cat rabbit hamster')?2:3;
       box(h,0,y-.1,z-3,hoof?4:5,2,snout,cream);
       box(h,0,y+1.32,z-3-snout/2,2,1,1,k==='griffin'?gold:k==='boar'?trim:ink);
    }
    if(is('fox wolf cat dog rabbit bat hyena griffin'))ears(h,y+5.9,z+1,2.75,k==='rabbit'?6:3);
    if(is('bear lion hamster panda squirrel raccoon ape')) for(let s of sides)box(h,3.5*s,y+4.6,z+1,2,2,2,dark);
    if(is('stag antelope')) crest(h,y+5,z+.7);
    if(is('ram goat cow yak giraffe')||dragon)for(let s of sides) {
       box(h,2.65*s,y+5,z+1,2,3,2,trim);box(h,3.1*s,y+7,z+2,1,2,2,cream);
       if(k==='ram')box(h,3.65*s,y+3,z+.47,1,3,3,gold);
    }
    if(is('horse unicorn')) {
       box(h,0,y+4,z+1,2,3,5,trim);ears(h,y+5.6,z+1,2);
       if(k==='unicorn')box(h,0,y+6,z-1.5,1,4,1,gold);
    }
    if(k==='elephant') {
       box(h,0,y-2,z-4,2,5,2,fur);box(h,0,y-2,z-5,2,2,2,trim);
       for(let s of sides)box(h,4.4*s,y+1,z+.7,3,5,2,dark);
    }
    if(k==='axolotl')for(let s of sides)for(let i=0;i<3;i++)box(h,(4.3+i*.55)*s,y+i*2,z+1,2,2,1,trim);
    if(detail==='tuft'||detail==='star')box(h,0,y+4,z-3,1,1,1,glow);
    if(k==='bat'||dragon||k==='griffin'||detail==='wings') wings(height+4,0,dragon?(baby?2:4):3,k==='bat'||dragon);
    if(!is('turtle frog'))tail(height+2,length/2);
 }
 // Distinct silhouettes for related species. Coordinates are local to the head's
 // crown and back surface, so ornament cubes follow the existing animation bones.
 const h=bones.find(b=>b.name==='head');
 const top=body.cubes.length?body.cubes[0].origin[1]+body.cubes[0].size[1]:0;
 function ridge(count,height=2,color=trim) {
    for(let i=0;i<count;i++)box(body,0,top-.25,3-i*1.6,1,height+(i%2),2,i%2?color:glow);
 }
 function armor(width,depth,color) {
    box(body,0,top-1,1,width,2,depth,color);
    for(let s of sides)box(body,s*(width/2-.5),top-2,1,1,3,depth,gold);
 }
 function accents(head,y,z) {
    const crown=(n,metal=gold)=>{
       box(head,0,y-.2,z,5,1,4,metal);
       for(let i=-1;i<=1;i++)box(head,2*i,y+.5,z-1.5,1,i===0?n:n-1,1,i===0?glow:metal);
    };
    const horns=(x,height,color=trim)=>{
       for(let s of sides) {
          box(head,s*x,y-1,z,1,height,2,color);
          box(head,s*(x+.48),y+height-1,z+.8,1,1,2,glow);
       }
    };
    const plume=(n,color=trim)=>{
       for(let i=0;i<n;i++)box(head,0,y-.3,z-1+i,2,n+1-i,1,i%2?color:glow);
    };
    const leaves=(n)=>{
       box(head,0,y-.4,z,1,n,1,0x68a543);
       for(let s of sides)box(head,s*1.2,y+n-1.5+s*.4,z,2,1,2,s<0?0x84cd30:0x468f25);
    };
    const mask=(color)=>{
       for(let s of sides)box(head,s*2.7,y-1,z-2.8,2,1,1,color);
    };
    switch(id){
       case 26: mask(cream);break;
       case 27: ridge(2,1,dark);break;
       case 30: leaves(3);break;
       case 31: mask(dark);break;
       case 33: plume(2);break;
       case 35: armor(7,3,trim);break;
       case 37: crown(2);break;
       case 40: leaves(6);break;
       case 42: ridge(4,5);break;
       case 49: horns(3,5,0x705038);break;
       case 52: mask(ink);ridge(1,1,ink);break;
       case 55: leaves(2);break;
       case 56: plume(3);break;
       case 58: crown(3);break;
       case 59: horns(2,4);break;
       case 62: mask(cream);break;
       case 63: armor(7,4,dark);break;
       case 66: plume(3);break;
       case 67: leaves(2);break;
       case 68: leaves(3);break;
       case 71: horns(1.5,3);break;
       case 72: plume(2);break;
       case 73: horns(1.5,5);break;
       case 74: armor(9,4,cream);break;
       case 77: plume(2);break;
       case 80: armor(7,5,trim);break;
       case 84: horns(3,4);break;
       case 85: horns(3,3);break;
       case 86: armor(8,3,cream);break;
       case 88: ridge(4,3);break;
       case 89: plume(3);break;
       case 90: crown(3);break;
       case 93: mask(cream);break;
       case 94: crown(3);break;
       case 95: mask(gold);break;
       case 99: mask(dark);break;
       case 101: horns(2,2);break;
       case 102: horns(4,6,0x7d4326);break;
       case 105: horns(2,5,gold);break;
       case 106: crown(2);break;
       case 107: plume(4);break;
       case 109: plume(3);break;
       case 110: mask(cream);break;
       case 113: ridge(4);break;
       case 115: horns(1,4);break;
       case 116: plume(2,dark);break;
       case 117: crown(4);break;
       case 119: plume(2);break;
       case 121: horns(3,3);break;
       case 122: horns(1.5,4);break;
       case 123: leaves(3);break;
       case 124: mask(trim);ridge(1,1);break;
       case 125: leaves(4);break;
       case 126: ridge(3);break;
       case 127: mask(cream);break;
       case 130: leaves(2);break;
       case 131: mask(trim);break;
       case 132: crown(4,dark);break;
       case 134: armor(7,2,dark);break;
       case 135: horns(2,2);break;
       case 137: mask(glow);break;
       case 139: horns(2,2);break;
       case 140: crown(3);break;
       case 141: horns(2.6,5);break;
       case 142: mask(gold);break;
       case 143: horns(1,2);break;
       case 145: horns(2,5);break;
       case 148: ridge(3);break;
    }
 }
 if(h){
    const skull=h.cubes[0];
    accents(h,skull.origin[1]+skull.size[1],skull.origin[2]+skull.size[2]/2);
 }
 if(id===54)box(body,0,5,5.5,1,1,3,ink);
 if(id===118)for(let s of sides)box(body,2*s,6,0,2,2,2,glow);
 if(id>=150 && id<250)holiday.decorate(rig);
 if(id>=250){
   const star=bone("constellation","root",0,16,0);
   for(let s of sides) {
     const x=s*(4+id%4), y=12+(id%7);
     box(star,x,y,id%5-2,1,3,1,glow);box(star,x,y+1,id%5-2,3,1,1,id>=300?trim:gold);
   }
 }
 return {id,bones,parts,style};
};
