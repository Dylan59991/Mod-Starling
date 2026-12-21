package fr.starling;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

class Economy {
  static final long HOUR = 3600000, DAY = 24 * HOUR;

  static class Data extends SavedData {
    CompoundTag root;

    Data() {
      this(new CompoundTag());
    }

    Data(CompoundTag n) {
      root = n;
    }

    public CompoundTag save(CompoundTag n) {
      return root;
    }
  }

  static CompoundTag child(CompoundTag n, String k) {
    if (!n.contains(k)) n.put(k, new CompoundTag());
    return n.getCompound(k);
  }

  static ListTag list(CompoundTag n, String k) {
    if (!n.contains(k)) n.put(k, new ListTag());
    return n.getList(k, 10);
  }

  static CompoundTag stack(ItemStack s) {
    return s.save(new CompoundTag());
  }

  static ItemStack model(CompoundTag n) {
    return ItemStack.of(n.getCompound("item"));
  }

  static void toggle(CompoundTag n, String k) {
    n.putBoolean(k, !n.getBoolean(k));
  }

  static int number(String s, int min, int max) {
    int i = Integer.parseInt(s);
    if (i < min || i > max) throw new IllegalArgumentException();
    return i;
  }

  static int find(ListTag rows, int id) {
    for (int i = 0; i < rows.size(); i++) if (rows.getCompound(i).getInt("id") == id) return i;
    return -1;
  }

  final ServerPlayer p;
  final long now = System.currentTimeMillis();
  final boolean admin, season, winter;
  final String theme, uuid;
  final CompoundTag root, users, user, shop, account, codes, cart;
  final ListTag products, market;
  final int[] flash = new int[3], daily = new int[4];
  final long age;

  Economy(ServerPlayer player, String t) {
    p = player;
    theme = t;
    admin = p.hasPermissions(2);
    season = !t.equals("market");
    winter = t.equals("noel");
    Data data =
        p.getServer()
            .overworld()
            .getDataStorage()
            .computeIfAbsent(Data::new, Data::new, "starling_market");
    data.setDirty();
    root = data.root;
    users = child(root, "players");
    uuid = p.getStringUUID();
    user = child(users, uuid);
    if (!user.contains("money")) user.putLong("money", 25000);
    user.putString("name", p.getGameProfile().getName());
    user.putString("uuid", uuid);
    account = local(user);
    cart = child(account, "cart");
    shop = season ? child(child(root, "shops"), t) : root;
    market = list(root, "market");
    codes = child(root, "codes");
    if (!codes.contains("STARLING10")) child(codes, "STARLING10").putInt("value", 10);
    products = list(shop, "products");
    if (season && !shop.getBoolean("v7")) {
      products.clear();
      shop.remove("hours");
      shop.putBoolean("v7", true);
      for (String key : users.getAllKeys()) {
        var u = local(users.getCompound(key));
        u.remove("cart");
        u.remove("fav");
      }
    }
    if (products.isEmpty()) {
      shop.putLong("start", now);
      populate();
    }
    if (!shop.getBoolean("expanded")) {
      if (!season) {
        Set<String> seen = new HashSet<>();
        for (var tag : products) {
          var n = (CompoundTag) tag;
          var a = model(n);
          if (!a.hasCustomHoverName() && !a.isEnchanted())
            seen.add(n.getCompound("item").getString("id"));
        }
        for (var id : new TreeSet<>(ForgeRegistries.ITEMS.getKeys()))
          if (id.getNamespace().equals("minecraft")
              && !id.getPath().equals("air")
              && !seen.contains(id.toString())) vanilla(id);
      }
      shop.putBoolean("expanded", true);
    }
    if (!shop.getBoolean("nova")) {
      for (var o : Relics.goods) {
        product(o.stack(), o.name(), o.group(), o.price());
        var row = products.getCompound(products.size() - 1);
        row.putInt("mode", o.id().equals("xp_booster") ? 2 : 1);
      }
      shop.putBoolean("nova", true);
    }
    if (!shop.getBoolean("atelier16")) {
      for (int k = products.size() - 1; k >= 0; k--) {
        String id = products.getCompound(k).getCompound("item").getString("id");
        if (!Starling.old(id) && !id.matches("starling:.*_egg")) continue;
        products.remove(k);
        for (String key : users.getAllKeys()) {
          var localUser = local(users.getCompound(key));
          shift(child(localUser, "cart"), k);
          shift(child(localUser, "fav"), k);
        }
        for (var h : list(shop, "hours")) shift((CompoundTag) h, k);
      }
      for (int k = 0; k < products.size(); k++) products.getCompound(k).putInt("id", k);
      for (int k = market.size() - 1; k >= 0; k--)
        if (Starling.old(market.getCompound(k).getCompound("item").getString("id")))
          market.remove(k);
      shop.putBoolean("atelier16", true);
    }
    if (!season && !shop.getBoolean("mill")) {
      for (String grain : List.of("wheat", "corn", "barley", "rice")) {
        var flour = new ItemStack(Mill.item(grain + "_flour"));
        product(flour, flour.getHoverName().getString(), 4, 12);
      }
      shop.putBoolean("mill", true);
    }
    age = Math.max(0, now - shop.getLong("start"));
    int[] events =
        season
            ? new int[] {18, 15, 24, 23, 11, 25, 14, 20, 19, 10}
            : new int[] {4, 5, 6, 7, 8, 9, 10, 11, 12};
    int[] picks = {
      23, 28, 14, 44, 18, 33, 11, 41, 24, 31, 15, 40, 19, 30, 17, 46, 25, 36, 13, 43, 20, 37, 16,
      49, 26, 32, 12, 42
    };
    int day = (int) (age / DAY);
    for (int i = 0; i < 3; i++) flash[i] = events[(int) (age / (8 * HOUR) * 3 + i) % events.length];
    for (int i = 0; i < 4; i++)
      daily[i] =
          season
              ? picks[(day * 4 + i) % picks.length]
              : day == 0 || i < 2 ? i : 13 + ((day - 1) * 2 + i - 2) % 45;
  }

  void shift(CompoundTag n, int start) {
    for (int k = start; k < products.size(); k++) {
      var value = n.get(Integer.toString(k + 1));
      if (value != null) n.put(Integer.toString(k), value);
      else n.remove(Integer.toString(k));
    }
    n.remove(Integer.toString(products.size()));
  }

  CompoundTag local(CompoundTag u) {
    return season ? child(u, theme) : u;
  }

  void product(ItemStack s, String name, int g, int price) {
    int i = products.size();
    var n = new CompoundTag();
    products.add(n);
    n.putInt("id", i);
    n.put("item", stack(s));
    n.putString("name", name);
    n.putInt("group", g);
    n.putInt("base", price);
    int stock =
        season
            ? (i < 10 ? 128 : i == 50 || i == 51 ? 6 : 24)
            : (i == 0 ? 2148 : price >= 1000 ? 32 : 512);
    n.putInt("stock", stock);
    n.putInt("cap", stock);
    n.putInt("batch", season ? Math.max(1, stock / 6) : 64);
    n.putInt("minutes", season ? 30 : 60);
    n.putInt(
        "mode",
        season
            ? (i >= 28 && i < 50 ? 2 : 1)
            : Set.of(13, 15, 30).contains(i) ? 2 : Set.of(25, 26, 27, 29).contains(i) ? 1 : 0);
  }

  void vanilla(ResourceLocation key) {
    var it = ForgeRegistries.ITEMS.getValue(key);
    var a = it.getDefaultInstance();
    String id = key.getPath();
    int g =
        it instanceof ArmorItem
            ? 6
            : it instanceof SwordItem || it instanceof ProjectileWeaponItem
                ? 5
                : it instanceof TieredItem || a.isDamageableItem()
                    ? 7
                    : it.isEdible()
                        ? 3
                        : id.matches(
                                ".*(redstone|piston|lever|button|rail|repeater|observer|hopper|comparator).*")
                            ? 9
                            : id.matches(".*(ore|ingot|diamond|emerald|coal|quartz|lapis).*")
                                ? 2
                                : id.matches(".*(sapling|seed|wheat|bamboo).*")
                                    ? 4
                                    : id.matches(
                                            ".*(candle|lantern|carpet|banner|flower|painting).*")
                                        ? 8
                                        : it instanceof BlockItem ? 1 : 10;
    int price =
        id.startsWith("netherite")
            ? 10000
            : id.startsWith("diamond")
                ? 2500
                : it instanceof SpawnEggItem
                    ? 3000
                    : g == 1 ? 50 : g == 3 ? 35 : g == 6 || g == 7 ? 550 : 120;
    product(a, a.getHoverName().getString(), g, price);
    var n = products.getCompound(products.size() - 1);
    n.putBoolean("translate", true);
    if (id.contains("command_block")
        || Set.of(
                "barrier",
                "bedrock",
                "structure_block",
                "structure_void",
                "debug_stick",
                "jigsaw",
                "light",
                "end_portal_frame",
                "spawner",
                "knowledge_book")
            .contains(id)) n.putBoolean("operator", true);
  }

  void populate() {
    if (season) {
      String[] ids =
          (winter
                  ? "snow_block ice packed_ice blue_ice spruce_log spruce_planks spruce_sapling"
                      + " lantern glowstone white_wool red_wool green_wool gold_ingot diamond"
                      + " cookie cake pumpkin_pie sweet_berries milk_bucket honey_bottle apple"
                      + " golden_apple golden_carrot diamond_sword diamond_pickaxe iron_axe"
                      + " shears compass chest barrel bell candle red_candle green_candle"
                      + " white_candle sea_lantern book paper map clock bread cooked_chicken"
                      + " baked_potato sugar cocoa_beans carrot snowball powder_snow_bucket"
                      + " white_carpet red_carpet"
                  : "pumpkin carved_pumpkin jack_o_lantern soul_lantern blackstone basalt obsidian"
                      + " crying_obsidian bone_block cobweb black_wool orange_wool gold_ingot"
                      + " diamond rotten_flesh spider_eye pumpkin_pie poisonous_potato"
                      + " fermented_spider_eye honey_bottle apple golden_apple golden_carrot"
                      + " diamond_sword diamond_pickaxe iron_axe shears compass chest barrel bell"
                      + " candle black_candle purple_candle orange_candle shroomlight book paper"
                      + " map clock bread cooked_chicken baked_potato sugar cocoa_beans carrot"
                      + " bone soul_sand black_carpet red_carpet")
              .split(" ");
      for (String id : ids) vanilla(new ResourceLocation(id));
      return;
    }
    String[] rows = {
      "diamond 2 500 Diamant",
      "gold_ingot 2 200 Or",
      "netherite_ingot 2 2500 Netherite",
      "elytra 7 6250 Élytres",
      "diamond_sword 5 3000 Lame Starling",
      "diamond_pickaxe 7 1550 Pioche en diamant",
      "diamond_chestplate 6 4000 Plastron en diamant",
      "end_crystal 10 1200 Cristal de l’End",
      "sea_lantern 8 120 Lanterne aquatique",
      "crossbow 5 350 Arbalète",
      "golden_carrot 3 80 Carotte dorée",
      "piston 9 90 Piston",
      "spyglass 7 120 Longue-vue",
      "stone 1 6 Roche",
      "oak_log 1 14 Bûche de chêne",
      "glass 1 10 Verre",
      "obsidian 1 80 Obsidienne",
      "bricks 1 25 Briques",
      "quartz_block 1 48 Bloc de quartz",
      "deepslate 1 10 Ardoise des abîmes",
      "iron_ingot 2 65 Fer",
      "emerald 2 160 Émeraude",
      "coal 2 16 Charbon",
      "copper_ingot 2 24 Cuivre",
      "lapis_lazuli 2 36 Lapis-lazuli",
      "apple 3 12 Pomme",
      "bread 3 22 Pain",
      "cooked_beef 3 40 Steak",
      "golden_apple 3 480 Pomme dorée",
      "wheat 4 9 Blé",
      "wheat_seeds 4 4 Graines de blé",
      "carrot 4 8 Carotte",
      "potato 4 8 Pomme de terre",
      "sugar_cane 4 12 Canne à sucre",
      "pumpkin 4 30 Citrouille",
      "iron_sword 5 160 Épée en fer",
      "bow 5 120 Arc",
      "arrow 5 6 Flèche",
      "trident 5 3000 Trident",
      "diamond_helmet 6 2500 Casque en diamant",
      "diamond_leggings 6 3500 Jambières en diamant",
      "diamond_boots 6 2000 Bottes en diamant",
      "shield 6 180 Bouclier",
      "diamond_axe 7 1550 Hache en diamant",
      "diamond_shovel 7 550 Pelle en diamant",
      "fishing_rod 7 80 Canne à pêche",
      "lantern 8 48 Lanterne",
      "painting 8 50 Tableau",
      "bookshelf 8 90 Bibliothèque",
      "redstone 9 16 Redstone",
      "sticky_piston 9 150 Piston collant",
      "repeater 9 90 Répéteur",
      "observer 9 120 Observateur",
      "hopper 9 380 Entonnoir",
      "experience_bottle 10 100 Fiole d’expérience",
      "ender_pearl 10 150 Perle de l’Ender",
      "enchanting_table 10 1450 Table d’enchantement",
      "blaze_rod 10 180 Bâton de Blaze",
      "starling:stellar_shard 11 1200 Éclat stellaire",
      "nether_star 11 9000 Étoile du Nether",
      "enchanted_golden_apple 11 7500 Pomme dorée enchantée",
      "totem_of_undying 11 6000 Totem d’immortalité"
    };
    for (String row : rows) {
      var f = row.split(" ", 4);
      var s = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(f[0])));
      if (products.size() == 4) {
        s.setHoverName(Component.literal(f[3]));
        s.enchant(Enchantments.SHARPNESS, 3);
      }
      product(s, f[3], Integer.parseInt(f[1]), Integer.parseInt(f[2]));
    }
  }

  int promo() {
    String code = user.getString("code");
    var c = codes.getCompound(code);
    return c.getBoolean("paused") ? 0 : c.getInt("value");
  }

  void update() {
    int count = products.size();
    int[] flow = new int[count];
    long revenue = 0;
    int sales = 0;
    for (Tag tag : list(shop, "hours")) {
      var h = (CompoundTag) tag;
      if (h.getLong("hour") <= now / HOUR - 24) continue;
      revenue += h.getLong("revenue");
      sales += h.getInt("sales");
      for (int i = 0; i < count; i++) flow[i] += h.getInt("" + i);
    }
    shop.putLong("revenue", revenue);
    shop.putInt("sales", sales);
    for (int i = 0; i < count; i++) {
      var n = products.getCompound(i);
      int stock = n.getInt("stock"), cap = n.getInt("cap");
      if (n.getInt("mode") == 1) {
        long dt = n.getInt("minutes") * 60000L, at = n.getLong("next");
        if (at == 0 || stock >= cap) n.putLong("next", now + dt);
        else if (now >= at) {
          long times = 1 + (now - at) / dt;
          n.putInt("stock", (int) Math.min(cap, stock + times * n.getInt("batch")));
          n.putLong("next", at + times * dt);
        }
      }
      int off = 0;
      for (int j = 0; j < 4; j++) if (daily[j] == i) off = new int[] {40, 25, 10, 20}[j];
      for (int j = 0; j < 3; j++) if (flash[j] == i) off = Math.max(off, 40 - j * 5);
      int change = Math.max(-15, Math.min(15, flow[i] / 8));
      int price = (int) Math.round(n.getInt("base") * (1 + change * .01));
      n.putInt("off", off);
      n.putInt("delta", change);
      n.putInt("before", price);
      n.putInt("sell", Math.max(1, (int) (price * .40)));
      int publicPrice = Math.max(1, (int) Math.round(price * (1 - .01 * off)));
      n.putInt("public", publicPrice);
      if (n.getInt("public") == n.getInt("lastRecorded") && n.getLong("recordDay") == now / DAY)
        continue;
      n.putLong("recordDay", now / DAY);
      n.putInt("lastRecorded", publicPrice);
      var series = list(n, "series");
      long time = now / 1800000;
      if (series.isEmpty() || series.getCompound(series.size() - 1).getLong("time") != time) {
        var point = new CompoundTag();
        point.putLong("time", time);
        series.add(point);
        while (series.size() > 1440 || series.getCompound(0).getLong("time") <= time - 1440)
          series.remove(0);
      }
      series.getCompound(series.size() - 1).putInt("price", publicPrice);
    }
  }

  int buy(CompoundTag n) {
    return Math.max(
        1,
        (int)
            Math.round(
                n.getInt("public") * (user.getBoolean("vip") ? .95 : 1) * (1 - .01 * promo())));
  }

  void trade(int id, int qty, long price) {
    var n = products.getCompound(id);
    if (Pass.valid(p)) {
      var key = ForgeRegistries.ITEMS.getKey(model(n).getItem());
      new Pass(this)
          .event(
              qty > 0 ? "buy" : "sell",
              key.getNamespace().equals("minecraft") && Starling.items.containsKey(key.getPath())
                  ? "vanilla_" + key.getPath()
                  : key.getPath(),
              0,
              Math.abs(qty));
    }
    if (n.getInt("mode") != 2) n.putInt("stock", n.getInt("stock") - qty);
    var hours = list(shop, "hours");
    if (hours.isEmpty() || hours.getCompound(0).getLong("hour") != now / HOUR) {
      var h = new CompoundTag();
      h.putLong("hour", now / HOUR);
      hours.add(0, h);
      if (hours.size() > 24) hours.remove(24);
    }
    var h = hours.getCompound(0);
    h.putInt("" + id, h.getInt("" + id) + qty);
    if (qty > 0) {
      h.putLong("revenue", h.getLong("revenue") + price);
      h.putInt("sales", h.getInt("sales") + qty);
    }
  }

  void money(CompoundTag u, long amount) {
    u.putLong("money", u.getLong("money") + amount);
  }

  void log(CompoundTag u, String message, int kind) {
    var n = new CompoundTag();
    n.putString("name", message);
    n.putLong("date", now);
    var history = list(u, "history");
    history.add(0, n);
    if (history.size() > 60) history.remove(60);
    if (u.getBoolean("mute" + kind)) return;
    var alerts = list(u, "alerts");
    alerts.add(0, n.copy());
    if (alerts.size() > 30) alerts.remove(30);
    u.putInt("unread", Math.min(30, u.getInt("unread") + 1));
    var to = p.getServer().getPlayerList().getPlayer(UUID.fromString(u.getString("uuid")));
    if (to != null) {
      int mode = u.getInt("notice");
      if (mode == 0) {
        var b = new CompoundTag();
        b.putString("banner", message);
        Network.view(to, b);
      }
      if (mode == 1 || mode == 2)
        to.displayClientMessage(Component.literal("§6Starling §f" + message), mode == 2);
      if (mode != 3 && !u.getBoolean("silent"))
        to.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, .4f, 1.3f);
    }
  }

  String pay(ServerPlayer other, long value) {
    if (other == p || value < 1 || user.getLong("money") < value)
      return "Paiement refusé. Vérifie le solde et le destinataire.";
    var u = new Economy(other, "market").user;
    money(user, -value);
    money(u, value);
    log(user, "Paiement envoyé à " + u.getString("name") + " • " + value + " $", 1);
    log(u, user.getString("name") + " t’a envoyé " + value + " $", 1);
    return "Paiement envoyé • " + value + " $";
  }

  // Simulate the whole transaction before committing any inventory change.
  class Bag {
    final List<ItemStack> slots = new ArrayList<>();

    Bag() {
      p.getInventory().items.forEach(s -> slots.add(s.copy()));
    }

    boolean move(ItemStack sample, int qty) {
      if (sample.isEmpty()) return false;
      for (var s : slots)
        if (ItemStack.isSameItemSameTags(s, sample)) {
          int d = Math.max(-s.getCount(), Math.min(qty, s.getMaxStackSize() - s.getCount()));
          s.grow(d);
          qty -= d;
          if (qty == 0) return true;
        }
      for (int i = 0; qty > 0 && i < slots.size(); i++)
        if (slots.get(i).isEmpty()) {
          int d = Math.min(qty, sample.getMaxStackSize());
          slots.set(i, sample.copyWithCount(d));
          qty -= d;
        }
      return qty == 0;
    }

    void commit() {
      for (int i = 0; i < slots.size(); i++) p.getInventory().items.set(i, slots.get(i));
      p.getInventory().setChanged();
      p.inventoryMenu.broadcastChanges();
    }
  }

  CompoundTag target(String name) {
    for (String key : users.getAllKeys()) {
      var u = users.getCompound(key);
      if (u.getString("name").equalsIgnoreCase(name)) return u;
    }
    throw new IllegalArgumentException();
  }

  int serial() {
    int i = root.getInt("serial") + 1;
    root.putInt("serial", i);
    return i;
  }

  String purchase(CompoundTag basket, CompoundTag recipient) {
    if (user.getBoolean("noBuy") || basket.isEmpty()) return "Achat impossible";
    var bag = new Bag();
    long total = 0;
    int count = 0;
    for (String key : basket.getAllKeys()) {
      int i = number(key, 0, products.size() - 1), qty = basket.getInt(key);
      var n = products.getCompound(i);
      if (qty <= 0
          || qty > 64
          || n.getBoolean("operator") && !admin
          || n.getBoolean("paused")
          || n.getInt("group") == 11 && !user.getBoolean("vip"))
        return "Article indisponible ou réservé aux VIP";
      if (n.getInt("mode") != 2 && n.getInt("stock") < qty) return "Stock insuffisant";
      if (recipient == null && !bag.move(model(n), qty)) return "Pas assez de place";
      count += qty;
      total += (long) qty * buy(n);
    }
    if (user.getLong("money") < total) return "Solde insuffisant";
    if (recipient == null) bag.commit();
    else {
      var gifts = list(local(recipient), "gifts");
      if (gifts.size() >= 30 || recipient == user) return "Boîte pleine ou destinataire invalide";
      var n = products.getCompound(Integer.parseInt(basket.getAllKeys().iterator().next()));
      var gift = new CompoundTag();
      gift.putInt("id", serial());
      gift.put("item", n.get("item").copy());
      gift.putString("name", n.getString("name"));
      gift.putInt("qty", count);
      gift.putString("owner", user.getString("name"));
      gifts.add(0, gift);
      log(
          recipient,
          "Cadeau de " + user.getString("name") + " • /" + (season ? theme : "boutique"),
          2);
    }
    for (String key : basket.getAllKeys()) {
      int i = Integer.parseInt(key), q = basket.getInt(key);
      trade(i, q, (long) q * buy(products.getCompound(i)));
    }
    if (promo() > 0) {
      child(user, "used").putBoolean(user.getString("code"), true);
      user.remove("code");
    }
    money(user, -total);
    user.putLong("points", user.getLong("points") + total / 100);
    String msg =
        (recipient == null ? "Achat" : "Cadeau à " + recipient.getString("name"))
            + " ×"
            + count
            + " • −"
            + total
            + " $";
    log(user, msg, 0);
    if (basket == cart) account.remove("cart");
    return msg;
  }

  String action(Network.Request r) {
    if (r.op().equals("buyPass")) {
      var a = new Pass(this);
      int i = r.id();
      if (!a.active || i < 1 || i > SpecialPasses.MAPPER || a.owns(i))
        return "Pass indisponible ou déjà acheté";
      int cost = Pass.num("price." + i);
      if (i == 6) {
        if (user.getBoolean("noBuy") || user.getLong("points") < cost)
          return "Fidélité insuffisante";
        Crates.credit(this, "points", -cost);
        a.state.putBoolean("own6", true);
        return "Pass fidélité activé";
      }
      if (user.getBoolean("noBuy") || user.getLong("money") < cost)
        return "Solde ou permission insuffisante";
      money(user, -cost);
      a.state.putBoolean("own" + i, true);
      log(user, "Pass " + Pass.names[i] + " • −" + cost + " $", 0);
      return "Pass activé pour la saison";
    }

    int i = r.id(), q = r.qty();
    String key = "" + i, t = r.text().strip(), op = r.op();
    var n = products.getCompound(i);
    var bag = new Bag();
    boolean valid = i >= 0 && i < products.size(),
        seller = (!p.isCreative() || admin) && !user.getBoolean("noSell");
    if (q < 1 || q > 64) return "Quantité invalide";
    switch (op) {
      case "refresh", "chart":
        return "";
      case "read":
        user.putInt("unread", 0);
        return "";
      case "sound":
        toggle(user, "silent");
        return "";
      case "notice":
        user.putInt("notice", (user.getInt("notice") + 1) % 4);
        return "";
      case "mute":
        if (i >= 0 && i <= 3) toggle(user, "mute" + i);
        return "";
      case "redeem":
        if (user.getLong("points") < 100) return "100 points nécessaires";
        user.putLong("points", user.getLong("points") - 100);
        money(user, 500);
        log(user, "Fidélité • +500 $", 0);
        return "+500 $";
      case "vip":
        if (user.getBoolean("vip") || user.getLong("money") < 15000 || user.getBoolean("noBuy"))
          return "VIP déjà actif ou achat impossible";
        money(user, -15000);
        user.putBoolean("vip", true);
        log(user, "VIP Starling • −15 000 $", 0);
        return "Bienvenue parmi les VIP !";
      case "code":
        t = t.toUpperCase(Locale.ROOT);
        if (!codes.contains(t)
            || codes.getCompound(t).getBoolean("paused")
            || child(user, "used").getBoolean(t)) return "Code inconnu, suspendu ou déjà utilisé";
        user.putString("code", t);
        return "Réduction activée • −" + promo() + " %";
      case "daily", "brew", "convert":
        {
          if (!season) break;
          int amount = 0;
          if (op.equals("daily")) {
            long day = now / DAY, prev = account.getLong("last");
            if (prev >= day) return "Déjà récupéré aujourd’hui";
            int streak = prev == day - 1 ? account.getInt("streak") + 1 : 1;
            account.putInt("streak", streak);
            account.putLong("last", day);
            amount = winter ? Math.min(60, 25 + 5 * streak) : 35;
          } else if (op.equals("brew")) {
            if (winter
                || p.isCreative()
                || !bag.move(new ItemStack(Items.PUMPKIN), -1)
                || !bag.move(new ItemStack(Items.SUGAR), -1)
                || !bag.move(new ItemStack(Items.SPIDER_EYE), -1))
              return "En survie • citrouille, sucre et œil d’araignée";
            bag.commit();
            amount = 25;
          } else {
            long tokens = account.getLong("tokens");
            if (tokens == 0) return "Aucun jeton";
            account.putLong("tokens", 0);
            money(user, tokens * 10);
            log(user, "Échange • +" + tokens * 10 + " $", 0);
            return "+" + tokens * 10 + " $";
          }
          account.putLong("tokens", account.getLong("tokens") + amount);
          return "+" + amount + " jetons";
        }
      case "checkout":
        return purchase(cart, null);
      case "claim":
        {
          var gifts = list(account, "gifts");
          int j = find(gifts, i);
          if (j < 0) break;
          var gift = gifts.getCompound(j);
          if (!bag.move(model(gift), gift.getInt("qty"))) return "Inventaire plein";
          bag.commit();
          gifts.remove(j);
          log(user, "Cadeau récupéré • " + gift.getString("name"), 2);
          return "Cadeau récupéré";
        }
      case "list":
        {
          var held = p.getMainHandItem();
          if (!seller || held.isEmpty() || market.size() >= 100 || stack(held).sizeInBytes() > 4096)
            return "Vente refusée • tiens un objet simple en survie";
          int price = number(t, 1, 100000000);
          var a = new CompoundTag();
          a.putInt("id", serial());
          a.putInt("price", price);
          a.put("item", stack(held));
          a.putString("owner", user.getString("name"));
          a.putString("uuid", uuid);
          a.putString("name", held.getHoverName().getString());
          market.add(0, a);
          p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
          return "Lot publié";
        }
      case "listing":
        {
          int j = find(market, i);
          if (j < 0) return "Annonce expirée";
          var a = market.getCompound(j);
          boolean mine = uuid.equals(a.getString("uuid"));
          long price = a.getInt("price");
          var s = model(a);
          if (!bag.move(s, s.getCount())) return "Inventaire plein";
          if (!mine) {
            if (user.getBoolean("noBuy") || user.getLong("money") < price)
              return "Achat impossible";
            var u = users.getCompound(a.getString("uuid"));
            money(user, -price);
            money(u, price);
            if (Pass.valid(p)) new Pass(this).event("market", "lot", 0);
            log(user, "Marché • −" + price + " $", 0);
            log(u, "Lot vendu • +" + price + " $", 3);
          }
          bag.commit();
          market.remove(j);
          return mine ? "Lot récupéré" : "Lot acheté";
        }
    }
    if (admin && p.isCreative()) {
      switch (op) {
        case "newcode":
          {
            String[] f = t.toUpperCase(Locale.ROOT).split(" +", 2);
            if (f.length != 2 || !f[0].matches("[A-Z0-9_-]{3,20}") || codes.size() >= 100) break;
            int v = number(f[1], 1, 30);
            child(codes, f[0]).putInt("value", v);
            return "Code enregistré";
          }
        case "pausecode":
          if (codes.contains(t)) toggle(codes.getCompound(t), "paused");
          return "";
        case "group":
          {
            if (i < 1 || i > 11 || t.isEmpty() || t.length() > 20) break;
            child(shop, "groups").putString(key, t);
            return "Catégorie renommée";
          }
        case "account":
          {
            var f = t.split(" +", 2);
            var u = target(f[0]);
            if (i == 0 && f.length > 1) {
              long x = Long.parseLong(f[1]);
              if (x < 0 || x > 1000000000000L) break;
              u.putLong("money", x);
            } else if (i >= 1 && i <= 3) toggle(u, new String[] {"", "vip", "noBuy", "noSell"}[i]);
            else break;
            log(u, "Compte modifié par " + user.getString("name"), 0);
            return "Compte mis à jour";
          }
        case "add":
          {
            var s = p.getMainHandItem().copyWithCount(1);
            if (s.isEmpty()
                || stack(s).sizeInBytes() > 4096
                || products.size() >= 1700
                || i < 1
                || i > 11) break;
            int price = number(t, 1, 10000000);
            product(s, s.getHoverName().getString(), i, price);
            return "Article créé";
          }
      }
      if (valid)
        switch (op) {
          case "rename":
            if (!t.isEmpty() && t.length() <= 40) {
              n.putString("name", t);
              n.remove("translate");
            }
            return "";
          case "paused", "locked":
            toggle(n, op);
            return "";
          case "mode":
            n.putInt("mode", (n.getInt("mode") + 1) % 3);
            n.remove("next");
            return "";
          case "base", "stock", "cap", "batch", "minutes", "groupId":
            n.putInt(
                op.equals("groupId") ? "group" : op,
                number(
                    t,
                    op.equals("stock") ? 0 : 1,
                    op.equals("groupId") ? 11 : op.equals("minutes") ? 43200 : 10000000));
            n.remove("next");
            return "Article mis à jour";
        }
    }
    if (valid)
      switch (op) {
        case "fav":
          toggle(child(account, "fav"), key);
          return "";
        case "cart":
          cart.putInt(key, Math.min(64, cart.getInt(key) + q));
          return "Ajouté au panier";
        case "remove":
          cart.remove(key);
          return "";
        case "buy":
          var b = new CompoundTag();
          b.putInt(key, q);
          return purchase(b, null);
        case "sell":
          long value = (long) q * n.getInt("sell");
          if (!seller)
            return user.getBoolean("noSell")
                ? "Vente interdite sur ce compte"
                : "Passe en survie pour vendre sans permission opérateur";
          if (n.getBoolean("locked")) return "Revente désactivée par l’administrateur";
          if (n.getBoolean("operator") && !admin) return "Réservé aux opérateurs";
          if (n.getBoolean("paused")) return "Article suspendu";
          if (n.getInt("group") == 11 && !user.getBoolean("vip")) return "Article réservé aux VIP";
          if (value == 0 || n.getInt("stock") > 100000000) return "Stock maximal ou prix invalide";
          if (!bag.move(model(n), -q)) return "Objets identiques insuffisants";
          bag.commit();
          money(user, value);
          trade(i, -q, -value);
          log(user, "Vente ×" + q + " • +" + value + " $", 3);
          return "+" + value + " $";
      }
    return "Action ou valeur incorrecte";
  }

  void handle(Network.Request r) {
    update();
    String msg;
    try {
      msg =
          r.op().startsWith("ps")
              ? new Pass(this).action(r)
              : r.op().equals("sellAll") ? sellAll(false) : action(r);
    } catch (IllegalArgumentException ex) {
      msg = "Valeur ou pseudo incorrect";
    }
    send(msg, false, r.op().equals("chart") ? r.id() : -1);
  }

  void send(String msg, boolean open) {
    send(msg, open, -1);
  }

  void send(String msg, boolean open, int chart) {
    update();
    var v = new CompoundTag();
    v.putString("theme", theme);
    v.putString("msg", msg);
    v.putBoolean("open", open);
    v.putLong("session", Network.sessions.get(p).token());
    v.putBoolean("admin", admin && p.isCreative());
    v.putBoolean("canSeeAdmin", p.isCreative());
    v.putBoolean("creative", p.isCreative() && !admin);
    v.putIntArray("flash", flash);
    v.putIntArray("daily", daily);
    v.putLong("remaining", 8 * HOUR - age % (8 * HOUR));
    v.putLong("revenue", shop.getLong("revenue"));
    v.putInt("sales", shop.getInt("sales"));
    v.put("groups", child(shop, "groups"));
    v.putInt("promo", promo());
    if (admin && p.isCreative()) v.put("codes", codes);
    if (chart >= 0 && chart < products.size()) {
      v.put("series", list(products.getCompound(chart), "series"));
      v.putInt("chart", chart);
    }
    CraftMastery.catalog(p);
    var learned = user.getCompound("mastery").getCompound("known");
    java.util.function.Predicate<String> restricted =
        k ->
            !p.isCreative()
                && !p.isSpectator()
                && CraftMastery.nodes.containsKey(k)
                && !learned.getBoolean(k);
    var rows = list(v, "rows");
    for (int i = 0; i < products.size(); i++) {
      var n = products.getCompound(i);
      var row = new CompoundTag();
      for (String k : n.getAllKeys()) if (!k.equals("series")) row.put(k, n.get(k));
      String key = n.getCompound("item").getString("id");
      if (!key.startsWith("minecraft:") || model(n).hasCustomHoverName() || model(n).isEnchanted())
        row.putBoolean("custom", true);
      if (restricted.test(key)) row.putBoolean("craftLocked", true);
      row.putInt("buy", buy(n));
      rows.add(row);
    }
    var me = new CompoundTag();
    for (String k :
        List.of(
            "uuid", "name", "money", "silent", "notice", "credits", "points", "vip", "noBuy",
            "noSell", "history", "unread", "alerts", "mute0", "mute1", "mute2", "mute3", "code"))
      if (user.contains(k)) me.put(k, user.get(k));
    for (String k : List.of("tokens", "last", "streak", "fav", "cart", "gifts"))
      if (account.contains(k)) me.put(k, account.get(k));
    v.put("me", me);
    var offers = market.copy();
    for (var tag : offers) {
      var offer = (CompoundTag) tag;
      if (restricted.test(offer.getCompound("item").getString("id")))
        offer.putBoolean("craftLocked", true);
    }
    v.put("market", offers);
    var top = new ArrayList<CompoundTag>();
    long total = 0;
    for (String id : users.getAllKeys()) {
      var u = users.getCompound(id);
      total += u.getLong("money");
      top.add(u);
    }
    top.sort(Comparator.comparingLong((CompoundTag u) -> u.getLong("money")).reversed());
    v.putLong("total", total);
    v.putInt("players", top.size());
    for (var u : top.subList(0, Math.min(admin ? 500 : 50, top.size()))) {
      var info = new CompoundTag();
      for (String k : List.of("name", "money", "vip", "noBuy", "noSell"))
        if (u.contains(k)) info.put(k, u.get(k));
      list(v, "top").add(info);
    }
    v.putString("page", initialPage);
    v.put("pass", new Pass(this).view());
    Network.view(p, v);
  }

  String initialPage = "home";

  String sellAll(boolean hand) {
    if (p.isSpectator() || !p.isAlive() || user.getBoolean("noSell") || p.isCreative() && !admin)
      return "Vente refusée";
    long total = 0;
    int count = 0;
    var inv = p.getInventory();
    for (int slot = 0; slot < inv.items.size(); slot++) {
      if (hand && slot != inv.selected) continue;
      var s = inv.items.get(slot);
      if (s.isEmpty()
          || !hand
              && (s.hasCustomHoverName() || s.isEnchanted() || s.isDamageableItem() || s.hasTag()))
        continue;
      for (int id = 0; id < products.size(); id++) {
        var n = products.getCompound(id);
        if (!n.getCompound("item")
                .getString("id")
                .equals(ForgeRegistries.ITEMS.getKey(s.getItem()).toString())
            || n.getBoolean("paused")
            || n.getBoolean("locked")
            || n.getBoolean("operator") && !admin
            || n.getInt("group") == 11 && !user.getBoolean("vip")
            || n.getInt("stock") > 100000000
            || !ItemStack.isSameItemSameTags(s, model(n))) continue;
        int q = s.getCount();
        long sum = (long) q * n.getInt("sell");
        if (sum <= 0) continue;
        trade(id, -q, -sum);
        total += sum;
        count += q;
        inv.items.set(slot, ItemStack.EMPTY);
        break;
      }
    }
    if (count == 0) return "Aucun article éligible";
    money(user, total);
    inv.setChanged();
    p.inventoryMenu.broadcastChanges();
    String msg = "Vente ×" + count + " • +" + total + " $";
    log(user, msg, 3);
    return msg;
  }
}
