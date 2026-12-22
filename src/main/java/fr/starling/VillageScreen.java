package fr.starling;

import static fr.starling.VillageData.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

final class VillageScreen extends Screen {
  static final ResourceLocation PORTRAITS = art("people"),
      SCENES = art("scenes"),
      LORDS = art("bosses"),
      STAGE_ART = art("stages");

  static ResourceLocation art(String id) {
    return new ResourceLocation("starling", "textures/gui/village/" + id + ".png");
  }

  static final int GOLD = 0xffffd475,
      CREAM = 0xffffefdc,
      PINK = 0xffef9eff,
      GREEN = 0xff98ef97,
      MUTED = 0xffbdacc7;
  static final int[] ACCENT = {0xff77e582, 0xffff8a56, 0xff75cdff, 0xffdc83ff};
  static final String[] TABS = {
    "Vue d’ensemble",
    "Bâtiments",
    "Habitants",
    "Ressources",
    "Quêtes",
    "Défenses",
    "Magie",
    "Commerce",
    "Recherches",
    "Évolution"
  };
  static final Item[] ICON = {
    Items.BELL,
    Items.IRON_AXE,
    Items.PLAYER_HEAD,
    Items.CHEST,
    Items.WRITABLE_BOOK,
    Items.SHIELD,
    Items.AMETHYST_SHARD,
    Items.GOLD_INGOT,
    Items.ENCHANTED_BOOK,
    Items.GOLDEN_HELMET
  };
  static final Item[] STATS = {
    Items.TOTEM_OF_UNDYING,
    Items.GOLD_INGOT,
    Items.APPLE,
    Items.WHEAT,
    Items.SHIELD,
    Items.AMETHYST_SHARD
  };
  static final Item[] TECHICON = {
    Items.WATER_BUCKET,
    Items.HAY_BLOCK,
    Items.LEATHER,
    Items.GLASS,
    Items.GLOW_BERRIES,
    Items.IRON_HOE,
    Items.STONE_BRICKS,
    Items.SHIELD,
    Items.DIAMOND_SWORD,
    Items.CROSSBOW,
    Items.IRON_BLOCK,
    Items.ANVIL,
    Items.CHEST,
    Items.COMPASS,
    Items.GOLD_BLOCK,
    Items.MAP,
    Items.GOLD_INGOT,
    Items.ENDER_CHEST,
    Items.POTION,
    Items.AMETHYST_CLUSTER,
    Items.PRISMARINE_SHARD,
    Items.BOOKSHELF,
    Items.END_CRYSTAL,
    Items.ENDER_EYE
  };

  record Hit(int x, int y, int w, int h, Runnable fn) {}

  final List<Hit> hits = new ArrayList<>();
  CompoundTag data;
  GuiGraphics g;
  float zoom, ox, oy;
  int mx, my, stage, tab, page, person, selected, preview, amount = 1, ticks;
  int[] ranks, stock, skills;
  boolean waiting;
  long last;
  String message = "";
  int feedback;

  VillageScreen(CompoundTag n) {
    super(Component.literal("Gestion du village"));
    update(n);
    person = Math.max(0, n.getInt("Actor"));
    if (person > 0) tab = 10;
    preview = stage;
  }

  void update(CompoundTag n) {
    data = n;
    stage = n.getInt("Village");
    ranks = n.getIntArray("Ranks");
    stock = n.getIntArray("Stock");
    skills = n.getIntArray("Skills");
    if (!n.getString("Message").isBlank()) {
      message = n.getString("Message");
      feedback = 100;
    }
    waiting = false;
  }

  static void receive(CompoundTag n) {
    var mc = Minecraft.getInstance();
    if (n.getLong("previous") == 0) mc.setScreen(new VillageScreen(n));
    else if (mc.screen instanceof VillageScreen s
        && s.data.getLong("session") == n.getLong("previous")) s.update(n);
  }

  int v(String key) {
    return data.getInt(key);
  }

  boolean known(int i) {
    return (v("Tech") & (1 << i)) != 0;
  }

  boolean active(int i) {
    return i < 2 || ranks[PEOPLE[i].post()] > 0;
  }

  public boolean isPauseScreen() {
    return false;
  }

  public void tick() {
    if (!BlockPos.of(data.getLong("Origin")).closerToCenterThan(minecraft.player.position(), 7)
        || !minecraft.player.isAlive()) {
      onClose();
      return;
    }
    if (feedback > 0) feedback--;
    if (++ticks % 40 == 0 && !waiting) send("refresh", 0, 0);
  }

  void send(String op, int i, int q) {
    long now = net.minecraft.Util.getMillis();
    if (waiting || now - last < 280) return;
    if (!op.equals("refresh")) last = now;
    waiting = true;
    Network.NET.sendToServer(new Network.Request(data.getLong("session"), op, i, q, ""));
  }

  public void onClose() {
    Network.NET.sendToServer(new Network.Request(data.getLong("session"), "close", 0, 0, ""));
    super.onClose();
  }

  boolean over(int x, int y, int w, int h) {
    return mx >= x && my >= y && mx < x + w && my < y + h;
  }

  public boolean mouseClicked(double x, double y, int button) {
    if (button == 1) {
      go(0);
      return true;
    }
    if (button != 0) return false;
    mx = (int) ((x - ox) / zoom);
    my = (int) ((y - oy) / zoom);
    for (var hit : hits)
      if (over(hit.x, hit.y, hit.w, hit.h)) {
        hit.fn.run();
        return true;
      }
    return false;
  }

  void go(int id) {
    tab = id;
    page = 0;
    feedback = 0;
    preview = stage;
    selected = 0;
  }

  void box(int x, int y, int w, int h, int edge, boolean lit) {
    g.fill(x + 2, y, x + w - 2, y + h, 0xff160a1d);
    g.fill(x, y + 2, x + w, y + h - 2, 0xff190e23);
    g.fill(x + 3, y + 1, x + w - 3, y + h - 1, edge);
    g.fill(x + 1, y + 3, x + w - 1, y + h - 3, edge);
    g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xff542949);
    g.fillGradient(
        x + 3,
        y + 3,
        x + w - 3,
        y + h - 3,
        lit ? 0xff8125aa : 0xff321932,
        lit ? 0xff340f56 : 0xff130f21);
    g.fill(x + 4, y + 3, x + w - 4, y + 4, lit ? 0xfffdacff : 0x50ffdf9a);
  }

  void panel(int x, int y, int w, int h) {
    box(x, y, w, h, 0xffbc8046, false);
  }

  void text(String s, int x, int y, int room, float size, int color) {
    float scale = Math.min(size, room / (float) Math.max(1, font.width(s)));
    g.pose().pushPose();
    g.pose().translate(x, y, 0);
    g.pose().scale(scale, scale, 1);
    g.drawString(font, s, -font.width(s) / 2, -4, color);
    g.pose().popPose();
  }

  void label(String s, int x, int y, int w) {
    text(s, x, y, w, 1.08f, CREAM);
  }

  void title(String s, int x, int y, int w) {
    text(s, x, y, w, 1.35f, GOLD);
  }

  void icon(Item item, int x, int y) {
    g.renderItem(new ItemStack(item), x - 8, y - 8);
  }

  void bar(int x, int y, int w, int pct, int c) {
    g.fill(x, y, x + w, y + 7, 0xff684253);
    g.fill(x + 1, y + 1, x + w - 1, y + 6, 0xff110c21);
    int end = x + 1 + (w - 2) * Town.percent(pct) / 100;
    g.fill(x + 1, y + 1, end, y + 6, c);
    g.fill(x + 1, y + 1, end, y + 2, 0x88ffffff);
  }

  void hit(int x, int y, int w, int h, Runnable fn) {
    if (fn != null) hits.add(new Hit(x, y, w, h, fn));
  }

  void button(int x, int y, int w, int h, String s, Runnable fn) {
    boolean hover = fn != null && over(x, y, w, h);
    box(x, y, w, h, fn == null ? 0xff5d4b5c : hover ? PINK : 0xffbe884d, hover);
    text(s, x + w / 2, y + h / 2, w - 9, 1.04f, fn == null ? MUTED : CREAM);
    hit(x, y, w, h, fn);
  }

  void portrait(int id, int x, int y, int w, int h) {
    g.blit(
        PORTRAITS,
        x,
        y,
        w,
        h,
        324 * (id % 5) + 5,
        324 * (id / 5) + 5,
        313,
        Math.min(313, 313 * h / w),
        1619,
        971);
  }

  void scene(int id, int x, int y, int w, int h) {
    if (w <= 92 || tab == 9 && w == 422) {
      int sw = Math.min(426, 352 * w / h), sh = Math.min(352, 426 * h / w);
      g.blit(
          STAGE_ART,
          x,
          y,
          w,
          h,
          Math.round((id % 5) * 434.4f) + (434 - sw) / 2,
          (id / 5) * 362 + (362 - sh) / 2,
          sw,
          sh,
          2172,
          724);
      return;
    }
    int i = id == 0 ? 0 : id <= 3 ? 1 : id <= 6 ? 2 : 3;
    int sw = Math.min(830, 464 * w / h), sh = Math.min(464, 830 * h / w);
    g.blit(
        SCENES,
        x,
        y,
        w,
        h,
        (i % 2) * 836 + (836 - sw) / 2,
        (i / 2) * 470 + (470 - sh) / 2,
        sw,
        sh,
        1672,
        941);
  }

  void header(String s) {
    scene(stage, 5, 5, 630, 56);
    g.fillGradient(5, 5, 635, 61, 0x44210534, 0xbb160d1e);
    for (int x : new int[] {21, 592}) {
      box(x, 0, 27, 51, GOLD, true);
      text("✦", x + 13, 26, 18, 1.8f, GOLD);
    }
    box(188, 3, 264, 37, GOLD, false);
    text("S T A R L I N G", 320, 20, 238, 2.38f, GOLD);
    box(208, 33, 224, 26, GOLD, true);
    title(s, 320, 46, 207);
    button(602, 9, 24, 21, "×", this::onClose);
    if (tab != 11) button(505, 12, 77, 20, "Objets", () -> go(11));
    if (tab != 0) button(52, 12, 74, 20, "‹ Accueil", () -> go(0));
  }

  void side() {
    panel(7, 62, 112, 277);
    for (int i = 0; i < 10; i++) {
      int id = i, y = 67 + 26 * i;
      boolean on = tab == i || over(12, y, 102, 25);
      box(12, y, 102, 25, on ? PINK : 0xff835552, on);
      icon(
          switch (i) {
            case 1 -> village(6);
            case 3 -> village(11);
            case 4 -> village(1);
            case 6 -> village(5);
            case 7 -> village(2);
            case 9 -> village(4);
            default -> ICON[i];
          },
          25,
          y + 12);
      text(TABS[i], 72, y + 12, 76, 1.02f, on ? GOLD : CREAM);
      hit(12, y, 102, 25, () -> go(id));
    }
  }

  public void render(GuiGraphics graphics, int mouseX, int mouseY, float dt) {
    g = graphics;
    hits.clear();
    zoom = Math.min(width / 640f, height / 360f);
    ox = (width - 640 * zoom) / 2;
    oy = (height - 360 * zoom) / 2;
    mx = (int) ((mouseX - ox) / zoom);
    my = (int) ((mouseY - oy) / zoom);
    g.fill(0, 0, width, height, 0xdb0d0815);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(zoom, zoom, 1);
    box(0, 0, 640, 360, GOLD, false);
    header(
        switch (tab) {
          case 2 -> "Les 15 PNJ du village";
          case 5 -> "Boss du village";
          case 8 -> "Arbre de technologies";
          case 9 -> "Évolution du village";
          case 12 -> "Production";
          case 11 -> "Objets du village";
          case 10 -> PEOPLE[person].name();
          default -> "Gestion du village";
        });
    if (tab != 2 && tab != 5 && tab != 8 && tab != 9 && tab != 10 && tab != 11) side();
    switch (tab) {
      case 0 -> overview();
      case 1 -> buildings();
      case 2 -> roster();
      case 3, 7 -> stock();
      case 4 -> quests();
      case 5 -> defence();
      case 6 -> magic();
      case 8 -> tech();
      case 9 -> evolution();
      case 10 -> dialog();
      case 11 -> items();
      case 12 -> production();
    }
    String foot =
        feedback > 0
            ? message
            : !data.getString("Blocked").isEmpty()
                ? data.getString("Blocked")
                : v("Job") >= 0
                    ? "Chantier • " + BUILD[v("Job")] + "   " + v("Cursor") + " / " + v("Steps")
                    : v("Study") >= 0
                        ? RESEARCH[v("Study")] + "   " + v("Seconds") + " s"
                        : stage == 0
                            ? "Aldric • Livre 4 planches dans Quêtes, puis dépose 8 planches et 8"
                                  + " pierres pour la mairie."
                            : "Trésorerie • "
                                + v("Coins")
                                + " pièces     ✦     Village • "
                                + v("XP")
                                + " XP     ✦     "
                                + (data.getBoolean("Day") ? "Jour" : "Nuit");
    text(foot, 320, 347, 605, 1, feedback > 0 ? PINK : GOLD);
    g.pose().popPose();
  }

  static Item village(int index) {
    return Mill.item(MillLoot.ITEMS.get(MillLoot.VILLAGE + index));
  }

  void items() {
    for (int j = 0; j < 12; j++) {
      int id = new int[] {0, 4, 5, 6, 2, 10, 8, 7, 11, 3, 1, 9}[j];
      int x = 13 + 103 * (j % 6), y = 76 + 122 * (j / 6);
      boolean hover = over(x, y, 100, 115);
      box(x, y, 100, 115, hover ? PINK : GOLD, hover);
      var stack = new ItemStack(village(id));
      g.pose().pushPose();
      g.pose().translate(x + 10, y + 6, 0);
      g.pose().scale(5, 5, 1);
      g.renderItem(stack, 0, 0);
      g.pose().popPose();
      box(x + 1, y + 88, 98, 25, GOLD, false);
      text(stack.getHoverName().getString(), x + 50, y + 100, 90, 1.15f, CREAM);
      if (hover) {
        var lines = new ArrayList<Component>();
        stack.getItem().appendHoverText(stack, minecraft.level, lines, TooltipFlag.NORMAL);
        label(lines.get(0).getString(), 320, 326, 585);
      }
    }
    if (!over(10, 76, 620, 237))
      label("Survole un objet pour découvrir son usage. Recettes dans /craft.", 320, 326, 580);
  }

  void production() {
    int rate = Town.productivity(v("Happiness"));
    int perHour = ranks[2] == 0 ? 0 : 8 << ranks[2];
    panel(124, 64, 505, 114);
    title("Moulin d’Elwyn  •  Rang " + ranks[2] + " / 5", 374, 79, 448);
    icon(Items.WHEAT, 153, 112);
    icon(Mill.item("wheat_flour"), 600, 112);
    label(
        data.getString("MillStatus")
            + "   •   "
            + perHour
            + " farines/h de base   •   Rendement "
            + rate
            + " %",
        376,
        100,
        396);
    bar(181, 112, 388, v("Flour") / 3600, PINK);
    label(
        "Blé • "
            + stock[2]
            + "      Farine • "
            + stock[3]
            + "      Farine enchantée • "
            + stock[9]
            + "      Mana • "
            + v("Mana"),
        377,
        136,
        469);
    text(
        "Un blé par tour. Dès le rang IV, prévois 2 mana. Au rang V, 1 chance sur 8 de farine"
            + " enchantée.",
        377,
        158,
        476,
        1,
        GOLD);
    panel(124, 183, 505, 81);
    title("Boulangerie  •  Rang " + ranks[3] + " / 5", 377, 197, 433);
    label("Deux farines par pain • " + stock[4] + " pains disponibles", 377, 216, 447);
    button(
        233,
        231,
        275,
        25,
        data.getBoolean("BakeryPaused") ? "Reprendre la cuisson" : "Suspendre la cuisson",
        ranks[3] > 0 ? () -> send("bakery", 0, 0) : null);
    panel(124, 269, 505, 67);
    label(
        "Ferme "
            + ranks[4]
            + "   •   Scierie "
            + ranks[5]
            + "   •   Carrière "
            + ranks[6]
            + "   •   Mine "
            + ranks[7]
            + "   •   Jardin "
            + ranks[27],
        377,
        284,
        469);
    button(165, 300, 196, 26, "Gérer les réserves", () -> go(3));
    button(375, 300, 201, 26, "Améliorer les bâtiments", () -> go(1));
  }

  void overview() {
    panel(123, 62, 330, 132);
    scene(stage, 127, 66, 322, 95);
    box(151, 61, 274, 24, GOLD, false);
    title("Niveau " + (stage + 1) + "  •  " + STAGES[stage], 288, 73, 262);
    int goal = XP[Math.min(9, stage + 1)];
    label("XP du village     " + v("XP") + " / " + goal, 287, 170, 290);
    bar(138, 180, 302, (int) (100L * v("XP") / goal), 0xffca53ed);
    String[] names = {"Population", "Trésorerie", "Bonheur", "Nourriture", "Défense", "Mana"};
    String[] values = {
      v("Population") + " / " + v("Capacity"),
      "" + v("Coins"),
      v("Happiness") + " %",
      "" + (stock[2] + stock[4] * 4),
      data.getIntArray("Mood")[2] + " %",
      v("Mana") + " / " + v("MaxMana")
    };
    for (int i = 0; i < 6; i++) {
      int x = 123 + 110 * (i % 3), y = 196 + 37 * (i / 3);
      panel(x, y, 109, 36);
      icon(
          switch (i) {
            case 1 -> village(2);
            case 2 -> village(10);
            case 5 -> village(5);
            default -> STATS[i];
          },
          x + 16,
          y + 18);
      label(names[i], x + 66, y + 11, 76);
      title(values[i], x + 66, y + 24, 75);
    }
    panel(123, 271, 330, 68);
    title("Actions rapides", 288, 281, 200);
    String[] quick = {"Construire", "Améliorer", "Recruter", "Produire", "Recherche", "Évoluer"};
    for (int i = 0; i < 6; i++) {
      int id = i, x = 128 + i * 53, dest = new int[] {1, 1, 2, 12, 8, 9}[i];
      box(x, 290, 53, 44, over(x, 290, 53, 44) ? PINK : GOLD, i == 5 || over(x, 290, 53, 44));
      icon(
          switch (i) {
            case 0 -> village(0);
            case 1 -> village(9);
            case 2 -> village(1);
            case 3 -> Items.WHEAT;
            case 5 -> village(4);
            default -> ICON[dest];
          },
          x + 26,
          304);
      label(quick[i], x + 26, 324, 46);
      hit(
          x,
          290,
          53,
          44,
          () -> {
            go(dest);
            if (id == 1) {
              for (int j = 0; j < 30; j++)
                if (ranks[j] > 0 && ranks[j] < 5) {
                  page = j / 10;
                  break;
                }
            }
          });
    }
    panel(456, 62, 177, 133);
    title("Évolution du village", 544, 74, 160);
    for (int i = 0; i < 5; i++) {
      int id = Math.min(5, stage) + i, y = 84 + 21 * i;
      box(461, y, 167, 21, id == stage ? PINK : 0xff956241, id == stage);
      scene(id, 465, y + 3, 35, 15);
      text((id + 1) + " • " + STAGES[id], 563, y + 10, 118, 1, id > stage ? MUTED : CREAM);
      hit(
          461,
          y,
          167,
          21,
          () -> {
            go(9);
            preview = id;
          });
    }
    panel(456, 198, 177, 141);
    title("Bonheur des habitants", 544, 211, 162);
    for (int i = 0; i < 6; i++) {
      int y = 230 + i * 18, pct = data.getIntArray("Mood")[i];
      label(MOOD[i], 499, y, 70);
      bar(537, y - 4, 57, pct, pct > 70 ? GREEN : GOLD);
      label(pct + " %", 610, y, 31);
    }
  }

  void buildings() {
    title("Chantiers    •    " + (page + 1) + " / 3", 372, 75, 285);
    button(125, 65, 56, 21, "‹", () -> page = (page + 2) % 3);
    button(573, 65, 56, 21, "›", () -> page = (page + 1) % 3);
    for (int i = 0; i < 10; i++) {
      int id = page * 10 + i, rank = ranks[id], y = 90 + 24 * i;
      panel(124, y, 507, 24);
      text(BUILD[id] + "  " + rank + "/5", 181, y + 12, 102, 1, GOLD);
      label(USE[id], 348, y + 12, 218);
      String b =
          rank >= 5
              ? "Max."
              : OPEN[id] > stage + 1
                  ? "Village " + OPEN[id]
                  : rank == 0 && id > 0
                      ? "Chantier offert"
                      : rank > stage ? "Niveau suivant" : "Bois + pierre • " + (rank + 1) * 8;
      button(
          462,
          y,
          105,
          24,
          b,
          rank <= stage
                  && rank < 5
                  && OPEN[id] <= stage + 1
                  && v("Job") < 0
                  && (id == 0 || rank > 0)
              ? () -> send("build", id, 0)
              : null);
      if (rank > 0 && List.of(8, 11, 14, 16, 17, 20, 21, 22, 23, 24, 25, 28).contains(id))
        button(
            568,
            y,
            62,
            24,
            "Service",
            () -> {
              go(6);
              selected = id;
            });
    }
  }

  void roster() {
    for (int i = 0; i < 15; i++) {
      int id = i, x = 15 + i % 5 * 122, y = 62 + i / 5 * 85;
      box(x, y, 119, 84, over(x, y, 119, 84) ? PINK : GOLD, false);
      scene(stage, x + 4, y + 4, 111, 59);
      portrait(id, x + 23, y + 4, 73, 59);
      if (!active(i)) g.fill(x + 4, y + 4, x + 115, y + 63, 0x9812071d);
      box(x + 11, y + 51, 97, 18, GOLD, over(x, y, 119, 84));
      text(PEOPLE[i].name(), x + 59, y + 60, 85, 1.1f, GOLD);
      text(PEOPLE[i].role(), x + 59, y + 75, 106, 1, active(i) ? CREAM : MUTED);
      hit(
          x,
          y,
          119,
          84,
          () -> {
            person = id;
            go(10);
          });
    }
    button(
        126,
        318,
        188,
        21,
        "Recruter • Auberge",
        ranks[11] > 0 ? () -> send("service", 11, 0) : null);
    button(
        323,
        318,
        188,
        21,
        "Soldats • Caserne",
        ranks[14] > 0 ? () -> send("service", 14, 0) : null);
  }

  void dialog() {
    var npc = PEOPLE[person];
    panel(22, 70, 249, 258);
    portrait(person, 27, 75, 239, 239);
    box(53, 296, 187, 27, GOLD, true);
    title(npc.role(), 146, 309, 172);
    panel(279, 70, 339, 258);
    title(npc.name() + "  •  " + npc.trait(), 448, 91, 300);
    label(npc.story(), 448, 113, 313);
    text(
        person == 0 && stage > 0
            ? "Nos habitants comptent sur toi pour développer " + STAGES[stage] + "."
            : npc.tip(),
        448,
        132,
        315,
        1.05f,
        PINK);
    label(
        "Poste • " + BUILD[npc.post()] + "    |    Compétence " + skills[person] + " / 100",
        448,
        155,
        305);
    String service =
        !active(person)
            ? "En attente"
            : person < 2 || person == 6 || data.getBoolean("Day") ? "En service" : "Au repos";
    label(
        service
            + "    •    "
            + (OPEN[npc.post()] > 6 ? "Légendaire" : OPEN[npc.post()] > 3 ? "Rare" : "Commun"),
        448,
        171,
        301);
    int count = 4 + data.getIntArray("Contracts")[person] % 5;
    icon(npc.request(), 302, 199);
    button(
        316,
        185,
        286,
        27,
        "Livrer "
            + count
            + " × "
            + npc.request().getDescription().getString()
            + "   •   +"
            + (stage + 1) * 100
            + " XP",
        active(person) ? () -> send("quest", person, 0) : null);
    icon(npc.gift(), 302, 231);
    button(
        316,
        218,
        286,
        27,
        npc.gift().getDescription().getString()
            + " × "
            + (1 + skills[person] / 30)
            + "  •  50 pièces   |   Stock "
            + data.getIntArray("Supply")[person],
        active(person) && stage > 0 ? () -> send("exchange", person, 0) : null);
    label("Contrats remplis • " + data.getIntArray("Contracts")[person], 448, 263, 301);
    button(295, 286, 150, 26, "‹ Habitants", () -> go(2));
    button(
        450,
        286,
        153,
        26,
        "Voir son bâtiment",
        () -> {
          go(1);
          page = npc.post() / 10;
        });
  }

  void stock() {
    boolean market = tab == 7;
    title(
        market ? "Marché  •  Lots de huit" : "Ressources  •  " + v("Storage") + " par réserve",
        276,
        75,
        275);
    if (!market)
      button(
          439,
          64,
          185,
          21,
          "Quantité  × " + amount,
          () -> amount = amount == 1 ? 8 : amount == 8 ? 32 : 1);
    else
      label(ranks[12] == 0 ? "Disponible au niveau 4" : "Dorian • Place du marché", 522, 75, 184);
    for (int i = 0; i < 10; i++) {
      int id = i, y = 88 + i * 20;
      panel(124, y, 505, 20);
      g.renderItem(stack(i), 135, y + 2);
      text(RESOURCE[i], 220, y + 10, 126, 1, GOLD);
      label("" + stock[i], 301, y + 10, 46);
      if (market) {
        button(
            339,
            y,
            137,
            20,
            "Acheter • " + PRICES[i] * (known(13) ? 12 : 16),
            ranks[12] > 0 && i != 9 ? () -> send("buy", id, 8) : null);
        button(
            477,
            y,
            148,
            20,
            "Vendre • " + PRICES[i] * (known(12) ? 10 : 8),
            ranks[12] > 0 && stock[i] >= 8 ? () -> send("sell", id, 8) : null);
      } else {
        button(339, y, 137, 20, "Déposer", i == 9 ? null : () -> send("deposit", id, amount));
        button(
            477,
            y,
            148,
            20,
            "Retirer",
            stock[i] >= amount ? () -> send("withdraw", id, amount) : null);
      }
    }
    label(
        "Solde • " + data.getLong("Wallet") + " $    |    Trésorerie • " + v("Coins") + " pièces",
        372,
        298,
        464);
    for (int i = 0; i < 3; i++) {
      int q = new int[] {250, 1000, 10000}[i];
      button(124 + i * 92, 308, 90, 25, "Verser " + q, () -> send("fund", 0, q));
    }
    button(404, 308, 103, 25, "Retirer 250", ranks[13] > 0 ? () -> send("cash", 0, 250) : null);
    button(
        508, 308, 121, 25, "Retirer 10 000", ranks[13] > 0 ? () -> send("cash", 0, 10000) : null);
  }

  void quests() {
    title("Contrats des habitants", 380, 76, 275);
    button(126, 65, 56, 22, "‹", () -> page = (page + 2) % 3);
    button(569, 65, 56, 22, "›", () -> page = (page + 1) % 3);
    for (int i = 0; i < 5; i++) {
      int id = page * 5 + i, y = 92 + i * 48;
      var c = PEOPLE[id];
      panel(124, y, 506, 46);
      portrait(id, 128, y + 4, 38, 38);
      text(c.name() + " • " + c.role(), 269, y + 14, 187, 1, GOLD);
      label(
          (4 + data.getIntArray("Contracts")[id] % 5)
              + " × "
              + c.request().getDescription().getString(),
          269,
          y + 31,
          183);
      icon(c.request(), 369, y + 22);
      label("+" + 100 * (stage + 1) + " XP", 421, y + 14, 75);
      label("+" + 300 * (stage + 1) + " pièces", 421, y + 31, 75);
      button(
          468,
          y + 11,
          76,
          25,
          "Parler",
          () -> {
            go(10);
            person = id;
          });
      button(545, y + 11, 80, 25, "Livrer", active(id) ? () -> send("quest", id, 0) : null);
    }
  }

  void magic() {
    int[] list = {8, 11, 14, 16, 17, 20, 21, 22, 23, 24, 25, 28};
    String[] fees = {
      "8 fers",
      "100 pièces + 1 pain",
      "100 pièces + 1 pain",
      "500 pièces",
      "2 herbes + 1 eau",
      "20 mana",
      "8 cristaux + 100 mana",
      "5 pains" + (stage == 9 ? " + 100 mana" : ""),
      "1 herbe",
      "4 cristaux + 100 mana",
      "Vers le lit • " + (known(23) ? 0 : 60 - ranks[25] * 10) + " mana",
      "1 000 pièces"
    };
    if (selected == 0) selected = 17;
    title("Services et magie", 377, 76, 295);
    for (int i = 0; i < list.length; i++) {
      int id = list[i], x = 125 + (i % 3) * 169, y = 90 + (i / 3) * 36;
      box(x, y, 167, 34, selected == id ? PINK : GOLD, selected == id || over(x, y, 167, 34));
      label(BUILD[id] + "  " + ranks[id] + "/5", x + 83, y + 10, 155);
      text(fees[i], x + 83, y + 23, 152, .9f, GOLD);
      hit(x, y, 167, 34, () -> selected = id);
    }
    panel(125, 238, 505, 96);
    title(BUILD[selected], 377, 253, 330);
    label(USE[selected], 377, 271, 460);
    String info =
        selected == 22 && v("Expedition") > 0
            ? "Retour dans " + v("Expedition") + " s"
            : selected == 28
                ? "Traités • " + v("Treaty")
                : "Mana • "
                    + v("Mana")
                    + "    |    Vivres • "
                    + stock[4]
                    + "    |    Cristaux • "
                    + stock[8];
    text(info, 377, 286, 460, 1, PINK);
    button(
        211,
        300,
        160,
        25,
        selected == 8 ? "Forger une épée" : "Confirmer",
        ranks[selected] > 0 ? () -> send("service", selected, 0) : null);
    button(
        375,
        300,
        161,
        25,
        selected == 8 ? "Forger un plastron" : "Ressources",
        selected == 8 ? (ranks[8] > 0 ? () -> send("service", 8, 1) : null) : () -> go(3));
  }

  void defence() {
    for (int i = 0; i < 4; i++) {
      int id = i, x = 9 + i * 156;
      box(x, 65, 154, 229, ACCENT[(i + 1) % 4], false);
      title(BOSS[i], x + 77, 79, 144);
      label(TITLE[i], x + 77, 92, 145);
      g.blit(LORDS, x + 5, 101, 144, 141, 418 * i + 3, 168, 410, 407, 1672, 941);
      text(
          "Niv. " + DANGER[i] + "  •  " + ((v("Wins") >> i & 1) == 1 ? "Vaincu" : "Siège"),
          x + 77,
          253,
          140,
          1,
          GOLD);
      button(
          x + 10,
          263,
          134,
          25,
          "Défier",
          stage + 1 >= DANGER[i] ? () -> send("boss", id, 0) : null);
    }
    label(
        "Soldats • "
            + v("Guards")
            + "     Prisonniers • "
            + v("Prisoners")
            + "     Défense • "
            + data.getIntArray("Mood")[2]
            + " %",
        320,
        304,
        580);
    button(195, 315, 121, 22, "Recruter", ranks[14] > 0 ? () -> send("service", 14, 0) : null);
    button(
        322,
        315,
        121,
        22,
        "Fortifications",
        () -> {
          go(8);
          selected = 6;
        });
  }

  void tech() {
    title("Cœur du village", 320, 72, 285);
    for (int i = 0; i < 4; i++) {
      int x = 9 + 156 * i;
      g.fill(x + 77, 82, x + 79, 254, ACCENT[i]);
      g.fill(86, 81, 555, 83, GOLD);
      box(x, 87, 154, 24, ACCENT[i], false);
      text(BRANCH[i], x + 77, 99, 144, 1.15f, ACCENT[i]);
      for (int j = 0; j < 6; j++) {
        int id = i * 6 + j, l = x + (j % 2) * 77, y = 117 + (j / 2) * 49;
        if (j < 4) g.fill(l + 37, y + 42, l + 39, y + 49, ACCENT[i]);
        boolean sel = id == selected || over(l, y, 76, 43);
        box(l, y, 76, 43, sel ? GOLD : known(id) ? GREEN : ACCENT[i], sel);
        icon(TECHICON[id], l + 38, y + 15);
        text(RESEARCH[id], l + 38, y + 32, 69, .89f, known(id) ? GREEN : CREAM);
        hit(l, y, 76, 43, () -> selected = id);
      }
    }
    panel(11, 264, 618, 49);
    int cost = 6 + selected % 6 / 2 * 6;
    title(RESEARCH[selected], 135, 278, 225);
    label(EFFECT[selected], 135, 298, 228);
    int duration =
        Math.max(10, (60 + 30 * (selected % 6 / 2)) / (1 + ranks[19]) / (known(21) ? 2 : 1));
    label(PEOPLE[EXPERT[selected / 6]].name() + " • " + duration + " s", 372, 279, 205);
    label(
        cost
            + " pierres • "
            + cost * 20
            + " pièces"
            + (selected >= 18 ? " • " + cost + " mana" : ""),
        372,
        298,
        225);
    button(
        497,
        274,
        124,
        29,
        known(selected) ? "Acquis" : v("Study") == selected ? v("Seconds") + " s" : "Rechercher",
        known(selected) || v("Study") >= 0 ? null : () -> send("study", selected, 0));
    progress(80, 318);
  }

  void progress(int x, int y) {
    for (int i = 0; i < 10; i++) {
      int id = i;
      box(x + i * 48, y, 46, 19, stage >= i ? PINK : 0xff937455, stage >= i);
      label("" + (i + 1), x + i * 48 + 23, y + 9, 36);
      hit(
          x + i * 48,
          y,
          46,
          19,
          () -> {
            go(9);
            preview = id;
          });
    }
  }

  void evolution() {
    panel(10, 63, 430, 245);
    scene(preview, 14, 67, 422, 237);
    box(21, 74, 236, 36, GOLD, false);
    title("Niveau " + (preview + 1) + " • " + STAGES[preview], 139, 92, 220);
    var list = new ArrayList<String>();
    for (int i = 0; i < 30; i++) if (OPEN[i] == preview + 1) list.add(BUILD[i]);
    int h = 43 + list.size() * 14;
    panel(21, 122, 158, h);
    label("Capacité • " + CAP[preview], 100, 136, 143);
    for (int i = 0; i < list.size(); i++) text("+ " + list.get(i), 100, 152 + 14 * i, 142, 1, GOLD);
    text(
        XP[preview] + " XP   •   " + COST[preview] + " pièces",
        100,
        122 + h - 12,
        145,
        .96f,
        CREAM);
    button(
        188,
        266,
        233,
        27,
        stage == 9
            ? "Royaume légendaire"
            : "Évoluer • "
                + XP[Math.min(stage + 1, 9)]
                + " XP et "
                + COST[Math.min(stage + 1, 9)]
                + " pièces",
        stage < 9 ? () -> send("evolve", 0, 0) : null);
    for (int i = 0; i < 10; i++) {
      int id = i, x = 444 + (i % 2) * 93, y = 63 + i / 2 * 49;
      box(x, y, 92, 48, preview == i ? PINK : GOLD, preview == i);
      scene(i, x + 4, y + 4, 84, 29);
      text((i + 1) + " • " + STAGES[i], x + 46, y + 39, 84, .95f, preview == i ? PINK : CREAM);
      hit(x, y, 92, 48, () -> preview = id);
    }
    progress(80, 317);
  }
}
