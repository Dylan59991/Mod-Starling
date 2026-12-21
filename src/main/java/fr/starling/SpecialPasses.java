package fr.starling;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Season-specific tracks. Only community XP is shared. Purchases, choices and claims belong to the
 * player.
 */
final class SpecialPasses {
  static final int COMMUNITY = 7,
      MINER = 8,
      EVOLVING = 9,
      BUILDER = 10,
      RESTORER = 11,
      COOK = 12,
      MAPPER = 13;
  static final String[] PATHS = {"Forge", "Familiers", "Fortune"};
  static final String[] PAGES = {
    "passcommunautaire",
    "passmineur",
    "passevolutif",
    "passbatisseur",
    "passrestaurateur",
    "passcuisinier",
    "passcartographe"
  };
  static final int STEP = 1000;
  static final int MINER_DAILY = 6000;

  static int limit(int track) {
    return track == COMMUNITY ? 500 : 100;
  }

  static int track(String page) {
    int index = Arrays.asList(PAGES).indexOf(page);
    return index < 0 ? -1 : COMMUNITY + index;
  }

  private final Pass pass;
  private final CompoundTag personal;
  private final CompoundTag server;

  SpecialPasses(Pass pass) {
    this.pass = pass;
    personal = Economy.child(pass.state, "special");
    server = Economy.child(pass.world, "team" + pass.id);
  }

  int xp(int track) {
    return switch (track) {
      case COMMUNITY -> server.getInt("xp");
      case COOK, MAPPER -> personal.getInt("job" + track);
      case RESTORER -> personal.getInt("restoreXP");
      case BUILDER -> personal.getInt("buildXP");
      case MINER -> personal.getInt("mining");
      case EVOLVING -> Math.min(100 * STEP, pass.xp());
      default -> 0;
    };
  }

  void cook(ItemStack food) {
    if (food.isEdible()) discover(COOK, ForgeRegistries.ITEMS.getKey(food.getItem()).toString());
  }

  void discover(int track, String key) {
    if (!pass.active || xp(track) >= 100000) return;
    String date = "date" + track;
    if (personal.getLong(date) != pass.day) {
      personal.putLong(date, pass.day);
      personal.remove("seen" + track);
    }
    var seen = Economy.child(personal, "seen" + track);
    if (seen.contains(key) || seen.size() >= 10) return;
    seen.putBoolean(key, true);
    int score = Math.min(100000, xp(track) + (track == COOK ? 500 : 1000) * pass.multiplier());
    personal.putInt("job" + track, score);
    pass.e.p.displayClientMessage(
        net.minecraft.network.chat.Component.literal(Pass.names[track] + " • " + score + " XP"),
        true);
  }

  void contribute(int amount) {
    int credit = Math.min(amount, limit(COMMUNITY) * STEP - xp(COMMUNITY));
    if (!pass.active || credit <= 0) return;
    if (personal.getInt("given") == 0) Pets.add(server, "players", 1);
    Pets.add(server, "xp", credit);
    Pets.add(personal, "given", credit);
  }

  // Called after Forge's natural ore, game mode and correct tool checks.
  void mine(String ore) {
    if (!pass.active || xp(MINER) >= limit(MINER) * STEP) return;
    if (personal.getLong("mineDay") != pass.day) {
      personal.putLong("mineDay", pass.day);
      personal.putInt("today", 0);
    }
    int base =
        switch (ore) {
          case "diamond_ore", "emerald_ore", "ancient_debris" -> 100;
          case "coal_ore", "copper_ore", "iron_ore", "nether_quartz_ore" -> 25;
          default -> 50;
        };
    int factor = pass.multiplier();
    int gain =
        Math.min(
            base * factor,
            Math.min(
                MINER_DAILY * factor - personal.getInt("today"), limit(MINER) * STEP - xp(MINER)));
    if (gain <= 0) return;
    Pets.add(personal, "today", gain);
    Pets.add(personal, "mining", gain);
    Pets.add(personal, "ores", 1);
    if ((xp(MINER) - gain) / STEP != xp(MINER) / STEP)
      pass.e.p.sendSystemMessage(
          net.minecraft.network.chat.Component.literal(
              "§bPass Mineur • Niveau " + xp(MINER) / STEP));
  }

  void build(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {
    if (!pass.active || xp(BUILDER) >= 100000) return;
    if (personal.getLong("buildDay") != pass.day) {
      personal.putLong("buildDay", pass.day);
      personal.remove("sites");
      personal.putInt("built", 0);
    }
    if (personal.getInt("built") >= 400 || pass.e.now - personal.getLong("buildLast") < 220) return;
    var sites = Economy.child(personal, "sites");
    String key = Pass.location(pass.e.p, pos);
    if (sites.contains(key)) return;
    sites.putBoolean(key, true);
    personal.putLong("buildLast", pass.e.now);
    Pets.add(personal, "built", 1);
    int pts = 25;
    if (block instanceof net.minecraft.world.level.block.StairBlock
        || block instanceof net.minecraft.world.level.block.DoorBlock
        || block instanceof net.minecraft.world.level.block.FenceBlock) pts = 40;
    pts += project(block);
    int before = xp(BUILDER), now = Math.min(100000, before + pts * pass.multiplier());
    personal.putInt("buildXP", now);
    if (now / 1000 > before / 1000)
      pass.e.p.sendSystemMessage(
          net.minecraft.network.chat.Component.literal("§6Pass Bâtisseur • Niveau " + now / 1000));
  }

  static final String[] sites = {"Pont de bois", "Tour de garde", "Village éclairé"};
  static final String[] materials = {
    "planches",
    "clôtures",
    "dalles",
    "briques de pierre",
    "escaliers",
    "murets",
    "portes",
    "vitres",
    "lanternes"
  };
  static final int[] goals = {36, 12, 16, 64, 16, 8, 6, 24, 12};

  static String projectText(CompoundTag progress) {
    int n = progress.getInt("project") % 3;
    String line = sites[n];
    for (int j = n * 3; j < n * 3 + 3; j++)
      line += "  •  " + progress.getInt("site" + j) + "/" + goals[j] + " " + materials[j];
    return line;
  }

  int project(net.minecraft.world.level.block.Block b) {
    String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b).getPath();
    int k =
        b.defaultBlockState().is(net.minecraft.tags.BlockTags.PLANKS)
            ? 0
            : id.endsWith("_fence")
                ? 1
                : id.endsWith("_slab")
                    ? 2
                    : id.endsWith("stone_bricks")
                        ? 3
                        : id.endsWith("_stairs")
                            ? 4
                            : id.endsWith("_wall")
                                ? 5
                                : id.endsWith("_door")
                                    ? 6
                                    : id.endsWith("glass_pane")
                                        ? 7
                                        : id.endsWith("lantern") ? 8 : -1;
    int n = personal.getInt("project") % 3;
    if (k < 0 || k / 3 != n || personal.getInt("site" + k) >= goals[k]) return 0;
    Pets.add(personal, "site" + k, 1);
    for (int j = n * 3; j < n * 3 + 3; j++) if (personal.getInt("site" + j) < goals[j]) return 0;
    for (int j = n * 3; j < n * 3 + 3; j++) personal.remove("site" + j);
    Pets.add(personal, "project", 1);
    pass.e.p.sendSystemMessage(
        net.minecraft.network.chat.Component.literal("§6Chantier • " + sites[n] + " terminé !"));
    Lucky.gift(pass.e, n, 1);
    return 1000;
  }

  static int choice(CompoundTag progress, int chapter) {
    return progress.getInt("path" + chapter) - 1;
  }

  static String claimKey(int track, int level) {
    return "lot" + track + "_" + level;
  }

  String choose(int chapter, int path) {
    if (!pass.active
        || !pass.owns(EVOLVING)
        || chapter < 0
        || chapter >= 10
        || path < 0
        || path >= PATHS.length) return "Choix indisponible";
    if (xp(EVOLVING) < (chapter * 10 + 1) * STEP) return "Chapitre verrouillé";
    if (choice(personal, chapter) >= 0) return "Voie déjà choisie";
    if (chapter > 0 && choice(personal, chapter - 1) < 0)
      return "Choisis d’abord le chapitre précédent";
    personal.putInt("path" + chapter, path + 1);
    return "Chapitre " + (chapter + 1) + " • " + PATHS[path];
  }

  record Prize(ItemStack item, int cash, int key, int egg) {
    boolean give(Economy economy) {
      if (!item.isEmpty()) {
        var bag = economy.new Bag();
        if (!bag.move(item, item.getCount())) return false;
        bag.commit();
      }
      if (cash > 0) economy.money(economy.user, cash);
      if (key >= 0) Crates.key(economy, key, 1);
      if (egg >= 0) Crates.egg(economy.p, egg, 1);
      return true;
    }
  }

  static final String[][] POOLS = {
    {
      "minecraft:emerald",
      "minecraft:gold_ingot",
      "starling:stellar_shard",
      "minecraft:experience_bottle",
      "minecraft:diamond",
      "starling:xp_booster",
      "minecraft:golden_apple",
      "minecraft:ender_pearl",
      "starling:soul_gem",
      "minecraft:amethyst_shard"
    },
    {
      "minecraft:torch",
      "minecraft:iron_ingot",
      "minecraft:lapis_lazuli",
      "minecraft:gold_ingot",
      "minecraft:redstone",
      "minecraft:diamond",
      "starling:glacium_ingot",
      "minecraft:experience_bottle",
      "minecraft:emerald",
      "starling:aetherite_ingot"
    },
    {
      "minecraft:iron_ingot",
      "minecraft:gold_ingot",
      "minecraft:obsidian",
      "starling:aetherite_ingot",
      "minecraft:diamond",
      "starling:sky_ingot",
      "minecraft:amethyst_shard",
      "minecraft:experience_bottle",
      "starling:shadow_ingot",
      "minecraft:netherite_scrap"
    }
  };

  static Prize prize(int track, int level, int path) {
    boolean milestone = level % 10 == 0;
    if (track == COOK || track == MAPPER) {
      var item =
          track == COOK
              ? (milestone
                  ? net.minecraft.world.item.Items.GOLDEN_APPLE
                  : net.minecraft.world.item.Items.GOLDEN_CARROT)
              : (milestone
                  ? net.minecraft.world.item.Items.ENDER_PEARL
                  : net.minecraft.world.item.Items.PAPER);
      return new Prize(new ItemStack(item, milestone ? 2 : 8), level * 10, milestone ? 0 : -1, -1);
    }
    if (track == RESTORER) return Restoration.prize(level);
    if (track == BUILDER) {
      var palette =
          new net.minecraft.world.item.Item[] {
            net.minecraft.world.item.Items.OAK_LOG,
            net.minecraft.world.item.Items.STONE_BRICKS,
            net.minecraft.world.item.Items.GLASS,
            net.minecraft.world.item.Items.QUARTZ_BLOCK,
            net.minecraft.world.item.Items.LANTERN,
            net.minecraft.world.item.Items.CHERRY_PLANKS,
            net.minecraft.world.item.Items.BRICKS,
            net.minecraft.world.item.Items.SEA_LANTERN,
            net.minecraft.world.item.Items.DEEPSLATE_TILES,
            net.minecraft.world.item.Items.COPPER_BLOCK
          };
      ItemStack s =
          milestone
              ? LuckyContent.block(Math.min(6, 1 + level / 20))
              : level % 5 == 0
                  ? LuckyContent.stack(level == 25 ? "scroll_normal" : "craft_scroll")
                  : new ItemStack(palette[(level - 1 + level / 10) % 10], 16 + level / 20 * 8);
      return new Prize(
          s,
          level % 2 == 0 ? 500 + 25 * level : 0,
          level % 25 == 0 ? 3 : -1,
          level == 100 ? 6 : -1);
    }
    int amount = 2 + level / 25;
    int money = 0, key = -1, egg = -1;
    ItemStack item = ItemStack.EMPTY;
    // Five multiple rewards per ten levels, with different positions per chapter.
    boolean bonus = (level * 7 + track + (level - 1) / 10 * 3) % 10 < 5;
    if (track == EVOLVING && path == 1) {
      egg = milestone ? (level == 100 ? 6 : 4) : level % 4 == 0 ? 8 : 0;
      if (bonus) money = 500 + level * 15;
    } else if (track == EVOLVING && path == 2) {
      money = 1200 + level * 40 + (milestone ? 6000 : 0);
      if (bonus) key = level >= 80 ? 4 : level >= 40 ? 3 : 2;
    } else {
      int pool = track - COMMUNITY;
      String id = POOLS[pool][(level - 1 + (level - 1) / 10 * 3) % 10];
      if (track == MINER && level % 25 == 0)
        id =
            switch (level) {
              case 25 -> "minecraft:diamond_pickaxe";
              case 50 -> "starling:aether_pick";
              case 75 -> "minecraft:netherite_pickaxe";
              default -> "starling:dawn_pick";
            };
      if (track == EVOLVING && milestone)
        id =
            level == 100
                ? "starling:sky_sword"
                : level % 20 == 0 ? "starling:shadow_sword" : "starling:aether_pick";
      if (track == COMMUNITY && level % 50 == 0) id = "minecraft:nether_star";
      var type =
          Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), id);
      item =
          new ItemStack(
              type,
              Math.min(type.getMaxStackSize(), id.equals("starling:xp_booster") ? 1 : amount));
      if (bonus) {
        if (level % 3 == 0) egg = milestone ? 4 : 0;
        else if (level % 3 == 1) key = milestone ? 3 : 1;
        else money = 500 + level * 12;
      }
    }
    if (level == limit(track)) {
      key = 5;
      egg = 6;
      money += 15000;
    }
    return new Prize(item, money, key, egg);
  }

  int claim(int track, int requested) {
    if (!pass.active || track < COMMUNITY || track > MAPPER || !pass.owns(track) || requested < 0)
      return 0;
    int last = xp(track) / STEP;
    if (requested > last) return 0;
    int count = 0;
    for (int level = requested == 0 ? 1 : requested;
        level <= (requested == 0 ? last : requested);
        level++) {
      String mark = claimKey(track, level);
      if (personal.getBoolean(mark)) continue;
      int path = choice(personal, (level - 1) / 10);
      if (track == EVOLVING && path < 0) continue;
      if (prize(track, level, path).give(pass.e)) {
        personal.putBoolean(mark, true);
        count++;
      }
    }
    return count;
  }

  void view(CompoundTag view) {
    CompoundTag summary = personal.copy();
    summary.remove("sites");
    summary.remove("seen12");
    summary.remove("seen13");
    summary.remove("restoredSites");
    summary.remove("credited");
    summary.remove("work");
    Restoration.summary(pass, personal, summary);
    if (personal.getLong("buildDay") != pass.day) summary.putInt("built", 0);
    summary.putInt("players", server.getInt("players"));
    if (personal.getLong("mineDay") != pass.day) summary.putInt("today", 0);
    summary.putInt("mineCap", MINER_DAILY * pass.multiplier());
    for (int track = COMMUNITY; track <= MAPPER; track++) {
      view.putBoolean("own" + track, pass.owns(track));
      summary.putInt("xp" + track, xp(track));
      if (track != COMMUNITY) view.putInt("cost" + track, Pass.num("price." + track));
    }
    view.put("special", summary);
  }
}
