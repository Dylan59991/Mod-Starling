// The same cubes and box UVs are used for inventory icons and wearable models.
const fs=require('node:fs'),render=require('./render.cjs');
const dir='src/main/resources/assets/starling/';
for(const folder of ['geo/gear','textures/entity/gear','textures/gui/festive'])
    fs.mkdirSync(dir+folder,{recursive:true});
const black=0x170e28,white=0xf6f1ff,gold=0xffb933,red=0xe01737,green=0x159549,
      orange=0xff7209,ice=0x92eaff,purple=0x9021dc,cream=0xffe7ce;
const halloween=[
 '51228a 7825c2 961dea f87b08 521059 fbf0d9 4b176f ac192d 33a9ff 2b1933',
 '7425c6 8a60b4 fddcbf f97300 63dfff 662f93 b3053e f22b04 b54dfe 5b506c',
 '5e18a5 73deff 633e87 ff7612 6c18ce 930a39 ece3ce f54211 88af22 309be5',
 '7220bf 4281fa 75458f f5920a b70c3c e1cfcd df3211 818522 51a7e7 422858',
 '581783 460e65 e7d6cf e27d08 8b1946 cb2027 689532 29a4fc 9333cd 5e3d71',
 '672298 476bea 76449d ff7a02 b90e28 f0360e 92ae31 63d2fe ab2fee ccc1db'
];
const winter=[
 'de0e33 e31632 4284eb 8cc1fe 99552a 28902a dd1430 ff2434 158e43 79b9ff',
 'ffc429 259c38 bfe5fd ff9d16 d81324 6badfa 8225b4 b7bbef c50d21 aa642a',
 'd70b2b 317be2 7732c5 adcfff bf1431 9d4829 17862a e90b30 da2131 84bdff',
 'd61417 60adff 4334c8 ffa211 b9d6ff 18933c 954026 d7182d c62d28 ffad1b',
 'e3182c 83dfff ffa714 b0cfff ae6535 009449 dd173a f13030 fcb629 b6e7ff',
 'd81a2b 731136 73bafb e01118 934527 16923a e71b2a 718ddd d1191e eaa022'
];
const colors=[...halloween,...winter].join(' ').split(' ').map(c=>parseInt(c,16));
const sides=[-1,1];
function model(id) {
    const parts=[],cubes=[];
    function box(x,y,z,w,h,d,color,pattern='') {
        const cube={origin:[x-w/2,y,z-d/2],size:[w,h,d]};
        parts.push({cube,color,pattern}); cubes.push(cube);
    }
    const n=id-60,i=n%60,v=i%10,xmas=n>=60;
    const c=colors[n],light=xmas?white:0xe283ff;
    const gem=xmas?([gold,gold,ice,white,gold,red,white,gold,green,ice][v]):
        [gold,ice,cream,orange,red,red,0xace62a,orange,ice,cream][v];
    function star(x,y,z,color) {
        box(x,y-1,z,1,3,1,color);
        box(x,y,z,3,1,1,color);
        box(x,y,z-.3,1,1,1,white);
    }
    function present(x,y,z,w){
        box(x,y,z,w,w,w,red);
        box(x,y,z,1,w+1,w+1,gold);
        box(x,y+w/2,z,w+1,1,w+1,gold);
        for(let s of sides)box(x+s,y+w,z,2,1,1,gold);
    }
    function face(x,y,z,skull=false){
        box(x,y,z,5,4,3,skull?cream:orange);
        for(let s of sides)box(x+s,y+2,z-1.6,1,1,1,black);
        box(x,y+.35,z-1.6,3,1,1,black);
        if(!skull)box(x,y+4,z,1,1,1,green);
    }
    function antlers(){
        for(let s of sides) {
            for(let a=0;a<4;a++)box(s*(2+a),1+a,0,2,2,1,c);
            box(s*3,3,0,1,3,1,gold);
            box(s*5,5,0,1,2,1,cream);
        }
    }
    if(id<60) {
        // Egg shells, highlights and themed ornaments.
        const winterEgg=id===7;
        for(let j=0;j<7;j++){
            const size=[7,10,12,12,11,9,6][j];
            const base=winterEgg?[green,red,red,green,red,red,white]:[black,purple,orange,orange,orange,purple,black];
            // Bevel all four corners of each band of shell.
            box(0,j*2,0,size,2,size-4,base[j]);
            box(0,j*2,0,size-4,2,size,base[j]);
            box(0,j*2,0,size-2,2,size-2,base[j]);
        }
        if(winterEgg) {
            for(let s of sides) {
                star(3.8*s,6,-6,gold);
                box(s*3,10,-4,1,1,1,gold);
                box(s*2,2,-5,1,1,1,white);
            }
            star(0,7,-6.5,white);
            for(let s of sides)box(s*2,14,0,4,2,2,green);
            box(0,14,-1,2,2,2,red);
        } else {
            for(let s of sides)box(2*s,7,-6,2,2,1,black);
            box(0,4,-6,5,1,1,black);
            for(let s of sides)box(s*3,5,-6,1,1,1,black);
            box(0,14,0,2,2,2,green);
            for(let s of sides){
                box(s*2,7,-6.25,1,1,1,0xffbb15);
                box(s*4,5,-5.7,1,4,1,0xcd4008);
                box(s*2,10,-4,1,1,1,0xffce42);
            }
        }
    } else if(i<(xmas?8:10)) {
        if(xmas&&i===4)antlers();
        else if(xmas&&i===6)present(0,0,0,7);
        else if(!xmas&&i===3){
            box(0,0,0,9,6,7,orange);face(0,1,-3);box(0,6,0,2,2,2,green);
        } else if(!xmas&&[5,6,7].includes(i)){
            box(0,0,0,8,3,6,i===5?cream:black);
            if(i===5)face(0,0,-2,true);
            if(i===7)for(let s of sides){
                box(4*s,0,0,3,3,3,red);box(5*s,2,0,2,3,2,red);box(4*s,5,0,1,2,1,orange);
            }
            if(i===6)for(let s of sides){
                box(s,1,-3,1,1,1,red);
                for(let a=-1;a<=1;a++){
                    box(4*s,2,a*2,3,1,1,purple);box(s*5,-1,a*2,1,3,1,c);
                }
            }
        } else {
            const tall=!xmas&&(i===4||i===9);
            box(0,0,0,xmas?10:12,xmas?2:1,8,xmas?white:c);
            box(0,1,0,8,tall?6:3,6,c);
            if(!xmas) {
                box(0,1.3,0,9,1,7,i===4||i===9?red:black);
                box(0,1,-3.6,2,2,1,gem);
            }
            if(!tall){
                for(let j=0;j<3;j++) box(j*.85,3+j,0,7-2*j,2,5-j,i===7&&j===0?white:c);
                box(3.5,5,0,2,2,2,c);box(4.5,4,0,2,2,2,xmas?white:c);
                if([1,2,5,8].includes(i))star(-1,3,-3,gold);
                if(!xmas&&i===2)for(let s of sides)box(5*s,-1,0,1,2,1,purple);
            } else if(i===9)for(let j=-1;j<2;j++)box(j*3,-1,-3,1,3,1,red);
        }
    } else if(i<(xmas?14:20)) {
        for(let s of sides) {
            box(0,0,3*s,9,1,1,c);
            box(4*s,0,0,1,1,6,c);
            for(let j=-1;j<2;j++)box(4*s,.8,j*2,1,1+((v+j+3)%3),1,c);
        }
        for(let j=-1;j<=1;j++){
            box(3*j,.7,-3,1,2+(j===0?1:0),1,c);
            if(!xmas&&[2,3].includes(v))face(3*j,0,-3,v===2);
            else if(xmas&&[8,1].includes(v))box(j*3,1,-3,2,2,2,red);
            else if(j===0)star(0,2,-3.6,gem);
            else box(j*3,2,-3,1,1,1,light);
        }
    } else if(i<(xmas?20:30)||xmas&&i>=50||i>=(xmas?30:40)&&i<(xmas?40:50)) {
        const scarf=i<(xmas?20:30),collar=xmas&&i>=50;
        for(let s of sides){
            box(0,-1,s*3,8,2,1,c);box(s*4,-1,0,1,2,6,c);
            if(!scarf&&!collar)box(s*3,-2,0,1,5,2,gem);
            if(scarf)box(s-.5,-4-(s<0?1:0),-3.5,2,s<0?5:4,1,c);
        }
        if(xmas && i===15)star(-1,-3,-4,white);
        if(xmas && i===16)star(1,-2,-4,gold);
        if(xmas && [30,35,38,55].includes(i))for(let side of sides){
            box(3*side,-1,-3.5,2,2,1,green);
            box(3*side,0,-4,1,1,1,red);
        }
        if(!xmas && [22,41].includes(i)) {
            for(let side of sides)for(let y of [-2,0,2]){
                box(side*2,y,-4.5,2,1,1,purple);
                box(side*3,y-1,-4.5,1,2,1,light);
            }
            box(0,-2,-5,3,4,2,red);
        }
        if(!xmas && [21,25,27,28,29,44,46,47].includes(i)){
            for(let j=-2;j<=2;j++)box(j*1.8,-2-Math.abs(j+v)%3,-3,1,3,1,c);
        }
        if(xmas&&[14,56].includes(i))for(let j=-1;j<=1;j++)box(3*j,-1,-3.1,1,2,1,white);
        if(!xmas&&[3,7,9].includes(v))face(0,-3,-4,v!==3);
        else if(xmas&&[37,53].includes(i))present(0,-3,-4,3);
        else if(xmas&&[50,18].includes(i)){box(0,-3,-4,2,3,2,gold);box(0,-4,-4,3,1,2,gold);}
        else if(xmas&&i===59){
            box(0,0,-3,1,3,1,gold);
            for(let side of sides)box(side*3,0,-3,1,2,1,gold);
            box(0,-1,-4,2,2,1,red);
        } else if(xmas||v%2)star(0,-2,-4,gem);
        else {box(0,-2,-4,3,3,1,gem);box(0,-1,-4.5,1,1,1,light);}
        if(!xmas&&v===6)for(let s of sides)box(s*3,-3,-3,1,3,1,0x90d735);
    } else if(i<(xmas?30:40)) {
        for(let j=0;j<6;j++)box(0,-j,1+.55*j,6+j,1,2,c);
        // Embroidery on the outside of the cape, visible from behind the pet.
        for(let side of sides) for(let j=1;j<=5;j++){
            box((2+j*.45)*side,-j,1.8+.55*j,1,1,1,xmas?white:light);
        }
        if(xmas&&v===7)present(0,-4,5,3);
        else if(!xmas && [3,5,8,9].includes(v)) {
            box(0,-4,5,5,4,1,v===3?orange:cream);
            for(let side of sides)box(side,-2,5.6,1,1,1,black);
            box(0,-4,5.6,3,1,1,black);
        } else star(0,-3,5,gem);
        box(0,.3,1,7,1,3,xmas?white:gem);
        for(let j=-2;j<=2;j++)box(j*2,-5-(j%2===0?1:0),5,2,2,2,j%2?c:gem);
        if(!xmas&&[3,5,8,9].includes(v))face(0,-4,3,v!==3);
        else star(0,-2,1,gem);
    } else {
        if(xmas&&v===4)antlers();
        else for(let s of sides){
            for(let j=0;j<6;j++){
                const len=xmas?6-Math.floor(j*.65):6-Math.floor(j*.6)+(j%2?1:0);
                box(s*(1.4+j*1.6),j*.9-len/2,1+j*.35,2,len,1,c);
                box(s*(1.4+j*1.6),j*.9+len/2,1+j*.35,2,1,1,xmas?white:gem);
                if(j%2===0)box(s*(1.4+j*1.6),j*.9-len/2-1,1+j*.35,1,2,1,light);
                if([2,4,8].includes(v))box(s*(1.4+j*1.6),j*.9,0.6+j*.35,1,1,1,gem);
            }
        }
        if(xmas&&v===6)present(0,-1,0,3);
        else star(0,0,0,gem);
    }
    const {skin,portrait}=render({parts,id:id+500,angle:id<60?.36:.42});
    const label=(id<60?'egg':'gear')+id;
    fs.writeFileSync(dir+'textures/gui/festive/'+label+'.png',portrait);
    if(id<60)return;
    const geometry={format_version:'1.12.0','minecraft:geometry':[{
        description:{identifier:'geometry.starling_gear_'+id,texture_width:128,texture_height:128},
        bones:[{name:'accessory',pivot:[0,0,0],cubes}]
    }]};
    fs.writeFileSync(dir+'geo/gear/'+id+'.geo.json',JSON.stringify(geometry)+'\n');
    fs.writeFileSync(dir+'textures/entity/gear/'+id+'.png',skin);
}
model(6);model(7);
for(let id=60;id<180;id++)model(id);
