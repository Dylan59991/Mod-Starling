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
    // Freeze the collection indices of 1.3.1 before appending the new variants.
    var variants =
        List.of(
            "syl_grapes",
            "syl_ruby",
            "syl_violet",
            "syl_amber",
            "syl_garnet",
            "syl_lights",
            "syl_bells",
            "syl_fern",
            "machine_6",
            "machine_7",
            "machine_8",
            "machine_9",
            "machine_10",
            "machine_11",
            "machine_12",
            "machine_13",
            "machine_14",
            "machine_15",
            "syl_dawn",
            "syl_twilight",
            "syl_comet",
            "syl_solstice");
    Starling.ITEMS.getEntries().stream()
        .map(x -> x.getId().getPath())
        .sorted()
        .filter(id -> !ITEMS.contains(id) && !variants.contains(id))
        .forEach(ITEMS::add);
    ITEMS.addAll(variants);
  }

  static int slots(int rank) {
    return 8 + PER_RANK + (ITEMS.size() - 18 + 5 - rank) / 6;
  }

  static String lucky(RandomSource random) {
    return "starling:" + ITEMS.get(random.nextInt(ITEMS.size()));
  }
}
