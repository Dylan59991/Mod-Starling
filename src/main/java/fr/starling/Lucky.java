package fr.starling;

import static fr.starling.Economy.child;
import static fr.starling.Economy.list;
import static fr.starling.LuckRules.*;
import static fr.starling.LuckyContent.*;
import static fr.starling.Pets.add;
import static net.minecraft.commands.Commands.*;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.time.*;
import java.util.*;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraftforge.registries.ForgeRegistries;

final class Lucky {
  static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

  static CompoundTag data(Economy e) {
    return child(e.user, "lucky22");
  }

  static void mail(Economy e, ItemStack s) {
    if (s.isEmpty()) return;
    var q = list(data(e), "inbox");
    while (!s.isEmpty()) {
      int n = Math.min(s.getCount(), s.getMaxStackSize());
      q.add(Economy.stack(s.copyWithCount(n)));
      s.shrink(n);
    }
  }

  static int collect(Economy e) {
    var q = list(data(e), "inbox");
    int delivered = 0;
    for (int i = 0; i < q.size() && i < 128; ) {
      var s = ItemStack.of(q.getCompound(i));
      if (s.isEmpty()) {
        i++;
        continue;
      }
      var bag = e.new Bag();
      if (!bag.move(s, s.getCount())) {
        i++;
        continue;
      }
      bag.commit();
      q.remove(i);
      delivered++;
      if (delivered >= 64) break;
    }
    return delivered;
  }

  static void gift(Economy e, int t, int count) {
    mail(e, block(t).copyWithCount(count));
    collect(e);
    e.p.sendSystemMessage(
        Component.literal(
            "§6+"
                + count
                + " Lucky Block • "
                + names[t]
                + (list(data(e), "inbox").isEmpty() ? "" : " • /lucky → Récompenses")));
  }

  static void commands(net.minecraftforge.event.RegisterCommandsEvent ev) {
    var cmd = literal("lucky").executes(c -> open(c.getSource().getPlayerOrException(), 0, 0));
    cmd.then(literal("stock").executes(c -> open(c.getSource().getPlayerOrException(), 0, 4)));
    cmd.then(literal("boutique").executes(c -> open(c.getSource().getPlayerOrException(), 0, 7)));
    cmd.then(
        literal("archive")
            .executes(
                c -> {
                  var p = c.getSource().getPlayerOrException();
                  if (!pet(p, 115))
                    return Network.feedback(c.getSource(), "Équipe le Corbeau Archiviste");
                  var mem = Pets.state(p).d.getCompound("archive");
                  String key = CraftMastery.key(p.getMainHandItem().getItem());
                  return Network.feedback(
                      c.getSource(),
                      mem.contains(key)
                          ? "Dernier coffre • " + mem.getString(key)
                          : "Accroupis-toi et clique sur un coffre pour le mémoriser. Tiens un"
                              + " objet pour le rechercher.");
                }));
    var admin = literal("admin").requires(s -> s.hasPermission(2));
    admin.then(
        literal("reload")
            .executes(
                c -> {
                  try {
                    reload();
                    LOG.info("Lucky reload {}", c.getSource().getTextName());
                    return Network.feedback(c.getSource(), "Lucky • 200 événements rechargés");
                  } catch (Exception ex) {
                    return Network.feedback(c.getSource(), ex.getMessage());
                  }
                }));
    admin.then(
        literal("stats")
            .then(
                argument("joueur", EntityArgument.player())
                    .executes(
                        c -> {
                          var p = EntityArgument.getPlayer(c, "joueur");
                          var d = data(new Economy(p, "market"));
                          return Network.feedback(
                              c.getSource(),
                              p.getScoreboardName()
                                  + " • "
                                  + d.getInt("opens")
                                  + " ouvertures • niveau "
                                  + level(d)
                                  + " • "
                                  + d.getInt("jack")
                                  + " jackpots • "
                                  + d.getInt("fusions")
                                  + " fusions");
                        })));
    admin.then(
        literal("give")
            .then(
                argument("joueur", EntityArgument.player())
                    .then(
                        argument("variante", IntegerArgumentType.integer(0, 19))
                            .then(
                                argument("nombre", IntegerArgumentType.integer(1, 640))
                                    .executes(
                                        c -> {
                                          var p = EntityArgument.getPlayer(c, "joueur");
                                          int t = IntegerArgumentType.getInteger(c, "variante"),
                                              n = IntegerArgumentType.getInteger(c, "nombre");
                                          gift(new Economy(p, "market"), t, n);
                                          LOG.info(
                                              "Lucky give {} to {} type {} x{}",
                                              c.getSource().getTextName(),
                                              p.getUUID(),
                                              t,
                                              n);
                                          return 1;
                                        })))));
    cmd.then(admin);
    ev.getDispatcher().register(cmd);
  }

  static int open(ServerPlayer p, int t, int tab) {
    if (p.isSpectator()) return 0;
    try {
      get();
    } catch (Exception ex) {
      p.sendSystemMessage(Component.literal(ex.getMessage()));
      return 0;
    }
    send(new Economy(p, "market"), t, tab, "", true);
    return 1;
  }

  static int level(CompoundTag d) {
    return Math.max(1, Math.min(50, d.getInt("level")));
  }

  static int needXP(int l) {
    return get().baseXP + (l - 1) * get().stepXP;
  }

  static void gain(CompoundTag d, int amount) {
    int l = level(d), xp = d.getInt("xp") + amount;
    while (l < 50 && xp >= needXP(l)) {
      xp -= needXP(l++);
      if (l % 5 == 0) add(d, "points", 1);
    }
    d.putInt("level", l);
    d.putInt("xp", l == 50 ? 0 : xp);
    if (l == 50) d.putBoolean("master", true);
  }

  static int[] boosts(Economy e) {
    var d = data(e);
    return new int[] {
      level(d) >= 25 ? 7 : level(d) >= 5 ? 2 : 0,
      Pets.state(e.p).bonus[8],
      e.p.getOffhandItem().is(stack("luck_charm").getItem()) ? 10 : 0,
      d.getInt("talent") * 2,
      d.getLong("boost") > e.now ? 20 : 0
    };
  }

  static int luck(Economy e) {
    return Math.max(0, Math.min(100, Arrays.stream(boosts(e)).sum()));
  }

  static boolean guarantee(CompoundTag d) {
    return get().protection > 0 && d.getInt("bad") >= get().protection;
  }

  static int fee(int n, int lv) {
    return get().fees[n] * (lv >= 40 ? 85 : lv >= 15 ? 95 : 100) / 100;
  }

  static int count(ServerPlayer p, ItemStack sample) {
    int n = 0;
    for (var s : p.getInventory().items)
      if (ItemStack.isSameItemSameTags(s, sample)) n += s.getCount();
    return n;
  }

  static boolean enabled(int t) {
    var a = get().tables[t];
    return a.enabled && (a.month == 0 || a.month == LocalDate.now(ZoneOffset.UTC).getMonthValue());
  }

  static long day(Economy e) {
    return e.now / Economy.DAY;
  }

  static String period(Economy e, int k) {
    return k == 0
        ? "w" + ((day(e) + 3) / 7)
        : k == 1 ? "m" + YearMonth.now(ZoneOffset.UTC) : "opens";
  }

  static CompoundTag today(Economy e, CompoundTag parent) {
    var n = child(parent, "lbDay");
    if (n.getLong("day") != day(e)) {
      n = new CompoundTag();
      n.putLong("day", day(e));
      parent.put("lbDay", n);
    }
    return n;
  }

  static int stock(Economy e, int t, boolean personal) {
    int max =
        t == 20
            ? (personal ? get().fragmentLimit : get().fragmentStock)
            : (personal ? get().tables[t].limit : get().tables[t].stock);
    return Math.max(0, max - today(e, personal ? data(e) : e.root).getInt("sold" + t));
  }

  static int price(int t) {
    return t == 20 ? get().fragmentPrice : get().tables[t].price;
  }

  static String purchase(Economy e, int t, int q) {
    if (t < 0 || t > 20 || q < 1 || q > 64 || t < 20 && !enabled(t) || e.user.getBoolean("noBuy"))
      return "Achat indisponible";
    if (q > stock(e, t, true) || q > stock(e, t, false))
      return "Stock ou limite quotidienne atteint";
    long cost = (long) price(t) * q;
    if (e.user.getLong("money") < cost) return "Solde insuffisant";
    var s = t == 20 ? stack("luck_fragment") : block(t);
    e.money(e.user, -cost);
    add(today(e, data(e)), "sold" + t, q);
    add(today(e, e.root), "sold" + t, q);
    mail(e, s.copyWithCount(q));
    collect(e);
    e.log(
        e.user,
        "Boutique Lucky • " + q + " × " + s.getHoverName().getString() + " • −" + cost + " $",
        1);
    return "Achat validé • −" + cost + " $";
  }

  static String fusion(Economy e, int t) {
    int lv = level(data(e));
    if (t < 0 || t >= 6 || lv < 10 || !enabled(t) || !enabled(t + 1)) return "Fusion indisponible";
    var bag = e.new Bag();
    int fragments = fee(t, lv);
    if (!bag.move(block(t), -get().inputs[t])
        || fragments > 0 && !bag.move(stack("luck_fragment"), -fragments))
      return "Blocs ou fragments insuffisants";
    bag.commit();
    add(data(e), "fusions", 1);
    gift(e, t + 1, 1);
    return "Fusion réussie • " + names[t + 1];
  }

  static String claim(Economy e, int i) {
    var d = data(e);
    if (i < 0 || i > 9 || d.getBoolean("claimed" + i)) return "Déjà récupéré";
    int goal = i < 7 ? goals[i] : i == 7 ? 12 : i == 8 ? 200 : 8;
    if ((i < 7
            ? d.getInt("opens")
            : d.getCompound(i == 7 ? "base" : i == 8 ? "events" : "exclusive").size())
        < goal) return "Collection incomplète";
    if (i == 4) {
      var s = Pets.state(e.p);
      if (Pets.pets(s.d).size() + Wardrobe.queued(s.d) >= 1200)
        return "Libère une place dans la collection";
      Pets.obtain(s.d, 118, 0, "Lucky • 250").putBoolean("lock", true);
      s.refresh();
    } else if (i == 1) e.money(e.user, 500);
    else {
      if (i == 6) d.putBoolean("legend", true);
      mail(e, block(new int[] {2, 0, 3, 4, 0, 5, 6, 6, 12, 16}[i]));
      collect(e);
    }
    d.putBoolean("claimed" + i, true);
    return "Récompense récupérée";
  }

  static String reward(Economy e, String id, int q, int tier) {
    var d = data(e);
    var p = e.p;
    int type = Math.min(5, tier / 2);
    if (q <= 0 || id.equals("none")) return "";
    if (item(id)) {
      ItemStack s = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), q);
      String label = s.getHoverName().getString();
      mail(e, s);
      return q + " × " + label;
    }
    switch (id) {
      case "money":
        e.money(e.user, q);
        return q + " $";
      case "credits":
        Crates.credit(e, "credits", q);
        return q + " crédits";
      case "gems":
        add(Pets.state(p).d, "dust", q);
        Pets.state(p).store.setDirty();
        return q + " cristaux";
      case "tokens":
        add(d, "tokens", q);
        return q + " jetons";
      case "talent":
        add(d, "points", q);
        return q + " points de talent";
      case "egg":
        Crates.egg(p, type >= 4 ? 4 : 0, q);
        return q + " œuf(s) " + Pets.titles[type >= 4 ? 4 : 0];
      case "xp":
        p.giveExperiencePoints(q);
        return q + " XP";
      case "key":
        Crates.key(e, type, q);
        return q + " clé(s) " + Crates.types[type];
      case "fragment":
        mail(e, stack("luck_fragment").copyWithCount(q));
        return q + " fragments";
      case "aura":
        d.putBoolean("aura", true);
        d.putBoolean("shine", true);
        return "Aura stellaire";
      case "title":
        d.putBoolean("title", true);
        return "Titre • Enfant des étoiles";
      case "accessory":
        {
          var s = Pets.state(p);
          for (var a : s.team)
            for (int j = 0; j < 16; j++)
              if ((Wardrobe.owned(a) & 1 << j) == 0) {
                a.putInt("unlocked", Wardrobe.owned(a) | 1 << j);
                s.store.setDirty();
                return Wardrobe.names[j] + " • " + Pets.name(a);
              }
          return reward(e, "gems", 25, tier);
        }
      case "potion":
        mail(
            e,
            net.minecraft.world.item.alchemy.PotionUtils.setPotion(
                new ItemStack(Items.POTION),
                net.minecraft.world.item.alchemy.Potions.STRONG_HEALING));
        return "Potion de soin";
      case "enchant":
        mail(
            e,
            EnchantedBookItem.createForEnchantment(
                new EnchantmentInstance(Enchantments.BLOCK_FORTUNE, 1 + type % 3)));
        return "Livre • Fortune";
    }
    return "";
  }

  static void log(Economy e, int t, int which, String text) {
    log(e, t, which, text, get().events[which]);
  }

  static void log(Economy e, int t, int which, String text, Event event) {
    var d = data(e);
    var entry = new CompoundTag();
    entry.putInt("block", t);
    entry.putInt("event", which);
    entry.putInt("group", event.group());
    entry.putLong("time", e.now);
    entry.putString("text", event.label + (text.isBlank() ? "" : " • " + text));
    var h = list(d, "log");
    h.add(0, entry);
    if (h.size() > 100) h.remove(100);
    if (event.group() == 0) {
      int score = event.power + Math.min(t, 6) * 10 + (event.effect == 1 ? 100 : 0);
      if (score > d.getInt("score")) {
        d.putInt("score", score);
        d.putString("best", entry.getString("text"));
      }
    }
    child(d, "events").putBoolean("" + which, true);
    if (t < 12) child(d, "base").putBoolean("" + t, true);
    add(d, "t" + t, 1);
    add(d, "g" + event.group(), 1);
    add(d, "opens", 1);
    for (int z = 0; z < 2; z++) {
      String period = period(e, z), key = "period" + z;
      if (!period.equals(d.getString(key))) {
        d.remove(d.getString(key));
        d.putString(key, period);
      }
      add(d, period, 1);
    }
    d.putInt("bad", event.group() == 2 ? d.getInt("bad") + 1 : 0);
    gain(d, get().tables[t].xp);
  }

  static String roll(Economy e, int t, int q) {
    var d = data(e);
    var p = e.p;
    var r = get();
    if (d.contains("sealed")) return "Un tirage est déjà en attente";
    if (t < 0 || t >= 20 || !enabled(t) || q < 1 || q > 10 || q > 1 && level(d) < 20)
      return "Ouverture indisponible";
    if (t == 18 && p.getTeam() == null) return "Rejoins une équipe Minecraft pour ce bloc";
    if (!r.allowed(p)) return "Zone non autorisée";
    if (list(d, "inbox").size() > 500) return "Récupère tes lots en attente";
    var bag = e.new Bag();
    if (!bag.move(block(t), -q)) return "Blocs insuffisants";
    var seal = prepare(e, t, q, q);
    bag.commit();
    d.put("sealed", seal);
    return "";
  }

  // The two draws are fixed before presentation. Never transmit the alternative to the client.
  static CompoundTag prepare(Economy e, int t, int left, int total) {
    var d = data(e);
    int table = effective(t, d);
    int[] odds = get().odds(table, luck(e), guarantee(d));
    var packet = new CompoundTag();
    packet.putInt("type", t);
    packet.putInt("tier", table);
    packet.putInt("left", left);
    packet.putInt("total", total);
    packet.putIntArray("odds", odds);
    packet.putInt("serial", d.getInt("opens") + 1);
    packet.put("first", draw(e, t, table, odds));
    packet.put("second", draw(e, t, table, odds));
    return packet;
  }

  static CompoundTag draw(Economy e, int t, int table, int[] odds) {
    var rnd = e.p.getRandom();
    var r = get();
    var d = data(e);
    int draw = rnd.nextInt(10000), group = draw < odds[0] ? 0 : draw < odds[0] + odds[1] ? 1 : 2;
    int index = r.pick(table, group, rnd);
    if (t == 19 && group == 2)
      for (int v = 0; v < 200; v++)
        if (r.events[v].effect == 18 && r.events[v].weight * r.tables[table].weights[v] > 0) {
          index = v;
          break;
        }

    var event = r.events[index];
    var n = new CompoundTag();
    n.putInt("index", index);
    n.putInt("effect", event.effect);
    n.putInt("power", event.power);
    n.putString("reward", event.reward);
    n.putString("label", event.label);
    n.putInt("amount", event.amount);
    if (group == 0) {
      int bonus =
          t == 13
              ? rnd.nextInt(8)
              : t == 16
                  ? Math.min(6, d.getInt("custom"))
                  : t == 17 ? (rnd.nextBoolean() ? 5 : 7) : table;
      n.putString("bonus", r.tables[bonus].bonus);
    }
    return n;
  }

  static String settle(Economy e, int serial, boolean retry) {
    var d = data(e);
    var p = e.p;
    if (!d.contains("sealed")) return "Aucun tirage en attente";
    var sealed = d.getCompound("sealed");
    if (serial != sealed.getInt("serial")) return "Choix déjà enregistré";
    int t = sealed.getInt("type"), table = sealed.getInt("tier"), left = sealed.getInt("left");
    if (!get().allowed(p)) return "Retourne dans une zone autorisée • tirage conservé";
    var n = sealed.getCompound(retry ? "second" : "first");
    int index = n.getInt("index");
    Event event = new Event();
    event.effect = n.getInt("effect");
    event.power = n.getInt("power");
    event.label = n.getString("label");
    event.amount = n.getInt("amount");
    event.reward = n.getString("reward");
    int group = event.group();
    d.remove("sealed");
    if (retry) add(d, "rerolls", 1);
    String text = reward(e, event.reward, event.amount, table);
    if (group == 0) {
      String extra = reward(e, n.getString("bonus"), 1, table);
      text += (text.isEmpty() ? "" : " + ") + extra;
      if (t >= 12) child(d, "exclusive").putBoolean("" + t, true);
      if (t == 15) Crates.egg(p, 5, 1);
      if (t == 12 || t == 18)
        for (var target : p.serverLevel().players())
          if (Pass.valid(target)
              && target.distanceToSqr(p) < 1024
              && (t == 12 || p.isAlliedTo(target))) {
            var team = new Economy(target, "market");
            team.money(team.user, 1000);
            target.sendSystemMessage(Component.literal("§6Lucky collectif • +1 000 $"));
          }
    }
    if (event.effect == 4) text += " + " + reward(e, event.reward, event.amount, table);
    if (event.effect == 1) {
      add(d, "jack", 1);
      if (event.power >= 8)
        p.getServer()
            .getPlayerList()
            .broadcastSystemMessage(
                Component.literal(
                    "§6★ Jackpot exceptionnel • " + p.getScoreboardName() + " • " + text),
                false);
    }
    log(e, t, index, (retry ? "Relance • " : "") + text, event);
    try {
      LuckyEffects.fire(e, event, t, true);
    } catch (RuntimeException ex) {
      LOG.warn("Lucky effect {}", index, ex);
    }
    collect(e);
    if (left > 1) d.put("sealed", prepare(e, t, left - 1, sealed.getInt("total")));
    String result =
        (retry ? "Relancé" : "Conservé") + " • " + list(d, "log").getCompound(0).getString("text");
    return result;
  }

  static int effective(int t, CompoundTag d) {
    return t == 14 ? Math.min(6, level(d) / 8) : t;
  }

  static String action(Economy e, Network.Request request) {
    int i = request.id(), q = request.qty();
    var d = data(e);
    if (!e.p.isAlive() || e.p.isSpectator()) return "Indisponible";
    if (request.op().equals("keep") || request.op().equals("retry"))
      return settle(e, i, request.op().equals("retry"));
    if (d.contains("sealed") && !Set.of("refresh", "collect").contains(request.op()))
      return "Décide du sort du lot en attente";
    if (list(d, "inbox").size() >= 512 && !Set.of("refresh", "collect").contains(request.op()))
      return "Récupère tes lots en attente";
    switch (request.op()) {
      case "refresh":
        return "";
      case "roll":
        return roll(e, i, q);
      case "buy":
        return purchase(e, i, q);
      case "fuse":
        return fusion(e, i);
      case "claim":
        return claim(e, i);
      case "collect":
        return collect(e) + " lot(s) reçu(s)";
      case "custom":
        if (i >= 0 && i < 7) d.putInt("custom", i);
        return "Bonus choisi";
      case "talent":
        if (d.getInt("points") > 0 && d.getInt("talent") < 35) {
          add(d, "points", -1);
          add(d, "talent", 1);
          return "+2 de chance permanente";
        }
        return "Point manquant ou maximum atteint";
      case "shine":
        if (d.getBoolean("aura")) Economy.toggle(d, "shine");
        return "";
      case "title":
        if (i >= 0
            && i <= 3
            && (i == 0 || d.getBoolean(new String[] {"", "title", "master", "legend"}[i]))) {
          d.putInt("badge", i);
          e.p.refreshDisplayName();
          return "Titre mis à jour";
        }
        break;
      case "exchange":
        if (d.getInt("tokens") >= 5) {
          add(d, "tokens", -5);
          mail(e, stack("luck_elixir"));
          collect(e);
          return "Élixir obtenu";
        }
        break;
      case "forge":
        {
          if (level(d) < 30) return "Maîtrise 30 nécessaire";
          var bag = e.new Bag();
          if (!bag.move(stack("luck_fragment"), -get().advancedFragments)
              || !bag.move(new ItemStack(Items.PAPER), -2)) return "Ressources insuffisantes";
          bag.commit();
          mail(e, stack("scroll_hard"));
          collect(e);
          return "Parchemin difficile créé";
        }
      case "trade":
        if (d.getLong("merchant") > e.now
            && e.user.getLong("money") >= 750
            && !e.user.getBoolean("noBuy")) {
          d.remove("merchant");
          e.money(e.user, -750);
          mail(e, stack("luck_fragment").copyWithCount(8));
          collect(e);
          return "Marchand • 8 fragments";
        }
        break;
      case "portal":
        return LuckyEffects.enter(e);
    }
    return "Action indisponible";
  }

  static void handle(ServerPlayer p, Network.Request req) {
    var e = new Economy(p, "market");
    String msg = action(e, req);
    if (!req.op().equals("refresh"))
      LOG.info("Lucky {} {} {} x{} : {}", p.getUUID(), req.op(), req.id(), req.qty(), msg);
    send(e, req.id(), -1, msg, false);
  }

  static void send(Economy e, int t, int tab, String msg, boolean open) {
    var p = e.p;
    var d = data(e);
    var r = get();
    var v = new CompoundTag();
    long token = UUID.randomUUID().getLeastSignificantBits();
    Network.sessions.put(p, new Network.Session("lucky", token));
    v.putBoolean("lucky", true);
    v.putBoolean("open", open);
    v.putLong("session", token);
    v.putInt("type", t);
    v.putInt("page", tab);
    v.putString("msg", msg);
    v.putLong("money", e.user.getLong("money"));
    v.putLong("server", e.now);
    var book = d.copy();
    book.remove("inbox");
    book.getCompound("sealed").remove("second");
    v.put("book", book);
    v.putInt("queue", list(d, "inbox").size());
    v.putInt("luck", luck(e));
    v.putIntArray("boosts", boosts(e));
    v.putInt("need", needXP(level(d)));
    v.putInt("protect", r.protection);
    v.putInt("advanced", r.advancedFragments);
    v.putIntArray("inputs", r.inputs);
    for (int i = 0; i < 21; i++) {
      var n = new CompoundTag();
      list(v, "shop").add(n);
      n.putInt("price", price(i));
      n.putInt("limit", stock(e, i, true));
      n.putInt("stock", stock(e, i, false));
      n.putInt("owned", count(p, i == 20 ? stack("luck_fragment") : block(i)));
      n.putBoolean("active", i == 20 || enabled(i));
      if (i < 20) {
        int a = effective(i, d);
        n.putIntArray("odds", r.odds(a, luck(e), guarantee(d)));
        n.putString("bonus", r.tables[i == 16 ? d.getInt("custom") : a].bonus);
        if (i < 6) n.putInt("fee", fee(i, level(d)));
        var preview = new LinkedHashSet<String>();
        for (int j = 0; j < 200; j++) {
          var event = r.events[j];
          if (event.group() == 0
              && event.weight * r.tables[a].weights[j] > 0
              && !event.reward.equals("none")) preview.add(event.reward);
        }
        n.putString("preview", String.join(" ", preview));
      }
    }
    for (int j = 0; j < 200; j++) {
      var row = new CompoundTag();
      row.putString("name", r.events[j].label);
      list(v, "events").add(row);
    }
    for (int k = 0; k < 3; k++) {
      String period = period(e, k);
      var ranking = new ArrayList<CompoundTag>();
      for (String id : e.users.getAllKeys()) {
        var user = e.users.getCompound(id);
        int score = user.getCompound("lucky22").getInt(period);
        if (score == 0) continue;
        CompoundTag row = new CompoundTag();
        row.putString("name", user.getString("name"));
        row.putInt("score", score);
        ranking.add(row);
      }
      ranking.sort(Comparator.comparingInt((CompoundTag row) -> row.getInt("score")).reversed());
      list(v, "rank" + k).addAll(ranking.subList(0, Math.min(100, ranking.size())));
    }
    Network.view(p, v);
  }
}
