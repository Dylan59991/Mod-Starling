package fr.starling;

import static fr.starling.Syl.*;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

final class SylFarm {
  static final int[] minutes = {5, 10, 15, 20, 25, 30, 45, 60, 90, 120},
      boost = {10, 20, 35, 50, 75},
      prices = {5000, 15000, 35000, 75000, 150000, 500000},
      width = {7, 11, 17, 25, 35, 64};
  static final String[] product = {
    "enchanted_flour",
    "mana_berry",
    "syl_essence",
    "spirit_powder",
    "ancestral_food",
    "magic_crystal",
    "mandrake",
    "eternal_essence",
    "mithril_fragment",
    "dragon_fruit"
  };

  static int area(CompoundTag d) {
    int n = 3 + 2 * d.getInt("farm");
    return n * n;
  }

  static long duration(CompoundTag d, int k) {
    return minutes[k]
        * 60000L
        * 100
        / (100 + boost[d.getInt("farm")] + (d.getBoolean("machine4") ? 30 : 0));
  }

  // Each timestamp describes a whole field, without forcing any chunk to load.
  static void update(CompoundTag d, long now) {
    if (!d.getBoolean("machine0")) return;
    long start = d.getLong("cropTime");
    if (start == 0) return;
    if (start > now) {
      d.putLong("cropTime", now);
      return;
    }
    int k = d.getInt("crop");
    long time = duration(d, k);
    long elapsed = Math.min(8 * 3600000, now - start);
    int cycles = (int) (elapsed / time);
    if (cycles == 0) return;
    int stored = d.getInt("store" + k);
    boolean auto = d.getBoolean("machine1") && d.getBoolean("machine2");
    int cap = d.getBoolean("machine3") ? 4096 : area(d);
    if (!auto) cycles = 1;
    d.putInt(
        "store" + k, Math.min(cap, stored + cycles * area(d) * (d.getBoolean("machine5") ? 2 : 1)));
    d.putLong("cropTime", now - elapsed % time);
    if (!auto) d.remove("cropTime");
  }

  static String action(Economy e, int n, Network.Request r) {
    var d = data(e);
    int i = r.id();
    long now = System.currentTimeMillis();
    update(d, now);
    if (n == 11) {
      if (r.op().equals("decor") && i >= 0 && i < 15 && spend(e, 250)) {
        reward(e, "syl_decor_" + i);
        return "Décoration reçue";
      }
      if (r.op().equals("house") && i >= 0 && i < 6) return house(e, i);
      if (r.op().equals("visit")) return visit(e.p);
      return "250 $ par décoration";
    }
    if (i < 0 || i > 9) return "Culture inconnue";
    switch (r.op()) {
      case "plant":
        if (!d.getBoolean("machine0")) return "Installe un générateur de Sylve";
        if (i > 6 && !d.getBoolean("machine5")) return "Installe un autel de mutation";
        if (!spend(e, 0, new ItemStack(Items.WHEAT_SEEDS))) return "Une graine de blé requise";
        d.putInt("crop", i);
        d.putLong("cropTime", now);
        return "Champ planté • " + area(d) + " parcelles";
      case "harvest":
        int count = d.getInt("store" + i);
        if (count <= 0) return "Réserve vide";
        var stack = stack(product[i]);
        int amount = Math.min(64, count);
        Crates.deliver(e, stack.copyWithCount(amount));
        Pets.add(d, "store" + i, -amount);
        return "Récolte × " + amount;
      case "takeMachine":
        if (i >= 6 || !spend(e, 500 * (i + 1))) return "Solde insuffisant";
        reward(e, "machine_" + i);
        return "Machine à poser reçue";
      case "machine":
        if (i >= 6 || d.getBoolean("machine" + i)) return "Déjà installée";
        if (!spend(e, 0, stack("machine_" + i)) && !spend(e, 500 * (i + 1)))
          return "Machine ou " + 500 * (i + 1) + " $ requis";
        d.putBoolean("machine" + i, true);
        return "Machine installée";
      case "farm":
        int level = d.getInt("farm");
        if (level == 4) return "Niveau maximum";
        if (!spend(e, 2000 * (level + 1))) return "Solde insuffisant";
        Pets.add(d, "farm", 1);
        return "Zone agrandie";
      default:
        return "Choisis une culture";
    }
  }

  static String house(Economy e, int i) {
    var p = e.p;
    var w = p.serverLevel();
    var d = data(e);
    if (d.contains("home" + i)) {
      if (d.contains("return")) return visit(p);
      d.putInt("lastHome", i);
      return travel(p, d.getLong("home" + i));
    }
    if (e.user.getLong("money") < prices[i]) return "Prix • " + prices[i] + " $";
    // Sky plots at distinct addresses. Check the entire envelope before writing.
    var pos =
        new BlockPos(
            p.getBlockX() + ((i % 3) - 1) * 72,
            Math.min(w.getMaxBuildHeight() - 17, p.getBlockY() + 55),
            p.getBlockZ() + i / 3 * 72);
    int size = width[i], a = -size / 2, b = a + size - 1, h = 4 + i;
    if (!w.getWorldBorder().isWithinBounds(pos.offset(a, 0, a))
        || !w.getWorldBorder().isWithinBounds(pos.offset(b, 0, b))) return "Hors des frontières";
    for (var q : BlockPos.betweenClosed(pos.offset(a, 0, a), pos.offset(b, h + 2, b)))
      if (!w.isEmptyBlock(q)) return "Terrain occupé • place-toi de l’autre côté du pavillon.";
    e.money(e.user, -prices[i]);
    for (int x = a; x <= b; x++)
      for (int z = a; z <= b; z++) {
        boolean edge = x == a || x == b || z == a || z == b;
        w.setBlock(
            pos.offset(x, 0, z),
            (edge ? Blocks.DARK_OAK_LOG : Blocks.BIRCH_PLANKS).defaultBlockState(),
            2);
        if (edge)
          w.setBlock(
              pos.offset(x, 1, z),
              Blocks.AZALEA_LEAVES
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true),
              2);
        int r = Math.max(Math.abs(x), Math.abs(z)), radius = Math.min(8, (size - 3) / 2);
        if (r > radius) continue;
        if (r == radius && !(z > 0 && Math.abs(x) <= 1))
          for (int y = 1; y <= h; y++)
            w.setBlock(
                pos.offset(x, y, z),
                (Math.min(Math.abs(x), Math.abs(z)) == radius
                        ? Blocks.STRIPPED_SPRUCE_LOG
                        : y == h ? Blocks.OCHRE_FROGLIGHT : Blocks.LIME_STAINED_GLASS)
                    .defaultBlockState(),
                2);
        w.setBlock(
            pos.offset(x, h + 1, z),
            (r == radius ? Blocks.GOLD_BLOCK : Blocks.DARK_PRISMARINE).defaultBlockState(),
            2);
      }
    w.setBlockAndUpdate(
        pos.offset(1, 1, -1),
        ((BlockItem) Mill.item("syl_decor_13")).getBlock().defaultBlockState());
    d.putLong("home" + i, pos.asLong());
    d.putInt("lastHome", i);
    return "Domaine acheté • accès par Visiter";
  }

  static String travel(ServerPlayer p, long location) {
    var d = data(new Economy(p, "market"));
    var pos = BlockPos.of(location).above();
    if (p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD
        || !p.level().isEmptyBlock(pos)
        || !p.level().isEmptyBlock(pos.above())
        || p.level().isEmptyBlock(pos.below())) return "Passage bloqué";
    if (d.contains("return")) d.remove("return");
    else d.putLong("return", p.blockPosition().below().asLong());
    p.teleportTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
    p.fallDistance = 0;
    return "Voyage terminé";
  }

  static String visit(ServerPlayer p) {
    var d = data(new Economy(p, "market"));
    String k = d.contains("return") ? "return" : "home" + d.getInt("lastHome");
    if (!d.contains(k)) return "Achète un logement";
    return travel(p, d.getLong(k));
  }
}
