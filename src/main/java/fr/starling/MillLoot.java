package fr.starling;

import java.util.List;
import net.minecraft.util.RandomSource;

/** Stable crate IDs after the exclusive rod. Three entries per ordinary rarity. */
final class MillLoot {
  static final int FIRST = 49;
  static final int PER_RANK = 3;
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
          "mill_plan");

  static String lucky(RandomSource random) {
    return "starling:" + ITEMS.get(random.nextInt(ITEMS.size()));
  }
}
