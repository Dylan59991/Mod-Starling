package fr.starling;

import static fr.starling.Economy.*;

import java.nio.file.*;
import java.time.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "starling")
public class Pass {
  static final String[] names = {
    "Gratuit",
    "Premium",
    "Noël",
    "Halloween",
    "Pâques",
    "Été",
    "Fidélité",
    "Communautaire",
    "Mineur",
    "Évolutif",
    "Bâtisseur",
    "Restaurateur",
    "Cuisinier",
    "Cartographe"
  };
  static final String[] periods = {"Jour", "Semaine", "Saison"};
  static final int[] counts = {10, 50, 150};
  static final Path path = FMLPaths.CONFIGDIR.get().resolve("starling-pass-09.properties");
  static Properties cfg;

  static int num(String key) {
    return Integer.parseInt(cfg.getProperty(key));
  }

  static int goal(int level) {
    return num("level." + level);
  }

  static int level(int xp) {
    int n = 0;
    while (n < 350 && xp >= goal(n + 1)) n++;
    return n;
  }

  static ItemStack reward(int t, int l) {
    var f = cfg.getProperty("reward." + t + "." + l).split(" ", 3);
    ResourceLocation id = new ResourceLocation(f[0]);
    if (!ForgeRegistries.ITEMS.containsKey(id)) throw new IllegalArgumentException(f[0]);
    var a = new ItemStack(ForgeRegistries.ITEMS.getValue(id), number(f[1], 1, 64));
    if (a.isEmpty() || a.getCount() > a.getMaxStackSize()) throw new IllegalArgumentException(f[0]);
    if (a.getCount() == 1 && f[0].startsWith("starling:"))
      a.setCount(Math.min(a.getMaxStackSize(), 3 + t + l % 5));
    if (f.length == 3) a.setHoverName(Component.literal(f[2]));
    return a;
  }

  static String[] quest(int id) {
    return cfg.getProperty("quest." + id).split(" ", 2);
  }

  static void reload() {
    var prev = cfg;
    try {
      if (!Files.exists(path))
        try (var in = Pass.class.getResourceAsStream("/starling-pass-09.properties")) {
          Files.copy(in, path);
        }
      var next = new Properties();
      try (var in = Files.newBufferedReader(path)) {
        next.load(in);
      }
      Properties builtins = new Properties();
      try (var stream = Pass.class.getResourceAsStream("/starling-pass-09.properties")) {
        builtins.load(
            new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
      }
      Properties legacy = new Properties();
      try (var stream = Pass.class.getResourceAsStream("/legacy12.properties")) {
        legacy.load(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
      }
      for (int i = 0; i < 1500; i++)
        if (Objects.equals(legacy.getProperty("quest." + i), next.getProperty("quest." + i))
            && Objects.equals(legacy.getProperty("label." + i), next.getProperty("label." + i))) {
          for (String prefix : List.of("quest.", "label."))
            next.setProperty(prefix + i, builtins.getProperty(prefix + i));
        }
      for (String key : next.stringPropertyNames()) {
        var value = next.getProperty(key);
        if (key.startsWith("label.") && value.equals("Acheter sur le marché des joueurs"))
          next.setProperty(key, "Effectuer un achat en boutique");
        if (key.startsWith("label.") && value.endsWith(" • Bloc Flocon 3D"))
          next.setProperty(key, value.replace("Bloc Flocon 3D", "Bloc Flocon de givre"));
        if (key.startsWith("reward.") && Starling.old(value.split(" ")[0]))
          next.setProperty(key, builtins.getProperty(key, "starling:stellar_shard 1"));
        if (key.startsWith("quest.")
            && Starling.retired.stream().anyMatch(x -> value.contains(":" + x + " "))) {
          String label = "label." + key.substring(6);
          next.setProperty(key, builtins.getProperty(key));
          next.setProperty(label, builtins.getProperty(label));
        }
      }
      for (String k : builtins.stringPropertyNames()) next.putIfAbsent(k, builtins.getProperty(k));
      try (var stream = Pass.class.getResourceAsStream("/defaults15.properties")) {
        var old = new Properties();
        old.load(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
        for (String k : old.stringPropertyNames())
          if (k.startsWith("quest.") && old.getProperty(k).equals(next.getProperty(k)))
            next.setProperty(k, builtins.getProperty(k));
      }
      cfg = next;
      for (int t :
          List.of(
              SpecialPasses.MINER,
              SpecialPasses.EVOLVING,
              SpecialPasses.BUILDER,
              SpecialPasses.RESTORER,
              SpecialPasses.COOK,
              SpecialPasses.MAPPER)) number(cfg.getProperty("price." + t), 1, 100000000);
      for (int i = 1; i <= 350; i++) {
        if (goal(i) <= (i == 1 ? 0 : goal(i - 1)) || goal(i) > 10000000)
          throw new IllegalArgumentException("level." + i);
        for (int t = 0; t < 7; t++) reward(t, i);
      }
      for (int i = 0; i < 1500; i++) {
        var f = quest(i);
        number(f[1], 1, 1000000);
        number(cfg.getProperty("xp." + i), 1, 100000);
        if (!f[0].matches(
            "(mine|kill|craft|boss|dungeon|event|buy|sell|market|use|open|smelt|fish|place|eat)(:[a-z0-9_.]+)?"))
          throw new IllegalArgumentException("quest." + i);
      }
      for (int t = 0; t < 7; t++) {
        number(cfg.getProperty("price." + t), 0, 100000000);
        number(cfg.getProperty("unlock." + t), 0, 350);
      }
      for (String k : List.of("days", "dailyCap", "actionCap"))
        number(cfg.getProperty(k), 1, 10000000);
      new ResourceLocation(cfg.getProperty("banner"));
      for (String k : List.of("start", "end"))
        if (!cfg.getProperty(k, "").isBlank()) LocalDate.parse(cfg.getProperty(k));
      if (!cfg.getProperty("end", "").isBlank()
          && !cfg.getProperty("start", "").isBlank()
          && date("end", 0) <= date("start", 0)) throw new IllegalArgumentException("dates");
    } catch (Exception e) {
      cfg = prev;
      throw new IllegalArgumentException("Configuration invalide • " + e.getMessage());
    }
  }

  static long date(String k, long fallback) {
    String s = cfg.getProperty(k, "");
    return s.isBlank() ? fallback : LocalDate.parse(s).toEpochDay() * DAY;
  }

  final Economy e;
  final CompoundTag world, profile, state, pins;
  final long day;
  final int id;
  final boolean active;

  Pass(Economy e) {
    this.e = e;
    if (cfg == null)
      try {
        reload();
      } catch (IllegalArgumentException ex) {
        System.err.println("Starling • " + ex.getMessage() + " • valeurs par défaut chargées");
        try (var in = Pass.class.getResourceAsStream("/starling-pass-09.properties")) {
          var defaults = new Properties();
          defaults.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
          cfg = defaults;
        } catch (java.io.IOException failure) {
          throw new IllegalStateException(failure);
        }
      }
    world = child(e.root, "pass");
    profile = child(e.user, "pass");
    pins = child(profile, "questLocks");
    day = e.now / DAY;
    if (!world.contains("id")) start();
    id = world.getInt("id");
    active =
        !world.getBoolean("stop")
            && e.now >= world.getLong("start")
            && e.now < world.getLong("end");
    state = child(profile, "s" + id);
    collectReserve();
    if (!state.getBoolean("q9")) {
      for (int t = 0; t < 3; t++) state.remove("q" + t);
      state.putBoolean("q9", true);
    }
    if (state.getLong("day") != day) {
      state.putLong("day", day);
      state.putInt("used", 0);
      state.putInt("earned", 0);
      state.putInt("questEarned", 0);
      state.putInt("actions", 0);
      state.remove("q0");
    }
    if (state.getLong("week") != (day + 3) / 7) {
      state.putLong("week", (day + 3) / 7);
      state.remove("q1");
    }
    for (int t = 0; t < 3; t++) {
      var row = child(state, "q" + t);
      if (row.getBoolean("variety")) continue;
      // Place protected slots before rolling the rest. The shared counters just reset.
      Set<String> seen = new HashSet<>();
      Set<Integer> taken = new HashSet<>();
      Set<Integer> fixed = new HashSet<>();
      for (String key : new HashSet<>(pins.getAllKeys())) {
        int cur = Integer.parseInt(key);
        if (cur / 500 != t) continue;
        CompoundTag pin = pins.getCompound(key);
        int slot = pin.getInt("slot");
        if (slot < 0
            || slot >= counts[t]
            || !pin.getString("key").equals(quest(cur)[0])
            || !fixed.add(slot)) {
          pins.remove(key);
          continue;
        }
        row.putInt("slot" + slot, cur);
        row.putInt("base" + cur, row.getInt(quest(cur)[0]) - pin.getInt("progress"));
        taken.add(cur);
        seen.add(quest(cur)[0]);
      }
      for (int k = 0; k < counts[t]; k++) {
        if (fixed.contains(k)) continue;
        int cur = index(t, k), pick = -1;
        for (int step = 0; step < 500; step++) {
          int alt = t * 500 + (cur + step * 37) % 500;
          if (taken.contains(alt) || row.getBoolean("#" + alt)) continue;
          if (pick < 0) pick = alt;
          if (!seen.contains(quest(alt)[0])) {
            pick = alt;
            break;
          }
        }
        if (pick < 0) continue;
        row.putInt("slot" + k, pick);
        taken.add(pick);
        seen.add(quest(pick)[0]);
      }
      row.putBoolean("variety", true);
    }
    if (!state.getBoolean("prestige13")) {
      state.putBoolean("prestige13", true);
      for (int n = 1; n <= prestige(); n++) Adventures.award(e.p, n);
    }
  }

  void dates() {
    long start = date("start", world.getLong("start"));
    world.putLong("start", start);
    world.putLong("end", date("end", start + num("days") * DAY));
  }

  void start() {
    world.putInt("id", world.getInt("id") + 1);
    world.putLong("start", e.now);
    world.putBoolean("stop", false);
    dates();
  }

  boolean owns(int t) {
    return t == 0 || t == SpecialPasses.COMMUNITY || state.getBoolean("own" + t);
  }

  int xp() {
    return state.getInt("xp");
  }

  int prestige() {
    return state.getInt("prestige");
  }

  int cap() {
    return 100 + 50 * prestige();
  }

  int multiplier() {
    return profile.getLong("boost") > e.now ? 2 : 1;
  }

  boolean locked(int i) {
    return pins.contains(Integer.toString(i));
  }

  String pinQuest(int i, boolean lock) {
    if (i < 0 || i >= 1500) return "Quête inconnue";
    int t = i / 500;
    var q = child(state, "q" + t);
    for (int j = 0; j < counts[t]; j++)
      if (index(t, j) == i && !q.getBoolean("#" + i)) {
        if (!lock) {
          pins.remove("" + i);
          return "Quête déverrouillée";
        }
        var pin = child(pins, "" + i);
        pin.putInt("slot", j);
        pin.putString("key", quest(i)[0]);
        pin.putInt("progress", done(i, q));
        return "Quête verrouillée • progression conservée à la rotation";
      }
    return "Cette quête a déjà changé";
  }

  static String got(int t, int l) {
    return l <= 100 ? "got" + (t * 100 + l - 1) : "pr" + t + "_" + l;
  }

  // A fixed shuffle for each track keeps claims, previews and saved worlds consistent.
  static final int CASH = 1, CREDITS = 2, KEY = 4, EGG = 8, LOYALTY = 16, ITEM = 32;
  static final int[][] bundles = bundles();

  static int[][] bundles() {
    int[][] result = new int[names.length][351];
    for (int t = 0; t < names.length; t++) {
      Random random = new Random(0x535441524c494e47L + t);
      for (int first = 1; first <= 350; first += 50) {
        List<Integer> levels = new ArrayList<>();
        for (int l = first; l < first + 50; l++) levels.add(l);
        Collections.shuffle(levels, random);
        for (int i = 0; i < 25; i++) {
          int l = levels.get(i);
          var options = new ArrayList<>(List.of(CASH, CREDITS, KEY, EGG, LOYALTY, ITEM));
          Collections.shuffle(options, random);
          int n = 1 + random.nextInt(4);
          for (int k = 0; k < n; k++) result[t][l] |= options.get(k);
        }
      }
    }
    return result;
  }

  static int money(int t, int l) {
    return (bundles[t][l] & CASH) != 0 ? 10000 * (1 + (l / 5 + t) % 10) : 0;
  }

  static ItemStack extra(int t, int l) {
    if ((bundles[t][l] & ITEM) == 0) return ItemStack.EMPTY;
    var a = bonus(t, l);
    var b = reward(t, l);
    if (!a.isEmpty() && a.is(b.getItem()))
      return new ItemStack(b.is(Items.DIAMOND) ? Items.EMERALD : Items.DIAMOND, 8);
    return a;
  }

  static String virtual(int t, int l, Economy e) {
    int j = l / 5 + t, mask = bundles[t][l];
    StringBuilder text = new StringBuilder();
    if ((mask & CREDITS) != 0) {
      int n = l % 50 == 1 && l > 1 ? 10000 : 500;
      if (e != null) Crates.credit(e, "credits", n);
      text.append(" + ").append(n).append(" crédits");
    }
    if ((mask & KEY) != 0) {
      int k = j % Crates.types.length;
      if (e != null) Crates.key(e, k, 3);
      text.append(" + 3 clés ").append(Crates.types[k]);
    }
    if ((mask & EGG) != 0) {
      int k = Crates.eggs[j % Crates.eggs.length];
      if (e != null) Crates.egg(e.p, k, 5);
      text.append(" + 5 œufs ").append(Pets.titles[k]);
    }
    if ((mask & LOYALTY) != 0) {
      if (e != null) Crates.credit(e, "points", 2500);
      text.append(" + 2 500 fidélité");
    }
    return text.toString();
  }

  static ItemStack bonus(int t, int l) {
    if (l % 5 == 0) return new ItemStack(Starling.items.get("xp_booster").get());
    return Relics.goods.get((l * 13 + t * 7) % Relics.goods.size()).stack();
  }

  // An additional stack every five levels. Keep every previously configured reward.
  static ItemStack millBonus(int track, int level) {
    if (track == 0 && level >= 8 && level <= 63 && (level - 8) % 5 == 0)
      return new ItemStack(Mill.item(MillLoot.ITEMS.get(MillLoot.VILLAGE + (level - 8) / 5)));
    if (track != 0 || level < 5 || level > 95 || level % 5 != 0) return ItemStack.EMPTY;
    int i = level / 5 - 1;
    return new ItemStack(
        Mill.item(i == 18 ? MillTreasure.CRATE : MillLoot.ITEMS.get(i)), i < 12 ? 4 : 1);
  }

  int claim(int first, int end) {
    int claimed = 0, lv = level(xp());
    long sum = 0;
    for (int ix = first; ix < end; ix++) {
      int t = ix / 350, l = ix % 350 + 1;
      if (!owns(t) || lv < Math.max(l, num("unlock." + t)) || state.getBoolean(got(t, l))) continue;
      var bag = e.new Bag();
      var bonus = millBonus(t, l);
      if (!bonus.isEmpty() && !bag.move(bonus, bonus.getCount())) continue;
      var main = reward(t, l);
      var b = extra(t, l);
      if (!bag.move(main, main.getCount()) || (!b.isEmpty() && !bag.move(b, b.getCount())))
        continue;
      bag.commit();
      sum += money(t, l);
      virtual(t, l, e);
      state.putBoolean(got(t, l), true);
      claimed++;
    }
    if (sum > 0) {
      e.money(e.user, sum);
      e.log(e.user, "Récompenses du pass • +" + sum + " $", 0);
    }
    return claimed;
  }

  void set(int x) {
    state.putInt("xp", Math.max(0, Math.min(goal(cap()), x)));
  }

  int index(int type, int i) {
    long seed = type == 0 ? day : type == 1 ? (day + 3) / 7 : id;
    var row = state.getCompound("q" + type);
    return row.contains("slot" + i)
        ? row.getInt("slot" + i)
        : type * 500 + (int) ((seed * 43 + i * 37) % 500);
  }

  void collectReserve() {
    if (!active) return;
    int n = Math.min(state.getInt("reserve"), goal(cap()) - xp());
    if (n > 0) {
      set(xp() + n);
      Pets.add(state, "reserve", -n);
    }
  }

  int gain(int amount) {
    int value =
        Math.min(
            amount,
            Math.min(goal(cap()) - xp(), num("dailyCap") * multiplier() - state.getInt("earned")));
    if (value <= 0) return 0;
    set(xp() + value);
    state.putInt("earned", state.getInt("earned") + value);
    e.p.displayClientMessage(
        Component.literal("§dPass  +" + value + " XP   §6Niv. " + level(xp())), true);
    return value;
  }

  void event(String kind, String target, int points) {
    event(kind, target, points, 1);
  }

  void event(String kind, String target, int points, int units) {
    if (units <= 0) return;
    Crates.job(e, kind, units);
    if (!active) return;
    if (kind.equals("mine") && target.startsWith("deepslate_")) target = target.substring(10);
    for (int i = 0; i < 3; i++) {
      var q = child(state, "q" + i);
      for (String key : List.of(kind, kind + ":" + target))
        q.putInt(key, Math.min(10000000, q.getInt(key) + units));
    }
    for (int t = 0; t < 3; t++) {
      var q = child(state, "q" + t);
      for (int j = 0; j < counts[t]; j++) {
        int i = index(t, j);
        String[] f = quest(i);
        if (q.getBoolean("#" + i) || !(f[0].equals(kind) || f[0].equals(kind + ":" + target)))
          continue;
        int progress = done(i, q);
        if (locked(i)) pins.getCompound("" + i).putInt("progress", progress);
        if (progress >= Integer.parseInt(f[1])) complete(t, j, i);
      }
    }
    if (points <= 0) return;
    var specials = new SpecialPasses(this);
    if (kind.equals("mine")) specials.mine(target);
    var limits = child(state, "limits");
    long delay = kind.equals("craft") ? 1200 : kind.equals("mine") ? 350 : 800;
    if (e.now - limits.getLong(kind) < delay) return;
    limits.putLong(kind, e.now);

    int taken = state.getInt("actions");
    int allowed =
        Math.min(
            points * multiplier(),
            Math.min(
                num("actionCap") * multiplier() - taken,
                num("dailyCap") * multiplier() - state.getInt("earned")));
    if (allowed <= 0) return;
    specials.contribute(allowed);
    state.putInt("actions", taken + allowed);
    gain(allowed);
  }

  // Quest XP bypasses action caps. Freeze the multiplier once, when the quest completes.
  String complete(int t, int slot, int i) {
    var q = child(state, "q" + t);
    if (index(t, slot) != i || q.getBoolean("#" + i) || done(i, q) < Integer.parseInt(quest(i)[1]))
      return "Quête incomplète ou déjà validée";
    int base = num("xp." + i), factor = multiplier(), pts = base * factor;
    q.putBoolean("#" + i, true);
    new SpecialPasses(this).contribute(pts);
    if (t > 0 || e.p.getRandom().nextInt(5) == 0) Lucky.gift(e, t == 2 ? 3 : t == 1 ? 2 : 0, 1);
    pins.remove("" + i);
    int before = xp();
    if (prestige() < 5 || xp() < goal(cap())) {
      int credit = prestige() < 5 ? pts : Math.min(pts, goal(cap()) - xp());
      Pets.add(state, "reserve", credit);
      Pets.add(state, "questEarned", credit);
      collectReserve();
    }
    int added = xp() - before;
    String result = (factor == 2 ? base + " × 2 = " : "") + "+" + pts + " XP du pass";
    if (added < pts)
      result +=
          prestige() < 5
              ? " • " + (pts - added) + " XP en réserve"
              : " • niveau maximum, +" + added + " XP appliqués";
    Pets.progress(e.p, "quests", 100);
    e.p.sendSystemMessage(
        Component.literal("§a✔ " + cfg.getProperty("label." + i) + " §6" + result));
    Set<Integer> taken = new HashSet<>();
    Set<String> keys = new HashSet<>();
    for (int h = 0; h < counts[t]; h++) {
      int k = index(t, h);
      taken.add(k);
      keys.add(quest(k)[0]);
    }
    int start = e.p.getRandom().nextInt(500), pick = -1;
    for (int h = 0; h < 500; h++) {
      int k = t * 500 + (start + h) % 500;
      if (taken.contains(k) || q.getBoolean("#" + k) || q.getBoolean("old" + k)) continue;
      if (pick < 0) pick = k;
      if (!keys.contains(quest(k)[0])) {
        pick = k;
        break;
      }
    }
    if (pick >= 0) {
      q.putInt("slot" + slot, pick);
      q.putInt("base" + pick, q.getInt(quest(pick)[0]));
    }
    return result;
  }

  int capacity() {
    return Math.min(50, 5 + profile.getInt("more"));
  }

  int done(int i, CompoundTag q) {
    return Math.max(0, q.getInt(quest(i)[0]) - q.getInt("base" + i));
  }

  String replaceQuest(int i) {
    if (i < 0 || i >= 1500 || state.getInt("used") >= capacity()) return "Plus de remplacements";
    if (locked(i)) return "Déverrouille cette quête avant de la remplacer";
    int t = i / 500, slot = -1;
    var q = child(state, "q" + t);
    Set<String> keys = new HashSet<>();
    for (int j = 0; j < counts[t]; j++) {
      int k = index(t, j);
      keys.add(quest(k)[0]);
      if (k == i) slot = j;
    }
    if (slot < 0 || q.getBoolean("#" + i) || done(i, q) >= Integer.parseInt(quest(i)[1]))
      return "Quête indisponible";
    int start = e.p.getRandom().nextInt(500);
    for (int j = 0; j < 500; j++) {
      int k = t * 500 + (j + start) % 500;
      String key = quest(k)[0];
      if (keys.contains(key) || q.getBoolean("#" + k) || q.getBoolean("old" + k)) continue;
      q.putBoolean("old" + i, true);
      q.putInt("slot" + slot, k);
      q.putInt("base" + k, q.getInt(key));
      Pets.add(state, "used", 1);
      return "Nouvelle quête • " + cfg.getProperty("label." + k);
    }
    return "Aucune autre quête disponible";
  }

  String action(Network.Request r) {
    int i = r.id();
    String op = r.op();
    if (e.admin && e.p.isCreative() && op.equals("psAdmin")) return admin(r.text());
    if (!active) return "Saison inactive";
    if (op.equals("psAbandon") && r.text().equals(Integer.toString(id)))
      return Restoration.abandon(this);
    if (op.equals("psPath") || op.equals("psTake")) {
      if (!r.text().equals(Integer.toString(id)) || i < 0)
        return "Saison modifiée • actualise le pass";
      var specials = new SpecialPasses(this);
      if (op.equals("psPath")) return specials.choose(i / 3, i % 3);
      int received = specials.claim(i / 1000, i % 1000);
      return received == 0 ? "Lot indisponible ou inventaire plein" : received + " lot(s) reçu(s)";
    }
    if (op.equals("psPin") || op.equals("psUnpin")) return pinQuest(i, op.equals("psPin"));
    if (op.equals("psSwap")) return replaceQuest(i);
    if (op.equals("psShop") && i >= 0 && i < 3) {
      int price = new int[] {1500, 15000, 50000}[i];
      if (e.user.getBoolean("noBuy") || e.user.getLong("money") < price)
        return "Achat refusé ou solde insuffisant";
      if (i == 1 && state.getInt("used") == 0 || i == 2 && capacity() >= 50)
        return "Déjà au maximum";
      if (i == 0) {
        var bag = e.new Bag();
        if (!bag.move(new ItemStack(Starling.items.get("xp_booster").get()), 1))
          return "Inventaire plein";
        bag.commit();
      }
      if (i == 1) state.putInt("used", 0);
      if (i == 2) Pets.add(profile, "more", 5);
      e.money(e.user, -price);
      e.log(e.user, "Boutique du pass • −" + price + " $", 0);
      return "Achat confirmé";
    }
    if (op.equals("psStyle")) return Adventures.style(e.p, i);
    if (op.equals("psPrestige")) {
      if (prestige() >= 5 || level(xp()) < cap()) return "Palier non atteint";
      state.putInt("prestige", prestige() + 1);
      Adventures.award(e.p, prestige());
      collectReserve();
      if (state.contains("carry")) {
        int bonus = state.getInt("carry");
        state.remove("carry");
        gain(bonus);
      }
      return "Prestige " + prestige() + " • niveau " + cap() + " débloqué";
    }
    if (op.equals("psAll") || op.equals("psClaim") && i >= 0 && i < 2450) {
      int n = op.equals("psAll") ? claim(0, 2450) : claim(i, i + 1);
      if (op.equals("psAll")) {
        var specials = new SpecialPasses(this);
        for (int track = SpecialPasses.COMMUNITY; track <= SpecialPasses.MAPPER; track++)
          n += specials.claim(track, 0);
      }
      return n == 0
          ? "Aucun lot disponible ou inventaire plein"
          : n + " lot(s) reçu(s) • les lots sans place restent disponibles";
    }
    if (op.equals("psQuest") && i >= 0 && i < 1500) {
      int type = i / 500;
      for (int j = 0; j < counts[type]; j++) if (index(type, j) == i) return complete(type, j, i);
      return "Quête incomplète ou déjà validée";
    }
    return "Indisponible";
  }

  String admin(String op) {
    if (!e.admin) return "Permission refusée";
    switch (op) {
      case "start" -> start();
      case "stop" -> world.putBoolean("stop", true);
      case "reload" -> {
        reload();
        dates();
      }
      default -> {
        return "Action inconnue";
      }
    }
    return "Pass • " + op + " OK";
  }

  CompoundTag view() {
    var v = new CompoundTag();
    v.putInt("id", id);
    v.putBoolean("active", active);
    v.putLong("end", world.getLong("end"));
    v.putLong("start", world.getLong("start"));
    v.putInt("xp", xp());
    int lv = level(xp());
    v.putInt("level", lv);
    new SpecialPasses(this).view(v);
    v.putInt("prestige", prestige());
    v.putInt("limit", cap());
    v.putLong("server", e.now);
    v.putInt("slots", capacity());
    v.putInt("left", capacity() - state.getInt("used"));
    v.putInt("styles", Pets.state(e.p).d.getInt("styles"));
    v.putLong("boost", profile.getLong("boost"));
    v.putInt("low", lv == 0 ? 0 : goal(lv));
    v.putInt("high", goal(Math.min(cap(), lv + 1)));
    v.putInt("max", goal(cap()));
    v.putString("banner", cfg.getProperty("banner"));
    v.putInt("cap", num("dailyCap") * multiplier());
    v.putInt("earned", state.getInt("earned"));
    v.putInt("questEarned", state.getInt("questEarned"));
    v.putInt("reserve", state.getInt("reserve"));
    for (int t = 0; t < 7; t++) {
      v.putBoolean("own" + t, owns(t));
      v.putInt("cost" + t, num("price." + t));
      v.putInt("min" + t, num("unlock." + t));
      for (int l = 1; l <= cap(); l++) {

        var a = stack(reward(t, l));
        a.putBoolean("got", state.getBoolean(got(t, l)));
        var b = extra(t, l);
        if (!b.isEmpty()) a.put("extra", stack(b));
        a.putInt("cash", money(t, l));
        var bonus = millBonus(t, l);
        if (!bonus.isEmpty()) a.put("mill", stack(bonus));
        a.putInt("more", Integer.bitCount(bundles[t][l]) + (bonus.isEmpty() ? 0 : 1));
        a.putString("virtual", virtual(t, l, null));
        list(v, "items").add(a);
      }
    }
    for (int t = 0; t < 3; t++) {
      var q = child(state, "q" + t);
      for (int j = 0; j < counts[t]; j++) {
        int i = index(t, j);
        var n = new CompoundTag();
        var f = quest(i);
        n.putInt("id", i);
        n.putString("key", f[0]);
        n.putInt("points", num("xp." + i));
        n.putBoolean("locked", locked(i));
        n.putString("label", cfg.getProperty("label." + i, f[0]));
        n.putInt("need", Integer.parseInt(f[1]));
        n.putInt("done", done(i, q));
        n.putBoolean("got", q.getBoolean("#" + i));
        list(v, "q" + t).add(n);
      }
    }
    for (int i = id; i > 0 && i > id - 100; i--) {
      var h = profile.getCompound("s" + i);
      var n = new CompoundTag();
      n.putInt("id", i);
      n.putInt("xp", h.getInt("xp"));
      list(v, "history").add(n);
    }
    return v;
  }

  static Pass player(ServerPlayer p) {
    return new Pass(new Economy(p, "market"));
  }

  static boolean valid(ServerPlayer p) {
    return !p.isCreative() && !p.isSpectator() && p.isAlive();
  }

  @SubscribeEvent
  public static void survey(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
    if (event.phase != net.minecraftforge.event.TickEvent.Phase.END
        || !(event.player instanceof ServerPlayer p)
        || p.tickCount % 100 != 0
        || !valid(p)
        || !p.isHolding(Items.FILLED_MAP)) return;
    var stack = p.getMainHandItem().is(Items.FILLED_MAP) ? p.getMainHandItem() : p.getOffhandItem();
    var map = MapItem.getSavedData(stack, p.level());
    if (map == null
        || map.locked
        || !map.dimension.equals(p.level().dimension())
        || Math.abs(p.getX() - map.centerX) >= (64 << map.scale)
        || Math.abs(p.getZ() - map.centerZ) >= (64 << map.scale)) return;
    p.level()
        .getBiome(p.blockPosition())
        .unwrapKey()
        .ifPresent(
            key ->
                new SpecialPasses(player(p))
                    .discover(SpecialPasses.MAPPER, key.location().toString()));
  }

  static String location(ServerPlayer p, net.minecraft.core.BlockPos pos) {
    return p.level().dimension().location() + "_" + pos.asLong();
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void place(BlockEvent.EntityPlaceEvent a) {
    if (a.getEntity() instanceof ServerPlayer builder
        && valid(builder)
        && !(a.getPlacedBlock().getBlock() instanceof net.minecraft.world.level.block.BushBlock)) {
      var pass = player(builder);
      new SpecialPasses(pass).build(a.getPos(), a.getPlacedBlock().getBlock());
      Restoration.place(pass, a.getPos(), a.getPlacedBlock().getBlock());
    }
    if (a.getEntity() instanceof ServerPlayer pl && valid(pl))
      player(pl)
          .event(
              "place", ForgeRegistries.BLOCKS.getKey(a.getPlacedBlock().getBlock()).getPath(), 0);
    if (a.getEntity() instanceof ServerPlayer p
        && (a.getPlacedBlock().is(Tags.Blocks.ORES) || a.getPlacedBlock().is(Blocks.SPAWNER)))
      child(player(p).world, "placed").putBoolean(location(p, a.getPos()), true);
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void mine(BlockEvent.BreakEvent a) {
    if (!(a.getPlayer() instanceof ServerPlayer p)) return;

    if (!a.getState().is(Tags.Blocks.ORES) && !a.getState().is(Blocks.SPAWNER)) return;
    var pass = player(p);
    var placed = child(pass.world, "placed");
    String key = location(p, a.getPos());
    if (placed.contains(key)) {
      placed.remove(key);
      return;
    }
    if (a.getState().is(Blocks.SPAWNER)) {
      if (valid(p)) pass.event("dungeon", "spawner", 250);
      return;
    }
    if (valid(p) && p.hasCorrectToolForDrops(a.getState())) Pets.ore(p, a);
    if (valid(p) && p.hasCorrectToolForDrops(a.getState()))
      pass.event("mine", ForgeRegistries.BLOCKS.getKey(a.getState().getBlock()).getPath(), 5);
  }

  @SubscribeEvent
  public static void spawn(MobSpawnEvent.FinalizeSpawn a) {
    if (a.getSpawnType() == MobSpawnType.NATURAL
        && a.getEntity() instanceof Enemy
        && a.getEntity().getRandom().nextInt(12) == 0) {
      a.getEntity().addTag("starling_event");
      a.getEntity().setCustomName(Component.literal("§dÉmissaire stellaire"));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void kill(LivingDeathEvent a) {
    if (!(a.getSource().getEntity() instanceof ServerPlayer p) || !valid(p)) return;
    var mob = a.getEntity();
    boolean boss =
        mob.getType() == EntityType.ENDER_DRAGON
            || mob.getType() == EntityType.WITHER
            || mob.getType() == Santa.type.get()
            || mob.getType() == EntityType.WARDEN;
    boolean special = mob.getTags().contains("starling_event");
    if (boss) Lucky.gift(player(p).e, 15, 1);
    if (boss && !(mob instanceof Santa)) Crates.key(player(p).e, 3, 1);
    if (boss || mob instanceof Enemy || special) Pets.kill(p, boss);
    if (boss || special || mob instanceof Enemy) {
      if ((boss || special) && mob instanceof Enemy)
        player(p).event("kill", ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()).getPath(), 0);
      player(p)
          .event(
              boss ? "boss" : special ? "event" : "kill",
              ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()).getPath(),
              boss ? 500 : special ? 50 : 10);
    }
  }

  @SubscribeEvent
  public static void craft(PlayerEvent.ItemCraftedEvent a) {
    if (a.getEntity() instanceof ServerPlayer p && valid(p) && !a.getCrafting().isEmpty()) {
      String key = ForgeRegistries.ITEMS.getKey(a.getCrafting().getItem()).getPath();
      var pass = player(p);
      new SpecialPasses(pass).cook(a.getCrafting());
      pass.event(
          "craft",
          key,
          Arrays.asList(cfg.getProperty("seasonal", "").split(",")).contains(key) ? 25 : 0,
          Math.max(1, a.getCrafting().getCount()));
    }
  }

  @SubscribeEvent
  public static void smelt(PlayerEvent.ItemSmeltedEvent a) {
    if (a.getEntity() instanceof ServerPlayer p && valid(p)) {
      var pass = player(p);
      new SpecialPasses(pass).cook(a.getSmelting());
      pass.event(
          "smelt",
          ForgeRegistries.ITEMS.getKey(a.getSmelting().getItem()).getPath(),
          0,
          Math.max(1, a.getSmelting().getCount()));
    }
  }

  @SubscribeEvent
  public static void eat(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish a) {
    if (a.getEntity() instanceof ServerPlayer p && a.getItem().isEdible())
      Relics.progress(p, "eat", a.getItem().getItem(), 0);
  }

  @SubscribeEvent
  public static void fish(net.minecraftforge.event.entity.player.ItemFishedEvent a) {
    if (a.getEntity() instanceof ServerPlayer p && valid(p)) player(p).event("fish", "catch", 0);
  }
}
