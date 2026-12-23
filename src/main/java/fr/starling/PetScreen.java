package fr.starling;

import static fr.starling.Economy.list;
import static fr.starling.Pets.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

class PetScreen extends Screen {
  static final int TEXT = 0xfffaf7ff,
      DIM = 0xffc7bedf,
      LILAC = 0xffd0a6ff,
      EDGE = 0xff494066,
      GOLD = 0xffffd66b,
      GOOD = 0xff7feed3;
  static final int[] colors = {
    0xffaeb3cc, 0xff6dda8e, 0xff59baff, 0xffb76bff, 0xffffb534, 0xffff65ad, 0xff7ffff5
  };
  static final String[] tabs = {
    "Collection",
    "Œufs",
    "Accessoires",
    "Incubateur",
    "Expéditions",
    "Encyclopédie",
    "Missions",
    "Historique",
    "Boutique"
  };
  static final String[] orders = {"Récent", "Rareté", "Niveau", "Favoris", "Équipés"};
  static final String[] desc = {
    "Chance de ressource bonus",
    "PV récupérés toutes les 5 s",
    "Vitesse de déplacement",
    "Rayon de ramassage",
    "Chance de récolte bonus",
    "Dégâts infligés",
    "Réduction des dégâts",
    "Vitesse de minage",
    "Butin bonus des monstres",
    "XP de combat et familier"
  };
  static final Map<String, ResourceLocation> textures = new HashMap<>();

  record Hit(int x, int y, int w, int h, Runnable fn) {}

  final List<Hit> hits = new ArrayList<>();

  CompoundTag d;
  int[] stock, wins = {};
  long deltaTime;
  long token, money, noticeUntil, updated;
  final RevealSequence sequence = new RevealSequence();
  int tab, selected, eggIndex, sort, page, mx, my, atlas, group = -1;
  boolean waiting;
  String modal = "", input = "", msg = "";
  GuiGraphics g;
  float scale, ox, oy;
  long now;

  PetScreen(CompoundTag v) {
    super(Component.literal("Familiers"));
    token = v.getLong("session");
    tab = v.getInt("page");
    eggIndex = Math.max(0, v.getInt("egg"));
    accept(v);
  }

  static void receive(CompoundTag v) {
    var mc = Minecraft.getInstance();
    if (v.getBoolean("open")) mc.setScreen(new PetScreen(v));
    else if (mc.screen instanceof PetScreen s && s.token == v.getLong("session")) s.accept(v);
  }

  void accept(CompoundTag v) {
    deltaTime = v.getLong("server") - System.currentTimeMillis();
    waiting = false;
    updated = System.currentTimeMillis();
    stock = v.getIntArray("stock");
    money = v.getLong("money");
    d = v.getCompound("book");
    if (buying >= 0 && v.getString("msg").contains("débloqué • clique")) {
      selectAcc(buying);
      buying = -1;
    }
    if (!v.getString("msg").isBlank()) {
      msg = v.getString("msg");
      noticeUntil = updated + 3000;
    }
    if (v.getIntArray("wins").length > 0) {
      wins = v.getIntArray("wins");
      sequence.begin(wins.length, false);
      eggIndex = v.getInt("egg");
      if (wins[0] > 0) selected = wins[0];
      page = 0;
      sort = 0;
    }
    if (lookup(d, selected) == null)
      selected = pets(d).isEmpty() ? 0 : pets(d).getCompound(0).getInt("id");
  }

  void send(String op, int id, int q, String name) {
    if (waiting && !op.equals("close")) return;
    waiting = true;
    updated = System.currentTimeMillis();
    Network.NET.sendToServer(new Network.Request(token, op, id, q, name));
  }

  void act(String op) {
    send(op, selected, 0, "");
  }

  void go(int i) {
    if (i == 12 && eggIndex >= 7) eggIndex = 0;
    tab = i;
    targetId = -1;
    page = 0;
    modal = "";
  }

  public boolean isPauseScreen() {
    return false;
  }

  public void onClose() {
    act("close");
    super.onClose();
  }

  String query = "";
  boolean typing, stars;
  int preset;

  String fold(String s) {
    return java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");
  }

  public boolean charTyped(char c, int mod) {
    if (typing) {
      if (c >= 32 && c != 167 && query.length() < 24) {
        query += c;
        page = 0;
      }
      return true;
    }
    if (modal.equals("rename") && input.length() < 24 && c >= 32 && c != '§') input += c;
    return true;
  }

  public boolean keyPressed(int key, int scan, int mods) {
    if (!modal.isEmpty()) {
      if (key == 256) modal = "";
      else if (key == 259 && !input.isEmpty())
        input = input.substring(0, input.offsetByCodePoints(input.length(), -1));
      else if ((key == 257 || key == 335) && modal.equals("rename")) confirm();
      return true;
    }
    if (typing) {
      if (key == 256 || key == 257 || key == 335) typing = false;
      if (key == 259 && !query.isEmpty()) {
        query = query.substring(0, query.length() - 1);
        page = 0;
      }
      return true;
    }
    if (key == 256 && wins.length > 0) {
      if (sequence.playing()) sequence.finish();
      else {
        wins = new int[0];
        page = 0;
      }
      return true;
    }
    return super.keyPressed(key, scan, mods);
  }

  boolean inside(int x, int y, int w, int h) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  public boolean mouseClicked(double x, double y, int button) {
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    typing = false;
    for (int i = hits.size() - 1; i >= 0; i--) {
      Hit h = hits.get(i);
      if (inside(h.x, h.y, h.w, h.h)) {
        h.fn.run();
        return true;
      }
    }
    return true;
  }

  public boolean mouseScrolled(double x, double y, double delta) {
    if (modal.isEmpty() && wins.length == 0) page = Math.max(0, page + (delta > 0 ? -1 : 1));
    return true;
  }

  void hit(int x, int y, int w, int h, Runnable action) {
    hits.add(new Hit(x, y, w, h, action));
  }

  void box(int x, int y, int w, int h, int e, int a, int b) {
    g.fill(x + 3, y, x + w - 3, y + h, e);
    g.fill(x, y + 3, x + w, y + h - 3, e);
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, e);
    g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, a, b);
  }

  void pane(int x, int y, int w, int h) {
    box(x, y, w, h, 0xff3c3456, 0xff201c34, 0xff100f20);
  }

  void text(String t, int x, int y, int width, int size, int c, boolean center) {
    float f = Math.min(size / 9f, width / (float) Math.max(1, font.width(t)));
    g.pose().pushPose();
    g.pose().translate(x, y, 0);
    g.pose().scale(f, f, 1);
    g.drawString(font, t, center ? -font.width(t) / 2 : 0, -4, c, true);
    g.pose().popPose();
  }

  void mid(String t, int x, int y, int width, int size, int c) {
    text(t, x, y, width, size, c, true);
  }

  void left(String t, int x, int y, int width, int size, int c) {
    text(t, x, y, width, size, c, false);
  }

  void pic(String name, int x, int y, int w, int h) {
    var res =
        textures.computeIfAbsent(
            name, k -> new ResourceLocation("starling", "textures/" + k + ".png"));
    g.blit(res, x, y, w, h, 0f, 0f, 1, 1, 1, 1);
  }

  void art(String k, int x, int y, int size) {
    pic("gui/pets/" + k, x, y, size, size);
  }

  void icon(int i, int x, int y, int size) {
    pic("item/" + ids[i], x, y, size, size);
  }

  void petImage(int i, int x, int y, int size, boolean locked) {
    art("" + i, x, y, size);
    if (locked) {
      g.fill(x, y, x + size, y + size, 0xc3121027);
      pic("gui/lock", x + size / 3, y + size / 3, size / 3, size * 2 / 5);
    }
  }

  void button(String t, int x, int y, int w, int h, boolean lit, Runnable fn) {
    boolean over = inside(x, y, w, h);
    box(
        x,
        y,
        w,
        h,
        over ? 0xfff0ccff : lit ? 0xffb183fd : 0xff655783,
        lit ? 0xff904fdc : over ? 0xff554082 : 0xff383052,
        lit ? 0xff472592 : 0xff201b34);
    mid(t, x + w / 2, y + h / 2, w - 9, 11, TEXT);
    hit(x, y, w, h, fn);
  }

  void meter(int x, int y, int w, int v, int max, String s) {
    box(x, y, w, 16, EDGE, 0xff120f23, 0xff221c3c);
    int f = (int) ((w - 4) * Math.min(1, (float) v / max));
    if (f > 0) g.fillGradient(x + 2, y + 2, x + 2 + f, y + 14, 0xffd68aff, 0xff7425cd);
    mid(s, x + w / 2, y + 8, w - 5, 10, TEXT);
  }

  void pager(int total, int x, int y) {
    page = Math.min(page, Math.max(0, total - 1));
    button("<", x - 66, y, 28, 23, false, () -> page = Math.max(0, page - 1));
    mid((page + 1) + " / " + Math.max(1, total), x, y + 12, 68, 11, TEXT);
    button(">", x + 38, y, 28, 23, false, () -> page = Math.min(Math.max(0, total - 1), page + 1));
  }

  void chrome() {
    g.fillGradient(0, 0, 960, 540, 0xff110f21, 0xff090914);
    g.fillGradient(0, 0, 960, 51, 0xff26203b, 0xff121021);
    g.fill(0, 50, 960, 51, 0xff6c4597);
    art("s10", 12, 9, 32);
    left("STARLING", 47, 20, 78, 13, TEXT);
    left("M O D", 66, 35, 48, 8, DIM);
    navigate();
    if (tab == 11 || tab == 12) return;
    for (int i = 0; i < tabs.length; i++) {
      int y = 66 + i * 44, k = new int[] {0, 1, 11, 12, 10, 6, 7, 8, 9}[i];
      boolean lit = tab == k;
      if (lit || inside(5, y, 128, 40))
        box(
            5,
            y,
            128,
            40,
            lit ? 0xffd78aff : EDGE,
            lit ? 0xff8549bb : 0xff423054,
            lit ? 0xff45257b : 0xff211833);
      else g.fill(12, y + 41, 127, y + 42, 0xff332d47);
      art("s" + i, 13, y + 10, 20);
      left(tabs[i], 41, y + 21, 86, 12, lit ? TEXT : DIM);
      hit(5, y, 128, 40, () -> go(k));
    }
  }

  public void render(GuiGraphics gg, int x, int y, float dt) {
    g = gg;
    hits.clear();
    now = System.currentTimeMillis();
    scale = Math.min(width / 960f, height / 540f);
    ox = (width - 960 * scale) / 2;
    oy = (height - 540 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xf6090816);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    if (wins.length > 0) {
      roulette();
      g.pose().popPose();
      return;
    }
    chrome();
    if (tab == 11) fitting();
    else if (tab == 12) incubator();
    else if (tab == 10) adventure();
    else if (tab == 1) eggsPage();
    else if (tab == 9) petshop();
    else if (tab == 6) encyclopedia();
    else if (tab == 7) missions();
    else if (tab == 8) journal();
    else collection();
    if (!modal.isEmpty()) {
      g.flush();
      g.pose().pushPose();
      g.pose().translate(0, 0, 550);
      if (modal.equals("buyAcc")) purchase();
      else dialog();
      g.pose().popPose();
    }

    if (now < noticeUntil && wins.length == 0) {
      box(241, 510, 510, 25, EDGE, 0xff44315d, 0xff201633);
      mid(msg, 496, 523, 490, 11, GOLD);
    }
    if (now - updated > (Wardrobe.queued(d) > 0 ? 2000 : 10000)
        && wins.length == 0
        && modal.isEmpty()) {
      waiting = false;
      act("sync");
    }
    g.pose().popPose();
  }

  ArrayList<CompoundTag> owned() {
    var l = new ArrayList<CompoundTag>();
    for (Tag t : pets(d)) {
      var a = (CompoundTag) t;
      if (!query.isBlank() && !fold(name(a) + " " + pet(a).name()).contains(fold(query))) continue;
      if (sort == 3 && !a.getBoolean("fav") || sort == 4 && !a.getBoolean("on")) continue;
      l.add(a);
    }
    if (sort == 1) l.sort(Comparator.comparingInt(a -> -pet(a).rank()));
    if (sort == 2) l.sort(Comparator.comparingInt(a -> -level(a)));
    return l;
  }

  void card(CompoundTag a, int x, int y, int w, int h, boolean highlight, Runnable fn) {
    int color = colors[pet(a).rank()];
    if (highlight) box(x - 2, y - 2, w + 4, h + 4, 0xfff4dbff, 0xffb068fe, 0xff9048dd);
    box(x, y, w, h, inside(x, y, w, h) ? TEXT : color, 0xff171528, 0xff272038);
    int size = Math.min(w - 6, h - 17);
    petImage(a.getInt("n"), x + (w - size) / 2, y + 2, size, false);
    if (a.getBoolean("fav")) left("★", x + w - 15, y + 10, 14, 11, GOLD);
    if (a.getBoolean("lock")) pic("gui/lock", x + 4, y + 4, 10, 12);
    mid(
        (a.getBoolean("on") ? "✔ " : "")
            + (grade(a) > 0 ? "+" + grade(a) + " " : "")
            + "Niv. "
            + level(a),
        x + w / 2,
        y + h - 10,
        w - 4,
        10,
        a.getBoolean("on") ? GOOD : TEXT);
    hit(x, y, w, h, fn);
  }

  void collection() {
    pane(143, 66, 332, 444);
    button(
        typing ? query + "_" : query.isEmpty() ? "Rechercher…" : query,
        151,
        73,
        109,
        24,
        typing,
        () -> typing = true);
    left("(" + count(d) + "/" + roster.length + ")", 263, 85, 63, 11, DIM);
    button(
        "↻",
        339,
        74,
        26,
        23,
        false,
        () -> {
          sort = 0;
          query = "";
          page = 0;
        });
    button(
        orders[sort] + "  ▾",
        371,
        74,
        94,
        23,
        false,
        () -> {
          sort = (sort + 1) % 5;
          page = 0;
        });
    var list = owned();
    pager((list.size() + 15) / 16, 308, 479);
    for (int j = 0; j < 16 && j + page * 16 < list.size(); j++) {
      var a = list.get(j + page * 16);
      int id = a.getInt("id");
      card(a, 153 + j % 4 * 79, 107 + j / 4 * 92, 74, 86, id == selected, () -> selected = id);
    }
    if (list.isEmpty()) {
      art("s0", 277, 194, 61);
      mid(
          !query.isEmpty()
              ? "Aucun résultat"
              : sort >= 3 ? "Aucun résultat" : "Ta collection t’attend",
          309,
          293,
          290,
          15,
          TEXT);
      button(
          !query.isEmpty() ? "Effacer" : sort >= 3 ? "Tout afficher" : "Ouvrir des œufs",
          221,
          320,
          176,
          35,
          true,
          () -> {
            if (!query.isEmpty()) query = "";
            else if (sort >= 3) sort = 0;
            else go(1);
          });
    }
    CompoundTag a = lookup(d, selected);
    if (a == null) {
      display(null, 0);
      pane(724, 66, 226, 444);
      mid("Premier compagnon", 837, 115, 206, 16, TEXT);
      mid("Chaque œuf donne un familier.", 837, 161, 201, 11, DIM);
      mid("Obtiens des œufs en boutique,", 837, 181, 201, 11, DIM);
      mid("dans le pass ou sur les boss.", 837, 201, 201, 11, DIM);
      icon(0, 783, 245, 108);
      button("Boutique d’œufs", 748, 387, 180, 40, true, () -> go(9));
      return;
    }
    display(a, a.getInt("n"));
    pane(724, 66, 226, 444);
    stats(a);
  }

  void display(CompoundTag a, int n) {
    pane(483, 66, 233, 444);
    pic("gui/pets/grove", 487, 101, 225, 279);
    art("s0", 493, 82, 21);
    left(a == null ? roster[n].name() : name(a), 520, 92, 138, 15, TEXT);
    left(
        (a == null ? "Aperçu • " : grades[grade(a)] + " • ") + rarity[roster[n].rank()],
        496,
        117,
        185,
        11,
        colors[roster[n].rank()]);
    if (a != null) {
      art("s11", 663, 83, 15);
      hit(
          658,
          74,
          23,
          29,
          () -> {
            modal = "rename";
            input = name(a);
          });
      mid(a.getBoolean("fav") ? "★" : "☆", 697, 93, 26, 20, a.getBoolean("fav") ? GOLD : LILAC);
      hit(682, 73, 30, 36, () -> act("fav"));
    }
    int t = (int) (Math.sin(now / 410d) * 3);
    petImage(n, 504, 156 + t, 191, false);
    if (a != null && grade(a) > 0)
      for (int j = 0; j < grade(a) * 4; j++) {
        int color =
            switch (grade(a)) {
              case 1 -> GOOD;
              case 2 -> GOLD;
              case 3 -> colors[j % 7];
              default -> 0xffb5fbff;
            };
        mid(
            "✦",
            599 + (int) (90 * Math.cos(j * 2.4 + now * .0006)),
            250 + (int) (92 * Math.sin(j * 2.4 + now * .0006)),
            12,
            10,
            color);
      }
    if (a == null) {
      mid("Non obtenu", 599, 400, 206, 13, DIM);
      button("Encyclopédie", 501, 448, 197, 38, false, () -> go(6));
      return;
    }
    int lv = level(a);
    mid("Niv. " + lv + " / 100", 599, 381, 215, 15, TEXT);
    meter(
        496,
        397,
        207,
        lv == 100 ? 500 : a.getInt("xp") % 500,
        500,
        lv == 100 ? "MAX" : a.getInt("xp") % 500 + " / 500 XP");
    mid("♥  " + food(a) + " / 100  •  " + zones[zone(n)], 599, 432, 205, 11, LILAC);
    button(
        a.getBoolean("on") ? "✔  Équipé" : "Équiper", 495, 450, 157, 42, true, () -> act("equip"));
    button("⇄", 658, 450, 45, 42, false, () -> go(11));
    var all = owned();
    if (all.size() > 1)
      for (int sign : new int[] {-1, 1})
        button(
            sign < 0 ? "<" : ">",
            sign < 0 ? 489 : 687,
            239,
            24,
            32,
            false,
            () -> {
              int q = Math.floorMod(all.indexOf(a) + sign, all.size());
              selected = all.get(q).getInt("id");
              page = q / 16;
            });
  }

  String amountText(CompoundTag a, int k) {
    int v = effect(a, k);
    return k == 1 ? "+" + (v / 10f) + " PV" : k == 3 ? (2 + v / 10f) + " blocs" : "+" + v + " %";
  }

  void stats(CompoundTag a) {
    left("Statistiques", 738, 89, 190, 15, TEXT);
    int i = 0;
    for (String row :
        new String[] {
          "Puissance|" + power(a),
          "Affection|" + food(a) + " %",
          "Équipe|" + equipped(d) + " / " + slots(d),
          "Rang|" + grades[grade(a)]
        }) {
      String[] parts = row.split("[|]");
      left(parts[0], 739, 117 + i * 21, 107, 11, DIM);
      mid(parts[1], 896, 117 + i * 21, 85, 11, GOOD);
      i++;
    }
    g.fill(735, 221, 938, 222, EDGE);
    left("Compétences", 738, 241, 190, 14, LILAC);
    int y = 258;
    for (int k : new int[] {pet(a).skill(), pet(a).second()}) {
      pane(734, y, 206, 59);
      art("s" + (k == pet(a).skill() ? 2 : 4), 742, y + 15, 24);
      left(skills[k], 773, y + 18, 88, 11, TEXT);
      mid(amountText(a, k), 899, y + 18, 71, 10, GOOD);
      left(desc[k], 773, y + 39, 158, 10, DIM);
      y += 65;
    }
    button("Nourrir  (" + stock[7] + ")", 735, 394, 100, 35, false, () -> act("feed"));
    button(
        a.getBoolean("lock") ? "Déverrouiller" : "Verrouiller",
        840,
        394,
        99,
        35,
        false,
        () -> act("lock"));
    button("Accessoires", 735, 443, 100, 50, true, () -> go(11));
    button("Libérer", 840, 443, 99, 50, false, () -> modal = "delete");
  }

  void header(String title) {
    pane(143, 66, 807, 445);
    left(title, 163, 91, 580, 16, TEXT);
  }

  void adventure() {
    header("Expéditions");
    long time = now + deltaTime;
    button("Accessoires", 183, 144, 337, 54, true, () -> go(11));
    button("Incubateur", 540, 144, 332, 54, false, () -> go(12));
    var a = lookup(d, selected);
    if (a != null) {
      art("" + a.getInt("n"), 165, 266, 131);
      left(name(a), 327, 275, 250, 15, TEXT);
      long t = a.getLong("trip");
      left(
          t == 0
              ? "5 min • or ou fer et 200 XP"
              : t > time ? "Retour dans " + ((t - time + 999) / 1000) + " s" : "Récolte prête",
          327,
          316,
          262,
          12,
          GOOD);
      button(t == 0 ? "Envoyer" : "Récupérer", 326, 355, 231, 34, true, () -> act("trip"));
    }
    button("Choisir dans la collection", 169, 430, 250, 40, false, () -> go(0));
    button(
        "Afficher le premier voyage",
        440,
        430,
        261,
        40,
        false,
        () -> {
          for (Tag t : pets(d))
            if (((CompoundTag) t).contains("trip")) {
              selected = ((CompoundTag) t).getInt("id");
              break;
            }
        });
    button("Historique", 720, 430, 195, 40, false, () -> go(8));
  }

  void petshop() {
    header("Boutique des familiers    •    " + ShopScreen.fmt(money) + " $");
    for (int i = 0; i < ids.length; i++) {
      int k = i, x = 157 + i / 7 * 393, y = 117 + i % 7 * 54;
      pane(x, y, 384, 49);
      icon(k, x + 6, y + 5, 38);
      left(titles[k] + " ×" + stock[k], x + 50, y + 25, 183, 12, TEXT);
      button(
          ShopScreen.fmt(prices[k]) + " $",
          x + 242,
          y + 8,
          132,
          34,
          true,
          () -> send("buyEgg", k, 1, ""));
    }
  }

  void eggsPage() {
    header("Éclosion  •  Tes œufs");
    for (int i = 0; i < Crates.eggs.length; i++) {
      int k = Crates.eggs[i], y = 110 + i * 30;
      button(titles[k] + "   × " + stock[k], 166, y, 215, 28, k == eggIndex, () -> eggIndex = k);
      icon(k, 175, y + 2, 24);
    }
    button("Incubateur  •  " + Wardrobe.queued(d), 674, 76, 254, 26, true, () -> go(12));
    int n = eggIndex;
    pic("gui/pets/grove", 408, 110, 210, 270);
    icon(n, 443, 195, 140);
    mid(titles[n], 770, 144, 270, 18, TEXT);
    if (n >= 8) {
      mid(
          n == 8
              ? "Transforme chaque Prisme en un œuf"
              : "Céleste • " + roster[Adventures.petsByRank[n - 9]].name(),
          770,
          192,
          285,
          13,
          GOLD);
      if (n == 8)
        for (int j = 0; j < 7; j++)
          left(
              titles[j] + "   " + new int[] {50, 12, 12, 12, 10, 3, 1}[j] + " %",
              670,
              226 + j * 21,
              210,
              12,
              TEXT);
      else petImage(Adventures.petsByRank[n - 9], 705, 210, 130, false);
    } else {
      mid(
          n == 5
              ? "Butin de boss"
              : n == 6
                  ? "Divin garanti"
                  : n == 4
                      ? "Légendaire ou supérieur"
                      : n == 0
                          ? (roster.length - 31) + " espèces classiques"
                          : "10 espèces exclusives",
          770,
          182,
          285,
          12,
          GOLD);
      int min = n == 6 ? 6 : n == 4 ? 4 : n == 5 ? 3 : 0, sum = 0;
      for (int i = min; i < 7; i++) sum += weights[i];
      for (int i = min; i < 7; i++)
        left(
            rarity[i] + String.format(Locale.FRANCE, "   %.2f %%", 100d * weights[i] / sum),
            662,
            218 + (i - min) * 23,
            250,
            12,
            colors[i]);
    }
    for (int q : new int[] {1, 3, 10})
      button(
          "Ouvrir × " + q,
          408 + (q == 1 ? 0 : q == 3 ? 175 : 350),
          413,
          162,
          50,
          stock[n] >= q,
          () -> send("hatch", n, q, ""));
  }

  int classic(int off) {
    int n = Math.floorMod(off * 17, roster.length - 31);
    return n < 50 ? n : n + 30;
  }

  void roulette() {
    hits.clear();
    g.fill(0, 0, 960, 540, 0xee090618);
    boolean prism = wins[0] < 0;
    int duration = wins.length > 1 ? 1650 : 2600;
    if (sequence.frame(now, duration)) {
      int index = sequence.cursor;
      int current = wins[index];
      var petTag = prism ? null : lookup(d, current);
      int winner = prism ? -1 - current : petTag == null ? 0 : petTag.getInt("n");
      mid("Éclosion  •  " + titles[eggIndex], 480, 86, 530, 23, LILAC);
      mid("Œuf " + (index + 1) + " / " + wins.length, 480, 126, 420, 17, GOLD);
      int fill = (int) (360 * (index + sequence.fraction) / (double) wins.length);
      g.fill(300, 148, 660, 152, 0xff33244b);
      g.fill(300, 148, 300 + fill, 152, 0xffcf8cff);
      double pos = 24 * Math.pow(1 - sequence.fraction, 2);
      for (int j = -3; j <= 3; j++) {
        int off = (int) pos + j, x = 480 + (int) ((off - pos) * 126);
        int n =
            off == 0
                ? winner
                : prism
                    ? Math.floorMod(off * 5 + index, 7)
                    : eggIndex >= 1 && eggIndex <= 3
                        ? 40 + 10 * eggIndex + Math.floorMod(off * 7 + index, 10)
                        : classic(off + index);
        boolean picked = sequence.landed() && off == 0;
        box(
            x - 59,
            204,
            118,
            132,
            picked ? GOLD : EDGE,
            picked ? 0xff634094 : 0xff302645,
            0xff130f24);
        if (prism) icon(n, x - 50, 216, 100);
        else art("" + n, x - 55, 213, 110);
      }
      mid("▼", 480, 184, 40, 22, GOLD);
      if (sequence.landed()) {
        if (sequence.justLanded)
          Minecraft.getInstance()
              .getSoundManager()
              .play(
                  net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                      net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1.3f));
        mid(
            prism
                ? "Œuf " + titles[winner]
                : petTag == null ? "Familier" : name(petTag) + "  •  " + rarity[pet(petTag).rank()],
            480,
            368,
            650,
            19,
            GOLD);
      }
      button(sequence.landed() ? "Suivant" : "Révéler", 310, 411, 162, 36, true, sequence::skipOne);
      button("Tout passer", 488, 411, 162, 36, false, sequence::finish);
      return;
    }
    mid(prism ? "Œufs obtenus" : "Familiers obtenus", 480, 74, 540, 22, GOLD);
    int cols = Math.min(5, wins.length);
    for (int i = 0; i < wins.length; i++) {
      if (prism) {
        int n = -1 - wins[i],
            x = 480 - cols * 80 + i % cols * 160,
            y = (wins.length <= 5 ? 184 : 110) + i / cols * 158;
        box(x + 3, y, 154, 151, LILAC, 0xff33244b, 0xff141127);
        icon(n, x + 29, y + 9, 102);
        mid("Œuf " + titles[n], x + 80, y + 128, 143, 12, GOLD);
        continue;
      }
      var a = lookup(d, wins[i]);
      if (a == null) continue;
      int x = 480 - cols * 80 + i % cols * 160, y = (wins.length <= 5 ? 184 : 110) + i / cols * 158;
      box(x + 3, y, 154, 151, colors[pet(a).rank()], 0xff33244b, 0xff141127);
      art("" + a.getInt("n"), x + 27, y + 4, 106);
      mid(name(a), x + 80, y + 120, 142, 12, TEXT);
      mid(rarity[pet(a).rank()], x + 80, y + 139, 140, 10, colors[pet(a).rank()]);
    }
    button(
        prism ? "Voir mes œufs" : "Voir ma collection",
        294,
        452,
        180,
        40,
        true,
        () -> {
          wins = new int[0];
          go(prism ? 1 : 0);
        });
    button("Continuer", 484, 452, 180, 40, false, () -> wins = new int[0]);
  }

  void encyclopedia() {
    header("Encyclopédie   •   " + count(d) + " / " + roster.length);
    pager((roster.length + 15) / 16, 415, 469);
    for (int i = 0; i < 16; i++) {
      int n = page * 16 + i, x = 165 + i % 4 * 131, y = 120 + i / 4 * 83;
      if (n >= roster.length) break;
      box(x, y, 124, 78, n == atlas ? GOLD : EDGE, 0xff302744, 0xff141021);
      petImage(n, x + 34, y + 1, 56, !d.getCompound("seen").contains("" + n));
      mid(roster[n].name(), x + 62, y + 66, 115, 10, colors[roster[n].rank()]);
      hit(x, y, 124, 78, () -> atlas = n);
    }
    mid(roster[atlas].name(), 816, 132, 215, 14, TEXT);
    mid(zones[zone(atlas)] + " • " + rarity[roster[atlas].rank()], 816, 162, 218, 11, LILAC);
    mid(
        skills[roster[atlas].skill()] + " + " + skills[roster[atlas].second()],
        816,
        191,
        216,
        11,
        GOOD);
    mid("Récompenses de série", 816, 233, 215, 12, GOLD);
    for (int i = 0; i < 5; i++) {
      int k = i, m = i == 4 ? roster.length : i == 0 ? roster.length - 31 : 10, c = collected(d, i);
      button(
          (i == 4 ? "Total" : zones[i])
              + "  "
              + c
              + "/"
              + m
              + (d.getBoolean("set" + i) ? " ✔" : ""),
          708,
          257 + i * 45,
          218,
          37,
          c == m,
          () -> send("set", k, 0, ""));
    }
  }

  void missions() {
    header("Missions du jour   •   Renouvellement à minuit UTC");
    var daily = d.getCompound("daily");
    for (int i = 0; i < 5; i++) {
      int k = i, y = 126 + i * 72, v = Math.min(targets[i], daily.getInt(keys[i]));
      left(tasks[i], 169, y + 13, 240, 13, TEXT);
      left(
          "150 XP • 5 cristaux • " + (i == 4 ? "1 œuf" : "3 bouchées"),
          169,
          y + 37,
          270,
          10,
          LILAC);
      meter(441, y + 18, 294, v, targets[i], v + " / " + targets[i]);
      button(
          daily.getBoolean("got" + i) ? "Reçu" : "Récupérer",
          761,
          y + 7,
          155,
          38,
          v == targets[i],
          () -> send("mission", k, 0, ""));
    }
    mid("Équipe un familier avant de partir à l’aventure.", 540, 488, 680, 11, DIM);
  }

  void journal() {
    header("Historique des obtentions");
    var l = list(d, "log");
    pager((l.size() + 6) / 7, 540, 475);
    for (int i = 0; i < 7 && page * 7 + i < l.size(); i++) {
      var a = l.getCompound(page * 7 + i);
      int y = 115 + i * 49;
      art("" + a.getInt("n"), 170, y, 44);
      left(history(a), 237, y + 22, 310, 12, colors[pet(a).rank()]);
      left(a.getString("source"), 565, y + 22, 130, 12, TEXT);
      left(
          Instant.ofEpochMilli(a.getLong("time"))
              .atZone(ZoneId.systemDefault())
              .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
          728,
          y + 22,
          192,
          11,
          DIM);
    }
  }

  void dialog() {
    hits.clear();
    g.fill(0, 0, 960, 540, 0xd8090516);
    pane(275, 192, 410, 155);
    mid(
        modal.equals("rename") ? "Renommer le compagnon" : "Libération définitive",
        480,
        222,
        380,
        15,
        GOLD);
    mid(
        modal.equals("rename") ? input + "_" : "Ce compagnon sera retiré de ta collection.",
        480,
        262,
        380,
        12,
        TEXT);
    button("Annuler", 300, 295, 170, 35, false, () -> modal = "");
    button("Confirmer", 490, 295, 170, 35, true, this::confirm);
  }

  void confirm() {
    send(modal, selected, 0, modal.equals("rename") ? input : "confirm");
    modal = "";
  }

  int picked = -1, draft = -1, filter = -1, targetId = -1, cell = 0, batch = 1;
  boolean lockedOnly = false;
  int buying = -1;

  void navigate() {
    if (tab == 11 || tab == 12) button("‹  Retour", 146, 9, 119, 32, false, () -> go(0));
    mid(
        tab == 11 ? "Accessoires" : tab == 12 ? "Incubateur" : "Familiers",
        437,
        26,
        250,
        18,
        LILAC);
    pane(768, 10, 63, 29);
    pic("item/soul_gem", 771, 16, 16, 16);
    mid("" + d.getInt("dust"), 809, 25, 40, 10, LILAC);
    pane(834, 10, 82, 29);
    pic("gui/coin", 836, 16, 16, 16);
    mid(ShopScreen.fmt(money), 883, 25, 59, 10, GOLD);
    button("×", 922, 10, 30, 29, false, this::onClose);
  }

  void selectAcc(int i) {
    int prev = Wardrobe.match(draft, Wardrobe.slot[i]);
    if (prev >= 0) draft &= ~(1 << prev);
    if (prev != i) draft |= 1 << i;
    picked = i;
  }

  void fitting() {
    pic("gui/pets/salon", 194, 53, 506, 424);
    pane(7, 57, 188, 419);
    left("Mes familiers (" + pets(d).size() + ")", 18, 77, 165, 13, TEXT);
    pager((pets(d).size() + 6) / 7, 101, 444);
    for (int i = 0; i < 7 && i + 7 * page < pets(d).size(); i++) {
      var a = pets(d).getCompound(i + 7 * page);
      int id = a.getInt("id"), y = 95 + i * 49;
      box(
          14,
          y,
          174,
          45,
          id == selected ? LILAC : EDGE,
          id == selected ? 0xff653b8a : 0xff312848,
          0xff171528);
      art("" + a.getInt("n"), 17, y + 2, 41);
      left(name(a), 64, y + 14, 119, 11, TEXT);
      left(
          "Niv. " + level(a) + " • " + rarity[pet(a).rank()],
          64,
          y + 31,
          115,
          9,
          colors[pet(a).rank()]);
      hit(
          14,
          y,
          174,
          45,
          () -> {
            selected = id;
            targetId = -1;
          });
    }
    var a = lookup(d, selected);
    if (targetId != selected) {
      targetId = selected;
      draft = a == null ? 0 : Wardrobe.worn(a);
      picked = -1;
    }
    int own = a == null ? 0 : Wardrobe.owned(a);
    pane(701, 57, 252, 419);
    button(stars ? "★ Favoris" : "☆ Favoris", 712, 65, 112, 25, stars, () -> stars = !stars);
    button(
        lockedOnly ? "Bloqués" : "Tous",
        832,
        65,
        108,
        25,
        lockedOnly,
        () -> lockedOnly = !lockedOnly);
    int pos = 0, hover = -1;
    for (int i = 0; i < 16; i++) {
      int k = i, bit = 1 << i;
      boolean locked = (own & bit) == 0;
      boolean star = (d.getInt("stars") & bit) != 0;
      if (stars && !star) continue;
      if (filter >= 0 && filter != Wardrobe.slot[i] || lockedOnly && !locked) continue;
      int x = 712 + (pos % 4) * 58, y = 104 + (pos / 4) * 63;
      pos++;
      boolean over = inside(x, y, 54, 58), on = (draft & bit) != 0;
      if (over) hover = i;
      box(
          x,
          y,
          54,
          58,
          on ? GOLD : over ? TEXT : 0xff714289,
          on ? 0xff694830 : 0xff161026,
          0xff492569);
      art("acc" + i, x + 3, y + 4, 48);
      if (locked) {
        box(x + 35, y + 39, 19, 18, EDGE, 0xff25182d, 0xff140f23);
        pic("gui/lock", x + 39, y + 41, 11, 13);
      } else if (on) mid("✔", x + 44, y + 47, 15, 12, GOOD);
      hit(
          x,
          y,
          54,
          58,
          () -> {
            if (a == null) {
              msg = "Obtiens un familier avant d’acheter";
              noticeUntil = now + 2500;
              return;
            }
            if (locked) {
              buying = k;
              modal = "buyAcc";
            } else selectAcc(k);
          });
      mid(star ? "★" : "☆", x + 10, y + 10, 17, 13, star ? GOLD : DIM);
      hit(x, y, 20, 20, () -> send("starAcc", k, 0, ""));
    }
    if (pos == 0) mid("Aucun accessoire", 826, 184, 212, 11, DIM);
    int show = hover >= 0 ? hover : picked;
    if (show >= 0) {
      mid(Wardrobe.names[show], 827, 372, 222, 13, TEXT);
      mid(skills[Wardrobe.stat[show]] + " +5 %", 827, 395, 223, 11, GOOD);
      mid(
          (own & (1 << show)) == 0 ? Wardrobe.cost[show] + " cristaux" : "Débloqué",
          827,
          417,
          214,
          11,
          GOLD);
    } else mid("Survole un accessoire", 827, 392, 218, 11, DIM);
    button("Toutes les catégories", 714, 436, 225, 28, filter < 0, () -> filter = -1);
    if (a == null) {
      mid("Aucun familier obtenu", 450, 231, 369, 17, TEXT);
      button("Ouvrir des œufs", 350, 270, 200, 40, true, () -> go(1));
      return;
    }
    left(name(a), 216, 80, 252, 19, TEXT);
    left("Niv. " + level(a) + " / 100", 216, 109, 91, 11, DIM);
    meter(
        309,
        101,
        200,
        level(a) == 100 ? 500 : a.getInt("xp") % 500,
        500,
        level(a) == 100 ? "MAX" : a.getInt("xp") % 500 + " / 500 XP");
    button(a.getBoolean("fav") ? "★" : "☆", 556, 69, 34, 32, false, () -> act("fav"));
    button(
        a.getBoolean("lock") ? "Protégé" : "Verrouiller",
        597,
        69,
        88,
        32,
        false,
        () -> act("lock"));
    for (int i = 0; i < 5; i++) {
      int k = i, y = 137 + i * 55, acc = Wardrobe.match(draft, k);
      button(acc < 0 ? "+" : "", 209, y, 49, 49, filter == k, () -> filter = k);
      if (acc >= 0) art("acc" + acc, 212, y + 3, 43);
      button(
          Wardrobe.slots[k],
          208 + i * 97,
          430,
          92,
          37,
          filter == k,
          () -> filter = filter == k ? -1 : k);
    }
    pane(548, 128, 139, 145);
    left("Bonus d’essayage", 557, 145, 123, 11, LILAC);
    int b = 0;
    for (int i = 0; i < 10; i++) {
      int v = Wardrobe.bonus(draft, i);
      if (v > 0) {
        left(skills[i], 557, 169 + 19 * b, 86, 10, TEXT);
        mid("+" + v + " %", 664, 169 + 19 * b, 39, 10, GOOD);
        b++;
      }
    }
    if (b == 0) mid("Aucun bonus", 618, 193, 116, 10, DIM);
    double angle = inside(270, 127, 275, 287) ? (mx - 404) * 1.32 : 30;
    var pose = g.pose();
    g.flush();
    pose.pushPose();
    pose.translate(410, 382, 250);
    pose.scale(10, -10, -10);
    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-14));
    pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float) angle));
    com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
    CompanionRenderer.model(
        a.getInt("n"),
        grade(a),
        draft,
        a.getInt("tint"),
        (now % 300000) / 50f,
        0,
        pose,
        g.bufferSource(),
        15728880);
    g.flush();
    pose.popPose();
    mid("Survole le familier pour le faire pivoter", 449, 413, 360, 10, TEXT);
    button(
        "Apparence aléatoire",
        149,
        488,
        218,
        37,
        false,
        () -> {
          draft = 0;
          var rand = new Random();
          for (int i = 0; i < 5; i++) {
            int c = 0, choice = -1;
            for (int z = 0; z < 16; z++)
              if (Wardrobe.slot[z] == i && (own & (1 << z)) != 0 && rand.nextInt(++c) == 0)
                choice = z;
            if (choice >= 0) draft |= 1 << choice;
          }
        });
    button("Tenue " + (preset + 1), 371, 488, 61, 37, false, () -> preset = (preset + 1) % 3);
    button("Sauver", 435, 488, 54, 37, false, () -> send("look" + preset, selected, draft, ""));
    button(
        "Charger",
        492,
        488,
        58,
        37,
        a.contains("look" + preset),
        () -> {
          if (a.contains("look" + preset)) draft = a.getInt("look" + preset);
        });
    button("Retirer tout", 553, 488, 171, 37, false, () -> draft = 0);
    button("Appliquer", 735, 488, 215, 37, true, () -> send("apply", selected, draft, ""));
  }

  void purchase() {
    hits.clear();
    g.fill(0, 0, 960, 540, 0xd8090516);
    pane(264, 146, 432, 249);
    art("acc" + buying, 282, 172, 111);
    left(Wardrobe.names[buying], 404, 190, 268, 16, TEXT);
    left(skills[Wardrobe.stat[buying]] + " +5 %", 404, 224, 251, 12, GOOD);
    left("Pour " + name(lookup(d, selected)), 404, 254, 249, 12, DIM);
    mid("Solde • " + d.getInt("dust") + " cristaux", 480, 303, 385, 12, GOLD);
    button("Annuler", 282, 334, 155, 40, false, () -> modal = "");
    button(
        "Acheter • " + Wardrobe.cost[buying] + " cristaux",
        447,
        334,
        230,
        40,
        true,
        () -> {
          modal = "";
          send("unlock", selected, buying, "");
        });
  }

  void incubator() {
    pic("gui/pets/lab", 6, 54, 751, 353);
    icon(eggIndex, 45, 66, 60);
    left("Incubateur de familiers", 112, 89, 581, 22, TEXT);
    int page = cell / 4;
    boolean owned = Wardrobe.unlocked(d, cell);
    button("‹", 558, 62, 35, 29, page > 0, () -> cell = ((page + 5) % 6) * 4);
    mid("Page " + (page + 1) + " / 6", 644, 77, 93, 13, GOLD);
    button("›", 696, 62, 35, 29, page < 5, () -> cell = ((page + 1) % 6) * 4);
    int speed = d.getInt("speed" + cell);
    left(
        "N° " + (cell + 1) + "   •   " + Wardrobe.delay(d, cell) / 1000 + " s par œuf",
        112,
        116,
        236,
        12,
        DIM);
    button(
        speed == 3 ? "Vitesse maximale" : "Améliorer • " + (10 + speed * 10) + " cristaux",
        352,
        103,
        198,
        28,
        owned && speed < 3,
        () -> {
          if (owned && speed < 3) send("faster", cell, speed, "");
        });
    button(
        d.getBoolean("muteEgg") ? "Alertes désactivées" : "Alertes activées",
        558,
        103,
        173,
        28,
        !d.getBoolean("muteEgg"),
        () -> act("notifyEgg"));
    long server = now + deltaTime;
    for (int i = page * 4; i < page * 4 + 4; i++) {
      int k = i, x = 105 + (i % 4) * 183, q = d.getInt("queue" + i), type = d.getInt("kind" + i);
      boolean lit = cell == i;
      if (lit) g.fill(x - 69, 393, x + 69, 396, 0xffeb9cff);
      mid("N° " + (i + 1), x, 166, 88, 12, lit ? GOLD : TEXT);
      if (q > 0) {
        icon(type, x - 48, 191 + (int) (Math.sin(now / 383d + i) * 4), 96);
        long t = Math.max(0, d.getLong("due" + i) - server);
        mid(
            t == 0 && pets(d).size() >= 1200 ? "Collection pleine" : titles[type] + "  × " + q,
            x,
            298,
            124,
            11,
            TEXT);
        mid(
            String.format(Locale.ROOT, "00:%02d:%02d", t / 60000, t / 1000 % 60),
            x,
            318,
            117,
            14,
            GOLD);
        meter(
            x - 58,
            336,
            116,
            (int) Math.max(0, Wardrobe.delay(d, i) - t),
            Wardrobe.delay(d, i),
            "");
      } else {
        mid(Wardrobe.unlocked(d, i) ? "+" : "×", x, 238, 93, 38, LILAC);
        mid(
            Wardrobe.unlocked(d, i) ? "Disponible" : "Verrouillé • " + Wardrobe.price(i) + " $",
            x,
            309,
            122,
            12,
            TEXT);
      }
      hit(x - 80, 147, 160, 249, () -> cell = k);
    }
    pane(764, 54, 189, 257);
    left("Types d’œufs", 777, 73, 160, 13, TEXT);
    for (int i = 0; i < 7; i++) {
      int k = i, y = 88 + i * 31;
      if (i == eggIndex) box(770, y, 176, 29, LILAC, 0xff572480, 0xff302049);
      icon(k, 774, y + 1, 26);
      left(titles[k], 808, y + 15, 101, 11, TEXT);
      mid("×" + stock[k], 924, y + 15, 40, 10, GOLD);
      hit(770, y, 175, 29, () -> eggIndex = k);
    }
    pane(764, 316, 189, 205);
    left("Taux d’obtention", 776, 337, 163, 13, TEXT);
    int min = eggIndex == 6 ? 6 : eggIndex == 5 ? 3 : eggIndex == 4 ? 4 : 0, sum = 0;
    for (int i = min; i < 7; i++) sum += weights[i];
    for (int i = 0; i < 7; i++) {
      left(rarity[i], 778, 364 + i * 22, 100, 10, colors[i]);
      mid(
          i < min ? "—" : String.format(Locale.FRANCE, "%.2f %%", 100d * weights[i] / sum),
          914,
          364 + i * 22,
          63,
          10,
          TEXT);
    }
    pane(7, 410, 748, 113);
    left("Mes œufs", 20, 429, 121, 12, TEXT);
    for (int i = 0; i < 7; i++) {
      int k = i, x = 18 + 54 * i;
      button("", x, 451, 50, 59, i == eggIndex, () -> eggIndex = k);
      icon(k, x + 6, 454, 38);
      mid("×" + stock[i], x + 25, 501, 47, 10, TEXT);
    }
    for (int i = 0; i < 3; i++) {
      int n = new int[] {1, 3, 10}[i];
      button("×" + n, 406 + 55 * i, 421, 49, 29, batch == n, () -> batch = n);
    }
    button("Historique", 585, 421, 155, 29, false, () -> go(8));
    boolean full = d.getInt("queue" + cell) > 0;
    button(
        !owned
            ? "Acheter • " + Wardrobe.price(cell) + " $"
            : full ? "Occupé" : "Incuber • " + (cell + 1),
        406,
        464,
        139,
        44,
        !full,
        () -> {
          if (!owned) send("buyCell", cell, 1, "");
          else if (!full) send("incubate", cell, batch, "" + eggIndex);
        });
    button(
        full ? "Éclore le prochain" : "Éclosion instantanée",
        552,
        464,
        188,
        44,
        false,
        () -> {
          if (full) {
            eggIndex = d.getInt("kind" + cell);
            send("instant", cell, 0, "");
          } else send("hatch", eggIndex, batch, "");
        });
  }
}
