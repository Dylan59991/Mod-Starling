package fr.starling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

final class MillerScreen extends Screen {
  static final ResourceLocation ART = new ResourceLocation("starling", "textures/gui/miller.png");
  static final int CREAM = 0xfffff1d8, GOLD = 0xffffd675, PINK = 0xffe6c1fc, GREEN = 0xff92f0bc;
  static final String[] TABS = {"Échanger", "Quêtes", "Améliorations", "Plans"};
  static final String[] RANKS = {
    "Apprenti meunier", "Compagnon", "Artisan", "Expert", "Maître meunier"
  };

  record Button(int x, int y, int w, int h, Runnable fn) {}

  final List<Button> buttons = new ArrayList<>();
  final List<Component> tooltip = new ArrayList<>();
  final ItemStack coin = MillerLedger.coin(1);
  CompoundTag data;
  int tab, mx, my;
  float zoom, ox, oy;
  long cooldown, feedback;
  boolean waiting;
  GuiGraphics g;

  MillerScreen(CompoundTag n) {
    super(Component.literal("Meunier Arcaniste"));
    data = n;
  }

  static void receive(CompoundTag n) {
    var mc = Minecraft.getInstance();
    if (n.getLong("previous") == 0) mc.setScreen(new MillerScreen(n));
    else if (mc.screen instanceof MillerScreen s
        && s.data.getLong("session") == n.getLong("previous")) {
      s.data = n;
      s.waiting = false;
      s.feedback = net.minecraft.Util.getMillis() + 4000;
    }
  }

  public boolean isPauseScreen() {
    return false;
  }

  @Override
  public void tick() {
    var npc = minecraft.level.getEntity(data.getInt("actor"));
    if (npc == null || !npc.isAlive() || minecraft.player.distanceToSqr(npc) > 36) onClose();
  }

  @Override
  public void onClose() {
    Network.NET.sendToServer(new Network.Request(data.getLong("session"), "close", 0, 0, ""));
    super.onClose();
  }

  void send(String op, int id, int qty) {
    long now = net.minecraft.Util.getMillis();
    if (waiting || now < cooldown) return;
    waiting = true;
    cooldown = now + 350;
    Network.NET.sendToServer(new Network.Request(data.getLong("session"), op, id, qty, ""));
  }

  boolean over(int x, int y, int w, int h) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  @Override
  public boolean mouseClicked(double x, double y, int button) {
    if (button != 0) return false;
    double a = (x - ox) / zoom, b = (y - oy) / zoom;
    for (var hit : buttons)
      if (a >= hit.x && a < hit.x + hit.w && b >= hit.y && b < hit.y + hit.h) {
        hit.fn.run();
        return true;
      }
    return false;
  }

  void rect(int x, int y, int w, int h, int color) {
    g.fill(x + 2, y, x + w - 2, y + h, color);
    g.fill(x, y + 2, x + w, y + h - 2, color);
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
  }

  void frame(int x, int y, int w, int h, int border, int fill) {
    rect(x, y, w, h, 0xff140b1e);
    rect(x + 1, y + 1, w - 2, h - 2, border);
    rect(x + 2, y + 2, w - 4, h - 4, fill);
    g.fill(x + 4, y + 2, x + w - 4, y + 3, 0x33fff4ed);
  }

  void text(String s, float x, float y, float max, float size, int color) {
    float scale = Math.min(size, max / Math.max(1, font.width(s)));
    g.pose().pushPose();
    g.pose().translate(x, y - 4 * scale, 0);
    g.pose().scale(scale, scale, 1);
    g.drawString(font, s, -font.width(s) / 2, 0, color, true);
    g.pose().popPose();
  }

  void icon(ItemStack s, int x, int y, float size) {
    g.pose().pushPose();
    g.pose().translate(x, y, 0);
    g.pose().scale(size / 16, size / 16, 1);
    g.renderItem(s, 0, 0);
    g.pose().popPose();
    if (over(x, y, (int) size, (int) size)) tooltip.add(s.getHoverName());
  }

  void button(
      String label, int x, int y, int w, int h, boolean selected, boolean action, Runnable run) {
    boolean hover = over(x, y, w, h);
    int line = selected ? GOLD : hover ? 0xffffe8ad : action ? 0xffdc87fb : 0xff9f639e;
    frame(x, y, w, h, line, selected ? 0xff61321a : action ? 0xff560d79 : 0xff301735);
    g.fillGradient(
        x + 3,
        y + 3,
        x + w - 3,
        y + h - 3,
        hover ? 0x90ffd77a : selected ? 0x60ffab47 : action ? 0x807d34e5 : 0x42ae719c,
        0x10000000);
    g.fill(
        x + 4,
        y + h - 4,
        x + w - 4,
        y + h - 3,
        selected ? 0xfff9ad55 : action ? 0xffb54aea : 0xff5b335b);
    text(label, x + w / 2, y + h / 2, w - 6, 1, selected ? GOLD : CREAM);
    buttons.add(new Button(x, y, w, h, run));
  }

  void trades() {
    var list = Economy.list(data, "deals");
    for (int i = 0; i < 5; i++) {
      int index = i + (tab == 3 ? 5 : 0), y = 94 + 32 * i;
      var row = list.getCompound(index);
      int cost = row.getInt("price");
      var item = Economy.model(row);
      frame(154, y, 205, 31, 0xff674565, 0xff29162e);
      frame(158, y + 3, 32, 25, 0xff895d71, 0xff180f22);
      icon(coin, 159, y + 6, 16);
      text("×" + cost, 181, y + 19, 16, .91f, data.getInt("coins") >= cost ? GREEN : CREAM);
      text("➜", 202, y + 15, 18, 1.65f, GOLD);
      frame(214, y + 3, 29, 25, 0xff855479, 0xff170e20);
      icon(item, 216, y + 6, 18);
      text("×" + item.getCount(), 236, y + 20, 12, .85f, CREAM);
      button("Échanger", 266, y + 5, 84, 21, false, true, () -> send("buy", index, 0));
      if (over(244, y + 3, 105, 24)) tooltip.add(item.getHoverName());
    }
    frame(363, 94, 96, 123, 0xffc48d55, 0xff22122b);
    text(tab == 0 ? "Marché du moulin" : "Plans et pièces", 411, 106, 88, 1, GOLD);
    g.fill(371, 113, 451, 114, 0xff98654a);
    for (int i = 0; i < 5; i++) {
      var item = Economy.model(list.getCompound(i + (tab == 3 ? 5 : 0)));
      int y = 116 + i * 19;
      icon(item, 369, y + 1, 15);
      text(item.getHoverName().getString(), 419, y + 9, 65, .93f, CREAM);
      if (over(384, y, 69, 18)) tooltip.add(item.getHoverName());
      if (i != 4) g.fill(370, y + 18, 451, y + 19, 0xff53334e);
    }
  }

  void quests() {
    for (int lane = 0; lane < 5; lane++) {
      int y = 94 + lane * 32, index = lane;
      var row = Economy.list(data, "quests").getCompound(lane);
      var q = MillerLedger.quest(row.getInt("id"));
      var target = q.target();
      var extra = q.delivery();
      boolean any = target.is(Mill.item("millstone"));
      int got = Math.min(row.getInt("done"), target.getCount()),
          stock = Math.min(row.getInt("stock"), extra.getCount());
      boolean ready = got == target.getCount() && stock == extra.getCount();
      String action =
          MillerLedger.VERBS[lane]
              + " "
              + got
              + "/"
              + target.getCount()
              + " "
              + (any ? "objets" : target.getHoverName().getString());
      String supply =
          "Livrer " + stock + "/" + extra.getCount() + " " + extra.getHoverName().getString();
      frame(154, y, 231, 31, ready ? 0xff8bda97 : 0xff754966, 0xff28142d);
      icon(target, 157, y + 3, 15);
      icon(extra, 168, y + 14, 13);
      text(action, 236, y + 10, 104, .92f, GOLD);
      text(supply, 236, y + 21, 104, .9f, CREAM);
      icon(coin, 290, y + 7, 15);
      text("+" + q.reward(), 313, y + 15, 17, .94f, GOLD);
      button("Valider", 323, y + 5, 59, 21, ready, true, () -> send("quest", index, q.id()));
      if (over(155, y, 28, 30)) {
        tooltip.clear();
        tooltip.add(Component.literal("§6" + MillerLedger.TITLES[lane] + " • nº " + (q.id() + 1)));
        tooltip.add(Component.literal(action));
        tooltip.add(Component.literal(supply));
        if (lane >= 2) tooltip.add(Component.literal("§aSeule la livraison est retirée."));
      }
    }
    frame(388, 94, 71, 120, 0xffb48759, 0xff23132a);
    text("Contrats", 423, 105, 62, 1, GOLD);
    String[] info = {
      "5 actifs", "sur 1 500", "", "Une quête", "terminée", "libère sa", "place.", "", "+10 réput."
    };
    for (int i = 0; i < info.length; i++)
      text(info[i], 423, 119 + 10 * i, 59, .92f, i == 8 ? GREEN : CREAM);
  }

  void upgrades() {
    int tier = data.getInt("tier"), stage = data.getInt("stage");
    frame(154, 94, 217, 158, 0xff995679, 0xff24132b);
    text("Moulin " + MillEngine.NAMES[tier] + " • Niv. " + (tier + 1), 262, 107, 202, 1.18f, GOLD);
    text(
        MillEngine.PHASE[stage] + "   •   Durabilité " + data.getInt("health") + " %",
        262,
        122,
        203,
        1,
        CREAM);
    if (stage != 6) {
      text("Termine la restauration au contrôleur.", 262, 150, 194, 1, PINK);
    } else if (tier < 4) {
      var cost = MillEngine.bill(6, tier);
      for (int i = 0; i < 2; i++) {
        var c = cost.get(i);
        icon(c, 161, 133 + 19 * i, 16);
        text(
            c.getCount() + " × " + c.getHoverName().getString(),
            230,
            141 + 19 * i,
            100,
            .95f,
            CREAM);
      }
      button("Améliorer", 286, 139, 79, 23, false, true, () -> send("upgrade", tier, 0));
    } else text("Niveau maximum", 262, 150, 190, 1.1f, GOLD);
    if (stage != 6)
      text("L’entretien sera disponible à la mise en service.", 262, 191, 197, .94f, PINK);
    else
      for (int i = 0; i < 2; i++) {
        int action = i + 7, y = 175 + 24 * i;
        var s = MillEngine.bill(action, tier).get(0);
        icon(s, 161, y + 2, 16);
        text(s.getHoverName().getString(), 231, y + 10, 102, .95f, CREAM);
        button(
            i == 0 ? "Huiler" : "Réparer",
            286,
            y,
            79,
            21,
            false,
            true,
            () -> send("repair", action, 0));
      }
    button("Ouvrir le contrôleur", 185, 224, 154, 23, false, true, () -> send("control", 0, 0));
    frame(376, 94, 83, 106, 0xffb48759, 0xff24132b);
    text("Production", 417, 109, 75, 1, GOLD);
    text(data.getInt("total") + " objets", 417, 124, 75, .93f, CREAM);
    text("Huile", 417, 145, 75, 1, GOLD);
    text(data.getInt("oil") + " cycles", 417, 158, 75, .94f, CREAM);
    text("Stockage", 417, 177, 75, 1, GOLD);
    text(MillEngine.CAP[tier] + " cases", 417, 189, 75, .94f, CREAM);
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float dt) {
    g = graphics;
    renderBackground(g);
    buttons.clear();
    tooltip.clear();
    zoom = Math.min(width / 480f, height / 320f);
    ox = (width - 480 * zoom) / 2;
    oy = (height - 320 * zoom) / 2;
    mx = (int) ((mouseX - ox) / zoom);
    my = (int) ((mouseY - oy) / zoom);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(zoom, zoom, 1);
    g.blit(ART, 0, 0, 0, 0, 480, 320, 480, 320);
    text("Meunier Arcaniste", 240, 36, 163, 1.65f, GOLD);
    text("Gestion du Moulin", 240, 48, 140, 1, CREAM);
    button("×", 439, 43, 22, 20, false, false, this::onClose);
    int[] x = {151, 225, 296, 386, 459};
    ItemStack[] icons = {
      coin,
      new ItemStack(Items.WRITABLE_BOOK),
      new ItemStack(Items.EXPERIENCE_BOTTLE),
      new ItemStack(Mill.item("mill_plan"))
    };
    for (int i = 0; i < 4; i++) {
      int select = i;
      int w = x[i + 1] - x[i] - 1;
      button("", x[i], 66, w, 24, i == tab, false, () -> tab = select);
      icon(icons[i], x[i] + 4, 70, 16);
      text(TABS[i], x[i] + w / 2 + 8, 78, w - 25, 1, CREAM);
    }
    frame(23, 216, 116, 38, 0xffd49d60, 0xff281529);
    if (net.minecraft.Util.getMillis() < feedback) {
      text("Meunier Arcaniste", 81, 226, 107, 1, GOLD);
      String msg = data.getString("message");
      int split = msg.length() <= 22 ? -1 : msg.lastIndexOf(' ', 22);
      text(split < 0 ? msg : msg.substring(0, split), 81, 237, 107, .98f, CREAM);
      if (split >= 0) text(msg.substring(split + 1), 81, 246, 107, .98f, CREAM);
    } else {
      text("Bienvenue, voyageur !", 81, 225, 107, .98f, GOLD);
      text(
          tab == 1 ? "Choisis tes contrats." : "Le vent porte la magie", 81, 235, 107, .93f, CREAM);
      text(
          tab == 1 ? "Je paie en pièces d’or." : "et fait tourner mon moulin.",
          81,
          245,
          107,
          .91f,
          CREAM);
    }
    if (tab == 1) quests();
    else if (tab == 2) upgrades();
    else trades();
    frame(47, 262, 303, 32, 0xff966796, 0xff23142a);
    icon(new ItemStack(Items.WHEAT), 51, 265, 24);
    int rep = data.getInt("reputation");
    text("Réputation • " + RANKS[rep / 250], 159, 271, 158, 1, GOLD);
    text(rep + " / 1 000", 261, 271, 62, .91f, CREAM);
    rect(79, 280, 207, 8, 0xff864863);
    rect(80, 281, 205, 6, 0xff120d21);
    if (rep > 0) g.fillGradient(80, 281, 80 + 205 * rep / 1000, 287, 0xffffed83, 0xffd6811c);
    icon(coin, 291, 269, 17);
    text("" + data.getInt("coins"), 326, 278, 34, 1.12f, GOLD);
    g.pose().popPose();
    if (!tooltip.isEmpty()) g.renderComponentTooltip(font, tooltip, mouseX, mouseY);
  }
}
