package fr.starling;

import static fr.starling.Syl.*;
import static fr.starling.SylMagic.*;

import java.util.Arrays;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * Artwork is sampled in a 960-wide design grid. Labels, costs and hit boxes share the same
 * coordinates.
 */
final class SylScreen extends PetScreen {
  final int npc;
  int sheet = 8, focus, slot, partner, gear, house = -1;
  int[] spell = recipes[0].clone();
  boolean takeaway;
  static final int CREAM = 0xffffe6af, MINT = 0xff89ff93;
  static final String[] titles = {
    "Cultures",
    "Talents",
    "Sorts",
    "Journal",
    "Elfes",
    "Logements",
    "Classe",
    "Défis",
    "Royaume",
    "Montures"
  };
  static final String[] fields = {"Élément", "Forme", "Puissance", "Portée", "Durée", "Contrôle"};

  SylScreen(CompoundTag v) {
    super(v);
    npc = v.getInt("npc");
    partner = 1;
  }

  static void receive(CompoundTag v) {
    var mc = Minecraft.getInstance();
    if (v.getBoolean("open")) mc.setScreen(new SylScreen(v));
    else if (mc.screen instanceof SylScreen s && s.npc == v.getInt("npc")) {
      s.token = v.getLong("session");
      s.accept(v);
    }
  }

  int service() {
    return switch (npc) {
      case 0 -> 6;
      case 3 -> 2;
      case 7 -> 1;
      case 10 -> 7;
      case 11 -> 5;
      case 12 -> 0;
      case 15 -> 9;
      default -> 3;
    };
  }

  void openSheet(int i) {
    sheet = i;
    focus = i == 4 ? npc : 0;
    house = -1;
  }

  void mission(int index) {
    if (npc == index) send("mission", 0, 0, "");
    else {
      openSheet(4);
      focus = index;
    }
  }

  static final int BRASS = 0xffc28b39, INK = 0xff061710;
  static final int[] owner = {12, 7, 3, -1, -1, 11, 0, 10, -1, 15};
  static final String[] roles = {
    "Souveraine du royaume",
    "Commandant de la garde",
    "Maîtresse des archers",
    "Archimage elfique",
    "Alchimiste",
    "Forgeron elfique",
    "Marchande d’équipements",
    "Druidesse",
    "Bibliothécaire",
    "Maître des familiers",
    "Gardien des donjons",
    "Couturière",
    "Herboriste",
    "Explorateur",
    "Marchande secrète",
    "Maître des écuries"
  };
  static final String[] crops = {
    "Blé elfique",
    "Baie lunaire",
    "Fleur de Sylve",
    "Champignon",
    "Carotte dorée",
    "Rose cristalline",
    "Mandragore",
    "Lotus éternel",
    "Arbre à mithril",
    "Fruit du dragon",
    "Raisin de Sylve",
    "Baie rubis",
    "Iris astral",
    "Lotus solaire",
    "Lotus grenat",
    "Lampions féeriques",
    "Clochettes",
    "Fougère étoilée",
    "Rose d’aurore",
    "Baie du crépuscule",
    "Clochette comète",
    "Lotus du solstice"
  };
  static final String[] homes = {
    "Cabane sylvestre",
    "Maison des branches",
    "Villa des Cimes",
    "Manoir ancestral",
    "Palais sylvestre",
    "Domaine céleste"
  };

  void art(int id, int u, int v, int sw, int sh, int x, int y, int w, int h) {
    int tw = id == 4 ? 1774 : 1672, th = id == 4 ? 887 : 941;
    float sx = tw / 960f, sy = th / (id == 4 ? 480f : 540f);
    var texture =
        textures.computeIfAbsent(
            "gui/syl/" + id, k -> new ResourceLocation("starling", "textures/" + k + ".png"));
    g.blit(texture, x, y, w, h, u * sx, v * sy, Math.round(sw * sx), Math.round(sh * sy), tw, th);
  }

  void portrait(int i, int x, int y, int w, int h) {
    if (i == 15) {
      art(9, 737, 98, 203, 101, x, y, w, h);
      return;
    }
    art(
        4,
        new int[] {20, 210, 395, 580, 764}[i % 5],
        new int[] {93, 219, 342}[i / 5],
        171,
        61,
        x,
        y,
        w,
        h);
  }

  void rim(int x, int y, int w, int h, boolean selected) {
    int edge = selected ? MINT : inside(x, y, w, h) ? 0xffffedaa : BRASS;
    g.renderOutline(x, y, w, h, edge);
    for (int s : new int[] {0, 1})
      for (int t : new int[] {0, 1}) {
        int a = x + s * (w - 5), b = y + t * (h - 5);
        g.fill(a, b, a + 5, b + 5, edge);
        g.fill(a + 1, b + 1, a + 4, b + 4, selected ? 0xffffffff : 0xff78411b);
      }
    if (selected) g.renderOutline(x + 2, y + 2, w - 4, h - 4, 0xff75b044);
  }

  void panel(int x, int y, int w, int h, boolean selected) {
    box(x, y, w, h, 0xff563719, selected ? 0xff285932 : 0xf3143322, INK);
    rim(x, y, w, h, selected);
  }

  void action(
      String label, int x, int y, int w, int h, boolean selected, boolean enabled, Runnable fn) {
    boolean over = enabled && inside(x, y, w, h);
    box(
        x,
        y,
        w,
        h,
        !enabled ? 0xff756348 : over ? MINT : selected ? GOLD : BRASS,
        !enabled ? 0xff282921 : over ? 0xff51832b : selected ? 0xff956020 : 0xff214f34,
        !enabled ? INK : selected ? 0xff412404 : INK);
    g.fill(x + 5, y + 2, x + w - 5, y + 3, 0x70ffe894);
    mid(
        label,
        x + w / 2,
        y + h / 2,
        w - 11,
        14,
        enabled ? selected ? 0xffffefae : CREAM : 0xffb5aa92);
    if (enabled) hit(x, y, w, h, fn);
  }

  void b(String label, int x, int y, int w, Runnable fn) {
    action(label, x, y, w, 34, false, true, fn);
  }

  boolean available() {
    return owner[sheet] < 0 || owner[sheet] == npc && d.getInt("rep") >= required[npc];
  }

  void command(String label, int x, int w, String op, int id) {
    action(label, x, 487, w, 36, true, available(), () -> send(op, id, 0, ""));
  }

  void line(String s) {
    mid(s, 480, 454, 908, 16, CREAM);
  }

  void select(int x, int y, int w, int h, int i) {
    rim(x, y, w, h, focus == i && house < 0);
    hit(
        x,
        y,
        w,
        h,
        () -> {
          focus = i;
          house = -1;
        });
  }

  void progress(int x, int y, int w, int value, int max) {
    box(x, y, w, 12, BRASS, INK, 0xff253222);
    int end = x + 3 + (int) ((w - 6) * Math.min(1, value / (double) max));
    if (end > x + 3) g.fillGradient(x + 3, y + 3, end, y + 9, 0xffcdff69, 0xff399448);
  }

  @Override
  public void render(GuiGraphics gg, int x, int y, float dt) {
    g = gg;
    hits.clear();
    now = System.currentTimeMillis();
    scale = Math.min(width / 960f, height / 540f);
    ox = (width - 960 * scale) / 2;
    oy = (height - 540 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xee020e09);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    art(8, 183, 68, 580, 385, 0, 0, 960, 540);
    g.fill(0, 0, 960, 540, 0xb501100a);
    art(0, 0, 0, 960, 62, 0, 0, 960, 62);
    b("×", 911, 12, 36, this::onClose);
    panel(17, 12, 282, 35, false);
    mid(names[npc] + "   •   " + ShopScreen.fmt(money) + " $", 158, 30, 262, 14, GOLD);
    panel(659, 12, 241, 35, false);
    mid(
        available()
            ? rank(d.getInt("rep")) + "   •   " + d.getInt("rep") + " / 8 000"
            : "Accès • " + names[owner[sheet]] + " (" + required[owner[sheet]] + ")",
        780,
        30,
        225,
        13,
        available() ? CREAM : GOLD);
    for (int j = 0; j < 10; j++) {
      int k = (j + 8) % 10;
      action(titles[k], 11 + 94 * j, 65, 91, 30, k == sheet, true, () -> openSheet(k));
    }
    panel(10, 434, 940, 102, false);
    g.fill(38, 474, 922, 475, 0xff87602c);
    switch (sheet) {
      case 8 -> welcome();
      case 4 -> elves();
      case 3 -> journal();
      case 0 -> agriculture();
      case 7 -> challenges();
      case 9 -> mounts();
      case 6 -> paths();
      case 1 -> talents();
      case 2 -> spells();
      case 5 -> housing();
    }
    if (now < noticeUntil && !msg.isBlank()) {
      box(133, 435, 694, 37, GOLD, 0xff17472b, 0xff021608);
      mid(msg, 480, 454, 680, 16, CREAM);
    }
    g.pose().popPose();
  }

  void welcome() {
    int q = d.getInt("quest"), rep = d.getInt("rep");
    art(8, 181, 70, 599, 405, 12, 103, 515, 322);
    rim(12, 103, 515, 322, false);
    panel(536, 103, 412, 322, false);
    portrait(npc, 541, 108, 402, 145);
    mid(names[npc], 742, 274, 385, 23, GOLD);
    mid(roles[npc], 742, 300, 386, 15, MINT);
    mid("Réputation   •   " + rank(rep) + "   " + rep + " / 8 000", 742, 333, 382, 14, CREAM);
    progress(568, 351, 348, rep, 8000);
    mid(q >= 15 ? "Histoire terminée" : quests[q], 742, 394, 380, 17, TEXT);
    line("« " + speech[npc] + " »");
    b("Services • " + titles[service()], 26, 488, 229, () -> openSheet(service()));
    boolean ok = rep >= required[npc];
    action(
        ok
            ? stack(sale[npc]).getHoverName().getString() + "   •   500 $"
            : required[npc] + " de réputation requis",
        267,
        488,
        381,
        34,
        true,
        ok,
        () -> send("buy", 0, 0, ""));
    b("Journal de quête", 659, 488, 272, () -> openSheet(3));
  }

  void elves() {
    for (int i = 0; i < 15; i++) {
      int x = 13 + i % 5 * 188, y = 103 + i / 5 * 109;
      panel(x, y, 182, 104, false);
      portrait(i, x + 3, y + 3, 176, 64);
      mid(names[i], x + 91, y + 78, 170, 14, GOLD);
      mid(roles[i], x + 91, y + 94, 170, 10, CREAM);
      select(x, y, 182, 104, i);
    }
    line(speech[focus]);
    b("‹", 21, 488, 46, () -> focus = (focus + 15) % 16);
    mid(
        names[focus] + "  •  " + roles[focus] + "  •  " + required[focus] + " de réputation",
        311,
        505,
        468,
        14,
        GOLD);
    b("Aethalion", 551, 488, 135, () -> focus = 15);
    b("›", 694, 488, 46, () -> focus = (focus + 1) % 16);
    b("Retour", 755, 488, 174, () -> openSheet(8));
  }

  void journal() {
    int q = d.getInt("quest"), k = Math.min(q, 14);
    panel(12, 103, 388, 322, false);
    int start = Math.max(0, Math.min(8, k - 3));
    for (int i = 0; i < 7; i++) {
      int j = start + i;
      int y = 113 + 43 * i;
      if (j == q) box(22, y, 367, 41, GOLD, 0xff735220, 0xff251c0b);
      left((j + 1) + "   " + quests[j], 35, y + 21, 325, 15, j < q ? MINT : j == q ? GOLD : TEXT);
    }
    panel(410, 103, 538, 322, false);
    art(0, 224, 98, 507, 84, 416, 109, 526, 89);
    mid(q >= 15 ? "Histoire terminée" : quests[k], 679, 231, 503, 22, GOLD);
    mid(q >= 15 ? "Sylvarëa te remercie !" : goals[k], 679, 275, 494, 16, TEXT);
    mid(
        q >= 15
            ? rank(d.getInt("rep"))
            : d.getInt("steps") + " / " + need[k] + "   •   +" + Syl.rep[k] + " de réputation",
        679,
        315,
        495,
        15,
        MINT);
    progress(449, 350, 460, q, 15);
    mid(q + " / 15 quêtes terminées", 679, 389, 490, 14, CREAM);
    line("Contrats de la garde et de l’alchimiste");
    b("Jour • Thalion, 8 fils", 24, 488, 205, () -> mission(1));
    b("Semaine • Faelwen, 8 yeux", 238, 488, 249, () -> mission(4));
    b("Actualiser", 496, 488, 181, () -> send("refresh", 0, 0, ""));
    b("Retour • " + names[npc], 686, 488, 245, () -> openSheet(8));
  }

  int machinePage;

  void preview(String id, int center, int y) {
    g.pose().pushPose();
    g.pose().translate(center - 36, y, 0);
    g.pose().scale(4.5f, 4.5f, 1);
    g.renderItem(stack(id), 0, 0);
    g.pose().popPose();
  }

  void agriculture() {
    int page = focus < 10 ? 0 : focus < 18 ? 1 : 2;
    int firstCrop = page == 2 ? 18 : page * 10;
    int end = page == 0 ? 10 : page == 1 ? 18 : crops.length;
    if (page == 2) {
      panel(390, 104, 558, 144, false);
      mid("Autel de mutation  •  Croisements", 669, 124, 530, 18, GOLD);
      mid(
          "Une récolte par main, puis clic droit sur l’autel pour obtenir deux semences.",
          669,
          147,
          536,
          12,
          CREAM);
      for (int k = 0; k < HybridSeeds.crosses.length; k++) {
        var pair = HybridSeeds.crosses[k];
        mid(pair.description(), 669, 171 + 19 * k, 530, 13, pair.result() == focus ? MINT : CREAM);
      }
    }
    for (int i = firstCrop; i < end; i++) {
      int x = 12 + 94 * (i - firstCrop);
      panel(x, 104, 90, 144, false);
      preview(SylFarm.product[i], x + 45, 108);
      mid(crops[i], x + 45, 193, 82, 12, CREAM);
      mid(SylFarm.minutes[i] + " min", x + 45, 214, 78, 13, GOLD);
      mid("× " + d.getInt("store" + i), x + 45, 234, 79, 12, MINT);
      select(x, 104, 90, 144, i);
    }
    art(0, 300, 365, 366, 30, 297, 253, 366, 30);
    action(
        "Cultures " + (page + 1) + "/3  ›",
        12,
        253,
        188,
        29,
        false,
        true,
        () -> focus = page == 0 ? 10 : page == 1 ? 18 : 0);
    action(
        "Machines " + (machinePage + 1) + "/3  ›",
        760,
        253,
        188,
        29,
        false,
        true,
        () -> machinePage = (machinePage + 1) % 3);
    for (int i = machinePage * 6; i < Math.min(machinePage * 6 + 6, SylGarden.roles.length); i++) {
      int k = i, role = SylGarden.roles[i], x = 12 + i % 6 * 157;
      panel(x, 287, 152, 138, false);
      preview("machine_" + i, x + 76, 291);
      mid(stack("machine_" + i).getHoverName().getString(), x + 76, 380, 144, 12, CREAM);
      boolean installed = !takeaway && d.getBoolean("machine" + role);
      action(
          installed ? "Installée" : 500 * (role + 1) + " $",
          x + 5,
          394,
          142,
          26,
          false,
          !installed && available(),
          () -> send(takeaway ? "takeMachine" : "machine", k, 0, ""));
    }
    long start = d.getLong("cropTime");
    int crop = d.getInt("crop");
    long remain = Math.max(0, start + SylFarm.duration(d, crop) - now - deltaTime);
    line(
        SylFarm.area(d)
            + " cases   •   "
            + stack(SylFarm.product[focus]).getHoverName().getString()
            + " × "
            + d.getInt("store" + focus)
            + (start > 0
                ? "   •   " + crops[crop] + "   " + remain / 1000 + " s"
                : "   •   Au repos"));
    command(focus >= 18 ? "Semer • 1 hybride" : "Semer • 1 graine", 22, 177, "plant", focus);
    command("Récolter", 205, 133, "harvest", focus);
    command(
        "Agrandir • " + (d.getInt("farm") == 4 ? "max" : 2000 * (d.getInt("farm") + 1) + " $"),
        345,
        217,
        "farm",
        0);
    b(
        takeaway ? "Mode • à emporter" : "Mode • sur place",
        569,
        488,
        211,
        () -> takeaway = !takeaway);
    b("Actualiser", 788, 488, 143, () -> send("refresh", 0, 0, ""));
  }

  void challenges() {
    for (int i = 0; i < 3; i++) {
      int x = 13 + 314 * i;
      panel(x, 103, 305, 322, false);
      art(7, 8 + i * 314, 345, 177, 170, x + 5, 108, 295, 240);
      mid(bosses[i], x + 152, 370, 270, 22, GOLD);
      mid(
          (160 + 120 * i) + " PV   •   " + new String[] {"Racines", "Poison", "Flammes"}[i],
          x + 152,
          403,
          269,
          16,
          CREAM);
      select(x, 103, 305, 322, i);
    }
    line("Vaelorn  •  " + bosses[focus] + "  •  Prérequis • " + quests[10 + focus]);
    command("Commencer le défi", 308, 345, "boss", focus);
  }

  void talents() {
    String[] branch = {"Guérison", "Protection", "Esprits", "Nature", "Combat"};
    for (int col = 0; col < 5; col++) {
      int x = 13 + 187 * col;
      panel(x, 103, 182, 323, false);
      mid(branch[col], x + 91, 123, 164, 18, GOLD);
      for (int j = 0; j < 6; j++) {
        int i = col * 6 + j, y = 141 + j * 47;
        art(
            1,
            new int[] {36, 186, 329, 478, 617}[col],
            157 + j * 41,
            38,
            38,
            x + 10,
            y + 4,
            35,
            35);
        left(skills[i], x + 54, y + 14, 119, 13, CREAM);
        int n = d.getInt("rank" + i);
        left(n + " / 5", x + 54, y + 31, 74, 11, n > 0 ? MINT : GOLD);
        select(x + 5, y, 172, 43, i);
      }
    }
    line(
        skills[focus]
            + "   •   "
            + d.getInt("points")
            + " points disponibles   •   "
            + d.getInt("mana")
            + " / 200 mana");
    command("Améliorer • 1 point", 206, 265, "learn", focus);
    command("Lier au sceptre", 488, 265, "equip", focus);
  }

  void paths() {
    panel(12, 104, 311, 320, false);
    art(6, 10, 89, 102, 142, 18, 110, 299, 309);
    int level = d.getInt("class");
    panel(334, 104, 614, 320, false);
    mid(
        level == 0 ? "Les six voies de Sylvarëa" : title(level) + "  •  Niveau " + level,
        641,
        133,
        582,
        21,
        GOLD);
    for (int i = 0; i < 6; i++) {
      int x = 348 + 198 * (i % 3), y = 162 + 120 * (i / 3);
      art(6, 125 + 53 * (i % 3), 115 + 53 * (i / 3), 34, 31, x + 62, y + 8, 62, 57);
      mid(specs[i], x + 93, y + 85, 174, 14, CREAM);
      select(x, y, 187, 110, i);
    }
    line(
        level == 0
            ? d.getBoolean("blood")
                ? "Apporte une rune de la nature au sceau du temple."
                : "Aelwyn • niveau 25, Allié, puis le rituel du temple"
            : specs[d.getInt("spec")]
                + "   •   "
                + d.getInt("xp")
                + " / 100 XP   •   "
                + d.getInt("mana")
                + " mana");
    command("Sang des Anciens • 5 cristaux de mana", 19, 346, "blood", 0);
    command("Choisir • " + specs[focus], 384, 341, "spec", focus);
    b("Talents", 742, 488, 190, () -> openSheet(1));
  }

  void spells() {
    panel(12, 103, 325, 322, false);
    art(2, 7, 48, 162, 200, 18, 109, 158, 195);
    art(2, 700, 120, 240, 111, 181, 109, 150, 92);
    mid(cost(spell) + " mana", 255, 225, 137, 16, MINT);
    mid(spell[4] * 3 + " secondes", 255, 252, 139, 14, TEXT);
    mid(spell[3] * 5 + " blocs", 255, 280, 142, 14, TEXT);
    int template = preset(spell);
    mid(
        template < 0 ? elements[spell[0]] + " • " + forms[spell[1]] : presets[template],
        174,
        336,
        297,
        18,
        GOLD);
    b(
        "‹",
        25,
        371,
        45,
        () -> spell = recipes[template < 0 ? 9 : Math.floorMod(template - 1, 10)].clone());
    mid("Modèle", 174, 388, 137, 15, CREAM);
    b("›", 278, 371, 45, () -> spell = recipes[(template + 1) % 10].clone());
    panel(346, 103, 602, 322, false);
    for (int j = 0; j < 10; j++) {
      int i = j, x = 356 + i % 5 * 117, y = 112 + i / 5 * 69;
      art(2, 422 + i % 5 * 51, 134 + i / 5 * 61, 42, 42, x + 4, y + 11, 39, 39);
      mid(elements[i], x + 76, y + 31, 60, 12, TEXT);
      rim(x, y, 109, 62, spell[0] == i);
      hit(x, y, 109, 62, () -> spell[0] = i);
    }
    String[] vals = {
      elements[spell[0]],
      forms[spell[1]],
      "" + spell[2],
      "" + spell[3],
      "" + spell[4],
      control[spell[5]]
    };
    for (int j = 0; j < 6; j++) {
      int i = j;
      b(
          fields[i] + " • " + vals[i],
          357 + j % 3 * 195,
          260 + j / 3 * 42,
          186,
          () -> {
            spell[i] = (spell[i] + 1) % new int[] {10, 4, 6, 6, 6, 6}[i];
            if (i >= 2 && i <= 4 && spell[i] == 0) spell[i] = 1;
          });
    }
    for (int j = 0; j < 12; j++) {
      int i = j;
      action(
          "" + (i + 1) + (d.contains("spell" + i) ? "*" : ""),
          358 + i * 48,
          365,
          44,
          40,
          slot == i,
          true,
          () -> slot = i);
    }
    int[] saved = d.getIntArray("spell" + slot);
    String label = saved.length == 6 ? elements[saved[0]] + " • " + forms[saved[1]] : "Vide";
    line(
        "Case "
            + (slot + 1)
            + "   •   "
            + label
            + "   •   Puissance + portée + durée   "
            + (spell[2] + spell[3] + spell[4])
            + " / 12");
    command("Kit • 750 $", 60, 253, "materials", 0);
    action(
        valid(spell) ? "Créer le sort" : "Incompatible",
        330,
        487,
        300,
        36,
        true,
        available() && valid(spell) && saved.length == 0,
        () -> send("write", slot, 0, Arrays.toString(spell).replaceAll("[^0-9,]", "")));
    command("Équiper", 648, 253, "equip", slot);
  }

  void housing() {
    for (int j = 0; j < 6; j++) {
      int i = j, x = 13 + i % 3 * 314, y = 103 + 115 * (i / 3);
      panel(x, y, 306, 109, false);
      art(5, 145 + i % 3 * 184, 82 + 157 * (i / 3), 170, 73, x + 5, y + 5, 162, 99);
      mid(homes[i], x + 235, y + 25, 130, 13, CREAM);
      mid(SylFarm.width[i] + " × " + SylFarm.width[i], x + 235, y + 54, 125, 14, TEXT);
      mid(
          d.contains("home" + i) ? "Acquis" : ShopScreen.fmt(SylFarm.prices[i]) + " $",
          x + 235,
          y + 82,
          122,
          15,
          GOLD);
      rim(x, y, 306, 109, house == i);
      hit(x, y, 306, 109, () -> house = i);
    }
    mid("Décorations elfiques", 480, 352, 320, 15, GOLD);
    for (int i = 0; i < 15; i++) {
      int x = 16 + i * 62;
      art(5, 22 + i * 61, 449, 47, 45, x + 3, 372, 51, 48);
      select(x, 368, 57, 56, i);
    }
    line(
        house < 0
            ? stack("syl_decor_" + focus).getHoverName().getString()
            : homes[house]
                + "  •  "
                + SylFarm.width[house]
                + " × "
                + SylFarm.width[house]
                + " blocs");
    if (house < 0) command("Décoration • 250 $", 140, 339, "decor", focus);
    else
      command(
          d.contains("home" + house) ? "Voyager" : "Acheter • " + SylFarm.prices[house] + " $",
          140,
          339,
          "house",
          house);
    command("Visiter / Revenir", 492, 315, "visit", 0);
  }

  void mounts() {
    for (int i = 0; i < 8; i++) {
      int x = 13 + i % 4 * 235, y = 103 + 163 * (i / 4);
      panel(x, y, 228, 158, false);
      art(9, 141 + i % 4 * 142, 103 + i / 4 * 192, 130, 87, x + 4, y + 4, 220, 114);
      mid(Sky.names[i], x + 114, y + 137, 204, 16, CREAM);
      select(x, y, 228, 158, i);
    }
    int lv = d.getInt("ride" + focus);
    long remain = d.getLong("egg" + focus) - now - deltaTime;
    line(
        Sky.names[focus]
            + "   •   "
            + (lv > 0
                ? "Niv. "
                    + lv
                    + "   •   Lien "
                    + d.getInt("bond" + focus)
                    + "   •   "
                    + (Math.round((Sky.speed[focus] + lv * .04) * 100) / 100d)
                    + " blocs/s"
                : d.contains("egg" + focus)
                    ? Math.max(0, remain / 1000) + " s"
                    : Sky.delay[focus] + " min")
            + "   •   "
            + stack("gear_" + gear).getHoverName().getString()
            + (d.getBoolean("gear" + focus + "." + gear) ? " équipée" : ""));
    command("Œuf • " + 1500 * (focus + 1) + " $", 16, 136, "egg", focus);
    command("Incuber / Éclore", 156, 138, "hatchMount", focus);
    command("Choisir", 298, 85, "selectMount", focus);
    command("Niv. + • " + lv * 100 + " $", 388, 140, "train", focus);
    b("Parent " + (partner + 1), 533, 488, 89, () -> partner = (partner + 1) % 8);
    action("Élever", 626, 488, 76, 34, false, available(), () -> send("breed", focus, partner, ""));
    b("Pièce " + (gear + 1), 707, 488, 82, () -> gear = (gear + 1) % 5);
    action(
        "Équiper • 1 000 $",
        793,
        488,
        150,
        34,
        true,
        available(),
        () -> send("gear", focus, gear, ""));
  }
}
