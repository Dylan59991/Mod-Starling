package fr.starling;

import static fr.starling.Syl.*;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

final class SylFarm {
  static final int[]
      minutes =
          {5, 10, 15, 20, 25, 30, 45, 60, 90, 120, 25, 30, 45, 50, 60, 75, 90, 120, 40, 55, 70, 95},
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
    "dragon_fruit",
    "syl_grapes",
    "syl_ruby",
    "syl_violet",
    "syl_amber",
    "syl_garnet",
    "syl_lights",
    "syl_bells",
    "syl_fern",
    "syl_dawn",
    "syl_twilight",
    "syl_comet",
    "syl_solstice"
  };

  static int area(CompoundTag d) {
    int n = 3 + 2 * d.getInt("farm");
    return n * n;
  }

  static long duration(CompoundTag d, int k) {
    return minutes[k]
        * 60000L
        * 100
        / (100
            + d.getInt("machineSpeed")
            + boost[d.getInt("farm")]
            + (d.getBoolean("machine4") ? 30 : 0));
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
    if (i < 0 || i >= product.length) return "Culture inconnue";
    int role = i < SylGarden.roles.length ? SylGarden.roles[i] : -1;
    switch (r.op()) {
      case "plant":
        if (!d.getBoolean("machine0")) return "Installe un générateur de Sylve";
        if (i > 6 && !d.getBoolean("machine5")) return "Installe un autel de mutation";
        if (d.contains("cropTime") && i >= 18 && i == d.getInt("crop")) return "Champ déjà occupé";
        if (i >= 18) {
          if (!spend(e, 0, stack(product[i])))
            return "Une graine hybride de cette variété est requise";
        } else if (!spend(e, 0, new ItemStack(Items.WHEAT_SEEDS)))
          return "Une graine de blé requise";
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
        if (role < 0 || !spend(e, 500 * (role + 1))) return "Solde insuffisant";
        reward(e, "machine_" + i);
        return "Machine à poser reçue";
      case "machine":
        if (role < 0 || d.getBoolean("machine" + role)) return "Déjà installée";
        if (!spend(e, 0, stack("machine_" + i)) && !spend(e, 500 * (role + 1)))
          return "Machine ou " + 500 * (role + 1) + " $ requis";
        d.putBoolean("machine" + role, true);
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
    int size = width[i], a = -size / 2, b = a + size - 1, h = 6 + i;
    if (!w.getWorldBorder().isWithinBounds(pos.offset(a, 0, a))
        || !w.getWorldBorder().isWithinBounds(pos.offset(b, 0, b))) return "Hors des frontières";
    for (var q : BlockPos.betweenClosed(pos.offset(a, -5, a), pos.offset(b, h + 3, b)))
      if (!w.isEmptyBlock(q)) return "Terrain occupé • place-toi de l’autre côté du pavillon.";
    e.money(e.user, -prices[i]);
    // Keep every detail inside the volume checked before charging the player.
    int radius = Math.min(8, (size - 3) / 2 - (i >= 2 ? 1 : 0));
    int wall = 3 + (i + 1) / 2;
    var roof =
        new net.minecraft.world.level.block.Block[] {
              Blocks.MOSS_BLOCK,
              Blocks.WARPED_PLANKS,
              Blocks.DARK_PRISMARINE,
              Blocks.DEEPSLATE_TILES,
              Blocks.OXIDIZED_COPPER,
              Blocks.PURPUR_BLOCK
            }
            [i];
    var beam = i < 3 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.QUARTZ_PILLAR;
    var glass =
        i < 2
            ? Blocks.YELLOW_STAINED_GLASS
            : i < 5 ? Blocks.CYAN_STAINED_GLASS : Blocks.LIGHT_BLUE_STAINED_GLASS;
    for (int x = a; x <= b; x++)
      for (int z = a; z <= b; z++) {
        int ax = Math.abs(x), az = Math.abs(z), r = Math.max(ax, az);
        boolean edge = x == a || x == b || z == a || z == b;
        boolean path = Math.min(ax, az) <= 1;
        var floor =
            edge
                ? Blocks.DARK_OAK_LOG
                : r <= radius
                    ? Blocks.BIRCH_PLANKS
                    : path
                        ? Blocks.SMOOTH_QUARTZ
                        : r <= radius + 2 ? Blocks.SPRUCE_PLANKS : Blocks.MOSS_BLOCK;
        w.setBlock(pos.offset(x, 0, z), floor.defaultBlockState(), 2);
        // Tapered timber and hanging gardens below the edge of each sky plot.
        if (edge) {
          int depth = 1 + Math.floorMod(x * 11 + z * 13, 5);
          for (int y = 1; y <= depth; y++) {
            var leaf = y == depth ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
            w.setBlock(
                pos.offset(x, -y, z),
                leaf.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true),
                2);
          }
          boolean lamp = (x + z) % 6 == 0;
          w.setBlock(
              pos.offset(x, 1, z),
              lamp
                  ? beam.defaultBlockState()
                  : Blocks.FLOWERING_AZALEA_LEAVES
                      .defaultBlockState()
                      .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true),
              2);
          if (lamp) w.setBlock(pos.offset(x, 2, z), Blocks.LANTERN.defaultBlockState(), 2);
        }
        if (!edge && (ax == az || ax == 0 || az == 0)) {
          for (int y = 1; y <= Math.min(5, size / 2 - r); y++)
            w.setBlock(pos.offset(x, -y, z), Blocks.DARK_OAK_WOOD.defaultBlockState(), 2);
        }
        if (r > radius + 1) {
          if (!edge && !path && r > radius + 2) {
            if (ax % 7 == 3 && az % 7 == 3) {
              for (int y = 1; y <= 4; y++)
                w.setBlock(
                    pos.offset(x, y, z),
                    (y == 4 ? Blocks.OCHRE_FROGLIGHT : beam).defaultBlockState(),
                    2);
              w.setBlock(pos.offset(x, 5, z), roof.defaultBlockState(), 2);
            } else if (Math.floorMod(7 * x + 5 * z, 17) == 2)
              w.setBlock(pos.offset(x, 1, z), Blocks.FLOWERING_AZALEA.defaultBlockState(), 2);
          }
          continue;
        }
        int rise = (h + 1 - wall) * (radius + 1 - (i >= 4 ? r : ax)) / (radius + 1);
        int top = wall + 1 + rise;
        if (r == radius) {
          int side = Math.min(ax, az);
          boolean post = side == radius || side == 2 || side == 5;
          for (int y = 1; y < top; y++) {
            if (z > 0 && ax <= 1 && y < wall) continue;
            var material =
                post
                    ? beam
                    : y == 1 || y == wall
                        ? Blocks.SPRUCE_PLANKS
                        : y == wall - 1 && side % 2 == 0 || y > wall && side == 0
                            ? Blocks.OCHRE_FROGLIGHT
                            : glass;
            w.setBlock(pos.offset(x, y, z), material.defaultBlockState(), 2);
          }
        }
        boolean trim = i >= 4 ? ax == az : az == radius + 1;
        int next =
            wall + 1 + (h + 1 - wall) * Math.max(0, radius - (i >= 4 ? r : ax)) / (radius + 1);
        var border = i >= 2 ? Blocks.SMOOTH_QUARTZ : Blocks.DARK_OAK_WOOD;
        for (int y = Math.min(top, next + 1); y <= top; y++)
          w.setBlock(pos.offset(x, y, z), (trim ? border : roof).defaultBlockState(), 2);
        if (trim && ax == 0)
          w.setBlock(pos.offset(x, top + 1, z), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        if (az == radius + 1 && ax == 2) {
          for (int y = 1; y < wall; y++)
            w.setBlock(pos.offset(x, y, z), beam.defaultBlockState(), 2);
          w.setBlock(pos.offset(x, wall, z), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
          w.setBlock(pos.offset(x, wall + 1, z), Blocks.LANTERN.defaultBlockState(), 2);
        }
        if (az == radius + 1 && ax >= 3 && ax < radius) {
          w.setBlock(
              pos.offset(x, 1, z),
              Blocks.FLOWERING_AZALEA_LEAVES
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true),
              2);
        }
        if (i >= 2 && ax == radius && az == radius) {
          for (int y = top; y <= h + 1; y++)
            w.setBlock(
                pos.offset(x, y, z),
                (y == h + 1 ? Blocks.GOLD_BLOCK : y == h ? Blocks.OCHRE_FROGLIGHT : beam)
                    .defaultBlockState(),
                2);
          w.setBlock(pos.offset(x, h + 2, z), Blocks.END_ROD.defaultBlockState(), 2);
        }
        if (r == radius - 1 && ax == az && radius > 2) {
          w.setBlock(pos.offset(x, 1, z), Blocks.BOOKSHELF.defaultBlockState(), 2);
          w.setBlock(pos.offset(x, 2, z), Blocks.LANTERN.defaultBlockState(), 2);
        }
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
