// Stable bestiary order. Each entry describes a skeleton, a palette and its ornaments.
const rows = [
 'fox.ember.fire wolf.ice.crystal dragon.violet stag.leaf bird.azure',
 'golem.rock tree.moss bee.honey rabbit.snow slime.aqua',
 'cat.void turtlehound.lava turtle.tide.crystal axolotl.fairy phoenix.sun',
 'griffin.ivory bat.plum bear.cocoa lion.gold ram.ivory',
 'panda.panda unicorn.fairy.wings mushroom.ruby owl.cocoa squirrel.cosmos',
 'raccoon.ember bear.ice bear.chestnut cat.frost.spots wolf.ash stag.moss cat.honey.spots lion.sun.fire',
 'raccoon.flame lizard.aqua cat.plum stag.flame.fire bird.sky.fairy cobra.violet cat.azure.tuft tree.leaf',
 'unicorn.pink dragon.ruby snake.leaf horse.sun.fire slime.violet.crown croc.forest horse.snow.wings wolf.void',
 'tree.forest elephant.rock horse.plum cat.amber.stripes robot.tide bee.gold mushroom.flame stag.ember.fire',
 'boar.chestnut stag.gold cobra.plum.dorsal frog.moss armadillo.violet wolf.snow stag.bronze crab.violet',
 'dino.tide dragon.plum bear.leaf panda.ash fox.amber.wings ape.moss cat.night horse.pink',
 'dragon.azure bear.silver hyena.ash fox.ice lion.honey.cub dog.patch turtle.leaf.flower unicorn.aqua',
 'ape.night lizard.ruby.spikes yak.azure lion.plum golem.cocoa dragon.silver giraffe.gold lion.flame',
 'serpent.azure phoenix.flame duck.honey turtle.moss raccoon.ash cat.violet.star stag.ivory butterfly.sun',
 'antelope.azure goat.ivory dog.ash squirrel.cocoa.wings robot.silver tree.chestnut monkey.cocoa star.flame',
 'phoenix.gold monkey.plum dragon.tide rabbit.snow.wings golem.azure yak.cocoa slug.leaf ray.pink',
 'wolf.azure bat.void stag.frost raven.night dragon.honey.royal crab.plum bear.ash hamster.amber',
 'robot.sky dog.violet ape.leaf bear.snow.cub robot.moss stag.azure fox.flame hedgehog.cobalt',
 'cow.ruby.mushroom cobra.leaf robot.cobalt golem.night dragon.lava dog.snow snake.violet rooster.flame',
 'dragon.ember.cub ram.ivory.wings bear.cobalt lion.amber cat.plum.tuft golem.bronze stag.amber scorpion.ruby',
 'golem.cobalt tree.forest.horns dog.lava.fire cat.ice.spots eagle.snow',
 'cat.void.witch cat.ember.pumpkin cat.night.curse cat.sky.ghost cat.night.vamp dog.ivory.bones wolf.void.shade wolf.aqua.ghost wolf.ash.beast wolf.lava.fire',
 'witch.plum.hair wizard.void.hat dragon.ruby.devil dragon.violet.imp dragon.lava.inferno ghost.snow.curious ghost.sky.frozen ghost.plum.shade ghost.ice.wisp ghost.violet.soul',
 'pumpkin.ember.live pumpkin.flame.laugh pumpkin.plum.curse pumpkin.ember.jack golem.ember.pumpkin spider.void.giant spider.snow.ghost spider.moss.toxic spider.night.curse spider.plum.queen',
 'bat.ash.moon bat.night.dark bat.ruby.vamp bat.sky.ice vampire.void.small vampire.night.noble bones.ivory.plain bones.snow.bow bones.ash.blade bones.ivory.king',
 'zombie.moss.plain zombie.forest.toxic zombie.flame.fire zombie.violet.witch mummy.ivory.wrap mummy.amber.king skull.snow.soul ghost.void.flare reaper.night.scythe horse.lava.rider',
 'stag.chestnut.bells stag.gold.holly stag.cocoa.young stag.frost.crystal sleigh.ruby.gifts elf.leaf.bells elf.forest.hammer elf.moss.shield elf.plum.magic elf.leaf.king',
 'santa.ruby.big santa.ruby.small ghost.ember.star snowman.snow.red snowman.ice.hat ape.ice.red bear.snow.young bear.ivory.red bear.ice.frozen panda.panda.festive',
 'penguin.night.holly penguin.cobalt.frozen penguin.ash.joy owl.cocoa.holly owl.ice.ice owl.cosmos.red fox.ember.red fox.snow.silver fox.sky.crystal fox.cosmos.star',
 'wolf.ash.red wolf.frost.crystal wolf.snow.silver cat.chestnut.red cat.ice.crystal cat.cosmos.star rabbit.snow.red rabbit.ice.silver squirrel.chestnut.bells squirrel.frost.crystal',
 'stag.amber.young stag.ice.silver stag.sun.star dragon.ruby.holly dragon.sky.crystal dragon.cosmos.star phoenix.ember.holly griffin.ice.wings ghost.aqua.snow raven.night.red',
];
// Base, shadow, fur, bright trim, magic.
const palettes = {
 ember:'ed5016 69202a fff1cd ff9716 ffe950', flame:'ff7011 a72a13 ffe4ae ffbe29 fff58a',
 lava:'402033 1b1229 f28428 ff4809 ffc626', ruby:'ce2348 600e31 fff1c6 ff6040 ffcd4f',
 ice:'d5eaff 5770bc f8fcff 92cffd 60eaff', frost:'98bffe 3d54a2 effaff 78a4fb 3bdaff',
 snow:'ece5ff 8877aa ffffff cccafa ffa1bf', silver:'adb8eb 464671 e1eeff 979bd0 84e7ff',
 sky:'65caff 3067ca ccfaff 9aeeff f3edff', aqua:'22c6f7 1c54a0 aefbff 2ee7fa 90fff7',
 azure:'428af6 263984 c0edff 2bceff 9ef8ff', cobalt:'305acf 172363 90bbff 5e96fc 53e6ff',
 tide:'1b9eb6 183460 a2ffd4 57cef9 97fff1', fairy:'86c9ff 4559bd fff5ff c171fc ff9fe6',
 cosmos:'6861df 241e75 a8e5ff 679eff eac9ff', violet:'9534cd 411471 e19afc c560ff ffd573',
 plum:'7421ad 260e58 cf7dfb 9e43ed ff5aea', void:'2e174d 160931 693694 5a2a82 fc36ff',
 night:'25224b 100e24 514aa4 474275 9b67ff', pink:'ec83ec 914095 ffe5fa cc66ec fff5ae',
 leaf:'64bb2e 215638 d6ef98 a1e63c ffdd64', forest:'2c6945 173a32 c4a665 66a137 ebd267',
 moss:'779925 354d20 d1db65 9ddb35 ffc643', gold:'efaa23 965221 fff2ae ffce30 fff88b',
 sun:'ffbb12 c54b10 fff6b0 ff780d ffff5a', amber:'df7e21 8d3520 ffe1a2 ffb238 ffef73',
 honey:'faaa19 52233a fffbbe ffdf43 fff8ad', ivory:'fff3d4 9a6554 fffbff e6b064 ffd975',
 ash:'81749b 3f3458 e8e2f4 aaa0bd c8baff', rock:'826662 3e3042 c9a97b a8896a ffd55c',
 chestnut:'a05a34 562531 f0bb77 c46f33 ffa94f', cocoa:'91502e 502439 f3c487 c17d44 f8dd6e',
 bronze:'b4692d 692f22 fbd29c e89a40 ffd354', panda:'efebff 282138 fffaff 42365d 86df86',
 patch:'f4e3bf 332137 fff5db a74a1e ffc666'
};
module.exports=rows.join(' ').split(' ').map((entry,id)=>{
 const [kind,palette,detail='']=entry.split('.');
 const colors=palettes[palette].split(' ').map(x=>parseInt(x,16));
 return {id,kind,palette,detail,colors};
});

// Brillants, then Astrals. Reuse the locomotion rigs with constellation ornaments.
const rigs=[1,0,3,2,14,15,26,52,35,38,21,47,69,80,149,59,86,18,19,5,23,149,23,116,97,54,7,64,144,144,8,4,56,57,71,20,50,73,81,24,112,65,112,9,9,65,65,13,12,107];
const astral=[...rigs.slice(0,30),38,30,56,19,57,71,20,50,73,81,...rigs.slice(40)];
for(const [theme,ids] of [rigs,astral].entries()) ids.forEach((base,n)=>{
 const {kind,detail}=module.exports[base];
 const palette=(theme?['cosmos','violet','azure','night','plum']:['ice','sun','ivory','pink','gold','aqua'])[n%(theme?5:6)];
 const colors=palettes[palette].split(' ').map(x=>parseInt(x,16));
 colors[4]=theme?0xc1faff:0xfff298;
 module.exports.push({id:module.exports.length,kind,detail,palette,colors});
});
