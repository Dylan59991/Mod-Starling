package fr.starling;

import static fr.starling.CraftMastery.*;
import static fr.starling.ShopScreen.fmt;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.common.crafting.IShapedRecipe;

class CraftScreen extends PetScreen {
  static final int[] hue = {0xff89fa77, 0xffffca59, 0xffff7083};
  static final String[] links = {
    "Progression", "Favoris", "Recherche", "Récompenses", "Statistiques"
  };
  static final String[] statuses = {"Débloqué", "Disponible", "Verrouillé"};
  static final Item[] iconItems = {
    Items.CRAFTING_TABLE, Items.ANVIL, CraftMastery.item("starling:shadow_sword")
  };
  static final Item[] catItems = {
    Items.BOOK,
    Items.IRON_PICKAXE,
    Items.IRON_SWORD,
    Items.IRON_CHESTPLATE,
    Items.STONE_BRICKS,
    Items.PISTON,
    Items.REDSTONE,
    Items.POTION,
    Items.ENCHANTED_BOOK,
    Items.END_CRYSTAL,
    Items.BUNDLE
  };
  final Map<String, Node> all = new LinkedHashMap<>();
  final Map<String, List<Node>> children = new HashMap<>();
  final Map<String, String> labels = new HashMap<>(), terms = new HashMap<>();
  final Map<String, ItemStack> icons = new HashMap<>();
  final boolean[] filters = {true, true, true, true, true, true};
  final int[] total = new int[3], done = new int[3];
  int completed,
      xp,
      tier,
      category,
      section,
      source,
      variant,
      milestone,
      limit,
      offset,
      previousPage;
  CompoundTag inv, known, fav;
  Node focus;
  String tip = "";
  Set<String> ready = Set.of();

  CraftScreen(CompoundTag v) {
    super(v);
    var list = v.getList("nodes", 10);
    for (int i = 0; i < list.size(); i++) {
      Node a = Node.read(list.getCompound(i));
      all.put(a.id, a);
      total[a.tier]++;
      children.computeIfAbsent(a.parent, k -> new ArrayList<>()).add(a);
      String name = stack(a.id).getHoverName().getString();
      if (a.special()) {
        String k = a.recipes.get(0).getPath();
        name =
            switch (k) {
              case "armor_dye" -> "Teinture d’armure";
              case "repair_item" -> "Réparation d’objet";
              case "banner_duplicate" -> "Copie de bannière";
              case "shulker_box_coloring" -> "Teinture de boîte de Shulker";
              default ->
                  k.endsWith("_smithing_trim")
                      ? "Ornement • " + k.split("_")[0]
                      : k.replace('_', ' ');
            };
      }
      labels.put(a.id, name);
      terms.put(a.id, fold(name + " " + a.id + " " + a.recipes.toString()));
    }
    for (var group : children.values())
      group.sort(Comparator.comparingInt(this::order).thenComparing(a -> labels.get(a.id)));
    read(v);
  }

  public Component getTitle() {
    return Component.literal("Starling Craft Mastery");
  }

  int order(Node a) {
    int r = Arrays.asList(roots).indexOf(a.id.substring(a.id.indexOf(':') + 1));
    return r < 0 ? 100 + a.price : r;
  }

  static void show(CompoundTag v) {
    var mc = Minecraft.getInstance();
    if (v.getBoolean("open")) mc.setScreen(new CraftScreen(v));
    else if (mc.screen instanceof CraftScreen s && s.token == v.getLong("session")) s.read(v);
  }

  void read(CompoundTag v) {
    accept(v);
    xp = v.getInt("xp");
    inv = v.getCompound("inv");
    known = d.getCompound("known");
    fav = d.getCompound("fav");
    ready = learned(all, known);
    completed = 0;
    Arrays.fill(done, 0);
    for (var a : all.values())
      if (owned(a)) {
        done[a.tier]++;
        completed++;
      }
  }

  boolean owned(Node a) {
    return known.getBoolean(a.id);
  }

  int state(Node a) {
    if (owned(a)) return 0;
    if (!a.prerequisites(all, ready) || a.price > money || a.level > xp) return 2;
    for (var e : a.costs.entrySet())
      if (a.amount(inv, e.getKey(), all, ready) < e.getValue()) return 2;
    return 1;
  }

  String progressText(int n, int max) {
    return String.format(Locale.FRANCE, "%.2f", max == 0 ? 0 : 100d * n / max);
  }

  int percent(int n, int max) {
    return max == 0 ? 0 : 100 * n / max;
  }

  ItemStack stack(String id) {
    return icons.computeIfAbsent(id, k -> new ItemStack(CraftMastery.item(k)));
  }

  void draw(ItemStack s, int x, int y, int size) {
    if (s == null || s.isEmpty()) return;
    var pose = g.pose();
    pose.pushPose();
    pose.translate(x, y, 0);
    pose.scale(size / 16f, size / 16f, 1);
    g.renderItem(s, -8, -8);
    pose.popPose();
    if (inside(x - size / 2, y - size / 2, size, size)) tip = s.getHoverName().getString();
  }

  @Override
  void pic(String name, int x, int y, int w, int h) {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    super.pic(name, x, y, w, h);
    RenderSystem.disableBlend();
  }

  void art(String name, int x, int y, int w, int h) {
    pic("gui/craft/" + name, x, y, w, h);
  }

  void frame(String type, int tint, int x, int y, int w, int h) {
    art(type + tint, x - 10, y - 10, w + 20, h + 20);
  }

  void btn(String s, int x, int y, int w, int h, int style, Runnable fn) {
    boolean over = inside(x, y, w, h) && fn != null;
    frame(w > 175 ? "btn" : "side", over ? 1 : style, x, y, w, h);
    mid(s, x + w / 2, y + h / 2, w - 15, 15, fn == null ? DIM : TEXT);
    if (fn != null) hit(x, y, w, h, fn);
  }

  void bar(int x, int y, int w, int h, int n, int count, int color) {
    box(x, y, w, h, 0xff635972, 0xff0a0811, 0xff211d2b);
    int f = (int) ((w - 4) * Math.min(1, n / (float) Math.max(1, count)));
    if (f > 0) {
      g.fillGradient(x + 2, y + 2, x + 2 + f, y + h - 2, color, color & 0xfffefefe);
      g.fill(x + 2, y + 2, x + 2 + f, y + 4, 0x68ffffff);
    }
  }

  public void render(GuiGraphics gg, int x, int y, float dt) {
    g = gg;
    hits.clear();
    now = System.currentTimeMillis();
    tip = "";
    scale = Math.min(width / 960f, height / 540f);
    ox = (width - 960 * scale) / 2;
    oy = (height - 540 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xff090712);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    if (section == 0) home();
    else {
      art("border", 0, 0, 960, 540);
      btn("<", 22, 18, 44, 28, 4, this::back);
      if (section == 6 && focus != null) {
        draw(new ItemStack(iconItems[tier]), 101, 31, 38);
        left("CRAFT " + tiers[tier].toUpperCase(Locale.ROOT), 131, 32, 346, 23, hue[tier]);
      } else {
        art("icon" + Math.min(4, section - 1), 81, 15, 32, 32);
        left(
            section == 3 ? "LISTE DES CRAFTS" : links[section - 1].toUpperCase(Locale.ROOT),
            126,
            32,
            257,
            22,
            TEXT);
      }
      if (section == 6) tree();
      else if (section == 2 || section == 3) listing();
      else progress();
    }
    int y0 = section == 0 ? 12 : 18;
    int x0 = section == 0 ? 637 : 753;
    box(x0, y0, 133, 30, 0xff786076, 0xff2e2137, 0xff0a0912);
    pic("gui/coin", x0 + 7, y0 + 3, 24, 24);
    mid(fmt(money) + " $", x0 + 81, y0 + 16, 94, 15, GOLD);
    if (section == 0) {
      box(779, 12, 98, 30, 0xff786076, 0xff2e2137, 0xff0a0912);
      pic("gui/star", 785, 14, 26, 26);
      mid("" + d.getInt("stars"), 839, 28, 48, 16, LILAC);
      hit(779, 12, 98, 30, () -> section = 4);
    }
    var tracked = all.get(d.getString("track"));
    if (section == 6 && focus != null) {
      Node target = focus;
      int choice = variant;
      boolean following =
          tracked == target
              && target.recipes.get(choice).toString().equals(d.getString("trackRecipe"));
      btn(
          following ? "Arrêter le suivi" : "Suivre ce craft",
          545,
          17,
          194,
          32,
          following ? 1 : 3,
          () -> send("track", choice, 0, target.id));
      if (inside(545, 17, 194, 32))
        tip =
            following
                ? "Masquer les matériaux en jeu"
                : "Afficher les matériaux en jeu • une recette à la fois";
    } else if (section == 0 && tracked != null) {
      btn(
          "Suivi • " + labels.get(tracked.id),
          22,
          14,
          230,
          30,
          1,
          () -> {
            select(tracked);
            for (int i = 0; i < tracked.recipes.size(); i++)
              if (tracked.recipes.get(i).toString().equals(d.getString("trackRecipe"))) variant = i;
          });
    }
    btn("×", 902, y0, 35, 29, 4, this::onClose);
    if (now < noticeUntil && !msg.isBlank()) {
      g.pose().pushPose();
      g.pose().translate(0, 0, 410);
      box(259, 493, 444, 36, 0xffd7a05f, 0xff332142, 0xff100c1e);
      mid(msg, 481, 511, 421, 15, GOLD);
      g.pose().popPose();
    }
    if (!tip.isEmpty()) {
      int w = Math.min(381, (int) (font.width(tip) * 1.5) + 22),
          xx = Math.max(9, Math.min(mx + 12, 950 - w)),
          yy = my > 488 ? my - 34 : my + 14;
      g.pose().pushPose();
      g.pose().translate(0, 0, 410);
      box(xx, yy, w, 26, EDGE, 0xff271634, 0xff120d21);
      mid(tip, xx + w / 2, yy + 13, w - 10, 13, TEXT);
      g.pose().popPose();
    }
    g.pose().popPose();
    if (!waiting && now - updated > 5000) send("refresh", 0, 0, "");
  }

  void home() {
    pic("gui/pass", 0, 0, 1580, 540);
    g.fillGradient(0, 0, 960, 540, 0x16190f29, 0xbc10091d);
    art("crest", 165, 0, 630, 140);
    mid("Débloquez et maîtrisez les crafts vanilla et moddés.", 480, 113, 551, 16, TEXT);
    String[] text1 = {"Survie et ressources", "Équipements, outils", "Objets rares, légendaires"};
    String[] text2 = {"de base", "et machines", "et moddés"};
    for (int i = 0; i < 3; i++) {
      int x = 22 + 310 * i, center = x + 148, k = i;
      boolean over = inside(x, 144, 296, 316);
      frame("card", i, x, 144, 296, 316);
      draw(new ItemStack(iconItems[i]), center, 207, over ? 114 : 100);
      tip = "";
      mid("CRAFT " + tiers[i].toUpperCase(Locale.ROOT), center, 273, 268, 24, hue[i]);
      mid(text1[i], center, 304, 258, 16, TEXT);
      mid(text2[i], center, 326, 258, 16, TEXT);
      mid(progressText(done[i], total[i]) + " % débloqué", center, 355, 245, 15, TEXT);
      bar(x + 33, 371, 230, 14, done[i], total[i], hue[i]);
      frame("btn", i, x + 34, 399, 228, 45);
      mid("ÉTUDIER", center, 422, 210, over ? 22 : 19, TEXT);
      hit(x, 144, 296, 316, () -> enter(k));
    }
    for (int i = 0; i < 5; i++) {
      int x = 25 + 184 * i, k = i + 1;
      frame("side", inside(x, 479, 173, 47) ? 1 : 4, x, 479, 173, 47);
      art("icon" + i, x + 12, 489, 27, 27);
      mid(links[i], x + 102, 504, 121, 15, TEXT);
      hit(
          x,
          479,
          173,
          47,
          () -> {
            section = k;
            page = 0;
            query = "";
            typing = k == 3;
            Arrays.fill(filters, true);
          });
    }
  }

  void enter(int t) {
    source = 0;
    category = 0;
    tier = t;
    Node a = all.get(mc(new String[] {"crafting_table", "iron_pickaxe", "enchanting_table"}[t]));
    if (t == 0 && !known.getBoolean(mc("crafting_table"))) {
      Node plank =
          all.values().stream()
              .filter(n -> n.id.endsWith("_planks") && n.tier == 0 && state(n) == 1)
              .findFirst()
              .orElse(null);
      if (plank != null && a != null && state(a) != 1) a = plank;
    }
    if (a == null) a = branch().stream().findFirst().orElse(null);
    if (a != null) select(a);
    else {
      msg = "Aucun craft dans ce groupe";
      noticeUntil = now + 2000;
    }
  }

  void select(Node a) {
    if (a == null) return;
    if (section == 2 || section == 3) {
      source = section;
      previousPage = page;
    }
    if (a.tier != tier || !matches(a)) category = 0;
    section = 6;
    tier = a.tier;
    focus = a;
    offset = variant = 0;
    typing = false;
  }

  void back() {
    if (section == 6 && source != 0) {
      section = source;
      source = 0;
      page = previousPage;
    } else if (section > 0) {
      section = 0;
      page = 0;
      typing = false;
    } else onClose();
  }

  public boolean keyPressed(int key, int scan, int mods) {
    if (!typing && key == 256) {
      back();
      return true;
    }
    if (!typing && key == 262) return mouseScrolled(0, 0, -1);
    if (!typing && key == 263) return mouseScrolled(0, 0, 1);
    return super.keyPressed(key, scan, mods);
  }

  boolean matches(Node a) {
    return category == 0
        || a.cat == category
        || category == 9 && !a.recipes.get(0).getNamespace().equals("minecraft");
  }

  List<Node> branch() {
    return all.values().stream()
        .filter(a -> a.tier == tier && matches(a))
        .sorted(Comparator.comparingInt(this::order).thenComparing(a -> labels.get(a.id)))
        .toList();
  }

  void step(int n) {
    var ls = branch();
    if (!ls.isEmpty()) select(ls.get(Math.floorMod(ls.indexOf(focus) + n, ls.size())));
  }

  public boolean mouseScrolled(double x, double y, double delta) {
    int by = delta > 0 ? -1 : 1;
    if (section == 6) step(by);
    else if (section == 2 || section == 3) page = Math.max(0, Math.min(limit, page + by));
    return true;
  }

  void wire(int x, int y, int to, int z, int col) {
    int mid = (y + z) / 2, l = Math.min(x, to), r = Math.max(x, to);
    for (int i = 4; i >= 1; i -= 3) {
      int c = i == 1 ? col : 0x24000000 | col & 0xffffff;
      g.fill(x - i, y, x + i, mid + i, c);
      g.fill(l - i, mid - i, r + i, mid + i, c);
      g.fill(to - i, mid, to + i, z, c);
    }
  }

  void tile(Node a, int x, int y, boolean active) {
    int st = state(a);
    frame("node", active ? 1 : st == 2 ? 3 : st, x - 36, y - 36, 72, 72);
    draw(stack(a.id), x, y - 2, 49);
    if (st == 2) art("icon5", x + 17, y + 15, 23, 23);
    if (st == 0) {
      box(x + 14, y + 14, 23, 21, 0xff71db79, 0xff134518, 0xff06280d);
      mid("✔", x + 25, y + 25, 20, 16, hue[0]);
    }
    if (inside(x - 36, y - 36, 72, 72)) tip = labels.get(a.id) + " • " + statuses[st];
    hit(x - 36, y - 36, 72, 72, () -> select(a));
  }

  void tree() {
    for (int i = 0; i < categories.length; i++) {
      int y = 75 + 39 * i, k = i;
      boolean any =
          all.values().stream()
              .anyMatch(
                  a ->
                      a.tier == tier
                          && (k == 0
                              || a.cat == k
                              || k == 9 && !a.recipes.get(0).getNamespace().equals("minecraft")));
      frame("side", category == i ? 1 : inside(19, y, 153, 32) && any ? 3 : 4, 19, y, 153, 32);
      draw(new ItemStack(catItems[i]), 36, y + 16, 23);
      left(categories[i], 55, y + 17, 111, 14, any ? TEXT : 0xff898198);
      if (any)
        hit(
            19,
            y,
            153,
            32,
            () -> {
              category = k;
              select(branch().get(0));
            });
    }
    btn(
        "Rechercher",
        19,
        497,
        153,
        26,
        3,
        () -> {
          section = 3;
          typing = true;
          page = 0;
          query = "";
          Arrays.fill(filters, true);
        });
    g.fill(183, 64, 184, 526, EDGE);
    var ls = branch();
    int idx = ls.indexOf(focus);
    int cx = 425;
    var parent = all.get(focus.parent);
    var group =
        children.getOrDefault(focus.parent, List.of()).stream()
            .filter(a -> a.tier == tier && matches(a))
            .toList();
    int pos = group.indexOf(focus),
        start = Math.max(0, Math.min(pos - 1, group.size() - 4)),
        size = Math.min(4, group.size());
    int base = cx - 49 * (size - 1), fx = base + 98 * (pos - start);
    int y = parent == null ? 122 : 216;
    if (parent != null) {
      for (int i = 0; i < size; i++)
        wire(cx, 114, base + i * 98, y, owned(parent) ? hue[0] : LILAC);
      tile(parent, cx, 114, false);
    }
    var next = children.getOrDefault(focus.id, List.of());
    int n = Math.min(4, next.size() - offset);
    for (int i = 0; i < n; i++) {
      int x = cx - 49 * (n - 1) + 98 * i;
      var sub = next.get(offset + i);
      wire(fx, y, x, y + 107, owned(focus) ? hue[0] : LILAC);
      var last = children.getOrDefault(sub.id, List.of());
      if (!last.isEmpty()) {
        var end = last.get(0);
        wire(x, y + 107, x, y + 212, owned(sub) ? hue[0] : LILAC);
        tile(end, x, y + 212, false);
      }
      tile(sub, x, y + 107, false);
    }
    for (int i = 0; i < size; i++)
      tile(group.get(start + i), base + i * 98, y, group.get(start + i) == focus);
    if (n == 0) {
      mid("Fin de cette branche", cx, y + 98, 370, 18, LILAC);
      mid("Choisis un autre objet ou remonte au prérequis.", cx, y + 126, 422, 14, DIM);
    }
    if (next.size() > 4) {
      btn(
          "<",
          189,
          y + 93,
          27,
          28,
          4,
          () -> offset = offset > 0 ? offset - 4 : 4 * ((next.size() - 1) / 4));
      btn(">", 636, y + 93, 27, 28, 4, () -> offset = offset + 4 < next.size() ? offset + 4 : 0);
      mid("Branches " + (offset / 4 + 1) + " / " + ((next.size() + 3) / 4), cx, 477, 210, 12, DIM);
    }
    if (parent == null && n > 0)
      mid("Clique sur un craft pour voir sa fiche", cx, 415, 315, 14, DIM);
    btn("<", 265, 489, 46, 30, 4, () -> step(-1));
    btn(">", 539, 489, 46, 30, 4, () -> step(1));
    mid("Craft " + (idx + 1) + " / " + ls.size(), cx, 505, 215, 16, TEXT);
    detail();
  }

  void detail() {
    Node a = focus;
    int st = state(a);
    frame("panel", 4, 670, 73, 266, 448);
    draw(stack(a.id), 706, 113, 48);
    left(labels.get(a.id), 740, 104, 149, 17, TEXT);
    left("Craft " + tiers[a.tier], 740, 126, 150, 13, hue[a.tier]);
    btn(
        fav.getBoolean(a.id) ? "★" : "☆",
        894,
        93,
        30,
        30,
        fav.getBoolean(a.id) ? 1 : 4,
        () -> send("fav", 0, 0, a.id));
    g.fill(682, 149, 923, 150, EDGE);
    left("Statut • " + statuses[st], 687, 167, 228, 15, hue[st]);
    left(st == 0 ? "Étude terminée" : "Conditions de déblocage", 687, 189, 232, 15, TEXT);
    String required = a.missing(all, ready, inv);
    // Follow previously paid nodes to the first unpaid step.
    Set<String> visited = new HashSet<>();
    while (!required.isEmpty() && known.getBoolean(required) && visited.add(required))
      required = all.get(required).missing(all, ready, inv);
    String target = required.isEmpty() ? a.parent : required;
    if (!target.isEmpty()) {
      cond(
          required.isEmpty(),
          (required.isEmpty() ? "" : "Apprendre • ") + labels.get(target) + "  >",
          207);
      hit(682, 196, 241, 21, () -> select(all.get(target)));
    } else cond(true, "Prérequis validés", 207);
    cond(st == 0 || xp >= a.level, "Niveau " + a.level + "   (actuel " + xp + ")", 226);
    cond(st == 0 || money >= a.price, a.price == 0 ? "Gratuit" : fmt(a.price) + " $", 245);
    int yy = 264;
    for (var cost : a.costs.entrySet()) {
      String id = cost.getKey();
      int n = a.amount(inv, id, all, ready);
      var opts = a.options(id);
      String display = opts.stream().filter(k -> inv.getInt(k) > 0).findFirst().orElse(id);
      if (all.containsKey(display)
          && !display.equals(a.id)
          && !ready.contains(display)
          && n < cost.getValue()) {
        hit(682, yy - 9, 240, 18, () -> select(all.get(display)));
      }
      String label = stack(display).getHoverName().getString();
      if (opts.size() > 1) {
        if (opts.stream().allMatch(k -> k.endsWith("_planks"))) label = "Planches au choix";
        else label += " ou équiv.";
        if (inside(687, yy - 9, 229, 18))
          tip =
              opts.stream()
                      .limit(4)
                      .map(k -> stack(k).getHoverName().getString())
                      .collect(java.util.stream.Collectors.joining(" / "))
                  + (opts.size() > 4 ? " …" : "");
      }
      if (n < cost.getValue()
          && all.containsKey(display)
          && !display.equals(a.id)
          && !ready.contains(display)) label += " ›";
      cond(
          st == 0 || n >= cost.getValue(),
          label + (st == 0 ? "  × " + cost.getValue() : "  (" + n + "/" + cost.getValue() + ")"),
          yy);
      yy += 19;
    }
    g.fill(682, 317, 923, 318, EDGE);
    left("Aperçu du craft", 687, 336, 136, 14, TEXT);
    int count = a.recipes.size();
    if (count > 1) {
      btn("<", 825, 325, 27, 22, 4, () -> variant = Math.floorMod(variant - 1, count));
      mid((variant + 1) + "/" + count, 876, 337, 43, 12, DIM);
      btn(">", 899, 325, 27, 22, 4, () -> variant = (variant + 1) % count);
    }
    var rec = minecraft.level.getRecipeManager().byKey(a.recipes.get(variant)).orElse(null);
    if (a.id.matches(
        "minecraft:netherite_(pickaxe|sword|hoe|axe|shovel|helmet|chestplate|leggings|boots)")) {
      String base = a.id.replace("netherite_", "diamond_");
      mid("Table de forge", 757, 368, 150, 13, GOLD);
      draw(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), 714, 405, 31);
      draw(stack(base), 753, 405, 31);
      draw(new ItemStack(Items.NETHERITE_INGOT), 792, 405, 31);
    } else if (rec != null && !a.special() && !rec.getIngredients().isEmpty()) {
      var items = rec.getIngredients();
      int w = rec instanceof IShapedRecipe<?> s ? Math.max(1, s.getRecipeWidth()) : 3;
      int side = Math.max(3, Math.max(w, (items.size() + w - 1) / w)),
          cell = Math.max(1, 111 / side);
      for (int i = 0; i < side * side && i < 4096; i++) {
        int x = i % side, z = i / side, j = z * w + x;
        box(701 + x * cell, 351 + z * cell, cell, cell, 0xff998fa9, 0xff342d40, 0xff141320);
        if (x >= w || j >= items.size()) continue;
        var opts = items.get(j).getItems();
        if (opts.length != 0)
          draw(
              opts[(int) (now / 1300 % opts.length)],
              701 + x * cell + cell / 2,
              351 + z * cell + cell / 2,
              Math.max(1, cell - 7));
      }
      String type =
          net.minecraftforge.registries.ForgeRegistries.RECIPE_TYPES
              .getKey(rec.getType())
              .getPath();
      if (!type.equals("crafting"))
        mid(
            switch (type) {
              case "smelting" -> "Four";
              case "milling" -> "Moulin";
              case "smoking" -> "Fumoir";
              case "stonecutting" -> "Taille";
              case "blasting" -> "Haut fourneau";
              case "smithing" -> "Forge";
              default -> type;
            },
            881,
            364,
            91,
            12,
            LILAC);
    } else {
      mid("Recette spéciale", 753, 394, 137, 14, DIM);
      mid(a.recipes.get(variant).getPath(), 753, 415, 128, 12, GOLD);
    }
    mid("→", 834, 406, 32, 24, TEXT);
    draw(stack(a.id), 882, 407, 48);
    if (rec != null && !a.special()) {
      int amount = rec.getResultItem(minecraft.level.registryAccess()).getCount();
      if (amount > 1) mid("× " + amount, 881, 447, 76, 15, GOLD);
    }
    btn(
        st == 0 ? "Débloqué" : st == 1 ? "Débloquer" : "Verrouillé",
        690,
        475,
        226,
        35,
        st == 1 ? 1 : 4,
        st == 1 ? () -> send("learn", 0, 0, a.id) : null);
  }

  void cond(boolean ok, String name, int y) {
    left(ok ? "✔" : "×", 688, y, 18, 14, ok ? hue[0] : hue[2]);
    left(name, 709, y, 211, 13, ok ? TEXT : 0xffffb1b8);
  }

  void listing() {
    box(397, 16, 317, 32, EDGE, 0xff0c0914, 0xff1a1424);
    art("icon2", 406, 21, 21, 21);
    left(
        query + (typing ? "_" : query.isEmpty() ? "Rechercher un craft…" : ""),
        436,
        33,
        253,
        14,
        typing ? TEXT : DIM);
    hit(397, 16, 317, 32, () -> typing = true);
    mid("×", 698, 32, 18, 16, TEXT);
    hit(
        684,
        16,
        30,
        32,
        () -> {
          query = "";
          page = 0;
          typing = true;
        });
    frame("panel", 4, 24, 79, 194, 438);
    left("Filtrer", 42, 105, 143, 18, TEXT);
    left("Difficulté", 42, 286, 148, 18, TEXT);
    for (int i = 0; i < 6; i++) {
      int y = 146 + i % 3 * 41 + (i / 3) * 178, k = i;
      box(42, y - 10, 20, 20, hue[i % 3], 0xff1a1223, 0xff0f0b18);
      if (filters[i]) mid("✔", 52, y, 17, 14, hue[i % 3]);
      left(i < 3 ? statuses[i] : tiers[i - 3], 75, y, 129, 15, filters[i] ? TEXT : DIM);
      hit(
          33,
          y - 16,
          172,
          32,
          () -> {
            filters[k] = !filters[k];
            page = 0;
          });
    }
    btn(
        "Réinitialiser",
        43,
        461,
        154,
        35,
        3,
        () -> {
          query = "";
          page = 0;
          Arrays.fill(filters, true);
        });
    String q = fold(query);
    var results =
        all.values().stream()
            .filter(
                a ->
                    (section == 3 || fav.getBoolean(a.id))
                        && terms.get(a.id).contains(q)
                        && filters[3 + a.tier]
                        && filters[state(a)])
            .sorted(Comparator.comparing(a -> labels.get(a.id)))
            .toList();
    limit = Math.max(0, (results.size() - 1) / 6);
    page = Math.min(limit, page);
    if (results.isEmpty())
      mid(
          section == 2
              ? "Aucun favori visible • utilise l’étoile sur une fiche."
              : "Aucun craft ne correspond aux filtres.",
          582,
          255,
          620,
          19,
          DIM);
    for (int i = 0; i < 6 && i + page * 6 < results.size(); i++) {
      Node a = results.get(i + page * 6);
      int y = 78 + i * 67, st = state(a);
      frame("row", inside(243, y, 684, 58) ? 3 : 4, 243, y, 684, 58);
      draw(stack(a.id), 278, y + 29, 42);
      left(labels.get(a.id), 312, y + 18, 251, 16, TEXT);
      left(categories[a.cat] + "  •  Craft " + tiers[a.tier], 312, y + 40, 251, 13, hue[a.tier]);
      mid(a.price == 0 ? "Gratuit" : fmt(a.price) + " $", 612, y + 29, 98, 15, GOLD);
      int x = 678;
      for (var cost : a.costs.entrySet()) {
        draw(stack(cost.getKey()), x, y + 29, 26);
        left("×" + cost.getValue(), x + 15, y + 30, 30, 12, TEXT);
        x += 62;
      }
      if (st == 2) art("icon5", 869, y + 14, 28, 28);
      else mid(st == 0 ? "✔" : "+", 884, y + 29, 34, 22, hue[st]);
      hit(243, y, 684, 58, () -> select(a));
    }
    btn("<", 381, 489, 48, 30, 4, () -> page = Math.floorMod(page - 1, limit + 1));
    btn(">", 737, 489, 48, 30, 4, () -> page = (page + 1) % (limit + 1));
    mid(
        results.size() + " crafts   •   " + (page + 1) + " / " + (limit + 1),
        583,
        505,
        282,
        15,
        DIM);
  }

  void progress() {
    int pc = percent(completed, all.size());
    frame("panel", 4, 26, 81, 567, 226);
    if (section == 5) {
      String[] lines = {
        "Recettes enregistrées",
        "Objets étudiés",
        "Objets moddés étudiés",
        "Favoris",
        "Argent dépensé",
        "Matériaux consommés",
        "Étoiles de maîtrise"
      };
      long[] amounts = {
        all.values().stream().mapToInt(a -> a.recipes.size()).sum(),
        completed,
        all.values().stream()
            .filter(a -> owned(a) && !a.recipes.get(0).getNamespace().equals("minecraft"))
            .count(),
        all.keySet().stream().filter(fav::getBoolean).count(),
        d.getLong("spent"),
        d.getInt("materials"),
        d.getInt("stars")
      };
      for (int i = 0; i < lines.length; i++) {
        left(lines[i], 61, 113 + i * 29, 301, 16, DIM);
        mid(fmt(amounts[i]), 487, 113 + i * 29, 133, 17, GOLD);
      }
    } else {
      for (int j = 0; j < 360; j++) {
        double q = j * Math.PI / 180;
        int x = 147 + (int) (62 * Math.sin(q)), y = 169 - (int) (62 * Math.cos(q));
        g.fill(x - 5, y - 5, x + 5, y + 5, j < 3.6 * pc ? hue[0] : EDGE);
      }
      mid(progressText(completed, all.size()) + " %", 147, 170, 103, 26, TEXT);
      mid("Progression globale", 147, 266, 205, 15, TEXT);
      mid(completed + " / " + all.size() + " crafts", 147, 291, 190, 14, DIM);
      for (int i = 0; i < 3; i++) {
        int y = 116 + i * 69, k = i;
        left("Craft " + tiers[i], 274, y, 179, 17, TEXT);
        mid(progressText(done[i], total[i]) + " %", 533, y, 80, 16, hue[i]);
        bar(274, y + 17, 189, 15, done[i], total[i], hue[i]);
        mid(done[i] + " / " + total[i], 517, y + 25, 88, 14, DIM);
        hit(267, y - 13, 295, 54, () -> enter(k));
      }
    }
    frame("panel", 4, 26, 341, 567, 175);
    mid("Récompenses de maîtrise", 309, 370, 506, 18, GOLD);
    bar(96, 440, 419, 8, Math.min(pc, 100), 100, GOLD);
    for (int i = 0; i < 4; i++) {
      int x = 102 + 138 * i, k = i;
      frame("node", milestone == i ? 1 : 4, x - 34, 402, 68, 66);
      pic("gui/crate" + (2 + i), x - 30, 405, 60, 58);
      mid(
          (d.getBoolean("paid" + i) ? "✔ " : "") + (i + 1) * 25 + " %",
          x,
          490,
          101,
          15,
          pc >= (i + 1) * 25 ? hue[0] : DIM);
      hit(x - 57, 390, 114, 117, () -> milestone = k);
    }
    int n = milestone + 1;
    frame("panel", 3, 618, 81, 314, 435);
    mid("RÉCOMPENSE • " + 25 * n + " %", 775, 116, 275, 19, GOLD);
    pic("gui/crate" + (milestone + 2), 693, 131, 164, 119);
    mid("Atteins " + 25 * n + " % de maîtrise", 775, 266, 277, 15, TEXT);
    String[] names = {
      fmt(payouts[milestone]) + " $",
      5 * n + " étoiles de maîtrise",
      n + " clé(s) légendaire(s)",
      3 * n + " œufs Mystère"
    };
    for (int i = 0; i < 4; i++) {
      int y = 305 + 37 * i;
      if (i == 3) draw(stack("starling:mystery_egg"), 665, y, 30);
      else if (i == 2) draw(new ItemStack(Items.TRIPWIRE_HOOK), 665, y, 26);
      else pic("gui/" + new String[] {"coin", "star"}[i], 651, y - 14, 28, 28);
      left(names[i], 701, y + 1, 205, 15, i == 0 ? GOLD : TEXT);
    }
    boolean claimed = d.getBoolean("paid" + milestone), ready = !claimed && pc >= 25 * n;
    btn(
        claimed ? "Déjà récupérée" : ready ? "Récupérer" : "À débloquer • " + 25 * n + " %",
        646,
        455,
        258,
        41,
        ready ? 1 : 4,
        ready ? () -> send("reward", milestone, 0, "") : null);
  }
}
