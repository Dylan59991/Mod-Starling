package fr.starling;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("starling")
public class Starling {
  static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(ForgeRegistries.ITEMS, "starling");
  static final DeferredRegister<Block> BLOCKS =
      DeferredRegister.create(ForgeRegistries.BLOCKS, "starling");
  static final DeferredRegister<CreativeModeTab> TABS =
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "starling");
  static final Map<String, RegistryObject<Item>> items = new HashMap<>();

  record Offer(String id, String name, int group, int price) {
    ItemStack stack() {
      return new ItemStack(items.get(id).get());
    }
  }

  public Starling() {
    if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isDedicatedServer())
      throw new IllegalStateException(
          "Starling est réservé au jeu solo. Installe ce mod dans ton profil Minecraft client.");
    var bus = FMLJavaModLoadingContext.get().getModEventBus();
    items.put(
        "stellar_shard",
        ITEMS.register("stellar_shard", () -> new Item(new Item.Properties().rarity(Rarity.RARE))));

    CollectionIndex.load();
    LuckyContent.register();
    Mill.register(bus);
    MillTreasure.register(bus);
    Pets.register(bus);
    Miller.register(bus);
    Santa.register(bus);
    Adventures.register();
    Physical.register();
    Syl.register(bus);
    MillLoot.extend();
    Relics.TYPES.register(bus);
    TABS.register(
        "main",
        () ->
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.starling.main"))
                .icon(() -> new ItemStack(items.get("stellar_shard").get()))
                .displayItems((ctx, out) -> ITEMS.getEntries().forEach(it -> out.accept(it.get())))
                .build());
    BLOCKS.register(bus);
    ITEMS.register(bus);

    TABS.register(bus);
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(Starling::retire);
    Network.init();
  }

  static final Set<String> retired =
      Set.of(
          "construction_plan",
          "royal_seal",
          "builder_hammer",
          "starling_coins",
          "village_heart",
          "prosperity_rune",
          "royal_banner",
          "prosperity_chest",
          "village_contract",
          "arcane_gear",
          "star_stag_spawn_egg",
          "snow_hare_spawn_egg",
          "velvet_cat_spawn_egg",
          "ember_pumpkin_spawn_egg",
          "crystal_golem",
          "elf_egg",
          "ether_dragon");

  static boolean old(String id) {
    return id.startsWith("starling:") && retired.contains(id.substring(9));
  }

  static void retire(MissingMappingsEvent e) {
    for (var m : e.getMappings(Registries.ITEM, "starling"))
      if (retired.contains(m.getKey().getPath())) m.remap(items.get("stellar_shard").get());
    for (var m : e.getMappings(Registries.BLOCK, "starling"))
      if (m.getKey().getPath().equals("town_hall"))
        m.remap(net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS);
    for (var m : e.getMappings(Registries.BLOCK_ENTITY_TYPE, "starling"))
      if (m.getKey().getPath().equals("town_hall")) m.ignore();
    for (var m : e.getMappings(Registries.ENTITY_TYPE, "starling"))
      if (Set.of(
              "townsfolk",
              "siege_lord",
              "star_stag",
              "snow_hare",
              "velvet_cat",
              "ember_pumpkin",
              "crystal_golem",
              "elf_egg",
              "ether_dragon")
          .contains(m.getKey().getPath())) m.ignore();
  }
}
