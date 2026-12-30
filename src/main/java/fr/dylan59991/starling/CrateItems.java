package fr.dylan59991.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.*;
import net.minecraftforge.registries.RegistryObject;
import java.util.*;

final class CrateItems {
    static final List<RegistryObject<Item>> KEYS=new ArrayList<>(), RELICS=new ArrayList<>();
    static void register() {
        // Keep the 0.7.x item registry order when upgrading an existing world.
        for(int i=0;i<Loot.BIRTHDAY;i++) registerKey(i);
        for(int i=0;i<150;i++){
            int id=i;
            RELICS.add(Rewards.ITEMS.register("relique_"+i,()->create(id)));
        }
        for(int i=Loot.BIRTHDAY;i<Loot.TYPES.length;i++) registerKey(i);
    }

    private static void registerKey(int id) {
        KEYS.add(Rewards.ITEMS.register("cle_crate_"+id,()->new Item(new Item.Properties().rarity(Rarity.RARE)){
            @Override public Component getName(ItemStack stack){return Component.literal(Loot.name(Loot.physical(id)));}
            @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
                var stack=player.getItemInHand(hand);
                if(player instanceof ServerPlayer p && !p.isSpectator()){
                    var t=Loot.account(PassData.state(p).tag());
                    if(t.getInt("key"+id)>=Integer.MAX_VALUE-100) return InteractionResultHolder.fail(stack);
                    stack.shrink(1);
                    Pets.add(t,"key"+id,1);
                    Pets.add(t,"rev",1);
                    p.displayClientMessage(Component.literal("+1 "+Loot.name(Loot.virtual(id))),true);
                }
                return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
            }
        }));
    }
    private static Item create(int id){
        var props=new Item.Properties().rarity(Rarity.values()[Loot.rank(250+id)/2]);
        return switch(id/15){
            case 0,8 -> new SwordItem(Tiers.DIAMOND,3+id%3,-2.4f,props);
            case 1 -> new PickaxeItem(Tiers.DIAMOND,1,-2.8f,props);
            case 2 -> new ArmorItem(ArmorMaterials.DIAMOND,ArmorItem.Type.CHESTPLATE,props);
            default -> new Item(props){
                @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
                    var s=player.getItemInHand(hand);
                    if(player instanceof ServerPlayer p) {
                        var effects=new MobEffect[]{MobEffects.MOVEMENT_SPEED,MobEffects.DAMAGE_BOOST,MobEffects.DIG_SPEED,MobEffects.REGENERATION,MobEffects.FIRE_RESISTANCE};
                        p.addEffect(new MobEffectInstance(effects[id%5],600+200*(id%3),id%2));
                        s.shrink(1);
                    }
                    return InteractionResultHolder.sidedSuccess(s,level.isClientSide);
                }
            };
        };
    }
    static void deliver(ServerPlayer p,PassData.State state,Catalog.Prize prize) {
        int i=prize.item(),n=prize.amount();
        if(i>=820) Rewards.give(p,new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("minecraft",Catalog.VANILLA[i-820])),n));
        else if(i==Loot.BIRTHDAY_KEY) Rewards.give(p,new ItemStack(KEYS.get(Loot.BIRTHDAY).get(),n));
        else if(i==Loot.BIRTHDAY_TOKEN) Pets.add(Loot.account(state.tag()),"key"+Loot.BIRTHDAY,n);
        else if(i<238) Rewards.give(p,new ItemStack(KEYS.get(i-226).get(),n));
        else if(i<250) Pets.add(Loot.account(state.tag()),"key"+(i-238),n);
        else if(i<400) Rewards.give(p,new ItemStack(RELICS.get(i-250).get(),n));
        else if(i==814) state.earn(n,0);
        else if(i>=815) Rewards.give(p,new ItemStack(Rewards.TYPES.get(i==815?1:4).get(),n));
        else {
            var t=Pets.data(state.tag());
            if(i<750) Pets.award(t,i-400);
            else if(i<810){
                if(PetGear.power(t,i-750)>0) Pets.add(t,"dust",10);
                else t.putInt("power"+(i-750),1);
            } else Pets.add(t,i<812?"egg"+(i-802):i==812?"dust":"egg5",n);
            Pets.add(t,"rev",1);
        }
    }
}
