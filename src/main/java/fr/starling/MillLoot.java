package fr.starling;

import java.util.List;
import net.minecraft.util.RandomSource;

/** Keep mill IDs 49–66. Distribute the additional registry entries across six ranks. */
final class MillLoot {
  static final int FIRST = 49;
  static final int PER_RANK = 3;
  static final List<String> ITEMS =
      new java.util.ArrayList<>(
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
              "mill_plan"));
  static final int NEXT = FIRST + 18;

  static void extend() {
    Starling.ITEMS.getEntries().stream()
        .map(x -> x.getId().getPath())
        .sorted()
        .filter(id -> !ITEMS.contains(id))
        .forEach(ITEMS::add);
  }

  static int slots(int rank) {
    return 8 + PER_RANK + (ITEMS.size() - 18 + 5 - rank) / 6;
  }

  static String lucky(RandomSource random) {
    return "starling:" + ITEMS.get(random.nextInt(ITEMS.size()));
  }
}
