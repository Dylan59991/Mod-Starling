package fr.starling;

import static fr.starling.Pets.*;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

final class Wardrobe {
  static final String[] names = {
    "Couronne royale",
    "Lunettes arcanes",
    "Haut-de-forme",
    "Capuche mystique",
    "Ailes angéliques",
    "Écharpe écarlate",
    "Nœud à grelot",
    "Collier étoilé",
    "Lunettes solaires",
    "Couronne fleurie",
    "Casque musical",
    "Sac d’aventure",
    "Auréole",
    "Ailes nocturnes",
    "Cape royale",
    "Bonnet de givre"
  };
  static final String[] slots = {"Tête", "Dos", "Cou", "Tenue", "Spécial"};
  static final int[] slot = {0, 4, 0, 3, 1, 2, 2, 2, 4, 0, 4, 1, 4, 1, 3, 0};
  static final int[] cost = {25, 15, 12, 15, 25, 10, 12, 10, 10, 12, 15, 10, 20, 20, 10, 10};
  static final int[] stat = {5, 7, 9, 6, 2, 1, 4, 2, 0, 1, 9, 3, 8, 5, 6, 6};
  static final int[] legacy = {7, 14, 12};

  static int bit(int k) {
    return 1 << k;
  }

  static int owned(CompoundTag a) {
    int val = a.getInt("unlocked");
    for (int k = 0; k < 3; k++) if (a.getBoolean("kit" + k)) val |= bit(legacy[k]);
    return val;
  }

  static int worn(CompoundTag a) {
    if (a.contains("outfit")) return a.getInt("outfit");
    int v = 0;
    for (int k = 0; k < 3; k++) if (a.getBoolean("wear" + k)) v |= bit(legacy[k]);
    return v;
  }

  static int match(int mask, int group) {
    for (int k = 0; k < 16; k++) if (slot[k] == group && (mask & bit(k)) != 0) return k;
    return -1;
  }

  static int bonus(int mask, int skill) {
    int b = 0;
    for (int k = 0; k < 16; k++) if (stat[k] == skill && (mask & bit(k)) != 0) b += 5;
    return b;
  }

  static final int CELLS = 24;

  static int price(int i) {
    return 500 * (i + 1);
  }

  static boolean unlocked(CompoundTag d, int i) {
    return d.getBoolean("cell" + i) || d.getInt("speed" + i) > 0 || d.contains("due" + i);
  }

  static int delay(CompoundTag d, int i) {
    return 60000 - 15000 * d.getInt("speed" + i);
  }

  static String change(ServerPlayer p, Network.Request r) {
    var d = state(p).d;
    int cell = r.id();
    if (r.op().equals("buyCell") && cell >= 0 && cell < CELLS) {
      if (unlocked(d, cell)) return "Déjà acheté";
      var e = new Economy(p, "market");
      if (e.user.getLong("money") < price(cell)) return "Solde insuffisant";
      e.money(e.user, -price(cell));
      d.putBoolean("cell" + cell, true);
      state(p).store.setDirty();
      return "Incubateur acheté";
    }
    if (r.op().equals("starAcc") && cell >= 0 && cell < 16) {
      d.putInt("stars", d.getInt("stars") ^ bit(cell));
      return "";
    }
    if (r.op().equals("notifyEgg")) {
      d.putBoolean("muteEgg", !d.getBoolean("muteEgg"));
      return "";
    }
    if (r.op().equals("faster") && cell >= 0 && cell < CELLS && unlocked(d, cell)) {
      int level = d.getInt("speed" + cell), price = 10 * (level + 1);
      if (level >= 3 || r.qty() != level) return "Niveau déjà atteint";
      if (d.getInt("dust") < price) return "Cristaux insuffisants";
      add(d, "dust", -price);
      d.putInt("speed" + cell, level + 1);
      if (d.getInt("queue" + cell) > 0)
        d.putLong(
            "due" + cell,
            Math.min(d.getLong("due" + cell), System.currentTimeMillis() + delay(d, cell)));
      return "Incubateur amélioré";
    }
    var a = lookup(d, r.id());
    if (a == null) return "Choisis un familier";
    int k = r.qty();
    if (r.op().equals("unlock")) {
      if (k < 0 || k >= 16 || (owned(a) & bit(k)) != 0) return "Déjà débloqué";
      if (d.getInt("dust") < cost[k]) return "Cristaux insuffisants";
      add(d, "dust", -cost[k]);
      a.putInt("unlocked", owned(a) | bit(k));
      return names[k] + " débloqué • clique sur Appliquer";
    }
    if ((k & ~owned(a)) != 0) return "Accessoire verrouillé";
    int used = 0;
    for (int i = 0; i < 16; i++)
      if ((k & bit(i)) != 0) {
        if ((used & bit(slot[i])) != 0) return "Emplacement occupé";
        used |= bit(slot[i]);
      }
    if (r.op().matches("look[0-2]")) {
      a.putInt(r.op(), k);
      return "Tenue sauvegardée";
    }
    if (!r.op().equals("apply")) return "";
    a.putInt("outfit", k);
    return "Apparence enregistrée";
  }

  static int queued(CompoundTag d) {
    int sum = 0;
    for (int i = 0; i < CELLS; i++) sum += d.getInt("queue" + i);
    return sum;
  }

  static void tick(ServerPlayer p, State s, long now) {
    var d = s.d;
    if (d.contains("queue")) {
      for (String k : new String[] {"queue", "kind", "due"}) {
        if (d.contains(k)) d.put(k + "0", d.get(k));
        d.remove(k);
      }
      s.store.setDirty();
    }
    for (int i = 0; i < CELLS; i++) {
      while (d.getInt("queue" + i) > 0 && now >= d.getLong("due" + i) && pets(d).size() < 1200)
        finish(p, s, i);
    }
  }

  static int finish(ServerPlayer p, State s, int slot) {
    var d = s.d;
    var a = obtain(d, roll(d.getInt("kind" + slot), p.getRandom()), 0, "Incubateur " + (slot + 1));
    add(d, "queue" + slot, -1);
    d.putLong("due" + slot, d.getLong("due" + slot) + delay(d, slot));
    s.store.setDirty();
    if (!d.getBoolean("muteEgg")) {
      p.displayClientMessage(
          net.minecraft.network.chat.Component.literal(
              "§d✦ Incubateur " + (slot + 1) + " • " + history(a)),
          true);
      p.playNotifySound(
          net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
          net.minecraft.sounds.SoundSource.PLAYERS,
          .35f,
          1.4f);
      p.sendSystemMessage(
          net.minecraft.network.chat.Component.literal("§dÉclosion • " + history(a)));
    }
    return a.getInt("id");
  }

  static String start(ServerPlayer p, Network.Request r) {
    var s = state(p);
    var d = s.d;
    int slot = r.id(), q = r.qty();
    if (slot < 0 || slot >= CELLS || !unlocked(d, slot) || d.getInt("queue" + slot) > 0)
      return "Emplacement indisponible";
    if (!r.text().matches("[0-6]") || !(q == 1 || q == 3 || q == 10)) return "Sélection invalide";
    int k = Integer.parseInt(r.text());
    if (pets(d).size() + queued(d) + q > 1200 || !spend(p, k, q))
      return "Place ou œufs insuffisants";
    d.putInt("kind" + slot, k);
    d.putInt("queue" + slot, q);
    d.putLong("due" + slot, System.currentTimeMillis() + delay(d, slot));
    return "Incubation lancée";
  }
}
