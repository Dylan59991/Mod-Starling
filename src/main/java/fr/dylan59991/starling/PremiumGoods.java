package fr.dylan59991.starling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static net.minecraft.world.item.enchantment.Enchantments.*;

/** Special editions use the existing item registry so old saves keep their item IDs. */
@Mod.EventBusSubscriber(modid="starling")
public final class PremiumGoods {
    record Edition(int id,String name,int icon,int rank,int price,boolean coins,String details){}
    static final Edition[] EDITIONS={
        new Edition(930,"Ailes du Néant",8,6,4990,false,"Élytres • Solidité III et Raccommodage"),
        new Edition(931,"Couronne Astrale",11,5,3490,false,"Couronne • Protection IV et Solidité III"),
        new Edition(932,"Cape Céleste",8,5,2990,false,"Cape royale • Solidité III et Raccommodage"),
        new Edition(933,"Monture Éthérée",10,7,5990,false,"Clic droit dans le vide • Un cheval apprivoisé avec selle"),
        new Edition(934,"Pioche Stellar",50,6,4990,false,"Pioche astrale • Efficacité V et Fortune III"),
        new Edition(935,"Set Divine",61,7,7990,false,"4 pièces astrales • Protection IV et Solidité III"),
        new Edition(937,"Aura Astrale",1,6,3990,false,"Tenir en main • Cercle de particules violettes"),
        new Edition(940,"Épée de Foudre",55,3,19900,true,"Épée astrale • Tranchant V et Aura de feu II"),
        new Edition(942,"Set Éthéré",61,4,49900,true,"4 pièces astrales • Protection III"),
        new Edition(944,"Ailes Célestes",8,4,5990,false,"Élytres • Raccommodage et Solidité II"),
        new Edition(950,"Épée Astrale",55,3,12500,true,"Épée astrale • Tranchant IV"),
        new Edition(951,"Pioche Céleste",50,2,9900,true,"Pioche astrale • Efficacité IV"),
        new Edition(952,"Hache Sylvestre",51,2,8750,true,"Hache astrale • Efficacité IV"),
        new Edition(953,"Arc Lunaire",57,3,2990,false,"Arc astral • Puissance V"),
        new Edition(954,"Armure Éthérée",61,4,18900,true,"Plastron astral • Protection IV")
    };
    private static final int[] DAILY={930,931,932,934,935,944};
    static int daily(long time){
        return DAILY[Math.floorMod(time/MarketOffice.DAY,DAILY.length)];
    }
    static Edition edition(int id){
        for(var e:EDITIONS)if(e.id==id)return e;
        throw new IllegalArgumentException("Édition "+id);
    }
    private static ItemStack enchanted(Item item,Enchantment enchantment,int rank){
        var stack=new ItemStack(item);
        stack.enchant(enchantment,rank);
        return stack;
    }
    private static Item astral(int i){return CollectionItems.TYPES.get(i).get();}
    static void describe(ServerPlayer player,net.minecraft.nbt.CompoundTag state,net.minecraft.nbt.CompoundTag held){
        var inventory=player.getInventory();
        for(int i=0;i<inventory.getContainerSize();i++){
            var stack=inventory.getItem(i);
            if(stack.isEmpty())continue;
            int id=stack.hasTag()?stack.getTag().getInt("StarlingEdition"):0;
            if(id==0 && stack.hasCustomHoverName()){
                String name=stack.getHoverName().getString();
                for(var edition:EDITIONS)if(name.equals(edition.name) || name.startsWith(edition.name+" • "))id=edition.id;
            }
            if(id==935 || id==942){
                for(int part=0;part<4;part++)if(stack.is(astral(28+part)))
                    held.putInt("parts"+id,held.getInt("parts"+id) | (1<<part));
            }else if(id>0)held.putBoolean("edition"+id,true);
            if(stack.is(Rewards.TYPES.get(8).get()))held.putBoolean("cape",true);
            if(stack.is(Items.ELYTRA) && stack.getHoverName().getString().equals(Market.FEATURED[0]))held.putBoolean("wings",true);
            if(stack.is(astral(23)) && stack.getHoverName().getString().equals(Market.FEATURED[2]))held.putBoolean("sword",true);
            if(stack.is(CollectionItems.TYPES.get(44).get()))held.putBoolean("crown",true);
        }

        var crates=Loot.account(state);
        for(int i=0;i<Loot.TYPES.length;i++)held.putInt("keys"+i,crates.getInt("key"+i));
        for(int i=0;i<Pets.ELEMENT.length;i++)held.putInt("eggs"+i,Pets.data(state).getInt("egg"+i));
    }
    static void give(ServerPlayer p,int id){
        int count=id==935 || id==942?4:1;
        for(int i=0;i<count;i++)Rewards.give(p,preview(id,i));
    }
    static ItemStack preview(int id,int part){
        String name=edition(id).name;
        if(id==935 || id==942){
            int i=28+Math.floorMod(part,4);
            var piece=enchanted(astral(i),ALL_DAMAGE_PROTECTION,id==935?4:3);
            if(id==935)piece.enchant(UNBREAKING,3);
            piece.getOrCreateTag().putInt("StarlingEdition",id);
            return piece.setHoverName(Component.literal(name+" • "+Catalog.STARLING_ITEMS[i]));
        }
        var stack=switch(id){
            case 930,944 -> enchanted(Items.ELYTRA,UNBREAKING,id==930?3:2);
            case 931 -> enchanted(Rewards.TYPES.get(11).get(),ALL_DAMAGE_PROTECTION,4);
            case 932 -> enchanted(Rewards.TYPES.get(8).get(),UNBREAKING,3);
            case 933,937 -> enchanted(Items.AMETHYST_SHARD,UNBREAKING,1);
            case 934,951 -> enchanted(astral(18),BLOCK_EFFICIENCY,id==934?5:4);
            case 940,950 -> enchanted(astral(23),SHARPNESS,id==940?5:4);
            case 952 -> enchanted(astral(19),BLOCK_EFFICIENCY,4);
            case 953 -> enchanted(astral(25),POWER_ARROWS,5);
            case 954 -> enchanted(astral(29),ALL_DAMAGE_PROTECTION,4);
            default -> throw new IllegalArgumentException("Édition "+id);
        };
        switch(id){
            case 930,932,944 -> stack.enchant(MENDING,1);
            case 931 -> stack.enchant(UNBREAKING,3);
            case 934 -> stack.enchant(BLOCK_FORTUNE,3);
            case 940 -> stack.enchant(FIRE_ASPECT,2);
        }
        stack.getOrCreateTag().putInt("StarlingEdition",id);
        return stack.setHoverName(Component.literal(name));
    }
    private static boolean tagged(ItemStack stack,int id){
        return stack.is(Items.AMETHYST_SHARD) && stack.hasTag() && stack.getTag().getInt("StarlingEdition")==id;
    }
    @SubscribeEvent public static void ride(PlayerInteractEvent.RightClickItem e){
        if(!tagged(e.getItemStack(),933) || e.getEntity().isSpectator())return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var level=p.serverLevel();
        var horse=EntityType.HORSE.create(level);
        if(horse==null)return;
        horse.moveTo(p.getX(),p.getY(),p.getZ(),p.getYRot(),0);
        if(!level.noCollision(horse)){
            p.displayClientMessage(Component.literal("Trouve un espace dégagé pour la monture"),true);
            return;
        }
        horse.setCustomName(Component.literal(edition(933).name));
        horse.tameWithName(p);
        horse.equipSaddle(null);
        horse.setGlowingTag(true);
        if(level.addFreshEntity(horse)){
            e.getItemStack().shrink(1);
            p.startRiding(horse);
        }
    }
    @SubscribeEvent public static void aura(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.isSpectator() || p.tickCount%5!=0)return;
        if(!tagged(p.getMainHandItem(),937) && !tagged(p.getOffhandItem(),937))return;
        for(int i=0;i<10;i++){
            double angle=i*Math.PI/5+p.tickCount*.04;
            p.serverLevel().sendParticles(ParticleTypes.WITCH,p.getX()+Math.cos(angle)*.8,p.getY()+.1,
                    p.getZ()+Math.sin(angle)*.8,1,0,0,0,0);
        }
    }
}
