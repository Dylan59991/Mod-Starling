// Run from the repository root after changing projects or exporting models.
const fs = require('node:fs');
const assert = require('node:assert/strict');
const species = require('./species.cjs');
const assets = 'src/main/resources/assets/starling/';
const read = file => JSON.parse(fs.readFileSync(file, 'utf8'));
const seen = new Set();

for (const {id} of species) {
    const file = 'blockbench/'+id+'.bbmodel';
    const project = read(file);
    const model = read(assets+'geo/pets/'+id+'.geo.json')['minecraft:geometry'][0];
    const clips = read(assets+'animations/pets/'+id+'.animation.json').animations;
    const texture = fs.readFileSync(assets+'textures/entity/pets/'+id+'.png', 'base64');
    assert.equal('geometry.'+project.model_identifier, model.description.identifier, file);
    assert.equal(project.textures.length, 1, file);
    assert.equal(project.textures[0].source, 'data:image/png;base64,'+texture, file);
    assert.equal(project.elements.length, model.bones.reduce((n,b)=>n+b.cubes.length,0), file);
    const groups = new Map(project.groups.map(g=>[g.uuid,g.name]));
    assert.deepEqual([...groups.values()].sort(), model.bones.map(b=>b.name).sort(), file);
    for (const element of project.elements) {
        for (const face of Object.values(element.faces)) assert.equal(face.texture, 0, file);
    }
    assert.equal(project.animations.length, Object.keys(clips).length, file);
    for (const animation of project.animations) {
        const clip = clips[animation.name];
        assert.equal(animation.loop, clip.loop ? 'loop' : 'once', file);
        assert.equal(animation.length, clip.animation_length, file);
        assert.deepEqual(Object.keys(animation.animators).map(uuid=>groups.get(uuid)).sort(),
            Object.keys(clip.bones).sort(), file);
    }
    const shape = JSON.stringify(model.bones.map(b=>[b.name,b.parent,b.pivot,b.cubes.map(c=>[c.origin,c.size,c.rotation])]));
    assert(!seen.has(shape), 'Duplicate shape in '+file);
    seen.add(shape);
}
console.log(seen.size+' distinct models with matching textures, rigs and animation tracks');
