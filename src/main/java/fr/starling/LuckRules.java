package fr.starling;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

final class LuckRules {
  static final String[] names =
      "Commun|Inhabituel|Rare|Épique|Légendaire|Mythique|Céleste|Maudit|Noël|Halloween|Pâques|Été|Géant collectif|Secret|Évolutif|Boss|Personnalisé|Instable|Guilde|Mimique"
          .split("[|]");
  static final String[] titles =
      "Pluie de diamants|Jackpot|Œuf mystérieux|Portail de donjon|Double butin|Marchand mystérieux|Fontaine magique|Forge antique|Trésor enchanté|Bénédiction|Météo féerique|Métamorphose|Saut spatial|Feu d’artifice|Invasion|Prison de glace|Malédiction|Météorites|Mimique hostile|Brume sombre"
          .split("[|]");
  static final int[] goals = {10, 25, 50, 100, 250, 500, 1000};
  static final Path path = FMLPaths.CONFIGDIR.get().resolve("starling-lucky.json");
  static final Gson json = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
  static LuckRules active;

  static class Event {
    int effect, power, weight, amount;
    String label, reward;

    int group() {
      return effect < 10 ? 0 : effect < 14 ? 1 : 2;
    }
  }

  static class Table {
    int positive, neutral, negative, boost, reduce, price, stock, limit, xp, month;
    int[] weights = new int[200];
    String bonus;
    boolean enabled = true;
  }

  int protection = 5,
      baseXP = 65,
      stepXP = 10,
      fragmentPrice = 250,
      fragmentStock = 12000,
      fragmentLimit = 250,
      advancedFragments = 30;
  int[] inputs = {5, 5, 4, 4, 3, 3}, fees = {2, 4, 8, 12, 20, 30};
  boolean weather = false;
  String[] dimensions = {"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"};
  // Dimension, inclusive minimum x,z and maximum x,z. Hostile mobs require an explicit arena.
  String[] protectedZones = {}, arenas = {};
  Table[] tables = new Table[20];
  Event[] events = new Event[200];
  static final String[] virtual = {
    "money",
    "credits",
    "gems",
    "tokens",
    "talent",
    "egg",
    "xp",
    "accessory",
    "key",
    "aura",
    "title",
    "enchant",
    "potion",
    "fragment"
  };

  static LuckRules defaults() {
    var r = new LuckRules();
    String[] prizes =
        "minecraft:diamond money egg key starling:luck_fragment tokens potion minecraft:iron_sword enchant talent credits gems fragment minecraft:amethyst_shard minecraft:gold_ingot minecraft:iron_ingot minecraft:emerald minecraft:diamond_pickaxe minecraft:iron_chestplate minecraft:golden_apple xp starling:xp_booster starling:craft_scroll accessory aura title starling:luck_elixir starling:luck_charm minecraft:lapis_lazuli minecraft:obsidian"
            .split(" ");
    String[] flavor =
        "du levant|des abysses|des ruines|des étoiles|des brumes|du solstice|de la lune|du zénith|du crépuscule|de minuit"
            .split("[|]");
    for (int i = 0; i < 200; i++) {
      Event e = r.events[i] = new Event();
      int f = e.effect = i / 10, k = i % 10;
      e.power = k + 1;
      e.weight = 11 - k;
      e.label = titles[f] + " " + flavor[k];
      e.reward = prizes[f == 0 ? 0 : f == 1 ? 1 : f == 2 ? 2 : (i + 3) % prizes.length];
      e.amount =
          switch (e.reward) {
            case "money" -> (k + 1) * 500;
            case "credits", "xp" -> 100 + k * 45;
            case "gems", "fragment", "tokens" -> 3 + k;
            case "minecraft:diamond" -> 1 + k / 2;
            default -> 1;
          };
      if (f >= 10) {
        e.reward = "none";
        e.amount = 0;
      }
    }
    int[][] odds = {
      {55, 25, 20, 25, 15},
      {60, 25, 15, 21, 12},
      {70, 20, 10, 16, 8},
      {75, 18, 7, 13, 6},
      {85, 10, 5, 9, 4},
      {90, 7, 3, 6, 2},
      {95, 4, 1, 4, 1},
      {25, 15, 60, 30, 25},
      {78, 15, 7, 12, 6},
      {65, 17, 18, 20, 14},
      {72, 19, 9, 15, 7},
      {74, 18, 8, 14, 7},
      {80, 15, 5, 11, 4},
      {60, 20, 20, 20, 15},
      {55, 25, 20, 25, 15},
      {75, 10, 15, 15, 10},
      {70, 20, 10, 15, 8},
      {45, 20, 35, 28, 21},
      {80, 15, 5, 12, 4},
      {30, 15, 55, 26, 21}
    };
    String[] bonus =
        "minecraft:iron_ingot minecraft:gold_ingot minecraft:emerald minecraft:diamond starling:stellar_shard starling:sky_ingot minecraft:netherite_ingot minecraft:obsidian starling:xmas_essence minecraft:carved_pumpkin minecraft:rabbit_foot minecraft:melon_slice minecraft:gold_block starling:craft_scroll minecraft:amethyst_shard minecraft:nether_star starling:luck_fragment minecraft:blaze_powder minecraft:emerald_block minecraft:ender_pearl"
            .split(" ");
    for (int i = 0; i < 20; i++) {
      Table t = r.tables[i] = new Table();
      int[] o = odds[i];
      t.positive = o[0];
      t.neutral = o[1];
      t.negative = o[2];
      t.boost = o[3];
      t.reduce = o[4];
      t.price =
          new int[] {
                1200, 3200, 8500, 19000, 45000, 90000, 175000, 1500, 12500, 12500, 12500, 12500,
                48000, 18000, 18000, 25000, 18000, 6000, 36000, 3000
              }
              [i];
      t.stock = i < 7 ? Math.max(20, 800 >> i) : 120;
      t.limit = i < 7 ? Math.max(2, 100 >> i) : 12;
      t.xp = 20 + Math.min(i, 6) * 5;
      t.bonus = bonus[i];
      for (int j = 0; j < 200; j++) t.weights[j] = 1 + ((i * 3 + j) % 7 == 0 ? 3 : 0);
    }
    return r;
  }

  static LuckRules get() {
    if (active == null) reload();
    return active;
  }

  static void reload() {
    try {
      if (!Files.exists(path))
        Files.writeString(path, json.toJson(defaults()), StandardOpenOption.CREATE_NEW);
      var r = json.fromJson(Files.readString(path), LuckRules.class);
      r.validate();
      active = r;
    } catch (Exception ex) {
      throw new IllegalArgumentException(
          "Configuration Lucky Block invalide • " + ex.getMessage(), ex);
    }
  }

  static void need(boolean b, String field) {
    if (!b) throw new IllegalArgumentException(field);
  }

  static boolean item(String id) {
    return id != null
        && !id.equals("minecraft:air")
        && id.contains(":")
        && ForgeRegistries.ITEMS.containsKey(new ResourceLocation(id));
  }

  void validate() {
    need(
        events.length == 200 && tables.length == 20 && inputs.length == 6 && fees.length == 6,
        "dimensions des tables");
    for (int n :
        new int[] {
          baseXP, stepXP, protection, fragmentPrice, fragmentLimit, fragmentStock, advancedFragments
        }) need(n >= 0 && n <= 1000000, "limites");
    need(baseXP > 0 && fragmentPrice > 0 && advancedFragments > 0, "prix");
    for (int i = 0; i < 6; i++)
      need(inputs[i] >= 2 && inputs[i] <= 64 && fees[i] >= 0 && fees[i] <= 10000, "fusion");
    for (String[] zones : List.of(protectedZones, arenas))
      for (String z : zones) {
        String[] a = z.split(" ");
        need(
            a.length == 5
                && Integer.parseInt(a[1]) <= Integer.parseInt(a[3])
                && Integer.parseInt(a[2]) <= Integer.parseInt(a[4]),
            "zone " + z);
      }
    for (Event e : events) {
      need(
          e.effect >= 0
              && e.effect < 20
              && e.power > 0
              && e.power <= 10
              && e.weight >= 0
              && e.weight <= 1000
              && e.label != null
              && e.label.length() < 70,
          "événement");
      need(
          e.amount >= 0
              && e.amount <= (item(e.reward) || "fragment".equals(e.reward) ? 64 : 1000000)
              && (e.reward.equals("none")
                  || item(e.reward)
                  || Arrays.asList(virtual).contains(e.reward)),
          "lot " + e.reward);
    }
    for (Table t : tables) {
      need(
          t.positive >= 0
              && t.positive <= 100
              && t.negative >= 0
              && t.negative <= 100
              && t.neutral >= 0
              && t.positive + t.negative + t.neutral == 100
              && t.reduce >= 0
              && t.reduce <= t.negative
              && t.boost >= t.reduce
              && t.boost <= 100
              && t.boost - t.reduce <= t.neutral,
          "probabilités");
      need(
          t.price > 0
              && t.price <= 100000000
              && t.stock >= 0
              && t.limit >= 0
              && t.month >= 0
              && t.month <= 12
              && t.xp >= 0
              && t.xp <= 1000000
              && item(t.bonus),
          "boutique ou bonus " + t.bonus);
      need(t.weights.length == 200, "poids");
      boolean[] seen = new boolean[3];
      for (int j = 0; j < 200; j++) {
        int w = t.weights[j];
        need(w >= 0 && w <= 100, "poids");
        if (w * events[j].weight > 0) seen[events[j].group()] = true;
      }
      need(seen[0] && seen[1] && seen[2], "table vide");
    }
  }

  int[] odds(int id, int luck, boolean guaranteed) {
    if (guaranteed) return new int[] {10000, 0, 0};
    var t = tables[id];
    int good = 100 * t.positive + t.boost * luck, bad = 100 * t.negative - t.reduce * luck;
    return new int[] {good, 10000 - good - bad, bad};
  }

  int pick(int t, int group, net.minecraft.util.RandomSource rnd) {
    int result = -1, sum = 0;
    for (int i = 0; i < 200; i++)
      if (events[i].group() == group) {
        int weight = events[i].weight * tables[t].weights[i];
        if (weight > 0 && rnd.nextInt(sum += weight) < weight) result = i;
      }
    return result;
  }

  boolean in(ServerPlayer p, String[] zones, int x, int z, int margin) {
    for (String spec : zones) {
      String[] a = spec.split(" ");
      if (a[0].equals(p.level().dimension().location().toString())
          && x >= Integer.parseInt(a[1]) + margin
          && x <= Integer.parseInt(a[3]) - margin
          && z >= Integer.parseInt(a[2]) + margin
          && z <= Integer.parseInt(a[4]) - margin) return true;
    }
    return false;
  }

  boolean allowed(ServerPlayer p) {
    return Arrays.asList(dimensions).contains(p.level().dimension().location().toString())
        && !in(p, protectedZones, p.getBlockX(), p.getBlockZ(), -3)
        && p.serverLevel().mayInteract(p, p.blockPosition())
        && p.level().getWorldBorder().isWithinBounds(p.blockPosition());
  }
}
