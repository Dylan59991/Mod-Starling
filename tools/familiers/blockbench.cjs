// Offline conversion with the official Blockbench web codecs. No network access.
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const {chromium} = require('playwright');
const species = require('./species.cjs');
const assets = 'src/main/resources/assets/starling/';
const local = process.argv[2];
const names = fs.readFileSync('src/main/java/fr/dylan59991/starling/Bestiary.java','utf8')
    .split('"""')[1].trim().split(/[|\n]/).map(s => s.trim().slice(1));

async function convert(page, id) {
    const geometry = JSON.parse(fs.readFileSync(assets+'geo/pets/'+id+'.geo.json'));
    const animation = fs.readFileSync(assets+'animations/pets/'+id+'.animation.json','utf8');
    const bitmap = 'data:image/png;base64,'+fs.readFileSync(assets+'textures/entity/pets/'+id+'.png','base64');
    const output = await page.evaluate(async ({id,name,geometry,animation,bitmap}) => {
        newProject(Formats.bedrock);
        Codecs.bedrock.parse(geometry, id+'.geo.json');
        Project.name = name;
        Project.geometry_name = 'starling_'+id;
        const tex = new Texture({name:id+'.png',mode:'bitmap'}).fromDataURL(bitmap).add(false);
        // Set dimensions before the asynchronous preview decode completes.
        tex.width = tex.height = 128;
        Animator.loadFile({name:id+'.animation.json',path:'',content:animation});
        const bb = Codecs.project.compile({compressed:false,raw:true,bitmaps:true});
        const result = JSON.stringify(bb);
        Project.saved = true;
        await Project.close(true);
        return result;
    }, {id,name:names[id],geometry,animation,bitmap});
    const bb = JSON.parse(output);
    assert.equal(bb.textures[0].source,bitmap);
    assert.equal(bb.textures[0].width,128);
    assert.equal(bb.animations.length,3);
    const bones=geometry['minecraft:geometry'][0].bones;
    assert.equal(bb.elements.length,bones.reduce((n,b)=>n+(b.cubes?.length||0),0));
    assert.equal(bb.groups.length,bones.length);
    fs.writeFileSync('blockbench/'+id+'.bbmodel',output+'\n');
}

async function main() {
    assert.equal(names.length,species.length);
    const browser = await chromium.launch({executablePath:process.env.CHROMIUM,
        args:['--enable-unsafe-swiftshader','--disable-dev-shm-usage']});
    try {
        const page = await browser.newPage();
        await page.route('**/*',r => {
            const url = new URL(r.request().url());
            if(url.hostname!=='localhost') return r.abort();
            if(url.pathname==='/') return r.fulfill({path:path.join(local,'bb.html')});
            if(url.pathname==='/dist/bundle.js') return r.fulfill({path:path.join(local,'bundle.js')});
            return r.fulfill({body:'{}',contentType:'application/json'});
        });
        await page.goto('http://localhost/',{timeout:150000});
        console.log('Blockbench',await page.evaluate(()=>{
            // Batch mode uses only the project codecs. Suppress 3D viewport redraws.
            window.requestAnimationFrame = () => 0;
            return Blockbench.version;
        }));
        for(const {id} of species) {
            if(id < Number(process.argv[3] || 0)) continue;
            await convert(page,id);
            console.log(id,names[id]);
        }
    } finally { await browser.close(); }
}
main().catch(e=>{ console.error(e.message.slice(0,350),e.stack.split('\n').slice(-4)); process.exitCode=1; });
