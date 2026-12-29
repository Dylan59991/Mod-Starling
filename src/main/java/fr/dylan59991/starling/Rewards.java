package fr.dylan59991.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.*;
import java.util.*;

final class Rewards {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Starling.MOD_ID);
    static final List<RegistryObject<Item>> TYPES = new ArrayList<>();

    static {
        for (int i = 0; i < Catalog.ITEMS.length; i++) {
            int id = i;
            TYPES.add(ITEMS.register(Catalog.ITEMS[id], () -> create(id)));
        }
    }

    private static Item create(int id) {
        var props = new Item.Properties().rarity(Rarity.EPIC);
        return switch (id) {
            case 7 -> new SwordItem(Tiers.DIAMOND, 4, -2.4f, props);
            case 8 -> new ElytraItem(props.durability(432));
            case 9 -> new ArmorItem(ArmorMaterials.IRON, ArmorItem.Type.CHESTPLATE, props);
            case 11 -> new ArmorItem(ArmorMaterials.GOLD, ArmorItem.Type.HELMET, props);
            case 0, 2, 5, 10, 12 -> new Item(props) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (player instanceof ServerPlayer sp) {
                        stack.shrink(1);
                        switch (id) {
                            case 0 -> give(sp, new ItemStack(Items.DIAMOND, 3));
                            case 2 -> sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
                            case 5 -> sp.giveExperiencePoints(250);
                            case 10 -> sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 12000));
                            case 12 -> give(sp, new ItemStack(Items.EMERALD, 5));
                        }
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            };
            default -> new Item(props);
        };
    }

    static void give(ServerPlayer p, ItemStack stack) {
        if (!p.addItem(stack) && !stack.isEmpty()) {
            var drop = p.drop(stack, false);
            if (drop != null) drop.setTarget(p.getUUID());
        }
    }

    static void deliver(ServerPlayer p, PassData.State state, Catalog.Prize prize) {
        // Wallet currencies are credited directly, never spawned in creative mode.
        if(prize.item()>=226) CrateItems.deliver(p,state,prize);
        else if (prize.item() >= Holiday.EGG_PRIZE) Holiday.deliver(state.tag(),prize);
        else if (prize.item() >= 32) give(p,new ItemStack(CollectionItems.TYPES.get(prize.item()-32).get(),prize.amount()));
        else if (prize.item() == 1) state.tag().putInt("gems", state.tag().getInt("gems") + prize.amount());
        else if (prize.item() == 4) state.tag().putInt("coins", state.tag().getInt("coins") + prize.amount());
        else give(p, new ItemStack(TYPES.get(prize.item()).get(), prize.amount()));
    }
}
