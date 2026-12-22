package fr.starling;

import static fr.starling.Crates.*;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;

class CrateScreen extends PetScreen {
  static final int[] hue = {
    0xffddd6ce, 0xff55bdff, 0xffd06eff, 0xffffbf37, 0xffff5946, 0xff5dfff9, 0xffff7667, 0xffff9439
  };
  static final String[] nav = {
    "Caisses", "Récompenses", "Collection", "Statistiques", "Historique", "Boutique", "Contrats"
  };
  int t = 3, section, sel, filterKind;
  long credits;
  boolean sounded;

  CrateScreen(CompoundTag v) {
    super(v);
    section =
        switch (v.getString("route")) {
          case "shop" -> 5;
          case "jobs" -> 6;
          default -> 0;
        };
    read(v);
  }

  static void show(CompoundTag v) {
    var mc = Minecraft.getInstance();
    if (mc.screen instanceof CrateScreen c && c.token == v.getLong("session")) c.read(v);
    else if (!v.getString("route").isEmpty()) mc.setScreen(new CrateScreen(v));
  }

  void read(CompoundTag v) {
    waiting = false;
    d = v.getCompound("book");
    credits = v.getLong("credits");
    money = v.getLong("money");
    msg = v.getString("msg");
    noticeUntil = System.currentTimeMillis() + 3600;
    wins = v.getIntArray("wins");
    if (wins.length > 0) {
      t = v.getInt("type");
      sequence.begin(wins.length, d.getBoolean("fast"));
      sounded = false;
      page = 0;
    }
  }

  boolean dossier;

  public boolean keyPressed(int key, int scan, int mods) {
    if (dossier && key == 256) {
      dossier = false;
      return true;
    }
    return super.keyPressed(key, scan, mods);
  }

  void frostPane(int y, int h, String title) {
    box(494, y, 456, h, 0xff717994, 0xf20a0f1b, 0xed070b13);
    left(title, 513, y + 20, 375, 18, TEXT);
  }

  void statue(int index, int x, int y, float scale, float angle) {
    var pose = g.pose();
    g.flush();
    pose.pushPose();
    pose.translate(x, y, 380);
    pose.scale(scale, -scale, -scale);
    pose.mulPose(Axis.XP.rotationDegrees(index == 0 ? -4 : -12));
    pose.mulPose(Axis.YP.rotationDegrees(angle));
    com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
    var vertex =
        g.bufferSource()
            .getBuffer(
                net.minecraft.client.renderer.RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    if (index == 0)
      for (var part : SantaRenderer.parts)
        CompanionRenderer.draw(part, 0, 0, 0, pose, vertex, 15728880);
    else CompanionRenderer.draw(SantaRenderer.shapes[index], 0, 0, 0, pose, vertex, 15728880);
    RenderSystem.setShaderColor(1.32f, 1.32f, 1.35f, 1);
    g.flush();
    RenderSystem.setShaderColor(1, 1, 1, 1);
    pose.popPose();
  }

  void bossCard() {
    pic("gui/frost", -23, 0, 540, 540);
    g.fillGradient(487, 0, 960, 540, 0xff10182c, 0xff18243b);
    box(54, 10, 384, 50, 0xff7985a6, 0xf1060b17, 0xe7080e1c);
    draw(Crates.item("santa_hat"), 88, 34, 41, false);
    mid("Boss • Père Noël", 264, 35, 297, 25, TEXT);
    box(49, 491, 396, 32, 0xff7785a6, 0xf5090e22, 0xde0b1224);
    mid("Survole le Père Noël pour le faire pivoter", 247, 507, 378, 12, TEXT);
    statue(0, 231, 467, 5.1f, inside(0, 62, 487, 423) ? (mx - 243) * .79f : -32f);
    frostPane(8, 106, "Informations");
    b("×", 911, 15, 29, 27, false, () -> dossier = false);
    left("♥   1 000 PV", 515, 55, 147, 14, 0xffff8c87);
    left("Dégâts de mêlée   15 à 24", 681, 55, 243, 13, TEXT);
    left("Réduction des dégâts ordinaires   80 %", 515, 78, 413, 12, 0xffc7e1ff);
    left("Événement de Noël   •   Invocation avec l’œuf du Père Noël", 515, 97, 414, 11, TEXT);
    frostPane(120, 147, "Phases du combat");
    for (int j = 0; j < 4; j++) {
      int y = 167 + j * 26, col = new int[] {0xff84e0ff, 0xffdca2ff, 0xffffc471, 0xffff8279}[j];
      mid("✦", 522, y, 20, 16, col);
      left(
          new String[] {"100 – 70 %", "70 – 40 %", "40 – 10 %", "10 – 0 %"}[j],
          544,
          y,
          87,
          12,
          col);
      left(
          new String[] {
                "Coups de canne et invocation de lutins.",
                "Neige et cadeaux explosifs en zone.",
                "Le boss accélère et appelle les rennes.",
                "Blizzard et pluie de cadeaux. Coups renforcés."
              }
              [j],
          642,
          y,
          289,
          12,
          TEXT);
    }
    frostPane(273, 109, "Principales attaques");
    frostPane(388, 144, "Récompenses");
    for (int i = 0; i < 5; i++) {
      int x = 542 + i * 90;
      if (i == 1 || i >= 3)
        statue(i == 1 ? 3 : i == 3 ? 2 : 1, x, 348, i == 1 ? 2.45f : i == 3 ? 1.6f : 1.04f, -25);
      else draw(Crates.item(Santa.loot[i == 0 ? 2 : 4]), x, 326, 36, false);
      mid(new String[] {"Canne", "Cadeau", "Tempête", "Rennes", "Lutins"}[i], x, 362, 81, 12, TEXT);
      draw(Crates.item(Santa.loot[i]), x, 441, 36, false);
      mid(
          new String[] {"Bonnet", "Manteau", "Canne", "Cadeau", "Essence ×12"}[i],
          x,
          476,
          81,
          11,
          TEXT);
    }
    mid("1 000 000 $   •   10 000 crédits", 722, 501, 423, 13, GOLD);
    mid("10 clés de chaque caisse et 10 œufs de chaque type", 722, 519, 417, 11, TEXT);
  }

  int sub;

  @Override
  void pic(String name, int x, int y, int w, int h) {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    super.pic(name, x, y, w, h);
    RenderSystem.disableBlend();
  }

  void art17(String n, int x, int y, int w, int h) {
    pic("gui/gold/" + n, x, y, w, h);
  }

  void legend(int i, int x, int y, int w) {
    int h = w * 29 / 160;
    art17("label" + i, x - w / 2, y - h / 2, w, h);
  }

  void sprite(boolean chest, int i, int x, int y, int w, int h) {
    boolean opened = chest && i >= 9;
    if (opened) i -= 9;
    String key = opened ? "gui/unsealed" : chest ? "gui/chests" : "gui/prizes";
    var id =
        textures.computeIfAbsent(
            key,
            k ->
                new net.minecraft.resources.ResourceLocation("starling", "textures/" + k + ".png"));
    int n = chest ? 3 : 4, u = 1254 * (i % n) / n, v = 1254 * (i / n) / n;
    if (chest && i >= 6) v -= 13;
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    g.blit(id, x, y, w, h, (float) u, (float) v, 1254 / n, 1254 / n, 1254, 1254);
    RenderSystem.disableBlend();
  }

  void chest(int i, int x, int y, int w, int h) {
    sprite(true, i, x, y, w, h);
  }

  void gem(int i, int x, int y, int s) {
    sprite(false, i, x, y, s, s);
  }

  void frame(int x, int y, int w, int h, boolean on) {
    String p =
        w > h * 5
            ? "wide"
            : w > h * 3 ? "side" : w > h * 2 ? "key" : w < h * 1.25 && h < 100 ? "tile" : "panel";
    int gap = Math.min(6, Math.max(2, h / 8));
    art17(p + (on ? 1 : 0), x - gap, y - gap, w + gap * 2, h + gap * 2);
  }

  void b(String title, int x, int y, int w, int h, boolean lit, Runnable fn) {
    frame(x, y, w, h, lit || inside(x, y, w, h));
    mid(title, x + w / 2, y + h / 2, w - 9, 13, lit ? GOLD : TEXT);
    hit(x, y, w, h, fn);
  }

  void draw(ItemStack a, int x, int y, int size, boolean rotate) {
    var p = g.pose();
    p.pushPose();
    p.translate(x, y, 0);
    if (rotate) p.mulPose(Axis.ZP.rotationDegrees((float) (4 * Math.sin(now * .002))));
    float f = size / 16f;
    p.scale(f, f, 1);
    g.renderItem(a, -8, -8);
    p.popPose();
  }

  void reward(int i, int x, int y, int s, boolean preview) {
    int k = i % 8;
    if (i >= 48) {
      draw(Crates.icon(t, i), x, y, s, preview);
      return;
    }
    if (k == 7) {
      var a = Crates.icon(t, i);
      if (a.is(Starling.items.get("santa_egg").get())) gem(11, x - s / 2, y - s / 2, s);
      else if (a.is(Starling.items.get("xmas_gift").get())) gem(14, x - s / 2, y - s / 2, s);
      else draw(a, x, y, s, preview);
      return;
    }
    if (k == 4) {
      icon(pet(t, i), x - s / 2, y - s / 2, s);
      return;
    }
    int img = k < 4 ? k : k == 5 ? 4 : 5 + (rank(i) + t) % 6;
    gem(img, x - s / 2, y - s / 2, s);
  }

  void slot(int i, int x, int y, int s) {
    boolean over = inside(x, y, s, s);
    art17("cell" + rank(i), x - 5, y - 5, s + 10, s + 10);
    if (over) art17("halo", x, y, s, s);
    reward(i, x + s / 2, y + s / 2, s * 4 / 5, false);
  }

  static final int[] DISPLAY_ORDER = {7, 4, 6, 5, 0, 1, 2, 3};

  ArrayList<Integer> available() {
    var a = new ArrayList<Integer>();
    for (int round = 0; round < 7; round++)
      for (int col : DISPLAY_ORDER) {
        int r = Math.floorMod(6 - round - col * 2, 7);
        int i = r * 8 + col;
        if (i < MillLoot.FIRST
            && visible(t, i)
            && ((section != 1 && section != 2) || filterKind == 0 || group(i) == filterKind))
          a.add(i);
      }
    if (section == 1 || section == 2) {
      int first = -1;
      for (int v : a) if (v == 48 || v % 8 == 7) first = Math.max(first, v);
      if (first >= 0) {
        a.remove((Integer) first);
        a.add(0, first);
      }
    }
    for (int i = MillLoot.FIRST; i < size(t); i++)
      if (visible(t, i)
          && ((section != 1 && section != 2) || filterKind == 0 || group(i) == filterKind))
        a.add(i);
    return a;
  }

  int group(int i) {
    if (i >= 48) return 4;
    return switch (i % 8) {
      case 0, 1, 2, 3 -> 1;
      case 4 -> 2;
      case 5 -> 3;
      default -> 4;
    };
  }

  void progress(int x, int y, int w, int n, int max) {
    g.fill(x - 1, y - 1, x + w + 1, y + 8, 0xffb98a46);
    g.fill(x, y, x + w, y + 7, 0xff150f11);
    int end = x + (w - 2) * Math.min(n, max) / max;
    if (n > 0) g.fillGradient(x + 1, y + 1, end + 1, y + 6, 0xfffff590, 0xffe99407);
  }

  void showTab(int k) {
    section = k;
    page = sel = filterKind = sub = 0;
  }

  void choose(int i) {
    t = Math.floorMod(i, 8);
    page = sel = filterKind = sub = 0;
  }

  void logo(int x, int y) {
    gem(12, x, y + 3, 45);
    art17("brand", x, y, 180, 51);
  }

  void backdrop(int x, int y, int w, int h) {
    pic("gui/keep", x, y, w, h);
    g.fill(0, 0, 960, 540, 0x68130902);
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
    g.fill(0, 0, width, height, 0xff08070b);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    if (wins.length > 0) reveal();
    else if (dossier) bossCard();
    else if (section == 1 || section == 2) catalog();
    else {
      backdrop(50, -34, 928, 561);
      art17("base", 0, 0, 960, 540);
      logo(16, 3);
      if (t == 6 || section == 5)
        b("Boss • Père Noël", 261, 13, 163, 31, t == 6, () -> dossier = true);
      int sum = 0;
      for (int i = 0; i < 8; i++) sum += d.getInt("k" + i);
      frame(554, 13, 98, 31, false);
      gem(4, 559, 14, 28);
      mid(ShopScreen.fmt(sum), 606, 29, 39, 13, TEXT);
      b("+", 625, 13, 27, 31, true, () -> showTab(5));
      frame(666, 13, 106, 31, false);
      gem(1, 667, 14, 28);
      mid(ShopScreen.fmt(credits), 733, 29, 67, 13, TEXT);
      frame(784, 13, 127, 31, false);
      gem(0, 786, 14, 29);
      mid(ShopScreen.fmt(money), 862, 29, 88, 13, TEXT);
      b("×", 924, 12, 30, 31, false, this::onClose);
      for (int k = 0; k < 6; k++) {
        int j = new int[] {0, 2, 3, 4, 5, 6}[k], yy = k == 5 ? 453 : 77 + k * 43;
        if (section == j || inside(10, yy, 161, 39) || k == 5)
          frame(10, yy, 161, 39, k != 5 || section == j);
        if (k == 0) chest(3, 24, yy + 7, 26, 25);
        else gem(new int[] {0, 13, 2, 12, 0, 14}[k], 24, yy + 7, 25);
        legend(k, 108, yy + 19, 120);
        hit(10, yy, 161, 39, () -> showTab(j));
      }
      for (int k = 0; k < 2; k++) {
        int i = k + 6, yy = 302 + k * 73;
        if (i == t || inside(9, yy, 163, 63)) frame(8, yy - 2, 166, 68, true);
        art17("season" + k, 9, yy, 164, 63);
        chest(i, 98, yy + 1, 70, 62);
        hit(
            9,
            yy,
            164,
            63,
            () -> {
              choose(i);
              if (section != 5) showTab(0);
            });
      }
      b(
          d.getBoolean("fast") ? "Rapide" : "Animé",
          9,
          503,
          75,
          26,
          false,
          () -> send("fast", t, 0, ""));
      int pending = Economy.list(d, "mail").size();
      b("Lots  " + pending, 90, 503, 81, 26, pending > 0, () -> send("mail", t, 0, ""));
      if (section == 0 || section == 5) {
        for (int i = 0; i < 6; i++) {
          int k = i, yy = 81 + i * 60;
          frame(196, yy, 130, 51, i == t || inside(196, yy, 130, 51));
          chest(i, 199, yy + 1, 52, 49);
          legend(21 + i, 285, yy + 16, 100);
          gem(4, 257, yy + 24, 22);
          mid("" + d.getInt("k" + i), 298, yy + 35, 47, 12, TEXT);
          hit(196, yy, 130, 51, () -> choose(k));
        }
        if (section == 0) home();
        else shop();
      } else {
        g.fill(184, 62, 960, 540, 0xff0f0c0b);
        details();
      }
    }
    if (!dossier && wins.length == 0 && now < noticeUntil && !msg.isBlank()) {
      frame(160, 501, 788, 33, true);
      mid(msg, 554, 517, 760, 12, TEXT);
    }
    g.pose().popPose();
  }

  void shine(int x, int y, int w) {
    art17("halo", x - w / 2, y - w / 2, w, w);
    art17("light", x - w / 2, y - w / 3, w, w * 2 / 3);
    for (int j = 0; j < 39; j++) {
      int u = x + (int) (Math.sin(j * 23.1) * w * .41),
          v = y + 86 - (int) ((now / (7 + j % 7) + j * 83) % 193);
      if (j % 5 == 0) g.fill(u - 2, v, u + 4, v + 1, GOLD);
      g.fill(u, v - 1, u + 1, v + 2, 0xffffdb72);
    }
  }

  void home() {
    gem(12, 489, 48, 53);
    art17("title" + t, 352, 88, 322, 49);
    shine(513, 234, 316);
    chest(t, 405, 141 + (int) (3 * Math.sin(now * .002)), 216, 173);
    b("‹", 350, 233, 31, 37, false, () -> choose(t - 1));
    b("›", 647, 233, 31, 37, false, () -> choose(t + 1));
    g.fillGradient(340, 321, 686, 443, 0xdb100b07, 0xff0b0806);
    int n = d.getInt("p" + t);
    left(
        "Garantie " + (t == 5 ? "Divine exclusive" : types[floor[t]] + "+"),
        356,
        345,
        248,
        13,
        GOLD);
    mid(n + " / " + limit[t], 629, 345, 84, 12, TEXT);
    progress(358, 360, 306, n, limit[t]);
    for (int k = 0; k < 4; k++) {
      int q = new int[] {1, 5, 10, 50}[k], x = 349 + k * 83;
      frame(x, 390, 77, 46, inside(x, 390, 77, 46) || k == 0);
      legend(15 + k, x + 39, 403, 85);
      gem(4, x + 17, 414, 20);
      mid("" + q, x + 49, 424, 32, 12, GOLD);
      hit(x, 390, 77, 46, () -> send("roll", t, q, ""));
    }
    art17("loot", 707, 82, 229, 29);
    var a = available();
    for (int k = 0; k < 8; k++) {
      int i = 0;
      int target = new int[] {5, 2, 3, 4, 1, 2, 3, 2}[k];
      int nearest = 10;
      for (int v : a) {
        if (v % 8 != DISPLAY_ORDER[k] || v >= 48) continue;
        int distance = Math.abs(rank(v) - target);
        if (distance < nearest) {
          nearest = distance;
          i = v;
        }
      }
      if (k == 0 && t == 5) i = 48;
      final int picked = i;
      int x = 708 + k % 4 * 58, y = 117 + k / 4 * 59;
      slot(i, x, y, 53);
      hit(
          x,
          y,
          53,
          53,
          () -> {
            showTab(1);
            sel = available().indexOf(picked);
            page = sel / 24;
          });
    }
    hit(695, 73, 253, 38, () -> showTab(1));
    art17("rates", 706, 270, 231, 29);
    int m = 0;
    for (int i = 0; i < 6; i++) if (odds[t][i] > 0) m++;
    int step = 110 / m, j = 0;
    for (int i = 0; i < 6; i++)
      if (odds[t][i] > 0) {
        int y = 299 + step * j++;
        g.fill(707, y, 934, y + step - 2, 0xa009090f);
        mid("◆", 721, y + step / 2, 18, 14, hue[i]);
        left(types[i], 736, y + step / 2, 106, 12, hue[i]);
        mid(odds[t][i] + ",00 %", 891, y + step / 2, 77, 12, TEXT);
      }
    hit(
        695,
        267,
        254,
        150,
        () -> {
          showTab(1);
          sub = 1;
        });
    gem(13, 206, 461, 49);
    art17("set", 222, 455, 174, 26);
    int seen = d.getInt("seen" + t), max = count(t);
    mid(seen + " / " + max + "  (" + 100 * seen / max + " %)", 671, 476, 136, 13, TEXT);
    progress(381, 496, 343, seen, max);
    chest(t, 748, 450, 69, 62);
    frame(827, 476, 111, 35, true);
    legend(7, 883, 494, 106);
    hit(827, 476, 111, 35, () -> showTab(1));
    hit(194, 449, 627, 73, () -> showTab(2));
  }

  public boolean mouseScrolled(double x, double y, double delta) {
    if (dossier) return true;
    if (wins.length == 0 && section == 0) {
      choose(t + (delta > 0 ? -1 : 1));
      return true;
    }
    return super.mouseScrolled(x, y, delta);
  }

  void catalog() {
    backdrop(0, 0, 960, 540);
    art17("book", 0, 0, 960, 540);
    logo(2, 1);
    gem(14, 206, 8, 42);
    art17(section == 1 ? "all" : "set", section == 1 ? 262 : 185, 2, 369, 39);
    frame(698, 9, 179, 39, false);
    chest(t, 704, 7, 46, 42);
    mid("Crate " + types[t], 815, 28, 114, 13, GOLD);
    b("×", 913, 11, 34, 34, false, () -> showTab(0));
    chest(t, 30, 67, 91, 79);
    mid("Crate", 75, 159, 127, 13, TEXT);
    mid(types[t], 75, 177, 128, 15, GOLD);
    for (int j = 0; j < 4; j++) {
      int k = j, y = 207 + j * 46;
      if (inside(6, y, 139, 39) || j == sub + 1) frame(6, y, 139, 39, true);
      gem(new int[] {12, 14, 1, 2}[j], 12, y + 7, 24);
      legend(6 + j, 88, y + 19, 107);
      hit(
          6,
          y,
          139,
          39,
          () -> {
            if (k == 0) showTab(0);
            else sub = k - 1;
          });
    }
    b("‹", 16, 414, 39, 31, false, () -> choose(t - 1));
    b("›", 94, 414, 39, 31, false, () -> choose(t + 1));
    b(
        section == 1 ? "Collection" : "Récompenses",
        9,
        470,
        131,
        34,
        false,
        () -> showTab(section == 1 ? 2 : 1));
    if (sub > 0) {
      info();
      return;
    }
    for (int f = 0; f < 5; f++) {
      int k = f, x = 165 + 112 * f, num = 0;
      for (int i = 0; i < size(t); i++) if (visible(t, i) && (k == 0 || group(i) == k)) num++;
      frame(x, 72, 105, 58, f == filterKind || inside(x, 72, 105, 58));
      gem(new int[] {12, 0, 15, 4, 14}[f], x + 40, 75, 24);
      legend(10 + f, x + 40, 113, 89);
      mid("" + num, x + 85, 113, 29, 11, GOLD);
      hit(
          x,
          72,
          105,
          58,
          () -> {
            filterKind = k;
            page = sel = 0;
          });
    }
    var a = available();
    int n = a.size();
    if (n == 0) {
      mid("Aucun lot dans cette catégorie", 445, 318, 485, 15, TEXT);
      return;
    }
    page = Math.min(page, (n - 1) / 24);
    if (sel / 24 != page || sel >= n) sel = page * 24;
    for (int j = 0; j < 24 && j + page * 24 < n; j++) {
      int l = j + page * 24, i = a.get(l), x = 175 + j % 6 * 89, y = 156 + j / 6 * 81;
      if (sel == l) frame(x - 2, y - 2, 78, 78, true);
      slot(i, x, y, 74);
      if (d.contains("found" + t + "_" + i)) mid("✔", x + 62, y + 62, 18, 12, GOOD);
      else if (section == 2) g.fill(x, y, x + 74, y + 74, 0xa0070714);
      hit(x, y, 74, 74, () -> sel = l);
    }
    b("‹", 356, 483, 37, 29, false, () -> page = Math.max(0, page - 1));
    mid((page + 1) + " / " + ((n + 23) / 24), 442, 497, 86, 12, GOLD);
    b("›", 491, 483, 37, 29, false, () -> page = Math.min((n - 1) / 24, page + 1));
    int i = a.get(sel), r = rank(i);
    String title = label(t, i);
    mid(title, 842, 94, 194, 16, GOLD);
    mid(r == 6 ? "Exclusive" : types[r], 842, 121, 184, 13, hue[r]);
    pic("gui/keep", 744, 141, 196, 166);
    g.fill(744, 141, 940, 308, 0x55230938);
    art17("halo", 747, 125, 192, 185);
    reward(i, 842, 197 + (int) (3 * Math.sin(now * .003)), 101, true);
    mid("Obtenu ×" + d.getInt("found" + t + "_" + i), 842, 329, 190, 13, TEXT);
    art17("guide", 744, 353, 184, 25);
    left("Type", 746, 400, 65, 11, DIM);
    mid(
        new String[] {"", "Devises / XP", "Familier", "Clé virtuelle", "Objet"}[group(i)],
        876,
        400,
        120,
        12,
        TEXT);
    left("Rareté", 746, 432, 61, 11, DIM);
    mid(r == 6 ? "Exclusive" : types[r], 876, 432, 113, 12, hue[r]);
    boolean pity = d.getInt("p" + t) + 1 >= limit[t];
    double chance =
        100d
            * weight(t, r, pity)
            / total(t, pity)
            / (r == 6 ? 1 : 8 + MillLoot.PER_RANK + MillLoot.VILLAGE_PER_RANK);
    mid("Prochaine ouverture", 842, 467, 182, 12, DIM);
    mid(String.format(Locale.FRANCE, "%.3f %%", chance), 842, 492, 180, 15, GOLD);
  }

  void info() {
    frame(161, 70, 562, 62, true);
    mid(sub == 1 ? "Probabilités de base" : "Garantie • " + types[t], 441, 101, 495, 18, GOLD);
    if (sub == 2) {
      int remaining = Math.max(1, limit[t] - d.getInt("p" + t));
      chest(t, 350, 146, 181, 160);
      mid(
          "Encore " + remaining + (remaining == 1 ? " ouverture" : " ouvertures") + " au maximum",
          442,
          341,
          486,
          17,
          TEXT);
      progress(222, 372, 440, d.getInt("p" + t), limit[t]);
      mid("Le compteur repart à zéro dès qu’un lot atteint", 442, 416, 480, 13, TEXT);
      mid("la rareté garantie ou une rareté supérieure.", 442, 440, 480, 13, TEXT);
    } else
      for (int i = 0; i < 6; i++) {
        int y = 177 + i * 57;
        left(types[i], 204, y, 157, 14, hue[i]);
        progress(355, y - 5, 236, odds[t][i], 100);
        mid(odds[t][i] + " %", 658, y, 85, 14, TEXT);
      }
    mid(
        "Garantie  •  " + (t == 5 ? "Divine exclusive" : types[floor[t]] + " ou mieux"),
        442,
        495,
        489,
        13,
        GOLD);
    mid("Compteur", 842, 102, 182, 15, GOLD);
    int n = d.getInt("p" + t);
    mid(n + " / " + limit[t], 842, 142, 182, 16, TEXT);
    progress(752, 169, 182, n, limit[t]);
    mid("Collection", 842, 224, 182, 16, GOLD);
    for (int k = 0; k < 5; k++) {
      int m = milestones[k];
      mid(
          m
              + " %   "
              + new String[] {
                    "10 de chaque + devises",
                    "30 rares + 30 œufs",
                    "20 épiques + 20 œufs",
                    "10 légendaires + 10 œufs",
                    "60 de chaque"
                  }
                  [k],
          842,
          274 + 44 * k,
          192,
          12,
          d.getBoolean("m" + t + "_" + m) ? GOOD : DIM);
    }
  }

  void shop() {
    frame(340, 73, 605, 423, false);
    mid("Boutique des clés", 641, 105, 549, 21, GOLD);
    chest(t, 370, 130, 130, 122);
    mid("Clé " + types[t], 707, 158, 349, 18, hue[t]);
    b("Acheter • " + cost[t] + " crédits", 553, 187, 309, 43, true, () -> send("buyKey", t, 1, ""));
    g.fill(363, 266, 925, 267, GOLD);
    mid("Pack de Noël    •    " + d.getInt("packs") + " / 5", 647, 302, 490, 20, GOLD);
    mid(
        "13 clés Noël   •   4 légendaires   •   4 épiques   •   3 œufs de boss",
        646,
        342,
        556,
        13,
        TEXT);
    mid("14 000 points fidélité   +   1 530 crédits", 646, 369, 532, 13, TEXT);
    b("Acheter • 10 000 crédits", 473, 408, 341, 54, true, () -> send("pack", 0, 1, ""));
  }

  void details() {
    frame(188, 73, 760, 423, false);
    mid(nav[section], 555, 105, 675, 19, GOLD);
    if (section == 3)
      for (int i = 0; i < 8; i++) {
        left(types[i], 208, 153 + 40 * i, 170, 14, hue[i]);
        left(d.getInt("opened" + i) + " ouvertures", 440, 153 + i * 40, 185, 13, TEXT);
        left(
            d.getInt("seen" + i) + " / " + count(i) + " découverts",
            710,
            153 + i * 40,
            187,
            13,
            GOLD);
      }
    if (section == 4) {
      var a = Economy.list(d, "history");
      pager((a.size() + 6) / 7, 562, 451);
      for (int j = 0; j < 7 && j + 7 * page < a.size(); j++) {
        var h = a.getCompound(j + 7 * page);
        int k = h.getInt("t"), i = h.getInt("i");
        draw(Crates.icon(k, i), 212, 156 + j * 42, 31, false);
        left(types[k] + "   •   " + label(k, i), 251, 156 + j * 42, 641, 13, hue[rank(i)]);
      }
    }
    if (section == 6)
      for (int i = 0; i < 3; i++) {
        int y = 166 + i * 104;
        left(
            new String[] {"Quotidien", "Hebdomadaire", "Principal"}[i] + "   •   " + contracts[i],
            203,
            y,
            428,
            15,
            TEXT);
        left("2 clés " + types[i + 1], 674, y, 210, 14, hue[i + 1]);
        progress(203, y + 31, 658, d.getInt("job" + i), targets[i]);
      }
  }

  void reveal() {
    int duration = wins.length > 1 ? 1950 : 4200;
    int
        best =
            Arrays.stream(wins)
                .boxed()
                .max(java.util.Comparator.comparingInt(Crates::rank))
                .orElse(0),
        r = rank(best),
        c = hue[r];
    backdrop(0, -29, 960, 569);
    art17("reel", 0, 0, 960, 540);
    gem(12, 358, 5, 45);
    art17("brand", 358, 1, 222, 58);
    if (sequence.frame(now, duration)) {
      int index = sequence.cursor, result = wins[index];
      long elapsed = (long) (sequence.fraction * duration);
      if (sequence.justLanded)
        Minecraft.getInstance()
            .getSoundManager()
            .play(
                SimpleSoundInstance.forUI(
                    SoundEvents.EXPERIENCE_ORB_PICKUP, .65f + rank(result) * .18f));
      frame(618, 106, 108, 33, false);
      mid("Clé " + (index + 1) + " / " + wins.length, 672, 123, 98, 13, GOLD);
      art17("open", 299, 55, 362, 43);
      frame(365, 104, 230, 37, true);
      chest(t, 380, 104, 42, 37);
      mid("Crate " + types[t], 501, 123, 155, 15, GOLD);
      shine(480, 256, 308);
      int wobble = (int) (Math.sin(elapsed * .05) * Math.max(0, 6 - elapsed * .01));
      chest(elapsed > 560 ? (t == 3 ? 8 : t + 9) : t, 375, 150 + wobble, 210, 171);
      if (elapsed > 580) {
        art17("halo", 405, 195, 150, 87);
        art17("light", 363, 161, 240, 143);
      }
      double f = 1 - sequence.fraction, pos = 30 * f * f * f;
      var pool = available();
      for (int z = -5; z <= 5; z++) {
        int off = (int) pos + z, x = 439 + (int) ((off - pos) * 91);
        if (x < 26 || x > 859) continue;
        int i = off == 0 ? result : pool.get(Math.floorMod(off * 17 + index * 11, pool.size()));
        slot(i, x, 367, 82);
      }
      for (int z = 0; z < 3; z++) {
        int col = new int[] {0xffffa209, 0xfffff5b1, 0xffffad11}[z], x = 436 - z, y = 364 - z;
        g.fill(x, y, 524 + z, y + 1, col);
        g.fill(x, 451 + z, 524 + z, 452 + z, col);
        g.fill(x, y, x + 1, 452 + z, col);
        g.fill(523 + z, y, 524 + z, 452 + z, col);
      }
      art17("arrow", 458, 335, 44, 27);
      if (sequence.landed()) {
        g.fill(281, 457, 679, 483, 0xf5100b07);
        mid(label(t, result), 480, 469, 390, 15, hue[rank(result)]);
      }
      b(sequence.landed() ? "Suivant" : "Révéler", 313, 490, 160, 36, true, sequence::skipOne);
      b("Tout passer", 487, 490, 160, 36, false, sequence::finish);
      return;
    }
    g.fill(0, 53, 960, 540, 0xb60d0812);
    art17("done", 276, 51, 408, 49);
    if (!sounded) {
      sounded = true;
      if (r >= 4)
        Minecraft.getInstance()
            .gui
            .getChat()
            .addMessage(
                net.minecraft.network.chat.Component.literal(
                    "§6✦ " + types[t] + " • " + label(t, best)));
      if (d.getBoolean("fast"))
        Minecraft.getInstance()
            .getSoundManager()
            .play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, .65f + r * .18f));
    }
    if (!d.getBoolean("fast"))
      for (int i = 0; i < 28 + 12 * r; i++) {
        double a = i * 2.4 + now * .0002 * (r + 1), rad = 75 + (now / 6 + i * 37) % 470;
        int x = 480 + (int) (rad * Math.cos(a)), y = 248 + (int) (rad * Math.sin(a));
        g.fill(x, y, x + 3, y + 3, c);
      }
    mid(wins.length == 1 ? "1 lot" : wins.length + " lots", 480, 113, 420, 14, c);
    pager((wins.length + 9) / 10, 480, 405);
    for (int i = 0; i < 10 && i + 10 * page < wins.length; i++) {
      int j = wins[i + 10 * page],
          x = wins.length == 1 ? 480 : 154 + i % 5 * 163,
          y = wins.length == 1 ? 198 : 141 + i / 5 * 127;
      slot(j, x - 42, y, 84);
      mid(label(t, j), x, y + 101, 145, 11, hue[rank(j)]);
    }
    b(
        "Continuer",
        363,
        458,
        234,
        43,
        true,
        () -> {
          wins = new int[0];
          page = 0;
        });
  }
}
