const fs=require("fs"),{createCanvas}=require("@napi-rs/canvas")
const root="src/main/resources/",a=root+"assets/starling/",d=root+"data/starling/",lang={}
function json(file,o){fs.mkdirSync(require('path').dirname(file),{recursive:true});fs.writeFileSync(file+".json",JSON.stringify(o))}
let names="Commun|Inhabituel|Rare|Épique|Légendaire|Mythique|Céleste|Maudit|Noël|Halloween|Pâques|Été|Géant collectif|Secret|Évolutif|Boss|Personnalisé|Instable|Guilde|Mimique".split('|')
let colors="aeb8da 22bf65 207cff 9c32ee f9a305 ef2a19 02cfea 482c66 cc0929 ff781a f57dd8 fbbd32 ffce54 323655 56cc82 980824 fd7aa8 b941ed 296ac7 6e3944".split(" ")
const tint=(c,f)=>'#'+c.match(/../g).map(h=>Math.min(255,Math.floor(parseInt(h,16)*f)).toString(16).padStart(2,'0')).join('')
let can,g,rect=(x,y,w,h,c)=>{g.fillStyle=c;g.fillRect(x,y,w,h)},save=f=>fs.writeFileSync(a+'textures/'+f+'.png',can.toBuffer('image/png'))
function reset(){can=createCanvas(32,32);g=can.getContext('2d');g.imageSmoothingEnabled=false}
const stamp=(pattern,x,y,size,c)=>pattern.split('/').forEach((l,j)=>[...l].forEach((v,i)=>{if(v=='1')rect(x+i*size,y+j*size,size,size,c)}))
let mark='011110/110011/110011/000011/000110/001100/001100/000000/001100/001100'
for(let i=0;i<20;i++){
 let id='lucky_'+i,c=colors[i],rim=['d3e2ff','a4ff97','84dfff','ed9cff','ffe264','ffbf21','fff6dc','b487ee','60da9d','4e2a35','ffeb90','35e8ff','fff6ad','7972cb','ffdd5f','ff7f29','b6fffa','ff9531','fff3bb','f4b47e'][i]
 lang['block.starling.'+id]='Lucky Block • '+names[i]
 for(let top of [false,true]){
 reset()
 for(let x=0;x<32;x+=2)for(let y=0;y<32;y+=2) rect(x,y,2,2,tint(c,.49+.62*(32-y)/32+.12*Math.sin(x*y+3*x+i)))
 for(let j=0;j<4;j++){
 rect(0,0,32,1,tint(rim,.36));rect(1,1,30,1,tint(rim,1));rect(2,2,28,1,tint(rim,.63))
 rect(0,0,8,4,tint(rim,.55));rect(0,0,4,8,tint(rim,.55));rect(1,1,6,2,tint(rim,1));rect(1,1,2,6,tint(rim,1));rect(2,2,2,2,'#fff7dd')
 rect(5,5,2,2,tint(c,1.42));g.translate(32,0);g.rotate(Math.PI/2)
 }
 let pattern=top?'000010000/000111000/001111100/011111110/111111111/011111110/001111100/000111000/000010000':mark
 if(i===9&&!top) pattern='100001/110011/110011/000000/100001/101101/111111/011110'
 if(i===19&&!top)pattern='110011/110011/000000/111111/101101/100001/000000'
 let x=top?7:10,y=top?7:6
 for(let k=-1;k<=1;k++)for(let j=-1;j<=2;j++)stamp(pattern,x+k,y+j,2,tint(c,.28))
 stamp(pattern,x,y+1,2,tint(rim,.86));stamp(pattern,x,y,2,'#fffbed')
 if(top)stamp('010/111/010',13,13,2,tint(c,1.1))
 if(i===8){rect(14,0,4,4,'#ffec69');rect(14,28,4,4,'#ffec69');if(top)rect(1,14,30,4,'#ffd966')}
 if(i===10||i===11)for(let k=0;k<6;k++)rect(3+4*k,24+k%2,4,2,k%2?'#7bfff9':'#fff79d')
 save('block/'+id+(top?'_top':''))
 }
 let base='starling:block/'+id
 let faces=Object.fromEntries(['north','east','south','west','up','down'].map(f=>[f,{texture:f=='up'||f=='down'?'#top':'#side'}]))
 let elements=[{from:[0,0,0],to:[16,16,16],faces}]
 function piece(x,y,z,w,h,b){elements.push({from:[x,y,z],to:[x+w,y+h,z+b],faces:Object.fromEntries(Object.keys(faces).map(f=>[f,{uv:[.5,.5,2,2],texture:'#top'}]))})}
 if(i===4||i===15)for(let k=0;k<5;k++)piece(3+k*2,16,6,2,k%2?1:3,4)
 if(i===8){piece(4,16,6,8,2,4);piece(6,16,4,4,2,8)}
 if(i===10){piece(3,16,7,3,6,2);piece(10,16,7,3,6,2)}
 if(i===9)piece(6,16,6,4,2,4)
 if([5,6,7,13,17].includes(i)){piece(6,16,6,4,1.5,4);piece(7,17.5,7,2,2,2)}
 json(a+'models/block/'+id,{parent:"minecraft:block/block",textures:{particle:base,side:base,top:base+'_top'},elements})
 json(a+'models/item/'+id,{parent:base})
 json(a+'blockstates/'+id,{variants:{"":{model:base}}})
 json(d+'loot_tables/blocks/'+id,{type:'minecraft:block',pools:[{rolls:1,entries:[{type:'minecraft:item',name:'starling:'+id}],conditions:[{condition:'minecraft:survives_explosion'}]}]})
}
for(let [id,name,c] of [['craft_scroll','Parchemin de craft','cd48ff'],['scroll_easy','Parchemin facile','49d53d'],['scroll_normal','Parchemin normal','169cff'],['scroll_hard','Parchemin difficile','fc4134'],['luck_fragment','Fragment de chance','8bfaff'],['luck_elixir','Élixir de chance','3af993'],['luck_charm','Talisman du destin','ffd32e'],['sea_shell','Coquillage nacré','f0a2ab']]){
 reset();lang['item.starling.'+id]=name
 let dark='#341529',gold='#ffd34d'
 if(id.includes('scroll')){
 g.translate(16,16);g.rotate(-.43);g.translate(-16,-16)
 rect(6,5,20,22,dark);rect(7,6,18,20,'#c78139');rect(9,7,14,18,'#ffe8a6')
 for(let y of [4,23]){rect(3,y-1,26,6,dark);rect(4,y,24,4,'#ab5827');rect(4,y,24,2,gold);for(let x of [6,24])rect(x,y-1,2,6,tint(c,.69))}
 rect(13,3,6,10,tint(c,.67));rect(14,4,4,9,tint(c,1.3))
 stamp("00100/01110/11111/01110/00100",11,8,2,'#'+c);stamp("010/111/010",13,10,2,gold)
 for(let x of [11,15,19])for(let y of [18,21])rect(x,y,3,2,'#aa642a')
 }else{
 for(let y=0;y<13;y++){let k=Math.min(y+1,13-y,5)
 if(id==='luck_elixir'&&y<4)k=2
 for(let x=-k;x<k;x++)rect(16+x*2,3+y*2,2,2,x===-k||x===k-1?dark:tint(c,x<0?1.18:.68))}
 if(id==='luck_elixir')rect(11,2,10,4,'#bc7734')
 if(id==='luck_charm')stamp("00100/11111/01110/01010",11,11,2,'#8122c6')
 else rect(12,11,2,5,'#fff8df')
 }
 save('item/'+id);json(a+'models/item/'+id,{parent:'minecraft:item/generated',textures:{layer0:'starling:item/'+id}})
}
for(let l of ['fr_fr','en_us'])json(a+'lang/'+l,{...JSON.parse(fs.readFileSync(a+'lang/'+l+'.json')), ...lang})
json(d+'recipes/craft_scroll',{type:'minecraft:crafting_shaped',pattern:[' P ','ASA',' P '],key:{P:{item:'minecraft:paper'},A:{item:'minecraft:amethyst_shard'},S:{item:'starling:stellar_shard'}},result:{item:'starling:craft_scroll'}})
for(let [i,chance] of [5,13,30,80,170,380,920,65,200,200,200,200].entries()){
 let id='wild_lucky_'+i,feature='starling:'+id
 let cfg=JSON.parse(fs.readFileSync(d+'worldgen/configured_feature/vein_glacium_ore.json'));cfg.config.size=2;cfg.config.discard_chance_on_air_exposure=0;cfg.config.targets.forEach(t=>t.state.Name='starling:lucky_'+i)
 json(d+'worldgen/configured_feature/'+id,cfg)
 let placed=JSON.parse(fs.readFileSync(d+'worldgen/placed_feature/vein_glacium_ore.json'));placed.feature=feature;placed.placement[0]={type:'minecraft:rarity_filter',chance};json(d+'worldgen/placed_feature/'+id,placed)
 json(d+'forge/biome_modifier/'+id,{type:'forge:add_features',biomes:'#minecraft:is_overworld',features:feature,step:'underground_ores'})
}
