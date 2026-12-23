package fr.starling;

import static fr.starling.LuckRules.*;
import static fr.starling.LuckyContent.*;
import static fr.starling.ShopScreen.fmt;

import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;

class LuckyScreen extends PetScreen {
  static final String[] tabs = {
    "Ouverture",
    "Fusion",
    "Maîtrise",
    "Collection",
    "Récompenses",
    "Statistiques",
    "Mes scores",
    "Boutique"
  };
  static final Item[] icons = {
    Items.CHEST,
    Items.ANVIL,
    Items.EXPERIENCE_BOTTLE,
    Items.BOOK,
    Items.ENDER_CHEST,
    Items.SPYGLASS,
    Items.GOLDEN_HELMET,
    Items.EMERALD
  };
  static final int[] hue = {
    0xffdad6f9,
    0xff85ef7f,
    0xff6fcaff,
    0xffdf83ff,
    0xffffbf58,
    0xffff604e,
    0xff78fafa,
    0xffcca2ff,
    0xffff7787,
    0xffff9438,
    0xffff9fde,
    0xffffef80,
    0xffffd66b,
    0xffa7a5ed,
    0xff77eabb,
    0xffff6444,
    0xffff99cf,
    0xffddb5f5,
    0xff9cbaff,
    0xffffbd89
  };
  static final int rose = 0xffff8899;
  CompoundTag info;
  int t, qty = 1, filter, bank, cycle;
  String hint = "", scroll;
  boolean confirm, risk;
  long reveal, spin;
  int serial;

  LuckyScreen(CompoundTag v) {
    super(v);
    scroll = v.getString("scroll");
    t = v.getInt("type");
    read(v);
    bank = t / 8;
  }

  static void show(CompoundTag v) {
    var mc = Minecraft.getInstance();
    if (v.getBoolean("open") || v.contains("scroll")) mc.setScreen(new LuckyScreen(v));
    else if (mc.screen instanceof LuckyScreen s && s.scroll.isEmpty()) s.read(v);
  }

  void read(CompoundTag v) {
    if (info != null && v.getCompound("book").getInt("opens") > d.getInt("opens"))
      reveal = System.currentTimeMillis() + 2500;
    token = v.getLong("session");
    accept(v);
    info = v;
    risk = false;
    if (d.contains("sealed")) {
      int next = d.getCompound("sealed").getInt("serial");
      if (serial != next) {
        serial = next;
        spin = System.currentTimeMillis();
      }
      t = d.getCompound("sealed").getInt("type");
      bank = t / 8;
      tab = 0;
      qty = 1;
      confirm = false;
    }
  }

  CompoundTag row(int i) {
    return info.getList("shop", 10).getCompound(i);
  }

  int owned(int i) {
    return row(i).getInt("owned");
  }

  int lv() {
    return Math.max(1, d.getInt("level"));
  }

  int[] odds() {
    return row(t).getIntArray("odds");
  }

  void post(String op, int id, int q) {
    send(op, id, q, "");
  }

  void change(int k) {
    tab = k;
    qty = 1;
    filter = page = 0;
    confirm = false;
    reveal = 0;
    if (k == 1 && t >= 6) t = 0;
    bank = t / 8;
    msg = "";
  }

  void sprite(ItemStack s, int x, int y, int size) {
    g.pose().pushPose();
    g.pose().translate(x - size / 2f, y - size / 2f, 20);
    float zoom = size / 16f;
    g.pose().scale(zoom, zoom, 1);
    g.renderItem(s, 0, 0);
    g.pose().popPose();
    if (inside(x - size / 2, y - size / 2, size, size)) hint = s.getHoverName().getString();
  }

  // Render the baked block itself with depth, independently of the flat inventory sprite.
  void cube(int x, int y, float size, float angle) {
    var pose = g.pose();
    g.flush();
    pose.pushPose();
    pose.translate(x, y, 180);
    pose.scale(size, -size, size);
    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(22));
    pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle));
    var buffers = minecraft.renderBuffers().bufferSource();
    minecraft
        .getItemRenderer()
        .renderStatic(
            block(t),
            ItemDisplayContext.NONE,
            net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
            pose,
            buffers,
            minecraft.level,
            0);
    buffers.endBatch();
    pose.popPose();
  }

  private ItemStack prizeIcon(CompoundTag seal) {
    var n = seal.getCompound("first");
    String key = n.getString("reward");
    if (key.equals("none"))
      return new ItemStack(n.getInt("effect") >= 14 ? Items.SKELETON_SKULL : Items.ENDER_PEARL);
    if (key.equals("egg") && seal.getInt("tier") >= 8) return stack("mythic_egg");
    return example(key);
  }

  int lastClick = -1;

  void animateSeal(CompoundTag seal) {
    double p = Math.max(0, Math.min(1, (now - spin) / 3000d));
    double remaining = Math.pow(1 - Math.min(1, p / .88), 3);
    int open = seal.getInt("total") - seal.getInt("left") + 1;
    pic("gui/keep", 0, -29, 960, 569);
    pic("gui/gold/reel", 0, 0, 960, 540);
    pic("gui/gold/wide1", 290, 24, 380, 58);
    mid("Lucky Block  •  " + names[t], 480, 53, 332, 21, GOLD);
    mid("Ouverture " + open + " / " + seal.getInt("total"), 480, 100, 390, 15, TEXT);
    pic("gui/luck_glow", 205, 98, 550, 264);
    pic("gui/gold/halo", 327, 96, 306, 268);
    pic("gui/gold/light", 309, 111, 342, 216);
    double burst = Math.max(0, (p - .66) / .34);
    for (int j = 0; j < 52; j++) {
      double a = j * 2.4 + 5 * p, radius = 104 + 24 * Math.sin(j + 12 * p) + burst * 162;
      int x = 480 + (int) (radius * Math.cos(a)), y = 228 + (int) (.7 * radius * Math.sin(a));
      int c = j % 3 == 0 ? hue[t] : GOLD, w = j % 4 == 0 ? 4 : 2;
      g.fill(x - w, y, x + w + 1, y + 1, c);
      g.fill(x, y - w, x + 1, y + w + 1, c);
    }
    int y = 226 - (int) (18 * Math.sin(Math.PI * p));
    if (p < .79)
      cube(
          480,
          y,
          (float) (96 + 14 * Math.sin(Math.PI * p) - Math.max(0, p - .68) * 770),
          (float) (32 + 720 * remaining));
    else sprite(prizeIcon(seal), 480, y, 105);
    if (p > .7 && p < .89) {
      g.pose().pushPose();
      g.pose().translate(0, 0, 360);
      int r = (int) (176 * Math.sin((p - .7) * Math.PI / .19));
      pic("gui/gold/halo", 480 - r, y - r, 2 * r, 2 * r);
      g.pose().popPose();
    }
    // Only the first server-supplied result may land in the frame.
    String[] pool = row(t).getString("preview").split(" ");
    double shift = 28 * remaining;
    int tick = (int) Math.round(shift);
    if (lastClick != tick) {
      lastClick = tick;
      minecraft
          .getSoundManager()
          .play(
              net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                  tick == 0
                      ? net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME
                      : net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.get(),
                  tick == 0 ? 1.2f : 1.55f,
                  tick == 0 ? .9f : .18f));
    }
    for (int j = tick - 5; j <= tick + 5; j++) {
      int x = 480 + (int) Math.round((j - shift) * 91);
      if (x < 55 || x > 905) continue;
      pic("gui/gold/tile" + (j == 0 ? 1 : 0), x - 43, 363, 86, 86);
      sprite(
          j == 0 ? prizeIcon(seal) : example(pool[Math.floorMod(j + serial, pool.length)]),
          x,
          406,
          59);
    }
    pic("gui/gold/arrow", 458, 334, 44, 27);
    g.renderOutline(435, 361, 90, 90, GOLD);
    g.renderOutline(436, 362, 88, 88, 0xffffefaa);
    gold("Passer", 394, 482, 172, 38, true, () -> spin = 0);
  }

  @Override
  void pic(String name, int x, int y, int w, int h) {
    com.mojang.blaze3d.systems.RenderSystem.enableBlend();
    com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
    super.pic(name, x, y, w, h);
    com.mojang.blaze3d.systems.RenderSystem.disableBlend();
  }

  void panel(int x, int y, int w, int h, String title) {
    box(x, y, w, h, 0xffce9853, 0xf6291736, 0xf40c0918);
    g.fill(x + 8, y + 34, x + w - 8, y + 35, 0xffb18043);
    mid(title, x + w / 2, y + 18, w - 19, 16, GOLD);
  }

  void gold(String title, int x, int y, int w, int h, boolean ready, Runnable fn) {
    boolean over = inside(x, y, w, h);
    box(
        x,
        y,
        w,
        h,
        ready ? GOLD : EDGE,
        ready ? over ? 0xfff8af30 : 0xffae5c0b : 0xff38294b,
        ready ? 0xff5d2f0b : 0xff1a1524);
    if (ready) g.fill(x + 4, y + 2, x + w - 4, y + 3, 0xffffd573);
    mid(title, x + w / 2, y + h / 2, w - 14, Math.min(18, h / 2), ready ? 0xffffefad : DIM);
    if (ready) hit(x, y, w, h, fn);
  }

  void pages(int total, int x, int y) {
    total = Math.max(1, total);
    int bound = total - 1;
    page = Math.min(bound, page);
    button("‹", x - 81, y, 36, 26, false, () -> page = Math.floorMod(page - 1, bound + 1));
    mid((page + 1) + " / " + total, x, y + 13, 77, 13, TEXT);
    button("›", x + 45, y, 36, 26, false, () -> page = (page + 1) % (bound + 1));
  }

  @Override
  public boolean mouseScrolled(double x, double y, double delta) {
    if (confirm || d.contains("sealed")) return true;
    if (tab == 0) {
      t = Math.floorMod(t + (delta > 0 ? -1 : 1), 20);
      bank = t / 8;
      qty = 1;
    } else page = Math.max(0, page + (delta > 0 ? -1 : 1));
    return true;
  }

  @Override
  public boolean keyPressed(int key, int scan, int mods) {
    if (key == 256 && risk) {
      risk = false;
      return true;
    }
    if (key == 256 && confirm) {
      confirm = false;
      return true;
    }
    return super.keyPressed(key, scan, mods);
  }

  @Override
  public void onClose() {
    if (scroll.isEmpty()) super.onClose();
    else minecraft.setScreen(null);
  }

  @Override
  public void render(GuiGraphics gg, int x, int y, float dt) {
    g = gg;
    hits.clear();
    hint = "";
    now = System.currentTimeMillis();
    scale = Math.min(width / 960f, height / 540f);
    ox = (width - 960 * scale) / 2;
    oy = (height - 540 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xb5050310);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    if (!scroll.isEmpty()) {
      pic("gui/luck_glow", 0, 0, 960, 540);
      panel(256, 126, 448, 288, "★   Craft débloqué !   ★");
      sprite(stack("craft_scroll"), 327, 238, 76);
      mid("→", 406, 239, 40, 24, GOLD);
      var s = new ItemStack(CraftMastery.item(scroll));
      sprite(s, 478, 235, 88);
      mid("Craft " + CraftMastery.tiers[info.getInt("tier")], 605, 220, 140, 15, LILAC);
      mid(s.getHoverName().getString(), 605, 246, 152, 16, TEXT);
      mid("La recette a été ajoutée à ton arbre de craft.", 480, 312, 404, 15, GOOD);
      gold("OK", 389, 345, 182, 45, true, this::onClose);
      g.pose().popPose();
      return;
    }
    if (d.contains("sealed") && now - spin < 3000) {
      animateSeal(d.getCompound("sealed"));
      button("×", 884, 24, 41, 33, false, this::onClose);
      g.pose().popPose();
      return;
    }
    pic("gui/keep", 0, 0, 960, 540);
    g.fill(0, 0, 960, 540, 0x86160626);
    pic("gui/gold/reel", 0, 0, 960, 540);
    pic("gui/gold/wide1", 300, 7, 360, 57);
    mid("✦   LUCKY BLOCKS   ✦", 480, 36, 310, 21, GOLD);
    left("Solde   " + fmt(money) + " $", 35, 40, 194, 15, GOLD);
    button(
        "Lots en attente • " + info.getInt("queue"),
        725,
        25,
        142,
        30,
        info.getInt("queue") > 0,
        () -> change(4));
    button("×", 884, 24, 41, 33, false, this::onClose);
    if (d.contains("sealed")) {
      hits.clear();
      button("×", 884, 24, 41, 33, false, this::onClose);
      sealedChoice(d.getCompound("sealed"));
      g.pose().popPose();
      return;
    }
    for (int i = 0; i < 8; i++) {
      int a = 24 + i * 114, k = i;
      boolean on = k == tab;
      box(
          a,
          72,
          111,
          55,
          on ? GOLD : inside(a, 72, 111, 55) ? 0xffffd796 : 0xff9f7545,
          on ? 0xffae5912 : 0xff382440,
          on ? 0xff4a2106 : 0xff150f27);
      sprite(new ItemStack(icons[i]), a + 55, 89, 22);
      mid(tabs[i], a + 55, 113, 102, 13, on ? GOLD : TEXT);
      hit(a, 72, 111, 55, () -> change(k));
    }
    hint = "";
    switch (tab) {
      case 0 -> home();
      case 1 -> fusion();
      case 2 -> skills();
      case 3 -> collectionLucky();
      case 4 -> gifts();
      case 5 -> statistics();
      case 6 -> leaders();
      case 7 -> market();
    }
    if (now < noticeUntil && !msg.isBlank()) mid(msg, 480, 512, 874, 14, GOLD);
    else if (!hint.isBlank()) mid(hint, 480, 512, 874, 14, LILAC);
    else
      mid(
          "✦   Les objets reçus restent soumis aux déblocages de /craft   ✦",
          480,
          512,
          800,
          12,
          DIM);
    if (confirm) {
      hits.clear();
      g.pose().pushPose();
      g.pose().translate(0, 0, 450);
      g.fill(0, 0, 960, 540, 0xbb080413);
      panel(235, 178, 490, 196, "Confirmer la fusion");
      mid(
          info.getIntArray("inputs")[t]
              + " × "
              + names[t]
              + "   +   "
              + row(t).getInt("fee")
              + " fragments    →    1 × "
              + names[t + 1],
          480,
          253,
          449,
          17,
          TEXT);
      button("Annuler", 269, 303, 197, 42, false, () -> confirm = false);
      gold(
          "Confirmer",
          485,
          303,
          197,
          42,
          true,
          () -> {
            confirm = false;
            post("fuse", t, 1);
          });
      g.pose().popPose();
    }
    g.pose().popPose();
  }

  String prizeText(String key, int q, int tier) {
    int rarity = Math.min(5, tier / 2);
    if (q == 0 || key.equals("none")) return "Effet temporaire";
    if (key.contains(":")) return q + " × " + example(key).getHoverName().getString();
    return switch (key) {
      case "money" -> fmt(q) + " $";
      case "egg" -> q + " × Œuf " + Pets.titles[rarity >= 4 ? 4 : 0];
      case "key" -> q + " × Clé " + Crates.types[rarity];
      case "talent" -> q + " point(s) de talent";
      case "xp" -> q + " XP Minecraft";
      case "credits" -> q + " crédits";
      case "gems" -> q + " cristaux";
      case "tokens" -> q + " jetons";
      case "fragment" -> q + " fragments de chance";
      case "accessory" -> "Accessoire ou 25 cristaux";
      case "title" -> "Titre • Enfant des étoiles";
      case "aura" -> "Aura stellaire";
      case "enchant" -> "Livre • Fortune " + (rarity % 3 + 1);
      case "potion" -> "Potion de soin";
      default -> "Événement";
    };
  }

  void sealedChoice(CompoundTag seal) {
    int serial = seal.getInt("serial"), type = seal.getInt("type"), total = seal.getInt("total");
    CompoundTag n = seal.getCompound("first");
    int effect = n.getInt("effect"), group = effect < 10 ? 0 : effect < 14 ? 1 : 2;
    int color = new int[] {GOOD, 0xffa4d6ff, rose}[group];
    String key = n.getString("reward");
    int[] odds = seal.getIntArray("odds");
    mid("✦   Relance scellée   ✦", 480, 98, 600, 26, GOLD);
    mid(
        "Lucky Block "
            + names[type]
            + "    •    Ouverture "
            + (total - seal.getInt("left") + 1)
            + " / "
            + total,
        480,
        128,
        650,
        15,
        hue[type]);
    box(75, 151, 391, 254, GOLD, 0xff462346, 0xff150f27);
    box(494, 151, 391, 254, risk ? rose : 0xffba87ff, 0xff432363, 0xff120d29);
    pic("gui/keep", 78, 154, 385, 146);
    g.fill(78, 154, 463, 300, 0x91140424);
    pic("gui/luck_stage", 497, 154, 385, 146);
    g.fill(497, 154, 882, 300, 0x95190434);
    mid(
        new String[] {"TIRAGE POSITIF", "TIRAGE NEUTRE", "TIRAGE NÉGATIF"}[group],
        270,
        176,
        355,
        15,
        color);
    mid("SECOND TIRAGE", 689, 176, 355, 15, LILAC);
    var icon = prizeIcon(seal);
    sprite(icon, 270, 240, 83);
    sprite(block(type), 689, 240 + (int) (4 * Math.sin(now / 380d)), 92);
    mid(n.getString("label"), 270, 321, 364, 17, TEXT);
    mid(
        (effect == 4 ? "2 ×  " : "") + prizeText(key, n.getInt("amount"), seal.getInt("tier")),
        270,
        350,
        354,
        16,
        GOLD);
    String extra = n.contains("bonus") ? "+ " + prizeText(n.getString("bonus"), 1, type) : "";
    if (n.contains("mill")) extra += " + " + prizeText(n.getString("mill"), 1, type);
    if (group == 0 && type == 15) extra += "  + Œuf Boss";
    if (group == 0 && (type == 12 || type == 18)) extra += "  + 1 000 $";
    if (effect == 3) extra += "  •  Portail 5 min";
    if (effect == 5) extra += "  •  Marchand 5 min";
    mid(extra, 270, 379, 365, 13, LILAC);
    mid("Une relance gratuite", 689, 321, 359, 17, TEXT);
    for (int j = 0; j < 3; j++) {
      int x = 567 + j * 122;
      mid(new String[] {"Positif", "Neutre", "Négatif"}[j], x, 350, 115, 13, DIM);
      mid(
          String.format(Locale.FRANCE, "%.2f %%", odds[j] / 100d),
          x,
          377,
          117,
          16,
          new int[] {GOOD, TEXT, rose}[j]);
    }
    gold("Conserver ce lot", 95, 419, 351, 43, !waiting, () -> post("keep", serial, 1));
    button(
        risk ? "Confirmer la relance" : "Risquer un autre tirage",
        514,
        419,
        351,
        43,
        true,
        () -> {
          if (risk) post("retry", serial, 1);
          else risk = true;
        });
    mid(
        risk
            ? "Le premier lot sera perdu. Le deuxième résultat sera définitif."
            : "La relance remplace le premier résultat, même si le second est moins favorable.",
        480,
        484,
        870,
        14,
        risk ? rose : DIM);
    mid(
        now < noticeUntil && !msg.isBlank()
            ? msg
            : "Tu peux fermer ce menu et reprendre le choix dans /lucky.",
        480,
        510,
        865,
        13,
        GOLD);
  }

  void home() {
    panel(24, 141, 220, 205, "Votre profil");
    String[] lines = {
      "Chance     " + info.getInt("luck") + " / 100",
      "Maîtrise     Niv. " + lv() + " / 50",
      "Ouvertures     " + fmt(d.getInt("opens")),
      "Meilleur résultat"
    };
    for (int i = 0; i < 4; i++)
      left(lines[i], 43, 194 + i * 26 + (i > 1 ? 24 : 0), 187, 14, i == 0 ? GOOD : TEXT);
    meter(
        41,
        234,
        184,
        lv() == 50 ? 1 : d.getInt("xp"),
        lv() == 50 ? 1 : info.getInt("need"),
        lv() == 50 ? "MAX" : d.getInt("xp") + " / " + info.getInt("need") + " XP");
    mid(d.contains("best") ? d.getString("best") : "Aucun tirage", 134, 327, 197, 13, GOLD);
    panel(24, 355, 220, 136, "Protection");
    int guard = info.getInt("protect");
    mid(
        guard == 0
            ? "Désactivée"
            : d.getInt("bad") >= guard
                ? "Positif garanti"
                : d.getInt("bad") + " / " + guard + " résultats négatifs",
        134,
        410,
        193,
        14,
        GOOD);
    button("Marchand • Portail", 42, 435, 184, 35, false, () -> change(7));
    box(255, 141, 443, 225, hue[t], 0xff472149, 0xff12091c);
    pic("gui/keep", 257, 143, 439, 221);
    g.fill(257, 143, 696, 364, 0x55260855);
    pic("gui/luck_stage", 257, 143, 439, 221);
    box(323, 149, 308, 32, hue[t], 0xff362041, 0xff160b21);
    mid("Lucky Block  " + names[t], 477, 165, 290, 17, hue[t]);
    cube(
        477, 264 + (int) (4 * Math.sin(now / 420d)), 91, 32 + (float) (15 * Math.sin(now / 1500d)));
    for (int j = 0; j < 20; j++) {
      double a = now / 970d + j * 2.35;
      int xx = (int) (477 + 141 * Math.cos(a)), yy = (int) (291 + 31 * Math.sin(a));
      g.fill(xx, yy, xx + 2, yy + 2, GOLD);
    }
    if (reveal > now) {
      g.pose().pushPose();
      g.pose().translate(0, 0, 350);
      var h = d.getList("log", 10).getCompound(0);
      box(273, 300, 407, 50, GOLD, 0xff281031, 0xff100c1e);
      mid(h.getString("text"), 476, 325, 387, 16, GOLD);
      g.pose().popPose();
    }
    String[] ranges = {"Raretés principales", "Saisons et variantes", "Blocs spéciaux"};
    button(
        "‹",
        258,
        371,
        34,
        25,
        false,
        () -> {
          bank = (bank + 2) % 3;
          t = bank * 8;
        });
    mid(ranges[bank], 475, 384, 305, 14, GOLD);
    button(
        "›",
        661,
        371,
        34,
        25,
        false,
        () -> {
          bank = (bank + 1) % 3;
          t = bank * 8;
        });
    for (int i = bank * 8; i < Math.min(20, bank * 8 + 8); i++) {
      int j = i, x = 255 + i % 8 * 56 + (bank == 2 ? 112 : 0);
      box(x, 402, 51, 80, hue[i], i == t ? 0xffa343bc : 0xff34244b, 0xff0f0b1c);
      sprite(block(i), x + 25, 425, 39);
      mid(names[i], x + 25, 453, 48, 10, TEXT);
      mid("×" + owned(i), x + 25, 470, 40, 11, hue[i]);
      hit(x, 402, 51, 80, () -> t = j);
    }
    panel(707, 141, 228, 152, "Aperçu des lots");
    String[] pool = row(t).getString("preview").split(" ");
    for (int j = 0; j < 8; j++) {
      int x = 717 + j % 4 * 53, y = 181 + j / 4 * 53;
      String key = j == 0 ? row(t).getString("bonus") : pool[(j - 1 + cycle * 7) % pool.length];
      box(x, y, 48, 48, j == 0 ? GOLD : 0xff8052a2, 0xff451f5e, 0xff181023);
      sprite(example(key), x + 24, y + 24, 36);
    }
    if (inside(712, 146, 209, 148)) hint = "Cliquer pour parcourir les récompenses possibles";
    hit(712, 146, 209, 148, () -> cycle++);
    panel(707, 300, 228, 132, "Probabilités finales");
    for (int i = 0; i < 3; i++) {
      int col = new int[] {GOOD, DIM, rose}[i];
      left(new String[] {"Positif", "Neutre", "Négatif"}[i], 725, 353 + 29 * i, 92, 14, col);
      mid(
          String.format(Locale.FRANCE, "%.2f %%", odds()[i] / 100d),
          873,
          353 + 29 * i,
          95,
          14,
          col);
    }
    int max = lv() >= 20 ? 10 : 1;
    button("−", 708, 440, 36, 44, false, () -> qty = Math.max(1, qty - 1));
    mid("" + qty, 760, 462, 26, 16, TEXT);
    button("+", 778, 440, 36, 44, false, () -> qty = Math.min(max, qty + 1));
    gold(
        "Ouvrir",
        820,
        440,
        114,
        44,
        owned(t) >= qty && row(t).getBoolean("active"),
        () -> post("roll", t, qty));
    if (inside(705, 436, 230, 54))
      hint =
          lv() < 20
              ? "Ouverture multiple au niveau 20"
              : "Jusqu’à 10 blocs • résultats dans Statistiques";
  }

  ItemStack example(String k) {
    if (k.contains(":")) return new ItemStack(CraftMastery.item(k));
    return switch (k) {
      case "egg" -> stack("mystery_egg");
      case "fragment" -> stack("luck_fragment");
      case "tokens", "credits" -> new ItemStack(Items.GOLD_NUGGET);
      case "aura", "title" -> new ItemStack(Items.NETHER_STAR);
      case "accessory" -> stack("luck_charm");
      case "xp" -> new ItemStack(Items.EXPERIENCE_BOTTLE);
      case "potion" -> new ItemStack(Items.POTION);
      case "enchant" -> new ItemStack(Items.ENCHANTED_BOOK);
      case "money" -> new ItemStack(Items.GOLD_INGOT);
      case "gems" -> new ItemStack(Items.AMETHYST_SHARD);
      case "key" -> new ItemStack(Items.TRIPWIRE_HOOK);
      default -> stack("stellar_shard");
    };
  }

  void fusion() {
    panel(29, 144, 902, 346, "Fusion garantie   •   Maîtrise 10");
    for (int j = 0; j < 6; j++) {
      int i = j, x = 53 + j * 144;
      button(names[i], x, 197, 135, 30, t == i, () -> t = i);
    }
    int need = info.getIntArray("inputs")[t], cost = row(t).getInt("fee");
    sprite(block(t), 190, 306, 105);
    sprite(stack("luck_fragment"), 440, 306, 83);
    sprite(block(t + 1), 758, 306, 119);
    mid("+", 313, 302, 40, 30, GOLD);
    mid("→", 588, 302, 80, 37, GOLD);
    mid(names[t] + " • " + owned(t) + " / " + need, 190, 383, 216, 16, hue[t]);
    mid("Fragments • " + owned(20) + " / " + cost, 440, 383, 216, 16, TEXT);
    mid("1 × " + names[t + 1], 758, 383, 218, 16, hue[t + 1]);
    int discount = lv() >= 40 ? 15 : lv() >= 15 ? 5 : 0;
    gold(
        lv() < 10 ? "Niveau 10 requis" : "Fusionner  •  −" + discount + " %",
        347,
        423,
        265,
        44,
        lv() >= 10 && owned(t) >= need && owned(20) >= cost,
        () -> confirm = true);
  }

  void skills() {
    panel(28, 143, 422, 348, "Chance personnelle • " + info.getInt("luck") + " / 100");
    int[] b = info.getIntArray("boosts");
    for (int i = 0; i < 5; i++) {
      left(
          new String[] {
                "Maîtrise",
                "Familiers et accessoires",
                "Talisman en main secondaire",
                "Talents",
                "Élixir temporaire"
              }
              [i],
          51,
          206 + i * 30,
          280,
          15,
          TEXT);
      mid("+" + b[i], 383, 206 + i * 30, 72, 16, GOOD);
    }
    mid("Talents disponibles • " + d.getInt("points"), 239, 362, 396, 16, GOLD);
    gold(
        "Investir 1 point   •   +2 chance",
        62,
        388,
        350,
        34,
        d.getInt("points") > 0 && d.getInt("talent") < 35,
        () -> post("talent", 0, 1));
    gold("Créer un parchemin difficile", 62, 431, 350, 31, lv() >= 30, () -> post("forge", 0, 1));
    mid(info.getInt("advanced") + " fragments + 2 papiers", 238, 476, 370, 12, DIM);
    panel(463, 143, 470, 348, "Maîtrise • " + lv() + " / 50");
    int[] levels = {1, 5, 10, 15, 20, 25, 30, 40, 50};
    for (int i = 0; i < levels.length; i++) {
      int c = lv() >= levels[i] ? GOOD : DIM;
      left("Niv. " + levels[i], 485, 202 + i * 32, 71, 14, c);
      left(
          new String[] {
                "Ouverture classique",
                "+2 chance",
                "Fusion garantie",
                "Réduction de fusion de 5 %",
                "Ouverture multiple • jusqu’à 10",
                "+5 chance supplémentaires",
                "Fabrication avancée",
                "Réduction de fusion de 15 %",
                "Titre • Maître de la chance"
              }
              [i],
          571,
          202 + i * 32,
          338,
          15,
          c);
    }
  }

  void collectionLucky() {
    panel(
        28,
        143,
        905,
        349,
        "Collection  •  "
            + d.getCompound("base").size()
            + " / 12 blocs    •    "
            + d.getCompound("events").size()
            + " / 200 événements");
    for (int i = 0; i < 3; i++) {
      int j = i;
      button(
          new String[] {"Variantes", "Exclusivités", "Événements"}[i],
          45 + i * 294,
          189,
          282,
          29,
          filter == i,
          () -> {
            filter = j;
            page = 0;
          });
    }
    if (filter < 2)
      for (int j = 0; j < (filter == 0 ? 12 : 8); j++) {
        int i = filter == 0 ? j : 12 + j, x = 47 + j % 6 * 146, y = 230 + j / 6 * 122;
        boolean seen = d.getCompound(filter == 0 ? "base" : "exclusive").getBoolean("" + i);
        box(x, y, 135, 111, seen ? hue[i] : EDGE, 0xff30203d, 0xff130d20);
        if (seen)
          sprite(filter == 0 ? block(i) : example(row(i).getString("bonus")), x + 67, y + 44, 72);
        else {
          pic("gui/lock", x + 44, y + 22, 46, 48);
        }
        mid(seen ? names[i] : "???", x + 67, y + 92, 121, 13, seen ? hue[i] : DIM);
      }
    else {
      pages(20, 480, 451);
      for (int j = 0; j < 10; j++) {
        int i = page * 10 + j;
        boolean known = d.getCompound("events").getBoolean("" + i);
        left(
            "#"
                + (i + 1)
                + "   "
                + (known ? info.getList("events", 10).getCompound(i).getString("name") : "???"),
            62 + j % 2 * 435,
            248 + j / 2 * 42,
            405,
            15,
            known ? GOLD : DIM);
      }
    }
  }

  void gifts() {
    panel(28, 143, 550, 350, "Paliers d’ouverture • " + d.getInt("opens"));
    String[] prizes = {
      "Bloc rare",
      "500 $",
      "Bloc épique",
      "Bloc légendaire",
      "Griffon du hasard",
      "Bloc mythique",
      "Bloc céleste + titre",
      "Bloc céleste",
      "Bloc géant",
      "Bloc personnalisable"
    };
    for (int i = 0; i < 10; i++) {
      int j = i, y = i < 7 ? 191 + i * 42 : 191 + (i - 7) * 42, x = i < 7 ? 43 : 600;
      if (i == 7) panel(589, 143, 345, 350, "Collections");
      boolean paid = d.getBoolean("claimed" + i);
      boolean ok =
          i < 7
              ? d.getInt("opens") >= goals[i]
              : d.getCompound(i == 7 ? "base" : i == 8 ? "events" : "exclusive").size()
                  >= (i == 7 ? 12 : i == 8 ? 200 : 8);
      left(
          i < 7 ? fmt(goals[i]) : new String[] {"12 blocs", "200 événements", "8 spéciaux"}[i - 7],
          x + 4,
          y + 15,
          i < 7 ? 63 : 112,
          13,
          GOLD);
      if (i < 7) left(prizes[i], x + 78, y + 15, 233, 15, TEXT);
      else if (inside(x, y, 319, 35)) hint = prizes[i];
      gold(
          paid ? "Reçu" : "Récupérer",
          i < 7 ? 390 : 738,
          y,
          166,
          32,
          ok && !paid,
          () -> post("claim", j, 1));
    }
    gold(
        "Retirer les lots • " + info.getInt("queue"),
        614,
        325,
        296,
        37,
        info.getInt("queue") > 0,
        () -> post("collect", 0, 1));
    button(
        d.getBoolean("shine") ? "Masquer l’aura" : "Activer l’aura",
        612,
        374,
        297,
        29,
        d.getBoolean("shine"),
        () -> post("shine", 0, 1));
    mid("Titres disponibles", 761, 422, 298, 13, GOLD);
    for (int i = 0; i < 4; i++) {
      int j = i;
      boolean on = i == 0 || d.getBoolean(new String[] {"", "title", "master", "legend"}[i]);
      button(
          on ? i == 0 ? "Aucun" : "★ " + i : "—",
          610 + i * 76,
          440,
          70,
          30,
          d.getInt("badge") == i,
          () -> post("title", j, 1));
      if (inside(610 + i * 76, 440, 70, 30)) hint = LuckyEffects.badges[i];
    }
  }

  void statistics() {
    panel(29, 142, 344, 350, "Statistiques • " + d.getInt("opens"));
    for (int i = 0; i < 3; i++)
      left(
          new String[] {"Positifs", "Neutres", "Négatifs"}[i] + "   " + d.getInt("g" + i),
          48,
          195 + i * 20,
          299,
          14,
          new int[] {GOOD, DIM, rose}[i]);
    left(
        "Jackpots   "
            + d.getInt("jack")
            + "  •  Fusions   "
            + d.getInt("fusions")
            + "  •  Relances   "
            + d.getInt("rerolls"),
        48,
        258,
        300,
        14,
        GOLD);
    for (int i = 0; i < 20; i++)
      left(
          names[i] + "   " + d.getInt("t" + i),
          47 + i / 10 * 163,
          283 + i % 10 * 20,
          146,
          12,
          hue[i]);
    var log = d.getList("log", 10);
    panel(384, 142, 548, 350, "Historique • " + log.size() + " / 100");
    pages((log.size() + 7) / 8, 660, 450);
    for (int j = 0; j < 8 && page * 8 + j < log.size(); j++) {
      var h = log.getCompound(page * 8 + j);
      int k = h.getInt("block");
      sprite(block(k), 414, 196 + j * 33, 27);
      left(
          h.getString("text"),
          441,
          196 + j * 33,
          471,
          14,
          new int[] {GOOD, DIM, rose}[h.getInt("group")]);
    }
  }

  void leaders() {
    panel(28, 143, 905, 347, "Mes ouvertures");
    for (int j = 0; j < 3; j++) {
      int k = j;
      button(
          new String[] {"Semaine", "Mois", "Général"}[j],
          47 + j * 293,
          188,
          279,
          31,
          filter == j,
          () -> {
            filter = k;
            page = 0;
          });
    }
    var a = info.getList("rank" + filter, 10);
    pages((a.size() + 6) / 7, 480, 450);
    if (a.isEmpty()) mid("Aucune ouverture enregistrée", 480, 324, 580, 19, DIM);
    for (int j = 0; j < 7 && j + 7 * page < a.size(); j++) {
      int index = j + 7 * page;
      var n = a.getCompound(index);
      int y = 241 + j * 31;
      left("#" + (index + 1), 116, y, 109, 16, GOLD);
      left(n.getString("name"), 238, y, 347, 15, TEXT);
      left(fmt(n.getInt("score")) + " ouvertures", 662, y, 220, 14, GOOD);
    }
  }

  void market() {
    panel(26, 143, 620, 347, "Boutique Lucky  •  Solde " + fmt(money) + " $");
    pages(3, 338, 454);
    for (int j = 0; j < 7; j++) {
      int k = j + 7 * page, y = 184 + j * 38;
      var a = row(k);
      sprite(k == 20 ? stack("luck_fragment") : block(k), 56, y + 16, 31);
      left(k == 20 ? "Fragment" : names[k], 81, y + 16, 126, 13, k == 20 ? GOOD : hue[k]);
      left(fmt(a.getInt("price")) + " $", 215, y + 16, 88, 13, GOLD);
      left(
          "Stock " + a.getInt("stock") + "  •  Limite " + a.getInt("limit"),
          319,
          y + 16,
          179,
          12,
          DIM);
      gold(
          a.getBoolean("active") ? "Acheter" : "Hors saison",
          513,
          y + 1,
          115,
          31,
          a.getBoolean("active")
              && a.getInt("limit") > 0
              && a.getInt("stock") > 0
              && money >= a.getInt("price"),
          () -> post("buy", k, 1));
    }
    panel(656, 143, 279, 347, "Offres spéciales");
    long clock = now + deltaTime;
    gold(
        "Marchand • 750 $",
        675,
        190,
        240,
        36,
        d.getLong("merchant") > clock,
        () -> post("trade", 0, 1));
    mid("8 fragments • offre temporaire", 796, 243, 235, 12, DIM);
    gold(
        "Portail de donjon",
        675,
        263,
        240,
        36,
        d.getLong("portal") > clock,
        () -> post("portal", 0, 1));
    mid("Défi du gardien en arène", 796, 315, 235, 12, DIM);
    gold(
        "Élixir • 5 jetons",
        675,
        334,
        240,
        35,
        d.getInt("tokens") >= 5,
        () -> post("exchange", 0, 1));
    mid("Tes jetons   " + d.getInt("tokens"), 796, 388, 236, 14, GOLD);
    mid("Bonus du bloc personnalisable", 796, 419, 244, 13, TEXT);
    button(
        names[d.getInt("custom")] + "  ›",
        675,
        438,
        241,
        30,
        false,
        () -> post("custom", (d.getInt("custom") + 1) % 7, 1));
  }
}
