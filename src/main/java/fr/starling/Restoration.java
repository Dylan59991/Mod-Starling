package fr.starling;

import static fr.starling.Economy.child;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/** Plans are tied to the first accepted position until completion or explicit abandonment. */
final class Restoration {
  record Plan(String name, String[] labels, int[] goals, Item[] examples) {}

  static final Plan[] plans = {
    new Plan(
        "Maison du meunier",
        new String[] {"planches", "escaliers", "vitres"},
        new int[] {12, 4, 4},
        new Item[] {Items.OAK_PLANKS, Items.OAK_STAIRS, Items.GLASS_PANE}),
    new Plan(
        "Puits du village",
        new String[] {"pierres", "clôtures", "dalles"},
        new int[] {10, 4, 6},
        new Item[] {Items.COBBLESTONE, Items.OAK_FENCE, Items.STONE_SLAB}),
    new Plan(
        "Forge abandonnée",
        new String[] {"pierres", "briques", "fours"},
        new int[] {12, 6, 2},
        new Item[] {Items.COBBLESTONE, Items.BRICKS, Items.FURNACE}),
    new Plan(
        "Bibliothèque",
        new String[] {"planches", "bibliothèques", "lanternes"},
        new int[] {12, 6, 2},
        new Item[] {Items.OAK_PLANKS, Items.BOOKSHELF, Items.LANTERN}),
    new Plan(
        "Remparts effondrés",
        new String[] {"pierres taillées", "murets", "torches"},
        new int[] {10, 6, 4},
        new Item[] {Items.STONE_BRICKS, Items.COBBLESTONE_WALL, Items.TORCH})
  };
  static final int DAILY = 4;

  static Plan plan(CompoundTag progress) {
    return plans[progress.getInt("repairs") % plans.length];
  }

  static boolean matches(Block b, Item example) {
    if (b.asItem() == example) return true;
    String key = ForgeRegistries.BLOCKS.getKey(b).getPath();
    if (example == Items.OAK_PLANKS) return b.defaultBlockState().is(BlockTags.PLANKS);
    if (example == Items.OAK_STAIRS) return b instanceof StairBlock;
    if (example == Items.STONE_SLAB) return b instanceof SlabBlock;
    if (example == Items.OAK_FENCE) return b instanceof FenceBlock;
    if (example == Items.GLASS_PANE) return key.endsWith("glass_pane");
    if (example == Items.COBBLESTONE) return b == Blocks.STONE || b == Blocks.COBBLED_DEEPSLATE;
    if (example == Items.FURNACE) return b instanceof AbstractFurnaceBlock;
    if (example == Items.LANTERN) return b instanceof LanternBlock;
    if (example == Items.COBBLESTONE_WALL) return b instanceof WallBlock;
    if (example == Items.TORCH) return b == Blocks.WALL_TORCH;
    return false;
  }

  static boolean village(ServerLevel w, BlockPos pos) {
    return w.isCloseToVillage(pos, 1)
        || !w.getEntitiesOfClass(Villager.class, new AABB(pos).inflate(24), Villager::isAlive)
            .isEmpty();
  }

  static void summary(Pass pass, CompoundTag d, CompoundTag view) {
    if (d.getLong("repairDay") != pass.day) view.putInt("todayRepairs", 0);
    view.putBoolean("nearVillage", village(pass.e.p.serverLevel(), pass.e.p.blockPosition()));
  }

  static void clear(CompoundTag d) {
    for (int i = 0; i < 3; i++) d.remove("phase" + i);
    d.remove("work");
    d.remove("anchor");
    d.remove("village");
  }

  static String abandon(Pass pass) {
    var d = child(pass.state, "special");
    if (!d.contains("anchor")) return "Aucun chantier en cours";
    clear(d);
    return "Plan repris à zéro • XP conservée";
  }

  static void place(Pass pass, BlockPos pos, Block b) {
    var p = pass.e.p;
    var d = child(pass.state, "special");
    if (!pass.active || !Pass.valid(p) || d.getInt("restoreXP") >= 100000) return;
    if (d.getLong("repairDay") != pass.day) {
      d.putLong("repairDay", pass.day);
      d.putInt("todayRepairs", 0);
    }
    if (d.getInt("todayRepairs") >= DAILY) return;
    var w = p.serverLevel();
    var plan = plan(d);
    int part = -1;
    for (int j = 0; j < 3; j++)
      if (matches(b, plan.examples[j])) {
        part = j;
        break;
      }
    if (part < 0) return;
    String dim = w.dimension().location().toString();
    if (d.contains("anchor")) {
      if (!dim.equals(d.getString("village"))
          || pos.distSqr(BlockPos.of(d.getLong("anchor"))) > 256) return;
    } else {
      if (part != 0 || !village(w, pos)) return;
    }
    var done = child(d, "restoredSites");
    if (done.contains(Pass.location(p, pos))) return;
    var work = child(d, "work");
    int[] count = new int[3];
    for (String k : java.util.List.copyOf(work.getAllKeys())) {
      var site = BlockPos.of(Long.parseLong(k));
      int idx = work.getInt(k);
      if (!w.hasChunkAt(site)) return;
      if (site.equals(pos) || !matches(w.getBlockState(site).getBlock(), plan.examples[idx]))
        work.remove(k);
      else count[idx]++;
    }
    for (int j = 0; j < 3; j++) d.putInt("phase" + j, count[j]);
    int stage = 0;
    while (stage < 3 && count[stage] >= plan.goals[stage]) stage++;
    if (stage != part) return;
    if (!d.contains("anchor")) {
      d.putLong("anchor", pos.asLong());
      d.putString("village", dim);
    }
    String key = Long.toString(pos.asLong());
    work.putInt(key, part);
    d.putInt("phase" + part, ++count[part]);
    // No repeated XP from removing and replacing the same support block.
    var credit = child(d, "credited");
    int gain = credit.contains(key) ? 0 : 100;
    credit.putBoolean(key, true);
    if (count[part] == plan.goals[part]) {
      if (part == 2) {
        for (String used : work.getAllKeys())
          done.putBoolean(Pass.location(p, BlockPos.of(Long.parseLong(used))), true);
        Pets.add(d, "repairs", 1);
        Pets.add(d, "todayRepairs", 1);
        clear(d);
        gain += 2000;
        p.sendSystemMessage(
            Component.literal(
                "§6Restauration terminée • "
                    + plan.name
                    + "  +"
                    + 2000 * pass.multiplier()
                    + " XP"));
      } else
        p.sendSystemMessage(
            Component.literal(
                "§dPlan révélé • " + plan.goals[part + 1] + " " + plan.labels[part + 1]));
    }
    int xp = Math.min(100000, d.getInt("restoreXP") + gain * pass.multiplier());
    d.putInt("restoreXP", xp);
    p.displayClientMessage(
        Component.literal(
            "§6"
                + plan.name
                + "  §f"
                + count[part]
                + "/"
                + plan.goals[part]
                + " "
                + plan.labels[part]
                + "  §a+"
                + gain * pass.multiplier()
                + " XP"),
        true);
  }

  static SpecialPasses.Prize prize(int l) {
    Item[] pool = {
      Items.STONE_BRICKS,
      Items.GLASS_PANE,
      Items.LANTERN,
      Items.BRICKS,
      Items.BOOKSHELF,
      Items.CHERRY_PLANKS,
      Items.COPPER_BLOCK,
      Items.MOSS_BLOCK,
      Items.QUARTZ_BLOCK,
      Items.EMERALD
    };
    var s =
        l == 100
            ? new ItemStack(Items.BEACON)
            : l % 10 == 0
                ? LuckyContent.block(2 + l / 20)
                : l % 5 == 0
                    ? LuckyContent.stack(l >= 75 ? "scroll_hard" : "scroll_normal")
                    : new ItemStack(pool[(l - 1 + l / 10) % 10], 8 + 8 * (l / 25));
    return new SpecialPasses.Prize(
        s, l % 2 == 0 ? 500 + 25 * l : 0, l % 25 == 0 ? l == 100 ? 5 : 3 : -1, l == 100 ? 6 : -1);
  }
}
