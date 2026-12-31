package fr.dylan59991.starling;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

@Mod(Starling.MOD_ID)
public final class Starling {
    public static final String MOD_ID = "starling";
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public Starling(FMLJavaModLoadingContext context) {
        software.bernie.geckolib.GeckoLib.initialize();
        CollectionItems.register();
        CrateItems.register();
        CrateNetwork.register();
        CollectionItems.BLOCKS.register(context.getModEventBus());
        Rewards.ITEMS.register(context.getModEventBus());
        PassNetwork.register();
        MarketNetwork.register();
        PetNetwork.register();
        Companion.TYPES.register(context.getModEventBus());
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.starling.main"))
                .icon(() -> new ItemStack(Items.NETHER_STAR))
                .withTabFactory(StarlingTab::new)
                .displayItems((parameters, output) -> Rewards.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
        TABS.register(context.getModEventBus());
    }

    private static final class StarlingTab extends CreativeModeTab {
        private StarlingTab(Builder builder) {
            super(builder);
        }

        // Minecraft masque par défaut les catégories vides.
        @Override
        public boolean shouldDisplay() {
            return true;
        }
    }
}
