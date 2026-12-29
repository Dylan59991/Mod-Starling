// Special body plans reuse the standard body, head, limb and wing tracks.
function build({id,k,detail,fur,dark,trim,cream,glow,body,bone,box,legs,eyes,side,sides,ink,white,gold}) {
    const red=0xc51f39,green=0x218346;
    const head=(y,z=0)=>bone('head','body',0,y,z);
    if(k==='spider') {
        box(body,0,4,2,7,5,6,fur,'spots');
        const h=head(5,-2);
        box(h,0,3,-2,6,4,5,dark);
        for(const s of sides) {
            box(h,1.3*s,4,-4.6,2,2,1,id===177?0xbeff2d:id===176?glow:0xff134f);
            box(h,s,2,-4,1,2,1,cream);
            for(let i=0;i<4;i++) {
                const b=bone('leg_'+side(s)+i,'body',s*2,5,1.6*i-2);
                const x=5+(i===1||i===2?2:0)+(id===175?1:0),z=i*2.7-3;
                box(b,s*(x/2+1),5,z,x,1,2,trim);
                box(b,s*x,2,z,1,4,1,fur);
                box(b,s*(x+.65),0,z,1,3,1,dark);
            }
        }
        if(id===176)box(body,0,9,2,4,1,3,white);
        if(id===177)for(let s of sides)box(body,s*2,8,2,1,3,2,0xa2f12e);
        if(id===179)for(let s=-1;s<=1;s++)box(h,s*2,7,-2,1,3-Math.abs(s),1,gold);
    } else if(k==='pumpkin') {
        const h=head(5);
        const size=id===171?9:10;
        box(h,0,1,0,size,9,9,fur);
        for(let i=-2;i<=2;i++)box(h,2.1*i,1+Math.abs(i)*.45,0,2,9-Math.abs(i),10-Math.abs(i),i%2?trim:fur);
        for(let s of sides)box(h,s*2.4,6,-5,2,2,1,id===170?ink:0xffef45);
        for(let i=-3;i<=3;i++)box(h,i,3+(Math.abs(i)===3?1:0),-5,1,i%2?2:1,1,id===173?glow:ink);
        box(h,0,10,0,2,id===172?4:2,2,green);
        box(h,1,11,0,3,1,2,0x83b533);
        if(id===173)box(h,0,12,0,1,2,1,0x87ce35);
        for(let s of sides)box(body,s*3,0,0,2,2,3,dark);
    } else if(k==='ghost'||k==='skull') {
        const h=head(7);
        const skull=k==='skull',height=skull?6:7+id%3;
        box(h,0,5,0,8,height,7,fur);
        box(h,0,5+height,0,6,1,5,trim);
        if(id===167||id===197)box(h,0,6,-3.6,6,5,1,ink);
        for(const s of sides){
            box(h,s*1.9,8,-3.9,2,skull?2:3,1,id===167||id===197?glow:ink);
            if(!skull){
                let arm=bone('front_'+side(s),'body',s*3,7,0);
                box(arm,s*4.2,4,0,2,4,2,trim);
                box(arm,s*5.4,3,-.25,1,2+id%3,2,fur);
            }
        }
        if(skull){
            for(let i=-1;i<2;i++)box(h,i*2,3,-2,1,2,2,cream);
            box(h,0,6,-3.6,1,1,1,dark);
        } else {
            for(let i=-2;i<=2;i++){
                const len=2+((id+i*i+2*i)%4);
                box(body,1.6*i,5.3-len,0,2,len,5,i%2?trim:fur);
            }
            if(id===165)box(h,0,6,-4,1,1,1,ink);
            if(id===248)for(let s of sides)box(h,s*2,12,0,1,4,2,white);
        }
    } else if(k==='sleigh'){
        for(let s of sides){
            box(body,s*3,1,0,1,1,13,gold);
            for(let z of [-3,3])box(body,s*3,2,z,1,2,1,dark);
            box(body,s*3,2,-6,1,2,1,gold);
        }
        box(body,0,3,0,8,3,10,red);
        box(body,0,6,4,8,4,2,red);
        box(body,0,10,4,8,1,2,gold);
        for(let s of sides) {
            box(body,s*2,6,0,4,s===1?4:3,4,s===1?green:trim);
            box(body,s*2,6,-2,1,4,1,gold);
        }
        eyes(body,4,-5,2);
    } else if(k==='snowman'||k==='penguin'){
        const snow=k==='snowman';
        const h=head(8);
        box(body,0,1,0,8,7,7,fur);
        box(body,0,2,-3.25,6,6,1,white);
        box(h,0,8,0,7,6,6,fur);
        if(!snow)box(h,0,8,-3,6,4,1,cream);
        eyes(h,10,-3.6,1.85);
        box(h,0,9,-4,snow?1:3,1,snow?4:2,0xff9b1d);
        if(snow)for(let i=0;i<3;i++)box(body,0,2+2*i,-4,1,1,1,ink);
        for(let s of sides){
            const b=bone('front_'+side(s),'body',4*s,7,0);
            box(b,s*(snow?5:4.5),snow?5:3,0,snow?3:2,snow?1:5,2,snow?0x713326:dark);
            box(body,s*2,0,-1,3,1,4,snow?trim:gold);
        }
    } else if(['wizard','witch','bones','vampire','zombie','mummy','reaper','santa','elf'].includes(k)){
        const height=detail==='small'?6:8;
        const h=head(height);
        const undead=['bones','reaper','vampire'].includes(k);
        const skin=undead?0xffefe3:['elf','witch','santa','wizard'].includes(k)?0xffc399:fur;
        legs(3,1.65,0,k==='bones'?1:2,false);
        box(body,0,3,0,6,height-2,4,k==='zombie'?0x317681:fur);
        box(body,0,4,0,6,1,5,dark);
        if(!undead)box(body,0,4,-2.5,2,1,1,gold);
        box(h,0,height,0,8,6,6,skin);
        if(k==='bones'||k==='reaper') {
            for(let s of sides)box(h,s*2,height+2,-3,2,2,1,ink);
            box(h,0,height+1,-3,1,1,1,ink);
            for(let i=0;i<3;i++)box(body,0,4+1.4*i,-2,5,1,1,cream);
        } else eyes(h,height+2,-3.2,2);
        for(let s of sides){
            let arm=bone('front_'+side(s),'body',s*3,height,0);
            box(arm,s*4,4,0,2,height-3,3,fur);
            box(arm,s*4,3,-.3,2,2,2,skin);
            if(k==='elf')box(h,s*4.5,height+2,0,2,2,2,skin);
            if(k==='witch')box(h,s*3.5,height-2,0,2,7,5,0x632173);
            if(k==='vampire'||k==='reaper')box(body,s*3,2,2.5,3,8,2,detail==='noble'?red:dark);
        }
        if(k==='reaper'){
            box(h,0,height+4,0,9,3,8,dark);
            for(let s of sides)box(h,s*4,height,0,1,5,8,ink);
            box(body,-5,0,-2,1,14,1,0x673458);
            box(body,-7,13,-2,6,2,1,trim);
            box(body,-10,11,-2,1,3,1,cream);
        }
        if(k==='mummy')for(let i=0;i<3;i++)box(h,0,height+i*2,-3.2,8,1,1,cream);
        if(k==='santa') {
            box(h,0,height-1,-3,7,3,2,white);
            box(h,0,height-2,-3,4,1,1,white);
            box(h,0,height+1,-4,2,1,1,0xff9b71);
        }
        if(['hammer','blade','bow','scythe','shield','magic'].includes(detail)&&k!=='reaper'){
            const arm=bone('tool','front_right',-4,4,-2);
            box(arm,-4,3,-2,1,7,1,gold);
            if(detail==='hammer')box(arm,-4,9,-2,4,3,2,ink);
            if(detail==='blade')box(arm,-4,6,-2,2,5,1,cream);
            if(detail==='magic')box(arm,-4,9,-2,2,3,2,glow);
            if(detail==='shield')box(arm,-4,3,-3,4,5,1,trim);
            if(detail==='bow')box(arm,-4,4,-3,1,5,1,0x93542b);
        }
    } else return false;
    return true;
}

function decorate({id,k,detail,fur,trim,glow,body,bones,box,wings,sides,white,gold,ink}) {
    const h=bones.find(b=>b.name==='head');
    if(!h)return;
    const {origin:[,base,front],size:[w,height,depth]}=h.cubes[0];
    const y=base+height,z=front+depth/2,red=0xe01934,green=0x14753a;
    const row=(x,v,d,a,b,c,color)=>box(h,x,y+v,z+d,a,b,c,color);
    function cap(color,witch=false) {
        row(0,0,0,w+2,1,7,witch?0x430b68:white);
        row(0,1,0,w,2,6,color);
        row(.7,3,0,w-2,2,4,color);
        row(2.2,4,0,3,2,3,color);
        row(3.8,witch?4:3,0,2,2,2,witch?color:white);
        if(witch)row(0,1,-3,2,2,1,gold);
    }
    function scarf(color) {
        row(0,-height-.6,1,w,2,6,color);
        row(-2,-height-2,-1.7,2,3,1,color);
        row(-2,-height-2,-1.9,2,1,1,gold);
    }
    if(['witch','hat'].includes(detail)&&id!==214) cap(0x8123c6,true);
    if(k==='elf'&&detail!=='king')cap(detail==='magic'?0x991bdb:id===205?green:red);
    if(k==='santa'||detail==='red'||id===219)cap(red);
    if(id===214){row(0,0,0,9,1,7,ink);row(0,1,0,6,4,5,ink);row(0,1,-2.6,5,1,1,red);}
    if(detail==='king') {
        row(0,0,0,8,1,6,gold);
        for(let i=-1;i<2;i++)row(3*i,1,-2,2,i===0?3:2,2,gold);
        row(0,1,-3,1,2,1,red);
    }
    if(detail==='vamp'&&k==='cat')wings(9,0,3,true);
    if(id===182)for(let s of sides)row(s,-height-.8,-depth/2,1,2,1,white);
    if(detail==='pumpkin') {
        row(0,-3,-depth/2,5,1,1,ink);
        row(0,0,0,2,3,2,green);
        if(id===151)cap(0x622187,true);
    }
    if(detail==='rider'){
        box(body,0,10,1,5,6,4,ink);
        box(body,0,15,1,3,2,3,0xff5700);
        box(body,0,17,1,1,2,1,gold);
    }
    if(['fire','inferno','flare'].includes(detail))for(let i=-2;i<=2;i++)row(1.3*i,-1,0,1,5-Math.abs(i),2,i%2?0xff4b15:0xffa41b);
    if(['frozen','crystal','ice'].includes(detail)){
        for(let s of sides)row(s*(w/2-1),0,.2,1,3+id%2,2,0x63eaff);
        row(0,-2,-depth/2,1,2,1,white);
    }
    if(['shade','curse','dark','moon','bones','silver','beast','ghost','toxic','noble','star','snow','hair','wings','young','soul','wisp','imp','devil'].includes(detail)) {
        const color=detail==='star'?gold:detail==='bones'?white:glow;
        row(0,-2,-depth/2,1,2,1,color);
        for(let s of sides)row(s*(w/2-.6),-1.6,.6,1,2+id%4,2,color);
    }
    if(detail==='holly'||detail==='bells'||id===219){
        row(0,-.3,-1,2,2,2,red);
        for(let s of sides)row(s*1.5,0,-1,2,1,2,green);
    }
    if(id>=200&&['holly','star','red','bells','joy','festive','wings'].includes(detail))scarf(id%2?green:red);
    if(id===201||id===242)for(let s of sides)row(s*4,4,1,2,2,1,0xffeb78);
    if(id===226||id===230||id===233)box(body,0,8,1,7,2,6,red,'spots');
    if(id===198||id===189||id===161)scarf(id===189?gold:0x82249c);
}
module.exports={build,decorate};
