package fr.starling;

import static fr.starling.Syl.*;
import static fr.starling.SylMagic.*;

import java.util.Arrays;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/** An illustrated atlas with a separate live action strip. All geometry uses atlas coordinates. */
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
    focus = 0;
    house = -1;
  }

  void mission(int index) {
    if (npc == index) send("mission", 0, 0, "");
    else {
      openSheet(4);
      focus = index;
    }
  }

  void frame(int x, int y, int w, int h, boolean selected) {
    if (selected || inside(x, y, w, h)) {
      int c = selected ? GOLD : MINT;
      g.fill(x, y, x + w, y + h, 0x297fff68);
      g.fill(x, y, x + w, y + 2, c);
      g.fill(x, y + h - 2, x + w, y + h, c);
      g.fill(x, y, x + 2, y + h, c);
      g.fill(x + w - 2, y, x + w, y + h, c);
    }
  }

  void pick(int x, int y, int w, int h, int i) {
    frame(x, y, w, h, focus == i && house < 0);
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

  void b(String label, int x, int y, int w, Runnable fn) {
    boolean h = inside(x, y, w, 26);
    box(x, y, w, 26, h ? MINT : 0xffcb9440, h ? 0xff305f32 : 0xff113624, 0xff02110b);
    mid(label, x + w / 2, y + 13, w - 8, 12, h ? MINT : CREAM);
    hit(x, y, w, 26, fn);
  }

  void command(String label, int x, int w, String op, int id) {
    b(label, x, 611, w, () -> send(op, id, 0, ""));
  }

  void line(String s) {
    mid(s, 480, 593, 920, 14, CREAM);
  }

  void live(String s, int x, int y, int w) {
    g.fill(x, y, x + w, y + 17, 0xff03190d);
    mid(s, x + w / 2, y + 8, w - 3, 11, MINT);
  }

  void portrait() {
    if (npc == 15) return;
    g.blit(
        new ResourceLocation("starling", "textures/gui/syl/4.png"),
        10,
        578,
        100,
        62,
        (float) (26 + (npc % 5) * 344),
        (float) (196 + (npc / 5) * 218),
        303,
        177,
        1774,
        887);
  }

  @Override
  public void render(GuiGraphics gg, int x, int y, float dt) {
    g = gg;
    hits.clear();
    now = System.currentTimeMillis();
    scale = Math.min(width / 960f, height / 648f);
    ox = (width - 960 * scale) / 2;
    oy = (height - 648 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xda020e09);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    box(0, 539, 960, 108, 0xffdbaa4e, 0xff0a271c, 0xff021108);
    pic("gui/syl/" + sheet, 0, sheet == 4 ? 30 : 0, 960, sheet == 4 ? 480 : 540);
    for (int j = 0; j < 10; j++) {
      int k = j;
      b(titles[k], 5 + j * 95, 546, 93, () -> openSheet(k));
      if (j == sheet) g.fill(9 + j * 95, 570, 94 + j * 95, 572, MINT);
    }
    b("×", 923, 6, 30, this::onClose);
    int rep = d.getInt("rep"), q = d.getInt("quest"), level = d.getInt("class");
    switch (sheet) {
      case 8 -> {
        portrait();
        left(
            names[npc] + "   •   " + rank(rep) + "   " + rep + " / 8 000   •   " + money + " $",
            123,
            589,
            805,
            14,
            GOLD);
        left(speech[npc], 123, 602, 802, 11, TEXT);
        b("Services • " + titles[service()], 122, 614, 196, () -> openSheet(service()));
        b(
            stack(sale[npc]).getHoverName().getString() + " • 500 $",
            326,
            614,
            252,
            () -> send("buy", 0, 0, ""));
        b("Réputation requise • " + required[npc], 587, 614, 201, () -> openSheet(3));
        b("Quête en cours", 796, 614, 147, () -> openSheet(3));
        hit(4, 76, 164, 92, () -> openSheet(6));
        hit(3, 197, 164, 100, () -> openSheet(7));
        hit(3, 338, 169, 100, () -> openSheet(2));
        hit(784, 186, 172, 111, () -> openSheet(5));
        hit(780, 349, 173, 110, () -> openSheet(0));
      }
      case 4 -> {
        for (int i = 0; i < 15; i++) pick(14 + i % 5 * 187, 128 + i / 5 * 118, 183, 113, i);
        line(names[focus] + "  •  " + speech[focus]);
        b(
            "Accès à " + required[focus] + " points de réputation",
            250,
            611,
            460,
            () -> openSheet(8));
      }
      case 3 -> {
        line(
            q >= 15
                ? "Histoire terminée • " + rank(rep)
                : quests[q]
                    + "   •   "
                    + goals[q]
                    + "   •   "
                    + d.getInt("steps")
                    + " / "
                    + need[q]
                    + "    +"
                    + Syl.rep[q]);
        live("" + money + " $", 9, 151, 82);
        live(rank(rep) + " • " + rep + " / 8000", 701, 171, 234);
        live("Journal du joueur", 372, 55, 291);
        live(q >= 15 ? "Toutes les étapes sont terminées" : goals[q], 505, 167, 164);
        live(
            q >= 15
                ? "15 / 15"
                : d.getInt("steps") + " / " + need[q] + "  •  +" + Syl.rep[q] + " réputation",
            505,
            187,
            164);
        live("Progression • " + q + " / 15", 505, 241, 164);
        for (int j = 0; j < 6; j++) {
          int k = Math.min(9, Math.max(0, q - 2)) + j;
          live((k < q ? "✔ " : "") + quests[k], 356, 83 + j * 28, 146);
        }
        live(q >= 15 ? "Histoire terminée" : quests[q], 502, 83, 169);
        b("Jour • Thalion, 8 fils", 24, 611, 205, () -> mission(1));
        b("Semaine • Faelwen, 8 yeux", 238, 611, 249, () -> mission(4));
        b("Ma progression", 496, 611, 181, () -> send("refresh", 0, 0, ""));
        b("Retour • " + names[npc], 686, 611, 245, () -> openSheet(8));
      }
      case 6 -> {
        for (int i = 0; i < 6; i++) pick(96 + 57 * (i % 3), 111 + 58 * (i / 3), 56, 55, i);
        line(
            level == 0
                ? "Aelwyn • niveau 25, Allié, Sang des Anciens puis rune au temple"
                : title(level)
                    + " "
                    + level
                    + " • "
                    + d.getInt("xp")
                    + " / 100 XP • "
                    + specs[d.getInt("spec")]
                    + " • "
                    + d.getInt("mana")
                    + " mana");
        command("Sang des Anciens • 5 cristaux de mana", 19, 346, "blood", 0);
        b("‹", 387, 611, 33, () -> focus = (focus + 5) % 6);
        command("Choisir • " + specs[focus], 424, 300, "spec", focus);
        b("›", 728, 611, 33, () -> focus = (focus + 1) % 6);
        b("Talents", 779, 611, 154, () -> openSheet(1));
      }
      case 1 -> {
        for (int i = 0; i < 30; i++) {
          int u = 26 + (i / 6) * 145, v = 156 + 41 * (i % 6);
          pick(u, v, 139, 40, i);
          live(d.getInt("rank" + i) + "/5", u + 84, v + 21, 45);
        }
        live("Points disponibles • " + d.getInt("points"), 214, 445, 211);
        live((level == 0 ? "Visiteur" : title(level)) + " • " + level, 754, 15, 175);
        live(skills[focus], 759, 105, 182);
        line(
            "Sylwen • "
                + skills[focus]
                + " • rang "
                + d.getInt("rank" + focus)
                + " / 5 • "
                + d.getInt("points")
                + " points • mana "
                + d.getInt("mana")
                + "/200");
        command("Améliorer • 1 point", 206, 265, "learn", focus);
        command("Lier au sceptre", 488, 265, "equip", focus);
        hit(758, 393, 182, 40, () -> send("learn", focus, 0, ""));
        for (int i = 0; i < 6; i++) {
          int a = new int[] {6, 1, 2, 9, 0, 5}[i];
          hit(49 + i * 149, 485, 145, 48, () -> openSheet(a));
        }
      }
      case 2 -> {
        for (int i = 0; i < 10; i++) {
          int k = i;
          int u = 419 + 54 * (i % 5), v = 135 + 63 * (i / 5);
          frame(u, v, 52, 61, spell[0] == i);
          hit(u, v, 52, 61, () -> spell[0] = k);
        }
        String[] vals = {
          elements[spell[0]],
          forms[spell[1]],
          "" + spell[2],
          "" + spell[3],
          "" + spell[4],
          control[spell[5]]
        };
        for (int i = 0; i < 6; i++) {
          int k = i;
          int u = 9 + 157 * i;
          b(
              fields[i] + " • " + vals[i],
              u,
              610,
              153,
              () -> {
                int max = new int[] {10, 4, 6, 6, 6, 6}[k];
                spell[k] = (spell[k] + 1) % max;
                if (k >= 2 && k <= 4 && spell[k] == 0) spell[k] = 1;
              });
        }
        int template = preset(spell);
        b("‹", 173, 117, 27, () -> spell = recipes[Math.floorMod(template - 1, 10)].clone());
        live(
            template < 0 ? elements[spell[0]] + " • " + forms[spell[1]] : presets[template],
            201,
            121,
            161);
        b("›", 362, 117, 27, () -> spell = recipes[(template + 1) % 10].clone());
        hit(188, 151, 98, 36, () -> spell[0] = (spell[0] + 1) % 10);
        hit(291, 151, 95, 36, () -> spell[1] = (spell[1] + 1) % 4);
        hit(193, 204, 192, 42, () -> spell[2] = spell[2] % 5 + 1);
        hit(193, 251, 192, 42, () -> spell[3] = spell[3] % 5 + 1);
        hit(193, 297, 192, 38, () -> spell[5] = (spell[5] + 1) % 6);
        for (int j = 0; j < 8; j++) {
          int k = j;
          hit(187 + j * 60, 340, 58, 87, () -> slot = k);
        }
        live("Mana • " + cost(spell), 728, 330, 200);
        live("Durée • " + (spell[4] * 3) + " s", 728, 349, 200);
        live("Portée • " + (spell[3] * 5) + " blocs", 728, 368, 200);

        b("Kit • 750 $", 15, 576, 142, () -> send("materials", 0, 0, ""));
        b("‹", 173, 576, 35, () -> slot = (slot + 11) % 12);
        b("›", 548, 576, 35, () -> slot = (slot + 1) % 12);
        int[] saved = d.getIntArray("spell" + slot);
        String label = saved.length == 6 ? elements[saved[0]] + " • " + forms[saved[1]] : "Vide";
        mid(
            (slot + 1) + " / 12 • " + label + " • " + cost(spell) + " mana",
            378,
            590,
            329,
            12,
            CREAM);
        Runnable write =
            () -> send("write", slot, 0, Arrays.toString(spell).replaceAll("[^0-9,]", ""));
        b(valid(spell) ? "Créer le sort" : "Incompatible", 597, 576, 168, write);
        hit(699, 429, 240, 50, write);
        b("Équiper", 773, 576, 158, () -> send("equip", slot, 0, ""));
      }
      case 0 -> {
        for (int i = 0; i < 10; i++) pick(8 + 95 * i, 209, 92, 155, i);
        for (int i = 0; i < 6; i++) {
          int k = i;
          int u = 8 + 158 * i;
          live(
              !takeaway && d.getBoolean("machine" + i) ? "Installée" : 500 * (i + 1) + " $",
              u,
              508,
              145);
          hit(u, 389, 151, 145, () -> send(takeaway ? "takeMachine" : "machine", k, 0, ""));
        }
        long start = d.getLong("cropTime");
        int crop = d.getInt("crop");
        long left = Math.max(0, start + SylFarm.duration(d, crop) - now - deltaTime);
        line(
            "Thalwen • "
                + SylFarm.area(d)
                + " cases • "
                + stack(SylFarm.product[focus]).getHoverName().getString()
                + " × "
                + d.getInt("store" + focus)
                + (start > 0
                    ? "   •   Culture " + (crop + 1) + " • " + left / 1000 + " s"
                    : "   •   Au repos"));
        command("Semer • 1 graine", 20, 218, "plant", focus);
        command("Récolter", 247, 192, "harvest", focus);
        command(
            "Agrandir • " + (d.getInt("farm") == 4 ? "max" : 2000 * (d.getInt("farm") + 1) + " $"),
            448,
            257,
            "farm",
            0);
        b(
            takeaway ? "Mode • à emporter" : "Mode • sur place",
            714,
            611,
            216,
            () -> takeaway = !takeaway);
        b("Actualiser", 833, 8, 90, () -> send("refresh", 0, 0, ""));
      }
      case 5 -> {
        for (int i = 0; i < 15; i++) pick(12 + i * 62, 438, 61, 91, i);
        for (int i = 0; i < 6; i++) {
          int k = i, u = 139 + i % 3 * 186, v = 78 + 157 * (i / 3);
          frame(u, v, 181, 152, house == i);
          hit(u, v, 181, 152, () -> house = k);
        }
        live("" + money + " $", 12, 144, 106);
        line(
            "Miralys • "
                + (house < 0
                    ? stack("syl_decor_" + focus).getHoverName().getString()
                    : SylFarm.width[house] + " × " + SylFarm.width[house] + " blocs")
                + " • "
                + money
                + " $");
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
      case 7 -> {
        for (int i = 0; i < 3; i++) pick(7 + 317 * i, 335, 309, 190, i);
        line("Vaelorn  •  " + bosses[focus] + "  •  Prérequis • " + quests[10 + focus]);
        command("Commencer le défi", 308, 345, "boss", focus);
      }
      case 9 -> {
        for (int i = 0; i < 8; i++) {
          int u = 126 + i % 4 * 144, v = 94 + 188 * (i / 4);
          pick(u, v, 142, 186, i);
          live("Niv. " + d.getInt("ride" + i), u + 16, v + 124, 112);
        }
        long remain = d.getLong("egg" + focus) - now - deltaTime;
        int lv = d.getInt("ride" + focus);
        live(Sky.names[focus], 727, 193, 206);
        live("Niveau " + lv + " • lien " + d.getInt("bond" + focus), 729, 226, 202);
        line(
            "Aethalion • "
                + Sky.names[focus]
                + "  •  "
                + (lv > 0
                    ? "Niv. "
                        + lv
                        + " • "
                        + (Math.round((Sky.speed[focus] + lv * .04) * 100) / 100d)
                        + " blocs/s"
                    : d.contains("egg" + focus)
                        ? Math.max(0, remain / 1000) + " s"
                        : Sky.delay[focus] + " min")
                + "  •  "
                + money
                + " $");
        command("Œuf • " + 1500 * (focus + 1) + " $", 9, 141, "egg", focus);
        command("Incuber / Éclore", 154, 140, "hatchMount", focus);
        command("Choisir", 298, 85, "selectMount", focus);
        command("Niv. + • " + lv * 100 + " $", 388, 140, "train", focus);
        b("Parent " + (partner + 1), 533, 611, 89, () -> partner = (partner + 1) % 8);
        b("Élever", 626, 611, 76, () -> send("breed", focus, partner, ""));
        b("Pièce " + (gear + 1), 707, 611, 82, () -> gear = (gear + 1) % 5);
        live(
            stack("gear_" + gear).getHoverName().getString()
                + (d.getBoolean("gear" + focus + "." + gear) ? " ✔" : ""),
            729,
            376,
            204);
        hit(728, 457, 66, 47, () -> send("train", focus, 0, ""));
        hit(861, 457, 70, 47, () -> send("selectMount", focus, 0, ""));
        b("Équiper • 1 000 $", 793, 611, 156, () -> send("gear", focus, gear, ""));
      }
    }
    if (sheet != 8 && sheet != 3 && sheet != 4 && service() != sheet)
      live(
          "Aperçu • service auprès de "
              + names[
                  switch (sheet) {
                    case 0 -> 12;
                    case 1 -> 7;
                    case 2 -> 3;
                    case 5 -> 11;
                    case 7 -> 10;
                    case 9 -> 15;
                    default -> 0;
                  }],
          260,
          6,
          440);
    if (now < noticeUntil) {
      box(162, 497, 636, 34, GOLD, 0xff17472b, 0xff021608);
      mid(msg, 480, 514, 613, 15, CREAM);
    }
    g.pose().popPose();
  }
}
