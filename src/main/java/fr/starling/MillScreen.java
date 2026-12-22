package fr.starling;

import static fr.starling.MillEngine.*;

import java.util.ArrayList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
    modid = "starling",
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.MOD)
public class MillScreen extends AbstractContainerScreen<MillMenu> {
  static final int GOLD = 0xffffd681, CREAM = 0xfffff1d1, CYAN = 0xff74eeff;
  static final String[] TABS = {
    "Production", "Recettes", "Améliorations", "Maintenance", "Statistiques"
  };
  static final ResourceLocation WOOD = new ResourceLocation("starling", "textures/gui/mill.png");

  boolean inner;

  record Hit(int x, int y, int w, boolean inner, Runnable action) {
    boolean over(double mx, double my) {
      if (inner) {
        mx -= 22;
        my = (my - 39) / .776f;
      }
      return mx >= x && mx < x + w && my >= y && my < y + 16;
    }
  }

  final ArrayList<Hit> hits = new ArrayList<>();
  GuiGraphics g;
  int mx, my;
  ItemStack hover = ItemStack.EMPTY;

  @SubscribeEvent
  public static void setup(FMLClientSetupEvent e) {
    e.enqueueWork(() -> MenuScreens.register(Mill.MENU.get(), MillScreen::new));
  }

  MillScreen(MillMenu menu, Inventory inv, Component name) {
    super(menu, inv, name);
    imageWidth = 360;
    imageHeight = 240;
  }

  int d(int i) {
    return menu.data.get(i);
  }

  int tier() {
    return d(1);
  }

  void send(int action) {
    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
  }

  void text(String s, int x, int y, int width, int c) {
    float scale = Math.min(1f, (float) width / Math.max(1, font.width(s)));
    g.pose().pushPose();
    g.pose().translate(x, y + 4, 0);
    g.pose().scale(scale, scale, 1);
    g.drawCenteredString(font, s, 0, -4, c);
    g.pose().popPose();
  }

  void panel(int x, int y, int w, int h, int edge, int color) {
    g.fill(x, y, x + w, y + h, edge);
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xff1d121e);
    g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, color, 0xff261823);
  }

  void button(String s, int x, int y, int w, boolean selected, Runnable action) {
    Hit hit = new Hit(x, y, w, inner, action);
    hits.add(hit);
    boolean over = mx >= x && mx < x + w && my >= y && my < y + 16;
    panel(
        x,
        y,
        w,
        16,
        over ? CREAM : selected ? GOLD : 0xff9f7152,
        selected ? 0xffab5d16 : over ? 0xff865ac0 : 0xff634030);
    boolean nav = x == 18 && y < 153;
    if (nav) g.fill(x + 3, y + 2, x + w - 3, y + 3, selected ? 0xffffd681 : 0xff977759);
    text(s, x + w / 2 + (nav ? 7 : 0), y + 4, w - (nav ? 20 : 6), selected || over ? GOLD : CREAM);
  }

  void icon(ItemStack s, int x, int y) {
    g.renderItem(s, x, y);
    g.renderItemDecorations(font, s, x, y);
    if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hover = s;
  }

  void costs(int action, int y) {
    var list = remaining(action, tier(), (d(14) & 65535) | (d(15) << 16));
    for (int i = 0; i < list.size(); i++) {
      var s = list.get(i);
      icon(s, 112, y + i * 19);
      text(s.getCount() + " × " + s.getHoverName().getString(), 199, y + 4 + i * 19, 132, CREAM);
    }
  }

  float zoom = 1;

  double local(double value, int origin) {
    return (value - origin) / zoom + origin;
  }

  public boolean mouseClicked(double x, double y, int b) {
    x = local(x, leftPos);
    y = local(y, topPos);
    if (b == 0)
      for (Hit hit : hits)
        if (hit.over(x - leftPos, y - topPos)) {
          hit.action.run();
          return true;
        }
    return super.mouseClicked(x, y, b);
  }

  public boolean mouseReleased(double x, double y, int button) {
    return super.mouseReleased(local(x, leftPos), local(y, topPos), button);
  }

  public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
    return super.mouseDragged(local(x, leftPos), local(y, topPos), button, dx / zoom, dy / zoom);
  }

  public void render(GuiGraphics g, int x, int y, float dt) {
    renderBackground(g);
    zoom = Math.min(width / 368f, height / 248f);
    leftPos = (int) ((width - imageWidth * zoom) / 2);
    topPos = (int) ((height - imageHeight * zoom) / 2);
    g.pose().pushPose();
    g.pose().translate(leftPos, topPos, 0);
    g.pose().scale(zoom, zoom, 1);
    g.pose().translate(-leftPos, -topPos, 0);
    super.render(g, (int) local(x, leftPos), (int) local(y, topPos), dt);
    g.pose().popPose();
    renderTooltip(g, x, y);
    if (!hover.isEmpty()) g.renderTooltip(font, hover, x, y);
  }

  protected void renderLabels(GuiGraphics g, int x, int y) {}

  void emblem(ItemStack item, int x, int y, float scale) {
    g.pose().pushPose();
    g.pose().translate(x, y, 0);
    g.pose().scale(scale, scale, 1);
    g.renderItem(item, 0, 0);
    g.pose().popPose();
  }

  void action(String label, int x, int color, Runnable fn) {
    var hit = new Hit(x, 208, 87, false, fn);
    hits.add(hit);
    boolean over = hit.over(mx, my);
    panel(x, 207, 87, 18, over ? CREAM : 0xffe6a658, over ? 0xffba8644 : color);
    g.fill(x + 4, 209, x + 83, 210, 0x88ffffff);
    text(label, x + 49, 212, 65, CREAM);
  }

  protected void renderBg(GuiGraphics gfx, float dt, int x, int y) {
    g = gfx;
    mx = x - leftPos;
    my = y - topPos;
    hits.clear();
    hover = ItemStack.EMPTY;
    g.pose().pushPose();
    g.pose().translate(leftPos, topPos, 0);
    g.blit(WOOD, 0, 0, 0, 0, 360, 240, 360, 240);
    g.pose().pushPose();
    g.pose().translate(180, 41, 0);
    g.pose().scale(1.72f, 1.72f, 1);
    g.drawCenteredString(
        font,
        Component.literal("Moulin Mécanique").withStyle(net.minecraft.ChatFormatting.BOLD),
        0,
        -4,
        0xffffe7a1);
    g.pose().popPose();

    var icons =
        new net.minecraft.world.item.Item[] {
          Mill.item("mill_plan"),
          Items.BOOK,
          Items.SPECTRAL_ARROW,
          Mill.item("repair_kit"),
          Items.COMPARATOR
        };
    for (int i = 0; i < 5; i++) {
      int t = i, b = 67 + 17 * i;
      button(
          TABS[i],
          18,
          b,
          70,
          i == menu.tab,
          () -> {
            menu.tab = t;
            menu.inventory = false;
          });
      emblem(new ItemStack(icons[i]), 21, b + 2, .73f);
    }
    if (menu.tab != 0 || d(0) < 6) {
      panel(98, 60, 238, 89, 0xffdca859, 0xff4a2818);
      g.pose().pushPose();
      g.pose().translate(22, 39, 0);
      g.pose().scale(1, .776f, 1);
      int oldX = mx, oldY = my;
      mx -= 22;
      my = (int) ((my - 39) / .776f);
      inner = true;
      switch (menu.tab) {
        case 0 -> restoration();
        case 1 -> recipes();
        case 2 -> upgrades();
        case 3 -> maintenance();
        case 4 -> stats();
      }
      inner = false;
      mx = oldX;
      my = oldY;
      g.pose().popPose();
    } else production();

    if (menu.tab == 0 && d(0) == 6)
      button(
          menu.inventory ? "Fermer" : "Inventaire",
          18,
          157,
          70,
          menu.inventory,
          () -> menu.inventory = !menu.inventory);
    if (menu.inventory) {
      panel(95, 147, 170, 80, GOLD, 0xff633516);
      text("Maj + clic", 302, 174, 56, GOLD);
      text("Transférer", 302, 188, 56, CREAM);
    } else dashboard();
    for (var slot : menu.slots)
      if (slot.isActive()) panel(slot.x - 1, slot.y - 1, 18, 18, 0xff966844, 0xff321e17);
    g.pose().popPose();
  }

  void dashboard() {
    int percent = Math.min(100, d(4) * 100 / Math.max(1, d(12)));
    if (!targets(d(0)).isEmpty())
      percent = 100 * Integer.bitCount((d(14) & 65535) | (d(15) << 16)) / targets(d(0)).size();
    panel(98, 153, 238, 22, 0xffdf9a49, 0xff653219);
    text(
        d(0) < 6 ? PHASE[d(0)] : STATUS[d(3)] + (d(3) == 5 ? " en cours…" : ""),
        152,
        160,
        99,
        CREAM);
    gauge(207, 162, 94, percent, 100, 0xff20dcff);
    text(percent + " %", 318, 160, 28, CYAN);
    int hp = d(13);
    for (int i = 0; i < 3; i++) panel(36 + 97 * i, 177, 95, 27, 0xffb87535, 0xff512710);
    emblem(new ItemStack(Items.FEATHER), 41, 182, 1);
    emblem(new ItemStack(Mill.item("iron_gear")), 137, 182, 1);
    emblem(new ItemStack(Items.NETHER_STAR), 235, 182, 1);
    text("Vent  " + (50 * d(2)) + " %", 91, 182, 64, CYAN);
    gauge(61, 195, 61, d(2), 4, 0xff21dafa);
    text("Durabilité " + hp + " %", 189, 182, 67, CREAM);
    gauge(158, 195, 61, hp, 100, hp <= 20 ? 0xffff805c : 0xff8ee446);
    text("Niveau " + (tier() + 1) + " / 5", 285, 182, 62, GOLD);
    for (int i = 0; i < 5; i++)
      g.fill(256 + i * 12, 194, 266 + i * 12, 200, i <= tier() ? 0xffffb636 : 0xff674739);
    action("Améliorer", 82, 0xff9b32de, () -> menu.tab = 2);
    action("Réparer", 190, 0xff168fc6, () -> menu.tab = 3);
    emblem(new ItemStack(Items.SPECTRAL_ARROW), 86, 209, .85f);
    emblem(new ItemStack(Mill.item("repair_kit")), 194, 209, .85f);
  }

  void gauge(int x, int y, int w, int value, int max, int color) {
    g.fill(x - 1, y - 1, x + w + 1, y + 5, 0xff120f23);
    int fill = w * value / max;
    g.fill(x, y, x + fill, y + 4, color);
    g.fill(x, y, x + fill, y + 1, 0x85ffffff);
  }

  void restoration() {
    int stage = d(0);
    if (stage < 6) {
      text("Restauration  " + (stage + 1) + " / 6   •   " + PHASE[stage], 194, 32, 208, GOLD);
      text(
          new String[] {
                "Déblayer les débris qui bloquent la transmission",
                "Consolider murs, toit, supports et stockage",
                "Remplacer les engrenages et l’axe cassés",
                "Rentoiler les pales abîmées",
                "Changer les meules fissurées",
                "Activer puis insérer du blé pour le premier essai"
              }
              [stage],
          194,
          45,
          210,
          CREAM);
      costs(stage, 56);
      if (stage == 0 || stage == 5) icon(new ItemStack(Mill.BLOCK.get()), 186, 75);
      button(
          stage == 0 ? "Nettoyer" : stage == 5 ? "Démarrer" : "Installer",
          126,
          117,
          120,
          true,
          () -> send(stage));
      if (!targets(stage).isEmpty())
        button(
            "Guide",
            257,
            117,
            43,
            false,
            () -> {
              send(14);
              minecraft.player.closeContainer();
            });
    }
  }

  void production() {
    text("Entrée", 130, 65, 53, GOLD);
    text("Sortie", 304, 65, 53, GOLD);
    panel(100, 74, 60, 60, GOLD, 0xff924619);
    panel(274, 74, 60, 60, GOLD, 0xff924619);
    int pages = CAP[tier()] / 9;
    if (pages > 1) {
      button("‹", 275, 135, 15, false, () -> menu.page = Math.floorMod(menu.page - 1, pages));
      button("›", 318, 135, 15, false, () -> menu.page = (menu.page + 1) % pages);
      text((menu.page + 1) + "/" + pages, 304, 139, 23, CREAM);
    }
    int offset =
        d(3) == 5 && d(5) == 0 && d(13) <= 20 ? (int) (System.currentTimeMillis() / 90 % 3) - 1 : 0;
    for (int x : new int[] {164, 260}) text("→", x + offset, 105, 14, GOLD);
  }

  void recipes() {
    var list = Milling.recipes(minecraft.level);
    for (int i = 0; i < Math.min(10, list.size()); i++) {
      var r = list.get(i);
      int x = 91 + 106 * (i / 5), y = 30 + i % 5 * 21;
      icon(r.getIngredients().get(0).getItems()[0], x, y);
      text("→", x + 26, y + 4, 12, GOLD);
      icon(r.getResultItem(minecraft.level.registryAccess()), x + 37, y);
      text(r.seconds + " s", x + 78, y + 4, 36, CREAM);
    }
  }

  void upgrades() {
    int t = tier();
    text("Niveau " + (t + 1) + "   •   " + NAMES[t], 194, 35, 194, GOLD);
    if (t == 4) {
      text("Niveau maximal", 194, 80, 170, CYAN);
      return;
    }
    text(
        NAMES[t + 1] + "   •   " + CAP[t + 1] + " cases   •   ×" + SPEED[t + 1] / 2.0,
        194,
        51,
        196,
        CREAM);
    costs(6, 68);
    if (d(0) == 6 && (d(10) != 0 || d(11) != 0))
      button("Améliorer", 144, 114, 100, true, () -> send(20 + t));
    else text("Terminer un premier broyage", 194, 117, 176, GOLD);
  }

  void maintenance() {
    if (d(0) < 6) {
      String[] faults = {
        "Débris dans le mécanisme",
        "Murs, toiture et coffre détériorés",
        "Engrenages, transmission et axe bloqués",
        "Pales endommagées",
        "Meules fissurées",
        "Essai de mise en service"
      };
      for (int i = 0; i < faults.length; i++) {
        text(i < d(0) ? "OK" : "" + (i + 1), 99, 33 + i * 17, 20, i < d(0) ? CYAN : GOLD);
        text(
            i < d(0) ? PHASE[i] : faults[i],
            204,
            33 + i * 17,
            185,
            i < d(0) ? CYAN : i == d(0) ? GOLD : CREAM);
      }
      return;
    }
    for (int i = 0; i < 4; i++) {
      int id = i + 9, y = 30 + i * 20;
      text(PART[i] + "  " + d(6 + i) + "/" + MAX[i], 148, y + 4, 117, CREAM);
      icon(bill(id, tier()).get(0), 210, y);
      button("Remplacer", 233, y, 65, false, () -> send(id));
    }
    button("Huile  •  " + d(5) + " cycles", 90, 116, 99, false, () -> send(7));
    button("Kit  •  +25 %", 197, 116, 97, false, () -> send(8));
  }

  void stats() {
    text(
        "Production cumulée   •   " + ((d(10) & 65535) | d(11) << 16) + " objets",
        194,
        34,
        205,
        GOLD);
    text("Farine / h à vent normal   •   " + 360 * SPEED[tier()], 194, 51, 200, CREAM);
    text(
        "Vent   " + 50 * d(2) + " %     •     Stock   " + CAP[tier()] + " cases",
        194,
        68,
        200,
        CYAN);
    text("Entrée par le haut ou les côtés, sortie dessous", 194, 85, 205, CREAM);
    text("Débloquer entrées et produits dans /craft", 194, 99, 205, CREAM);
    if (d(0) == 6) button("Utiliser mes déblocages", 117, 115, 153, false, () -> send(13));
  }
}
