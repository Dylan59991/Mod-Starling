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

  record Hit(int x, int y, int w, Runnable action) {
    boolean over(double mx, double my) {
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
    imageWidth = 312;
    imageHeight = 232;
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
    Hit hit = new Hit(x, y, w, action);
    hits.add(hit);
    boolean over = hit.over(mx, my);
    panel(
        x,
        y,
        w,
        16,
        over ? CREAM : selected ? GOLD : 0xff9f7152,
        selected ? 0xffab5d16 : over ? 0xff865ac0 : 0xff634030);
    text(s, x + w / 2, y + 4, w - 6, selected || over ? GOLD : CREAM);
  }

  void icon(ItemStack s, int x, int y) {
    g.renderItem(s, x, y);
    g.renderItemDecorations(font, s, x, y);
    if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hover = s;
  }

  void costs(int action, int y) {
    var list = bill(action, tier());
    for (int i = 0; i < list.size(); i++) {
      var s = list.get(i);
      icon(s, 112, y + i * 19);
      text(s.getCount() + " × " + s.getHoverName().getString(), 199, y + 4 + i * 19, 132, CREAM);
    }
  }

  public boolean mouseClicked(double x, double y, int b) {
    if (b == 0)
      for (Hit hit : hits)
        if (hit.over(x - leftPos, y - topPos)) {
          hit.action.run();
          return true;
        }
    return super.mouseClicked(x, y, b);
  }

  public void render(GuiGraphics g, int x, int y, float dt) {
    renderBackground(g);
    super.render(g, x, y, dt);
    renderTooltip(g, x, y);
    if (!hover.isEmpty()) g.renderTooltip(font, hover, x, y);
  }

  protected void renderLabels(GuiGraphics g, int x, int y) {}

  protected void renderBg(GuiGraphics gfx, float dt, int x, int y) {
    g = gfx;
    mx = x - leftPos;
    my = y - topPos;
    hits.clear();
    hover = ItemStack.EMPTY;
    g.pose().pushPose();
    g.pose().translate(leftPos, topPos, 0);
    g.blit(WOOD, 0, 0, 0, 0, 312, 232, 312, 232);
    text("MOULIN MÉCANIQUE", 156, 8, 145, GOLD);
    for (int i = 0; i < 5; i++) {
      int t = i;
      button(TABS[i], 6, 28 + 19 * i, 72, i == menu.tab, () -> menu.tab = t);
    }
    text("Vent  " + (50 * d(2)) + " %", 42, 124, 64, CYAN);
    gauge(10, 135, 63, d(2), 4, 0xff38dcff);
    panel(82, 24, 224, 116, 0xffce9854, 0xff462d27);
    switch (menu.tab) {
      case 0 -> production();
      case 1 -> recipes();
      case 2 -> upgrades();
      case 3 -> maintenance();
      case 4 -> stats();
    }
    for (var slot : menu.slots)
      if (slot.isActive()) panel(slot.x - 1, slot.y - 1, 18, 18, 0xff946546, 0xff1b1017);
    text("Niveau " + (tier() + 1) + " / 5", 36, 161, 49, GOLD);
    text(NAMES[tier()], 36, 175, 48, CREAM);
    text("Durabilité", 275, 161, 47, GOLD);
    int hp = d(13);
    text(hp + " %", 274, 175, 50, hp <= 20 ? 0xffff805c : 0xffb3f480);
    for (int i = 0; i < 5; i++)
      g.fill(16 + 9 * i, 186, 23 + 9 * i, 191, i <= tier() ? GOLD : 0xff674739);
    gauge(253, 186, 44, hp, 100, hp <= 20 ? 0xffff805c : 0xff94d748);
    button("Améliorer", 8, 202, 60, false, () -> menu.tab = 2);
    button("Réparer", 244, 202, 60, false, () -> menu.tab = 3);
    g.pose().popPose();
  }

  void gauge(int x, int y, int w, int value, int max, int color) {
    g.fill(x - 1, y - 1, x + w + 1, y + 5, 0xff120f23);
    int fill = w * value / max;
    g.fill(x, y, x + fill, y + 4, color);
    g.fill(x, y, x + fill, y + 1, 0x85ffffff);
  }

  void production() {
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
          134,
          117,
          120,
          true,
          () -> send(stage));
      return;
    }
    text("Entrée", 116, 30, 54, GOLD);
    text("Sortie", 266, 30, 54, GOLD);
    int pages = CAP[tier()] / 9;
    button("‹", 239, 98, 15, false, () -> menu.page = Math.floorMod(menu.page - 1, pages));
    button("›", 279, 98, 15, false, () -> menu.page = (menu.page + 1) % pages);
    text((menu.page + 1) + "/" + pages, 266, 102, 22, CREAM);
    int shift =
        d(3) == 5 && d(5) == 0 && d(13) <= 20 ? (int) (System.currentTimeMillis() / 90 % 3) - 1 : 0;
    g.pose().pushPose();
    g.pose().translate(170 + shift, 43, 0);
    g.pose().scale(3, 3, 1);
    g.renderItem(new ItemStack(Mill.item("millstone")), 0, 0);
    g.pose().popPose();
    text("→", 156, 63, 12, GOLD);
    text("→", 231, 63, 12, GOLD);
    text(STATUS[d(3)], 161, 101, 142, CREAM);
    int percent = d(4) * 100 / Math.max(1, d(12));
    gauge(94, 123, 168, percent, 100, 0xff38dcff);
    text(percent + " %", 283, 121, 34, CYAN);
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
