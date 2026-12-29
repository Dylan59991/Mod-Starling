package fr.dylan59991.starling;

import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.*;
import java.util.*;

final class CollectionItems {
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Starling.MOD_ID);
    static final List<RegistryObject<Item>> TYPES = new ArrayList<>();
    static final String[] NAMES = {
        "Pierre astrale","Briques astrales","Pavés astraux","Bois astral","Planches astrales",
        "Verre astral","Pilier astral","Bloc de cristal","Lampe astrale","Autel astral",
        "Minerai astral","Minerai solaire","Minerai lunaire","Cristal brut","Gemme astrale","Gemme solaire",
        "Lingot astral","Lingot lunaire","Pioche astrale","Hache astrale","Pelle astrale","Houe astrale",
        "Canne à pêche astrale","Épée astrale","Dague astrale","Arc astral","Marteau astral","Bâton magique",
        "Casque astral","Plastron astral","Jambières astrales","Bottes astrales","Pomme astrale","Baie lunaire",
        "Pain magique","Champignon astral","Poisson céleste","Fruit solaire","Potion de soin","Potion de mana",
        "Potion de vitesse","Potion d’expérience","Anneau astral","Amulette lunaire","Couronne céleste",
        "Talisman du voyage","Clé astrale","Coffre astral","Grimoire astral","Pièce Starling"
    };
    static final String[] IDS = ("pierre briques paves bois planches verre pilier bloc_cristal lampe autel " +
            "minerai_astral minerai_solaire minerai_lunaire cristal_brut gemme_astrale gemme_solaire lingot_astral lingot_lunaire " +
            "pioche hache pelle houe canne epee_astrale dague arc marteau baton casque plastron_astral jambieres bottes " +
            "pomme baie pain champignon poisson fruit soin mana vitesse experience anneau amulette couronne_celeste " +
            "talisman cle coffre_astral grimoire_astral piece_starling").split(" ");

    static void register() {
        for (int i=0;i<IDS.length;i++) {
            int id=i;
            String name=IDS[i];
            if (id<13) {
                var block=BLOCKS.register(name,()->{
                    var props=BlockBehaviour.Properties.copy(id==5?Blocks.GLASS:id==3?Blocks.OAK_LOG:
                            id==4?Blocks.OAK_PLANKS:Blocks.STONE).lightLevel(s->id==8?15:id>=7?7:0);
                    return id==3?new RotatedPillarBlock(props):id==5?new GlassBlock(props):new Block(props);
                });
                TYPES.add(Rewards.ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties())));
            } else TYPES.add(Rewards.ITEMS.register(name,()->create(id)));
        }
    }

    private static Item create(int id) {
        var p=new Item.Properties().rarity(Rarity.RARE);
        var tier=Tiers.DIAMOND;
        return switch (id) {
            case 18 -> new PickaxeItem(tier,1,-2.8f,p);
            case 19 -> new AxeItem(tier,5,-3,p);
            case 20 -> new ShovelItem(tier,1.5f,-3,p);
            case 21 -> new HoeItem(tier,-3,0,p);
            case 22 -> new FishingRodItem(p.durability(256));
            case 23 -> new SwordItem(tier,4,-2.4f,p);
            case 24 -> new SwordItem(tier,1,-1.4f,p);
            case 25 -> new BowItem(p.durability(640));
            case 26 -> new AxeItem(tier,8,-3.3f,p);
            case 28,29,30,31,44 -> new ArmorItem(ArmorMaterials.DIAMOND,switch(id) {
                case 29 -> ArmorItem.Type.CHESTPLATE;
                case 30 -> ArmorItem.Type.LEGGINGS;
                case 31 -> ArmorItem.Type.BOOTS;
                default -> ArmorItem.Type.HELMET;
            },p);
            case 32,33,34,35,36,37 -> new Item(p.food(new FoodProperties.Builder()
                    .nutrition(4+id-32).saturationMod(0.7f).build()));
            case 27,38,39,40,41,42,43,45,47,48 -> new Active(id,p);
            default -> new Item(p);
        };
    }

    private static final class Active extends Item {
        final int id;
        Active(int id, Properties props) { super(props.stacksTo(id==27 || id==42 || id==43 || id==45?1:16)); this.id=id; }
        @Override public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
            ItemStack stack=player.getItemInHand(hand);
            if (!world.isClientSide) {
                switch(id) {
                    case 27 -> {
                        var v=player.getLookAngle();
                        var bolt=new SmallFireball(world,player,v.x,v.y,v.z);
                        bolt.setPos(player.getX()+v.x,player.getEyeY()+v.y,player.getZ()+v.z);
                        world.addFreshEntity(bolt);
                        player.getCooldowns().addCooldown(this,40);
                    }
                    case 38 -> player.heal(10);
                    case 39 -> player.getCooldowns().removeCooldown(TYPES.get(27).get());
                    case 40 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,1800,1));
                    case 41,48 -> player.giveExperiencePoints(id==41?100:350);
                    case 47 -> {
                        if (!player.getInventory().contains(new ItemStack(TYPES.get(46).get()))) {
                            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Clé astrale requise"),true);
                            return InteractionResultHolder.fail(stack);
                        }
                        player.getInventory().clearOrCountMatchingItems(s->s.is(TYPES.get(46).get()),1,player.inventoryMenu.getCraftSlots());
                        player.getInventory().placeItemBackInInventory(new ItemStack(Items.DIAMOND,5));
                    }
                    default -> {
                        player.addEffect(new MobEffectInstance(id==42?MobEffects.DAMAGE_BOOST:
                                id==43?MobEffects.NIGHT_VISION:MobEffects.MOVEMENT_SPEED,1200));
                        player.getCooldowns().addCooldown(this,2400);
                    }
                }
                if (id>=38 && id<=41 || id==47 || id==48) stack.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(stack,world.isClientSide);
        }
    }
}
