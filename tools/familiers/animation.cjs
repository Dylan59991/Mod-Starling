// Export only tracks with bones present in this skeleton.
module.exports=function animations({bones,style,id}){
 const all={};
 for(const action of ['idle','move','attack']){
    const move=action==='move',hit=action==='attack';
    const fly=style==='flight',hop=style==='hop',swim=style==='swim'||style==='coil';
    const duration=hit?.45:move?.55+(id%4)*.05:fly?1.2:2.4+(id%4)*.1;
    const tracks={};
    const zero=[0,0,0];
    function keys(bone,channel,values) {
       if(!bones.some(b=>b.name===bone))return;
       const channelKeys={};
       values.forEach((value,i)=>channelKeys[(duration*i/(values.length-1)).toFixed(3)]=value);
       (tracks[bone]??={})[channel]=channelKeys;
    }
    const rot=(b,...v)=>keys(b,'rotation',v);
    const pos=(b,...v)=>keys(b,'position',v);
    const wave=(b,x,y,z)=>rot(b,[x,y,z],zero,[-x,-y,-z],zero,[x,y,z]);
    if(hit){
       pos('root',zero,[0,-.4,1],[0,1.3,-4],[0,.5,-2],zero);
       rot('body',zero,[-12,0,0],[16,0,0],[5,0,0],zero);
       rot('head',zero,[-9,0,0],[20,0,0],zero);
       rot('tail',zero,[16,0,0],[-18,0,0],zero);
    }else{
       if(fly) pos('root',[0,3,0],[0,4.2,0],[0,3,0],[0,4.2,0],[0,3,0]);
       else if(move&&hop) pos('root',zero,[0,2.4,0],[0,3.2,0],[0,2.4,0],zero);
       else if(move&&!swim)pos('root',zero,[0,.48,0],zero,[0,.48,0],zero);
       pos('body',zero,[0,move?.2:.32,0],zero);
       wave('body',move?3:1.6,swim&&move?9:0,0);
       wave('head',move?3:2,move?0:6,move?0:2);
       wave('tail',3,swim?30:move?21:13,0);
       rot('tip',zero,[0,16,0],zero,[0,-16,0],zero);
    }
    for(const s of [-1,1]){
       const side=s<0?'right':'left';
       const reach=hit?36:move?(hop?19:28):0;
       wave('front_'+side,hop?reach:reach*s,0,0);
       wave('rear_'+side,hop?-reach:-reach*s,0,0);
       for(let i=0;i<4;i++) wave('leg_'+side+i,0,reach*s*(i%2?1:-1),0);
       wave('claw_'+side,hit?26:5,12*s,0);
       rot('ear_'+side,zero,zero,[0,0,9*s],zero,zero);
       const flap=(fly||move?37:11)*s;
       const stroke=[[0,0,flap],[0,0,-flap],[0,0,flap]];
       rot('wing_'+side,...(fly&&!move?[...stroke,...stroke.slice(1)]:stroke));
    }
    all['animation.familier.'+action]={loop:!hit,animation_length:+duration.toFixed(3),bones:tracks};
 }
 return {format_version:'1.8.0',animations:all};
};
