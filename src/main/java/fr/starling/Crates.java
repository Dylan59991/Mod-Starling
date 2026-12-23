package fr.starling;

import static fr.starling.Economy.*;
import static fr.starling.Pets.add;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;

class Crates {
  static final String[] types = {
    "Commune", "Rare", "Épique", "Légendaire", "Mythique", "Divine", "Noël", "Halloween"
  };
  static final int[] limit = {10, 15, 25, 50, 75, 100, 25, 25},
      floor = {1, 2, 3, 4, 5, 6, 3, 3},
      cost = {100, 250, 600, 1500, 3500, 7500, 1200, 1200};
  static final int[][] odds = {
    {75, 20, 4, 1, 0, 0},
    {25, 55, 16, 3, 1, 0},
    {0, 35, 48, 13, 3, 1},
    {0, 0, 55, 35, 9, 1},
    {0, 0, 20, 45, 30, 5},
    {0, 0, 0, 30, 50, 20},
    {10, 25, 35, 20, 8, 2},
    {5, 30, 30, 25, 8, 2}
  };
  static final int[] eggs =
      java.util.stream.IntStream.range(0, Pets.ids.length).filter(i -> i != 7).toArray();
  static final String[] marks = {"money", "credits", "points", "xp"};
  static final String[] units = {"$", "crédits", "fidélité", "XP du pass"};
  static final String[] contracts = {"Extraire 64 blocs", "Vaincre 100 monstres", "Vaincre 4 boss"};
  static final int[] targets = {64, 100, 4};
  static final String[] actions = {"mine", "kill", "boss"};

  static CompoundTag bank(Economy e) {
    var ledger = child(e.user, "crates");
    if (!ledger.getBoolean("catalog130")) {
      // 1.2 used 67..78. Keep both retained items and convert the other records to shards.
      int[] moved = new int[12];
      for (int j = 0; j < 12; j++)
        moved[j] =
            MillLoot.FIRST
                + MillLoot.ITEMS.indexOf(
                    j == 3 ? "enchanted_flour" : j == 5 ? "mana_crystal" : "stellar_shard");
      for (int t = 0; t < types.length; t++) {
        int[] old = new int[12];
        String prefix = "found" + t + "_";
        for (int j = 0; j < 12; j++) {
          String key = prefix + (67 + j);
          old[j] = ledger.getInt(key);
          ledger.remove(key);
        }
        for (int j = 0; j < 12; j++) if (old[j] > 0) add(ledger, prefix + moved[j], old[j]);
        int seen = 0;
        for (int j = 0; j < size(t); j++) if (visible(t, j) && ledger.contains(prefix + j)) seen++;
        ledger.putInt("seen" + t, seen);
      }
      var history = list(ledger, "history");
      for (int j = 0; j < history.size(); j++) {
        var record = history.getCompound(j);
        int id = record.getInt("i");
        if (id >= 67 && id < 79) record.putInt("i", moved[id - 67]);
      }
      ledger.putBoolean("catalog130", true);
    }
    return ledger;
  }

  static void key(Economy e, int t, int q) {
    add(bank(e), "k" + t, q);
  }

  static void egg(ServerPlayer p, int t, int q) {
    var s = Pets.state(p);
    add(s.d, "vault" + t, q);
    s.store.setDirty();
  }

  static void all(Economy e, int q) {
    for (int i = 0; i < types.length; i++) key(e, i, q);
    for (int i : eggs) egg(e.p, i, q);
  }

  static void credit(Economy e, String k, long q) {
    e.user.putLong(k, e.user.getLong(k) + q);
  }

  static void reset(Economy e) {
    var d = bank(e);
    for (int j = 0; j < 2; j++) {
      long t = j == 0 ? e.now / DAY : (e.now / DAY + 3) / 7;
      if (d.getLong("date" + j) != t) {
        d.putLong("date" + j, t);
        d.putInt("job" + j, 0);
      }
    }
  }

  static void job(Economy e, String k, int q) {
    reset(e);
    var d = bank(e);
    for (int j = 0; j < 3; j++)
      if (actions[j].equals(k) && d.getInt("job" + j) < targets[j]) {
        add(d, "job" + j, q);
        if (d.getInt("job" + j) >= targets[j]) {
          key(e, j + 1, 2);
          e.p.sendSystemMessage(Component.literal("§6Contrat • 2 clés " + types[j + 1]));
        }
      }
  }

  static ItemStack item(String id) {
    return new ItemStack(Starling.items.get(id).get());
  }

  static void deliver(Economy e, ItemStack a) {
    e.p.addItem(a);
    if (!a.isEmpty()) list(bank(e), "mail").add(a.save(new CompoundTag()));
  }

  static void mail(Economy e) {
    var l = list(bank(e), "mail");
    for (int i = 0; i < l.size(); ) {
      var a = ItemStack.of(l.getCompound(i));
      e.p.addItem(a);
      if (a.isEmpty()) l.remove(i);
      else {
        l.set(i, a.save(new CompoundTag()));
        break;
      }
    }
  }

  static String pack(Economy e) {
    var d = bank(e);
    if (d.getInt("packs") >= 5 || e.user.getLong("credits") < 10000 || e.user.getBoolean("noBuy"))
      return "Limite atteinte ou crédits insuffisants";
    add(d, "packs", 1);
    credit(e, "credits", -8470);
    credit(e, "points", 14000);
    key(e, 6, 13);
    key(e, 3, 4);
    key(e, 2, 4);
    deliver(e, item("santa_egg").copyWithCount(3));
    return "Pack reçu • 13 Noël, 4 légendaires, 4 épiques, 3 boss, 14 000 points et 1 530 crédits";
  }

  static int rank(int id) {
    if (id >= MillLoot.NEXT) return (id - MillLoot.NEXT) % 6;
    return id < MillLoot.FIRST ? id / 8 : (id - MillLoot.FIRST) / MillLoot.PER_RANK;
  }

  static int weight(int t, int r, boolean pity) {
    if (pity && floor[t] == 6) return r == 6 ? 1 : 0;
    return r > 5 || pity && r < floor[t] ? 0 : odds[t][r];
  }

  static int total(int t, boolean pity) {
    int n = 0;
    for (int r = 0; r <= 6; r++) n += weight(t, r, pity);
    return n;
  }

  static int size(int t) {
    return MillLoot.FIRST + MillLoot.ITEMS.size();
  }

  static boolean visible(int t, int id) {
    return id == 48 ? t == 5 : odds[t][rank(id)] > 0;
  }

  static int count(int t) {
    int n = 0;
    for (int i = 0; i < size(t); i++) if (visible(t, i)) n++;
    return n;
  }

  static int kind(int t, int i) {
    return (t + rank(i)) % types.length;
  }

  static int pet(int t, int i) {
    return eggs[(t * 3 + rank(i)) % eggs.length];
  }

  static int qty(int t, int i) {
    if (i == 48 || i >= MillLoot.NEXT) return 1;
    if (i >= MillLoot.FIRST) return rank(i) < 4 ? 4 : 1;
    int m = (rank(i) + 1) * (t + 2);
    return switch (i % 8) {
      case 0 -> m * 5000;
      case 1 -> m * 45;
      case 2 -> m * 500;
      case 3 -> m * 250;
      case 4 -> 2 + rank(i);
      case 5 -> 1 + rank(i) / 3;
      case 6 -> 4 + 2 * rank(i);
      default -> 1;
    };
  }

  static ItemStack icon(int t, int i) {
    if (i >= MillLoot.FIRST)
      return new ItemStack(Mill.item(MillLoot.ITEMS.get(i - MillLoot.FIRST)));
    if (i == 48) {
      var a = item("astral_cane");
      return a;
    }
    int r = rank(i);
    return switch (i % 8) {
      case 0 -> new ItemStack(Items.GOLD_INGOT);
      case 1 -> new ItemStack(Items.AMETHYST_SHARD);
      case 2 -> new ItemStack(Items.NETHER_STAR);
      case 3 -> new ItemStack(Items.EXPERIENCE_BOTTLE);
      case 4 -> Pets.egg(pet(t, i), 1);
      case 5 -> new ItemStack(Items.TRIPWIRE_HOOK);
      case 6 ->
          new ItemStack(
              new Item[] {
                    Items.IRON_INGOT,
                    Items.GOLD_INGOT,
                    Items.EMERALD,
                    Items.DIAMOND,
                    Items.ANCIENT_DEBRIS,
                    Items.NETHERITE_INGOT
                  }
                  [(r + t) % 6]);
      default ->
          t == 6
              ? item(Santa.loot[r])
              : r == 4
                  ? item("santa_egg")
                  : Relics.goods.get((r * 17 + t * 11) % Relics.goods.size()).stack();
    };
  }

  static String label(int t, int i) {
    if (i == 48) return "Canne astrale exclusive";
    int k = i >= MillLoot.FIRST ? 7 : i % 8;
    return qty(t, i)
        + " × "
        + (k < 4
            ? units[k]
            : k == 5 ? "Clé " + types[kind(t, i)] : icon(t, i).getHoverName().getString());
  }

  static void grant(Economy e, int t, int i) {
    int q = qty(t, i);
    if (i >= 48) {
      deliver(e, icon(t, i).copyWithCount(q));
      return;
    }
    switch (i % 8) {
      case 0, 1, 2 -> credit(e, marks[i % 8], q);
      case 3 -> {
        var pass = new Pass(e);
        add(pass.state, "reserve", q * pass.multiplier());
        pass.collectReserve();
      }
      case 4 -> egg(e.p, pet(t, i), q);
      case 5 -> key(e, kind(t, i), q);
      default -> deliver(e, icon(t, i).copyWithCount(q));
    }
  }

  static int roll(int t, boolean pity, net.minecraft.util.RandomSource rnd) {
    int v = rnd.nextInt(total(t, pity)), r = 0;
    while (v >= weight(t, r, pity)) {
      v -= weight(t, r, pity);
      r++;
    }
    if (r == 6) return 48;
    int slot = rnd.nextInt(MillLoot.slots(r));
    if (slot >= 11) return MillLoot.NEXT + r + (slot - 11) * 6;
    return slot < 8 ? r * 8 + slot : MillLoot.FIRST + r * MillLoot.PER_RANK + slot - 8;
  }

  static final int[] milestones = {15, 25, 50, 75, 100};

  static void milestone(Economy e, int t) {
    var d = bank(e);
    int pc = 100 * d.getInt("seen" + t) / count(t);
    for (int m : milestones)
      if (pc >= m && !d.getBoolean("m" + t + "_" + m)) {
        d.putBoolean("m" + t + "_" + m, true);
        if (m == 15) {
          all(e, 10);
          credit(e, "money", 1000000);
          credit(e, "credits", 10000);
        } else if (m == 100) all(e, 60);
        else {
          int k = m / 25, n = 40 - k * 10;
          key(e, k, n);
          egg(e.p, 0, n);
        }
        e.p.sendSystemMessage(
            Component.literal("§6Collection " + types[t] + " • palier " + m + " % reçu"));
      }
  }

  static int open(ServerPlayer p, String page) {
    Network.sessions.put(
        p, new Network.Session("crates", UUID.randomUUID().getLeastSignificantBits()));
    view(new Economy(p, "market"), page, "", new int[0], 0);
    return 1;
  }

  static void view(Economy e, String page, String msg, int[] wins, int t) {
    reset(e);
    mail(e);
    var v = new CompoundTag();
    v.putBoolean("crates", true);
    v.putString("route", page);
    v.putString("msg", msg);
    v.putLong("session", Network.sessions.get(e.p).token());
    v.put("book", bank(e).copy());
    v.putIntArray("wins", wins);
    v.putInt("type", t);
    for (String k : marks) v.putLong(k, e.user.getLong(k));
    Network.view(e.p, v);
  }

  static void handle(ServerPlayer p, Network.Request r) {
    int t = r.id(), q = r.qty();
    if (t < 0 || t >= types.length) return;
    var e = new Economy(p, "market");
    var d = bank(e);
    String msg = "";
    int[] wins = {};
    if (r.op().equals("fast")) d.putBoolean("fast", !d.getBoolean("fast"));
    if (r.op().equals("pack")) msg = pack(e);
    if (r.op().equals("buyKey")) {
      if (e.user.getBoolean("noBuy") || e.user.getLong("credits") < cost[t])
        msg = "Crédits insuffisants ou achat interdit";
      else {
        credit(e, "credits", -cost[t]);
        key(e, t, 1);
        msg = "Clé reçue";
      }
    }
    if (r.op().equals("roll") && (q == 1 || q == 5 || q == 10 || q == 50)) {
      if (d.getInt("k" + t) < q) msg = "Pas assez de clés";
      else if (list(d, "mail").size() > 100) msg = "Libère des places dans ton inventaire";
      else {
        key(e, t, -q);
        wins = new int[q];
        for (int j = 0; j < q; j++) {
          int n = d.getInt("p" + t) + 1, i = roll(t, n >= limit[t], p.getRandom());
          wins[j] = i;
          d.putInt("p" + t, rank(i) >= floor[t] ? 0 : n);
          add(d, "opened" + t, 1);
          add(d, "rank" + rank(i), 1);
          String k = "found" + t + "_" + i;
          if (!d.contains(k)) add(d, "seen" + t, 1);
          add(d, k, 1);
          grant(e, t, i);
          var h = list(d, "history");
          var a = new CompoundTag();
          a.putInt("t", t);
          a.putInt("i", i);
          a.putLong("time", e.now);
          h.add(0, a);
          if (h.size() > 150) h.remove(150);
        }
        milestone(e, t);
      }
    }
    view(e, "", msg, wins, t);
  }
}
