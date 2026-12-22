package fr.starling;

import java.util.List;
import net.minecraft.util.RandomSource;

/** Preserve IDs 49–66 for the mill, then append two village items per rarity. */
final class MillLoot {
  static final int FIRST = 49;
  static final int PER_RANK = 3;
  static final int VILLAGE = 18;
  static final int VILLAGE_PER_RANK = 2;
  static final List<String> ITEMS =
      List.of(
          "corn",
          "barley",
          "rice",
          "raw_salt",
          "wheat_flour",
          "corn_flour",
          "barley_flour",
          "rice_flour",
          "fine_salt",
          "cocoa_powder",
          "coal_powder",
          "dough",
          "iron_gear",
          "millstone",
          "machine_oil",
          "drive_shaft",
          "repair_kit",
          "mill_plan",
          "construction_plan",
          "village_contract",
          "starling_coins",
          "enchanted_flour",
          "royal_seal",
          "mana_crystal",
          "builder_hammer",
          "royal_banner",
          "prosperity_rune",
          "arcane_gear",
          "village_heart",
          "prosperity_chest");

  static String lucky(RandomSource random) {
    return "starling:" + ITEMS.get(random.nextInt(ITEMS.size()));
  }
}
