const species=require('./species.cjs'),mesh=require('./mesh.cjs'),render=require('./render.cjs');
const animations=require('./animation.cjs'),fs=require('fs');
const out='src/main/resources/assets/starling/';
const shapes=new Set();
for(const speciesData of species) {
    const {id}=speciesData;
    const m=mesh(speciesData);
    const shape=JSON.stringify(m.bones);
    if(shapes.has(shape)) throw Error("Duplicate geometry for pet "+id);
    shapes.add(shape);
    if(id < Number(process.argv[2] || 0)) continue;
    const {skin,portrait}=render(m);
    const geometry={format_version:'1.12.0','minecraft:geometry':[{
        description:{identifier:'geometry.starling_'+id,texture_width:128,texture_height:128,
            visible_bounds_width:4,visible_bounds_height:4,visible_bounds_offset:[0,1,0]},
        bones:m.bones
    }]};
    const json=(path,data)=>fs.writeFileSync(out+path,JSON.stringify(data)+'\n');
    json('geo/pets/'+id+'.geo.json',geometry);
    json('animations/pets/'+id+'.animation.json',animations(m));
    fs.writeFileSync(out+'textures/entity/pets/'+id+'.png',skin);
    fs.writeFileSync(out+'textures/gui/'+(id<150?'pets/':'festive/')+id+'.png',portrait);
}
console.log(species.length+' models rendered');
