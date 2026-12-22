package fr.starling;

import static fr.starling.Economy.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public class ShopScreen extends Screen {
  static final int GOLD = 0xfffac35e,
      WHITE = 0xfffff8ef,
      GRAY = 0xffc7bed4,
      GREEN = 0xff8affbc,
      RED = 0xffff879e;
  static String toast = "";
  static long until;

  static void receive(CompoundTag v) {
    if (v.getBoolean("village")) {
      VillageScreen.receive(v);
      return;
    }
    if (v.getBoolean("miller")) {
      MillerScreen.receive(v);
      return;
    }
    if (v.getBoolean("lucky") || v.contains("scroll")) {
      LuckyScreen.show(v);
      return;
    }
    if (v.getBoolean("tracker")) {
      CraftTracker.receive(v);
      return;
    }
    if (v.getBoolean("mastery")) {
      CraftScreen.show(v);
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    if (v.getBoolean("crates")) {
      CrateScreen.show(v);
      return;
    }
    if (v.getBoolean("pets")) {
      PetScreen.receive(v);
      return;
    }
    if (v.contains("banner")) {
      toast = v.getString("banner");
      until = System.currentTimeMillis() + 3400;
      return;
    }
    if (v.getBoolean("open")) mc.setScreen(new ShopScreen(v));
    else if (mc.screen instanceof ShopScreen s && s.token == v.getLong("session")) s.accept(v);
  }

  @SubscribeEvent
  public static void hud(RenderGuiEvent.Post event) {
    var mc = Minecraft.getInstance();
    if (until > System.currentTimeMillis() && !(mc.screen instanceof ShopScreen)) {
      var g = event.getGuiGraphics();
      int x = g.guiWidth() / 2;
      g.fill(x - 110, 9, x + 110, 29, 0xf51b0c2e);
      g.fill(x - 110, 28, x + 110, 29, GOLD);
      g.drawCenteredString(mc.font, mc.font.plainSubstrByWidth("★ " + toast, 210), x, 15, GOLD);
    }
  }

  record Hit(int x, int y, int w, int h, Runnable fn) {
    boolean has(double a, double b) {
      return a >= x && a < x + w && b >= y && b < y + h;
    }
  }

  final List<Hit> hits = new ArrayList<>();
  CompoundTag data, me, selected;
  ListTag rows, series = new ListTag();
  ItemStack[] stacks;
  String theme, page = "home", query = "", prompt = "", typing = "", message = "", titleText = "";
  String[] groups =
      "Accueil|Blocs|Minerais|Nourriture|Agriculture|Armes|Armures|Outils|Décoration|Redstone|Magie|Exclusivités|Promotions"
          .split("[|]");
  long token, requested, updated, lastMsg, slideTime;
  int index,
      qty = 1,
      category,
      offset,
      slide,
      mx,
      my,
      days = 1,
      accent,
      deep,
      base,
      stocked,
      active;
  long units;
  boolean admin, season, winter;
  float scale, ox, oy;
  Consumer<String> submit;
  GuiGraphics g;

  ShopScreen(CompoundTag v) {
    super(Component.literal("Starling"));
    token = v.getLong("session");
    theme = v.getString("theme");
    season = !theme.equals("market");
    winter = theme.equals("noel");
    index = season ? 23 : 0;
    accent = winter ? 0xff147963 : season ? 0xffbd4810 : 0xff9f22ce;
    deep = winter ? 0xff09312c : season ? 0xff442032 : 0xff35144f;
    base = winter ? 0xff071b1c : season ? 0xff190e20 : 0xff120d21;
    if (season) {
      groups[4] = "Agriculture";
      groups[9] = "Redstone";
      groups[10] = "Divers et œufs";
    }
    accept(v);
    page = v.getString("page");
    if (page.equals("eggs")) {
      page = "products";
      query = "Œuf de familier";
    }
    int route = SpecialPasses.track(page);
    if (route >= 0) selectTrack(route);
    else first = Math.max(0, v.getCompound("pass").getInt("level") - 4);
    slideTime = updated;
  }

  void accept(CompoundTag v) {
    var ps = v.getCompound("pass");
    if (data != null && track < 7 && ps.getInt("level") != data.getCompound("pass").getInt("level"))
      first = Math.max(0, ps.getInt("level") - 4);
    data = v;
    me = v.getCompound("me");
    rows = list(v, "rows");
    admin = v.getBoolean("admin");
    stacks = new ItemStack[rows.size()];
    active = stocked = 0;
    units = 0;
    for (int j = 0; j < rows.size(); j++) {
      var n = rows.getCompound(j);
      stacks[j] = model(n);
      if (n.getBoolean("translate")) n.putString("name", stacks[j].getHoverName().getString());
      if (!n.getBoolean("paused")) {
        active++;
        if (n.getInt("mode") == 2 || n.getInt("stock") > 0) stocked++;
        if (n.getInt("mode") != 2) units += n.getInt("stock");
      }
    }
    for (String k : v.getCompound("groups").getAllKeys())
      groups[Integer.parseInt(k)] = v.getCompound("groups").getString(k);
    if (v.contains("series") && v.getInt("chart") == index) series = list(v, "series");
    updated = System.currentTimeMillis();
    if (!v.getString("msg").isBlank()) {
      message = v.getString("msg");
      lastMsg = updated;
    }
  }

  void send(String op, int id, String text) {
    Network.NET.sendToServer(new Network.Request(token, op, id, qty, text));
  }

  void send(String op) {
    send(op, index, "");
  }

  boolean extraTracks;

  void trackPage(int x, int y, int width, int height) {
    button(
        x, y, width, height, extraTracks ? "‹ 2 / 2" : "1 / 2 ›", () -> extraTracks = !extraTracks);
  }

  void go(String dest) {
    extraTracks = track >= 12;
    if (dest.endsWith("admin") && !admin) {
      message = "Permission opérateur nécessaire";
      lastMsg = System.currentTimeMillis();
      return;
    }
    chapter = -1;
    pendingPath = -1;
    page = dest;
    offset = 0;
    query = "";
    prompt = "";
  }

  void select(int id) {
    index = id;
    qty = 1;
    go("home");
  }

  void group(int id) {
    category = id;
    go(id == 0 ? "home" : "products");
  }

  void ask(String question, Consumer<String> fn) {
    prompt = question;
    typing = "";
    submit = fn;
  }

  void search() {
    ask(
        "Rechercher dans la boutique",
        q -> {
          group(0);
          page = "products";
          query = q;
        });
    typing = query;
  }

  void enter() {
    String s = typing.strip();
    prompt = "";
    submit.accept(s);
  }

  public boolean isPauseScreen() {
    return false;
  }

  public void onClose() {
    send("close");
    super.onClose();
  }

  public boolean charTyped(char c, int mod) {
    if (!prompt.isEmpty() && typing.length() < 68 && c >= 32 && c != '§') typing += c;
    return true;
  }

  public boolean keyPressed(int k, int scan, int mod) {
    if (!prompt.isEmpty()) {
      if (k == 256) prompt = "";
      if (k == 259 && !typing.isEmpty())
        typing = typing.substring(0, typing.offsetByCodePoints(typing.length(), -1));
      if (isPaste(k)) {
        String s =
            typing + minecraft.keyboardHandler.getClipboard().replaceAll("[\\p{Cntrl}§]", "");
        typing = s.substring(0, Math.min(68, s.length()));
      }
      if (k == 257 || k == 335) enter();
      return true;
    }
    if (k == 70 && hasControlDown()) {
      search();
      return true;
    }
    if (k == 256 && !page.equals("home")) {
      if (page.equals("pass")) onClose();
      else go(page.startsWith("pass") ? "pass" : "home");
      return true;
    }
    return super.keyPressed(k, scan, mod);
  }

  public boolean mouseClicked(double x, double y, int button) {
    for (int i = hits.size() - 1; i >= 0; i--) {
      var h = hits.get(i);
      if (h.has((x - ox) / scale, (y - oy) / scale)) {
        h.fn.run();
        return true;
      }
    }
    return true;
  }

  public boolean mouseScrolled(double x, double y, double delta) {
    if ((page.equals("passlist") || page.equals("licenses")) && prompt.isEmpty())
      extraTracks = delta < 0;
    else if (page.equals("pass") && prompt.isEmpty())
      first = Math.max(0, first + (delta < 0 ? 7 : -7));
    else if (page.equals("passrewards"))
      offset =
          Math.min(
              (SpecialPasses.limit(7) - 1) / 8 * 8, Math.max(0, offset + (delta < 0 ? 8 : -8)));
    else if (prompt.isEmpty()) offset = Math.max(0, offset + (delta < 0 ? 6 : -6));
    return true;
  }

  void hit(int x, int y, int w, int h, Runnable fn) {
    hits.add(new Hit(x, y, w, h, fn));
  }

  void box(int x, int y, int w, int h, int edge, int top, int bottom) {
    g.fill(x + 3, y, x + w - 3, y + h, edge);
    g.fill(x, y + 3, x + w, y + h - 3, edge);
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, edge);
    g.fillGradient(x + 2, y + 1, x + w - 2, y + h - 1, top, bottom);
    g.fill(x + 1, y + 3, x + 2, y + h - 3, top);
    g.fill(x + w - 2, y + 3, x + w - 1, y + h - 3, bottom);
  }

  void panel(int x, int y, int w, int h) {
    box(x, y, w, h, 0xffcf8636, deep, base);
    box(x + 2, y + 2, w - 4, h - 4, 0xff684232, base, 0xff0a0811);
    for (int i : new int[] {x + 2, x + w - 9})
      for (int j : new int[] {y + 2, y + h - 4}) g.fill(i, j, i + 7, j + 2, 0xffffdd91);
  }

  void label(String s, int x, int y, int max, int size, int color) {
    float f = Math.min(size / 9f, (float) max / Math.max(1, font.width(s)));
    g.pose().pushPose();
    g.pose().translate(x, y, 0);
    g.pose().scale(f, f, 1);
    g.drawString(font, s, -font.width(s) / 2, -4, color, true);
    g.pose().popPose();
  }

  void text(String s, int x, int y, int w) {
    label(s, x, y, w, 10, WHITE);
  }

  static String fmt(long x) {
    return String.format(Locale.US, "%,d", x).replace(',', ' ');
  }

  static String cash(long x) {
    return fmt(x) + " $";
  }

  void pic(String id, int x, int y, int w, int h) {
    g.blit(
        new ResourceLocation("starling", "textures/gui/" + id + ".png"),
        x,
        y,
        w,
        h,
        0f,
        0f,
        1,
        1,
        1,
        1);
  }

  void item(ItemStack s, int x, int y, int size) {
    g.pose().pushPose();
    g.pose().translate(x - size / 2f, y - size / 2f, 0);
    g.pose().scale(size / 16f, size / 16f, 1);
    g.renderFakeItem(s, 0, 0);
    g.pose().popPose();
  }

  void btn(int x, int y, int w, int h, String s, int icon, boolean on, Runnable fn) {
    boolean over = mx >= x && mx < x + w && my >= y && my < y + h;
    box(
        x,
        y,
        w,
        h,
        over ? WHITE : on ? GOLD : 0xff77504b,
        over ? accent : on ? accent : deep,
        over ? deep : on ? deep : base);
    int pad = icon >= 0 ? Math.min(h, 23) : 0;
    if (icon >= 0) pic("i" + icon, x + 4, y + (h - pad) / 2 + 2, pad - 3, pad - 3);
    label(s, x + (w + pad) / 2, y + h / 2, w - pad - 7, h > 23 ? 11 : 10, on ? 0xffffebac : WHITE);
    hit(x, y, w, h, fn);
  }

  void button(int x, int y, int w, int h, String s, Runnable fn) {
    btn(x, y, w, h, s, -1, false, fn);
  }

  void nav(int x, int y, int w, int h, String s, int icon, String dest) {
    btn(x, y, w, h, s, icon, page.equals(dest), () -> go(dest));
  }

  void check(String s, boolean b, int y) {
    label((b ? "✓ " : "× ") + s, 701, y, 93, 9, b ? GREEN : RED);
  }

  String stock(CompoundTag n) {
    return n.getInt("mode") == 2 ? "Illimité" : fmt(n.getInt("stock"));
  }

  void chrome() {
    pic(theme, 0, 0, 836, 470);
    panel(103, 56, 160, 40);
    PlayerFaceRenderer.draw(g, minecraft.player.getSkinTextureLocation(), 110, 62, 28);
    pic("i18", 144, 63, 25, 25);
    label(me.getString("name"), 211, 69, 79, 12, WHITE);
    label(me.getBoolean("vip") ? "VIP" : "Membre", 211, 84, 78, 11, GOLD);
    panel(573, 56, 160, 40);
    pic("coin", 580, 58, 18, 18);
    pic("star", 581, 77, 16, 15);
    label("Solde • " + cash(me.getLong("money")), 649, 68, 99, 11, GOLD);
    label("Fidélité • " + fmt(me.getLong("points")), 648, 85, 96, 10, WHITE);
    btn(
        701,
        62,
        27,
        27,
        "",
        -1,
        me.getInt("unread") > 0,
        () -> {
          go("alerts");
          send("read");
        });
    pic("i20", 704, 64, 20, 20);
    if (me.getInt("unread") > 0) label("" + me.getInt("unread"), 722, 83, 15, 9, WHITE);
    int x = 80;
    String[] tabs = {
      "Boutique",
      "Promotions",
      "Nouveautés",
      "Mes dépôts",
      "Panier " + me.getCompound("cart").size(),
      "Historique",
      creative() ? "Admin" : "Favoris"
    };
    for (int i = 0; i < 7; i++) {
      int w = new int[] {91, 95, 96, 112, 86, 92, 76}[i];
      int j = i;
      String target =
          new String[] {
                "home",
                "products",
                "new",
                "market",
                "cart",
                "history",
                creative() ? "admin" : "favorites"
              }
              [i];
      btn(
          x,
          107,
          w - 1,
          24,
          tabs[i],
          i == 6 && !creative() ? 21 : i,
          page.equals(target) && (i != 1 || category == 12),
          () -> {
            if (j == 1) group(12);
            else go(target);
          });
      x += w;
    }
    button(729, 107, 27, 24, "×", this::onClose);
    panel(80, 134, 108, 271);
    label("Catégories", 134, 147, 94, 12, GOLD);
    for (int i = 0; i < 13; i++) {
      int j = i;
      btn(
          84,
          158 + i * 17,
          100,
          17,
          groups[i],
          i == 12 ? 1 : 7 + i,
          i == 0 ? page.equals("home") : page.equals("products") && category == i,
          () -> group(j));
    }
    btn(
        84,
        380,
        100,
        20,
        "Crates • " + fmt(me.getLong("credits")) + " cr",
        21,
        true,
        () -> send("crates", 0, ""));
    if (creative()) button(510, 76, 60, 17, "Favoris", () -> go("favorites"));
    panel(647, 134, 109, 66);
    label("Permissions", 701, 146, 94, 11, GOLD);
    check("Achats", !me.getBoolean("noBuy"), 161);
    check("Ventes", !me.getBoolean("noSell") && !data.getBoolean("creative"), 175);
    check("Articles VIP", me.getBoolean("vip"), 189);
    panel(647, 203, 109, 83);
    label("Statistiques • 24 h", 701, 216, 96, 10, GOLD);
    text("Ventes  " + fmt(data.getInt("sales")), 701, 232, 95);
    text(cash(data.getLong("revenue")), 701, 246, 95);
    text("En stock  " + stocked, 701, 260, 94);
    text("Actifs  " + active, 701, 274, 94);
    panel(647, 289, 109, 60);
    label("Offre et demande", 701, 301, 96, 10, GOLD);
    int d = selected.getInt("delta");
    label(
        selected.getString("name") + "  " + (d >= 0 ? "+" : "") + d + " %",
        701,
        317,
        96,
        10,
        d >= 0 ? GREEN : RED);
    button(
        652,
        325,
        99,
        19,
        "Graphique",
        () -> {
          go("chart");
          send("chart");
        });
    nav(647, 352, 109, 25, "Mon solde", 18, "top");
    nav(647, 380, 109, 25, "Circulation", 8, "money");
    nav(82, 412, 144, 32, "Acheter de l’argent", 2, "points");
    nav(229, 412, 94, 32, "VIP Starling", 18, "vip");
    nav(326, 412, 126, 32, "Acheter des pass", 4, "licenses");
    nav(455, 412, 84, 32, "Mon pass", 18, "pass");
    btn(542, 412, 104, 32, "Lucky Blocks", 2, false, () -> send("lucky"));
    btn(649, 412, 105, 32, "Familiers", 19, false, () -> send("companions"));
  }

  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
    g = graphics;
    hits.clear();
    scale = Math.min(width / 836f, height / 470f);
    ox = (width - 836 * scale) / 2;
    oy = (height - 470 * scale) / 2;
    mx = (int) ((mouseX - ox) / scale);
    my = (int) ((mouseY - oy) / scale);
    if (!creative()
        && List.of("admin", "passadmin", "accounts", "catalog", "edit", "codes").contains(page))
      go(page.startsWith("pass") ? "pass" : "home");
    showLockTip = false;
    selected = rows.getCompound(index);
    g.fill(0, 0, width, height, 0xee090511);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    if (page.startsWith("pass")) seasonUI();
    else {
      chrome();
      if (page.equals("home")) home();
      else if (page.equals("try")) preview();
      else content();
    }
    long now = System.currentTimeMillis();
    if (now - Math.max(requested, updated)
        > (page.equals("passquests") || page.startsWith("pass") ? 5000 : 15000)) {
      send(page.equals("chart") ? "chart" : "refresh");
      requested = now;
    }
    if (now - lastMsg < 3200 || until > now) {
      box(258, 445, 320, 20, GOLD, deep, base);
      label(now - lastMsg < 3200 ? message : toast, 418, 455, 305, 11, GOLD);
    }
    if (showLockTip && prompt.isEmpty()) {
      int tx = Math.max(4, Math.min(mx + 12, 582)), ty = my > 380 ? my - 56 : my + 14;
      g.pose().pushPose();
      g.pose().translate(0, 0, 430);
      box(tx, ty, 249, 45, 0xffff9a73, 0xff43203d, 0xff190e24);
      label("Utilisation verrouillée", tx + 124, ty + 13, 232, 12, GOLD);
      label("Achat possible • débloque la recette via /craft", tx + 124, ty + 31, 233, 10, WHITE);
      g.pose().popPose();
    }
    if (!prompt.isEmpty()) {
      hits.clear();
      g.pose().translate(0, 0, 500);
      g.fill(0, 0, 836, 470, 0xba060413);
      panel(246, 180, 344, 110);
      label(prompt, 418, 200, 320, 13, GOLD);
      box(260, 216, 316, 24, accent, deep, base);
      text(typing + (now % 1000 < 500 ? "_" : ""), 418, 228, 306);
      button(261, 251, 150, 25, "Annuler", () -> prompt = "");
      btn(425, 251, 150, 25, "Valider", -1, true, this::enter);
    }
    g.pose().popPose();
  }

  boolean showLockTip;

  void lock(CompoundTag row, int x, int y, int size) {
    if (!row.getBoolean("craftLocked")) return;
    if (over(x - 3, y - 3, size + 6, size + 6)) showLockTip = true;
    g.pose().pushPose();
    g.pose().translate(x, y, 270);
    g.pose().scale(size / 18f, size / 18f, 1);
    box(0, 0, 18, 18, 0xffff886c, 0xff682034, 0xff280d1b);
    g.fill(6, 3, 12, 5, WHITE);
    g.fill(5, 4, 7, 9, WHITE);
    g.fill(11, 4, 13, 9, WHITE);
    g.fill(4, 8, 14, 15, 0xffffc362);
    g.fill(8, 10, 10, 13, 0xff501421);
    g.pose().popPose();
  }

  void preview() {
    panel(192, 134, 451, 271);
    var pl = minecraft.player;
    var stack = stacks[index];
    if (stack.getItem() instanceof net.minecraft.world.item.Equipable eq) {
      var inv = pl.getInventory().armor;
      int slot = eq.getEquipmentSlot().getIndex();
      var old = inv.get(slot);
      try {
        inv.set(slot, stack.copy());
        g.flush();
        net.minecraft.client.gui.screens.inventory.InventoryScreen
            .renderEntityInInventoryFollowsAngle(g, 306, 363, 100, (mx - 306) / 26f, 0, pl);
      } finally {
        inv.set(slot, old);
      }
    }
    label(stack.getHoverName().getString(), 507, 193, 207, 14, GOLD);
    if (selected.getBoolean("craftLocked")) {
      lock(selected, 399, 226, 16);
      label("Utilisation bloquée • /craft", 518, 234, 198, 11, RED);
    } else text("Bouge la souris pour pivoter", 508, 234, 213);
    text(prices(index), 508, 267, 213);
    button(413, 295, 188, 30, "Ajouter au panier", () -> send("cart", index, ""));
    button(413, 339, 188, 30, "Retour", () -> go("home"));
  }

  void home() {
    long now = System.currentTimeMillis();
    if (now - slideTime > 6500) {
      slide = (slide + 1) % 3;
      slideTime = now;
    }
    int f = data.getIntArray("flash")[slide];
    var feature = rows.getCompound(f);
    btn(192, 134, 173, 21, "Rechercher…   Ctrl + F", -1, false, this::search);
    btn(
        368,
        134,
        112,
        21,
        data.getInt("promo") > 0 ? "−" + data.getInt("promo") + " % actif" : "Code promo",
        1,
        false,
        () -> ask("Code pour le prochain achat", s -> send("code", index, s)));
    panel(192, 158, 288, 75);
    pic("storm", 195, 161, 282, 69);
    label("Ventes flash", 277, 177, 111, 16, GOLD);
    long sec = Math.max(0, data.getLong("remaining") - (now - updated)) / 1000;
    text(
        String.format("%02d h %02d min %02d s", sec / 3600, sec / 60 % 60, sec % 60),
        277,
        196,
        104);
    label(
        feature.getBoolean("paused") ? "En pause" : feature.getString("name"),
        277,
        216,
        112,
        11,
        WHITE);
    item(stacks[f], 370, 194, 61);
    lock(feature, 338, 163, 15);
    box(402, 175, 53, 19, 0xfffc9a66, 0xffcb2338, 0xff620923);
    label("−" + feature.getInt("off") + " %", 428, 185, 44, 12, WHITE);
    label(prices(f), 425, 207, 65, 10, GOLD);
    hit(215, 158, 243, 75, () -> select(f));
    button(
        196,
        185,
        17,
        22,
        "‹",
        () -> {
          slide = (slide + 2) % 3;
          slideTime = now;
        });
    button(
        459,
        185,
        17,
        22,
        "›",
        () -> {
          slide = (slide + 1) % 3;
          slideTime = now;
        });
    label("✦   Offres du jour   ✦", 336, 244, 251, 12, GOLD);
    int x = 192;
    for (int j : data.getIntArray("daily")) {
      var row = rows.getCompound(j);
      btn(x, 254, 70, 78, "", -1, index == j, () -> select(j));
      item(stacks[j], x + 35, 274, 33);
      lock(row, x + 4, 258, 14);
      text(row.getString("name"), x + 35, 296, 62);
      label(prices(j), x + 35, 310, 65, 10, GOLD);
      label(
          row.getBoolean("paused") ? "En pause" : "−" + row.getInt("off") + " %",
          x + 35,
          323,
          58,
          9,
          RED);
      x += 73;
    }
    panel(192, 335, 288, 70);
    pic("i3", 200, 338, 17, 17);
    text("Mes dépôts", 287, 348, 139);
    button(404, 339, 70, 17, "Voir tout", () -> go("market"));
    var market = list(data, "market");
    if (market.isEmpty()) {
      label("Aucun lot déposé", 336, 368, 260, 10, GRAY);
      btn(240, 380, 192, 19, "Déposer le lot en main", 4, true, this::deposit);
    } else
      for (int i = 0; i < Math.min(3, market.size()); i++) {
        int a = 197 + i * 93;
        var n = market.getCompound(i);
        button(a, 360, 91, 39, "", () -> go("market"));
        item(model(n), a + 16, 379, 23);
        lock(n, a + 2, 361, 12);
        label(n.getString("name"), a + 58, 370, 56, 9, WHITE);
        label(n.getString("owner"), a + 58, 380, 56, 8, GRAY);
        label("×" + model(n).getCount(), a + 58, 390, 56, 9, GOLD);
      }
    var n = selected;
    panel(484, 134, 159, 271);
    box(491, 143, 58, 61, GOLD, deep, base);
    item(stacks[index], 520, 174, 49);
    lock(n, 492, 144, 17);
    if (stacks[index].getItem() instanceof net.minecraft.world.item.Equipable)
      button(491, 190, 58, 16, "Essayer", () -> go("try"));
    boolean fav = me.getCompound("fav").getBoolean("" + index);
    btn(612, 142, 24, 21, "", 21, fav, () -> send("fav"));
    label(fav ? "Favori" : "Ajouter", 581, 152, 52, 9, fav ? GOLD : GRAY);
    label(n.getString("name"), 594, 177, 82, 13, WHITE);
    if (n.getBoolean("craftLocked")) {
      label("Utilisation bloquée", 594, 192, 85, 10, RED);
      label("Débloquer via /craft", 594, 203, 87, 9, GOLD);
      if (over(489, 141, 148, 69)) showLockTip = true;
    } else label(groups[n.getInt("group")], 594, 194, 81, 10, GOLD);
    g.fill(493, 211, 634, 212, 0xff785939);
    pic("coin", 494, 217, 16, 16);
    label("Unité • " + prices(index), 572, 225, 123, 11, GOLD);
    text("Stock   " + stock(n), 563, 246, 138);
    label(
        n.getInt("mode") == 1
            ? "Réassort • " + n.getInt("minutes") + " min"
            : n.getInt("off") > 0 ? "Réduction • −" + n.getInt("off") + " %" : "Prix du marché",
        563,
        262,
        133,
        9,
        GREEN);
    text("Qté", 504, 285, 30);
    button(520, 274, 21, 21, "−", () -> qty = Math.max(1, qty - 1));
    text("" + qty, 557, 285, 29);
    button(573, 274, 21, 21, "+", () -> qty = Math.min(64, qty + 1));
    button(
        597,
        274,
        39,
        21,
        "Max",
        () ->
            qty =
                Math.max(
                    1,
                    (int)
                        Math.min(
                            Math.min(64, n.getInt("mode") == 2 ? 64 : n.getInt("stock")),
                            me.getLong("money") / buyPrice(index))));
    label("Total    " + cash((long) qty * buyPrice(index)), 563, 309, 134, 13, GOLD);
    btn(491, 323, 73, 26, "Acheter", -1, true, () -> send("buy"));
    button(566, 323, 70, 26, "Vendre", () -> send("sell"));
    label(
        "Revente   "
            + (n.getBoolean("locked") ? "Désactivée" : cash((long) qty * n.getInt("sell"))),
        563,
        361,
        140,
        10,
        GRAY);
    btn(491, 374, 73, 24, "Panier", 4, false, () -> send("cart"));
    button(
        566,
        374,
        70,
        24,
        "Tout vendre",
        () ->
            ask(
                "Tout vendre • tape OUI pour confirmer",
                s -> {
                  if (s.equalsIgnoreCase("oui")) send("sellAll");
                }));
  }

  final java.util.Map<Integer, Integer> quantities = new java.util.HashMap<>();

  String prices(int i) {
    var n = rows.getCompound(i);
    return (n.getInt("off") > 0 ? fmt(n.getInt("before")) + " → " : "") + cash(buyPrice(i));
  }

  int buyPrice(int i) {
    return rows.getCompound(i).getInt("buy");
  }

  void deposit() {
    send("list", 0, "");
  }

  void line(String s, int y) {
    label(s, 417, y, 419, 12, WHITE);
  }

  void wide(String s, int y, Runnable fn) {
    btn(260, y, 316, 24, s, -1, false, fn);
  }

  void cell(int c, int r, String s, Runnable fn) {
    btn(202 + c * 219, 177 + r * 31, 213, 27, s, -1, false, fn);
  }

  void content() {
    panel(192, 134, 451, 271);
    String head =
        switch (page) {
          case "products" -> query.isEmpty() ? groups[category] : "Recherche • " + query;
          case "favorites" -> "Mes favoris";
          case "new" -> "Nouveautés";
          case "market" -> "Mes dépôts";
          case "cart" -> "Mon panier";
          case "history" -> "Historique";
          case "top" -> "Mon solde";
          case "money" -> "Circulation monétaire";
          case "alerts" -> "Notifications";
          case "prefs" -> "Préférences des notifications";
          case "licenses" -> "Pass de saison";
          case "points" -> "Acheter de l’argent";
          case "event" -> winter ? "Calendrier de Noël" : "Chaudron";
          case "vip" -> "VIP Starling";
          case "gifts" -> "Mes cadeaux";
          case "chart" -> "Cours • " + selected.getString("name");
          case "admin" -> "Tableau de bord";
          case "edit" -> "Modifier • " + selected.getString("name");
          case "accounts" -> "Mon compte";
          case "codes" -> "Codes promo";
          case "catalog" -> "Éditeur de boutique";
          default -> "";
        };
    button(
        201,
        143,
        62,
        21,
        "Retour",
        () ->
            go(
                switch (page) {
                  case "edit" -> "catalog";
                  case "codes", "catalog", "accounts" -> "admin";
                  case "prefs" -> "alerts";
                  default -> "home";
                }));
    label(head, 411, 154, 263, 13, GOLD);
    if (page.equals("market")) button(552, 143, 81, 21, "Déposer", this::deposit);
    else if (page.equals("licenses")) trackPage(552, 143, 81, 21);
    else if (page.equals("alerts")) button(552, 143, 81, 21, "Réglages", () -> go("prefs"));
    else if (page.equals("catalog"))
      button(
          552,
          143,
          81,
          21,
          "Créer",
          () ->
              ask(
                  "Catégorie (1–11) et prix du modèle en main",
                  s -> {
                    var f = s.split(" +", 2);
                    if (f.length == 2 && f[0].matches("[0-9]{1,2}"))
                      send("add", Integer.parseInt(f[0]), f[1]);
                  }));
    else if (page.equals("codes"))
      button(
          552,
          143,
          81,
          21,
          "Créer",
          () -> ask("Code puis remise de 1 à 30 • ex. HIVER 15", s -> send("newcode", 0, s)));
    else button(552, 143, 81, 21, "Recherche", this::search);
    switch (page) {
      case "licenses" -> licenses();
      case "points" -> {
        line(fmt(me.getLong("points")) + " points • 1 point par tranche de 100 $ dépensés", 192);
        wide("Échanger 100 points contre 500 $", 210, () -> send("redeem"));
        line("Paiement uniquement en points de fidélité", 260);
      }
      case "event" -> {
        if (season) {
          line(
              fmt(me.getLong("tokens")) + " jetons • série de " + me.getInt("streak") + " jour(s)",
              258);
          wide(
              me.getLong("last") >= System.currentTimeMillis() / DAY
                  ? "Déjà récupéré • retour à minuit UTC"
                  : winter
                      ? "Ouvrir la case du jour • 30 à 60 jetons"
                      : "Récompense du jour • 35 jetons",
              277,
              () -> send("daily"));
          wide("Convertir tous mes jetons • 10 $ par jeton", 308, () -> send("convert"));
          if (!winter)
            wide("Brasser • une citrouille, un sucre, un œil d’araignée", 340, () -> send("brew"));
        }
      }
      case "vip" -> {
        pic("i18", 376, 182, 82, 82);
        line("5 % de réduction et accès aux exclusivités des trois boutiques", 284);
        wide(me.getBoolean("vip") ? "VIP actif" : "Devenir VIP • 15 000 $", 316, () -> send("vip"));
      }
      case "money" -> {
        pic("coin", 382, 183, 70, 70);
        line("Solde du monde • " + cash(data.getLong("total")), 277);
        wide("Voir mon compte", 312, () -> go("top"));
      }
      case "prefs" -> {
        for (int j = 0; j < 4; j++) {
          int k = j;
          wide(
              new String[] {"Achats", "Paiements", "Cadeaux", "Ventes"}[j]
                  + (me.getBoolean("mute" + j) ? " • masqués" : " • affichés"),
              180 + j * 31,
              () -> send("mute", k, ""));
        }
        wide(
            "Affichage • "
                + new String[] {"Bannière", "Chat", "Barre d’action", "Journal uniquement"}
                    [me.getInt("notice")],
            309,
            () -> send("notice"));
        wide(me.getBoolean("silent") ? "Son coupé" : "Son activé", 340, () -> send("sound"));
      }
      case "admin" -> {
        line(
            active
                + " articles actifs • "
                + (active - stocked)
                + " ruptures • "
                + fmt(units)
                + " unités hors illimité",
            198);
        line(
            "Sur 24 h • "
                + fmt(data.getInt("sales"))
                + " ventes • "
                + cash(data.getLong("revenue")),
            225);
        wide("Gérer le catalogue et les stocks", 251, () -> go("catalog"));
        wide("Modifier l’article sélectionné", 282, () -> go("edit"));
        wide("Comptes et permissions", 313, () -> go("accounts"));
        wide("Codes promotionnels", 344, () -> go("codes"));
      }
      case "edit" -> {
        String[] keys = {"base", "stock", "cap", "batch", "minutes", "groupId"};
        String[] labels = {
          "Prix de base",
          "Stock",
          "Capacité",
          "Lot de réassort",
          "Délai en minutes",
          "Catégorie (1–11)"
        };
        for (int j = 0; j < 6; j++) {
          int k = j;
          cell(
              j % 2,
              j / 2,
              labels[j] + " • " + selected.getInt(j == 5 ? "group" : keys[j]),
              () -> ask(labels[k], s -> send(keys[k], index, s)));
        }
        cell(
            0,
            3,
            "Mode • " + new String[] {"Manuel", "Auto", "Illimité"}[selected.getInt("mode")],
            () -> send("mode"));
        cell(1, 3, selected.getBoolean("paused") ? "Réactiver" : "Suspendre", () -> send("paused"));
        cell(
            0,
            4,
            selected.getBoolean("locked") ? "Autoriser la revente" : "Bloquer la revente",
            () -> send("locked"));
        cell(1, 4, "Renommer l’article", () -> ask("Nom public", s -> send("rename", index, s)));
        cell(
            0,
            5,
            "Renommer la catégorie",
            () -> ask("Nouveau nom de catégorie", s -> send("group", selected.getInt("group"), s)));
        cell(1, 5, "Voir le catalogue", () -> go("catalog"));
        line("Les modifications sont enregistrées immédiatement.", 380);
      }
      case "chart" -> chart();
      default -> listing();
    }
  }

  void listing() {
    var entries = new ArrayList<CompoundTag>();
    var basket = me.getCompound("cart");
    long total = 0;
    switch (page) {
      case "market" -> list(data, "market").forEach(n -> entries.add((CompoundTag) n));
      case "alerts", "history", "gifts" ->
          list(me, page).forEach(n -> entries.add((CompoundTag) n));
      case "accounts", "top" -> list(data, "top").forEach(n -> entries.add((CompoundTag) n));
      case "codes" -> {
        var codes = data.getCompound("codes");
        for (String name : new TreeSet<>(codes.getAllKeys())) {
          var n = codes.getCompound(name);
          n.putString("name", name);
          entries.add(n);
        }
      }
      default -> {
        for (int j = 0; j < rows.size(); j++) {
          var n = rows.getCompound(j);
          String key = "" + j;
          if (n.getBoolean("paused") && !page.equals("catalog") && !page.equals("cart")) continue;
          if (page.equals("products")
              && (category == 12
                  ? n.getInt("off") == 0
                  : category != 0 && category != n.getInt("group"))) continue;
          if (!n.getString("name")
              .toLowerCase(Locale.ROOT)
              .contains(query.toLowerCase(Locale.ROOT))) continue;
          if (page.equals("favorites") && !me.getCompound("fav").getBoolean(key)) continue;
          if (page.equals("cart")) {
            if (basket.getInt(key) <= 0) continue;
            total += (long) basket.getInt(key) * buyPrice(j);
          }
          entries.add(n);
        }
        if (page.equals("new")) {
          entries.removeIf(n -> !n.getBoolean("custom"));
          Collections.reverse(entries);
        }
      }
    }
    boolean sortable =
        Set.of("products", "new", "favorites", "catalog", "market", "cart").contains(page);
    if (sortable && sortMode != 0)
      entries.sort(
          java.util.Comparator.comparingInt(
              n ->
                  (sortMode == 1 ? 1 : -1)
                      * (page.equals("market") ? model(n).getCount() : n.getInt("buy"))));
    int size = entries.size(), end = Math.max(0, (size - 1) / 6 * 6);
    offset = Math.min(offset, end);
    if (size == 0) line("Aucun résultat pour le moment", 255);
    for (int j = offset; j < Math.min(offset + 6, size); j++) {
      var n = entries.get(j);
      int id = n.getInt("id"), y = 171 + (j - offset) * 32;
      String name = n.getString("name");
      box(201, y, 432, 30, 0xff523345, deep, base);
      if (n.contains("item")) {
        item(model(n), 219, y + 15, 24);
        lock(n, 202, y + 1, 14);
        if (n.getBoolean("craftLocked") && over(202, y, 158, 29)) showLockTip = true;
      }
      switch (page) {
        case "alerts", "history" -> {
          label(
              new SimpleDateFormat("dd/MM HH:mm").format(new Date(n.getLong("date"))),
              249,
              y + 15,
              83,
              10,
              GOLD);
          label(name, 460, y + 15, 323, 11, WHITE);
        }
        case "accounts" -> {
          text(name, 254, y + 15, 98);
          button(
              307,
              y + 3,
              103,
              24,
              cash(n.getLong("money")),
              () -> ask("Nouveau solde de " + name, s -> send("account", 0, name + " " + s)));
          for (int z = 1; z <= 3; z++) {
            int k = z;
            btn(
                411 + (z - 1) * 73,
                y + 3,
                71,
                24,
                new String[] {"", "VIP", "Achat", "Vente"}[z],
                -1,
                z == 1 ? n.getBoolean("vip") : !n.getBoolean(z == 2 ? "noBuy" : "noSell"),
                () -> send("account", k, name));
          }
        }
        case "top" -> {
          text("#" + (j + 1) + "   " + name, 320, y + 15, 219);
          label(cash(n.getLong("money")), 527, y + 15, 184, 12, GOLD);
        }
        case "codes" -> {
          text(name + "   −" + n.getInt("value") + " %", 350, y + 15, 260);
          button(
              498,
              y + 3,
              129,
              24,
              n.getBoolean("paused") ? "Activer" : "Suspendre",
              () -> send("pausecode", id, name));
        }
        case "gifts" -> {
          text(name + " ×" + n.getInt("qty") + " • de " + n.getString("owner"), 357, y + 15, 240);
          button(495, y + 3, 132, 24, "Récupérer", () -> send("claim", id, ""));
        }
        case "market" -> {
          text(
              name + " ×" + model(n).getCount(),
              307,
              y + (n.getBoolean("craftLocked") ? 9 : 15),
              143);
          if (n.getBoolean("craftLocked")) label("Usage bloqué • /craft", 307, y + 22, 140, 9, RED);
          text(n.getString("owner"), 423, y + 15, 77);
          label("Dépôt", 499, y + 15, 70, 10, GOLD);
          button(538, y + 3, 89, 24, "Retirer", () -> send("listing", id, ""));
        }
        default -> {
          int q = quantities.getOrDefault(id, 1);
          label(name, 298, y + 10, 122, 10, WHITE);
          if (n.getBoolean("craftLocked") && !n.getBoolean("paused") && !n.getBoolean("operator"))
            label("Usage bloqué • /craft  ·  " + stock(n), 298, y + 22, 124, 9, RED);
          else
            label(
                n.getBoolean("operator")
                    ? "Opérateur"
                    : n.getBoolean("paused") ? "En pause" : "Stock • " + stock(n),
                298,
                y + 22,
                120,
                8,
                GRAY);
          hit(
              202,
              y,
              160,
              29,
              () -> {
                select(id);
                qty = q;
              });
          int off = n.getInt("off");
          if (off > 0) label(cash(n.getInt("before")) + "  −" + off + " %", 411, y + 9, 93, 9, RED);
          label(cash(buyPrice(id)), 411, y + (off > 0 ? 21 : 15), 90, 10, GOLD);
          if (page.equals("cart")) {
            text("×" + basket.getInt("" + id), 504, y + 15, 39);
            button(536, y + 3, 91, 24, "Retirer", () -> send("remove", id, ""));
          } else if (page.equals("catalog")) {
            button(
                505,
                y + 3,
                120,
                24,
                "Éditer",
                () -> {
                  select(id);
                  go("edit");
                });
          } else {
            button(462, y + 4, 21, 22, "−", () -> quantities.put(id, Math.max(1, q - 1)));
            text("" + q, 498, y + 15, 25);
            button(513, y + 4, 21, 22, "+", () -> quantities.put(id, Math.min(64, q + 1)));
            btn(
                539,
                y + 3,
                89,
                24,
                "Panier",
                4,
                true,
                () -> Network.NET.sendToServer(new Network.Request(token, "cart", id, q, "")));
          }
        }
      }
    }
    button(202, 370, 42, 25, "‹", () -> offset = Math.max(0, offset - 6));
    button(590, 370, 42, 25, "›", () -> offset = Math.min(end, offset + 6));
    text((offset / 6 + 1) + " / " + (end / 6 + 1), 284, 382, 70);
    if (page.equals("cart"))
      btn(328, 370, 249, 25, "Valider • " + cash(total), 4, true, () -> send("checkout"));
    else if (sortable)
      button(
          338,
          370,
          231,
          25,
          size
              + " articles • "
              + (page.equals("market")
                      ? new String[] {
                        "Trier par quantité", "Quantité croissante", "Quantité décroissante"
                      }
                      : new String[] {"Trier par prix", "Prix croissant", "Prix décroissant"})
                  [sortMode],
          () -> sortMode = (sortMode + 1) % 3);
    else label(size + " résultat(s)", 458, 382, 220, 10, GRAY);
  }

  void chart() {
    long time = System.currentTimeMillis() / 1800000, lo = time - 48 * days;
    int min = Integer.MAX_VALUE, max = 0;
    for (Tag tag : series) {
      var n = (CompoundTag) tag;
      if (n.getLong("time") >= lo) {
        int v = n.getInt("price");
        min = Math.min(v, min);
        max = Math.max(v, max);
      }
    }
    if (max > 0) {
      label(
          "Min. " + cash(min) + "    •    Max. " + cash(max) + "    •    Tarif public",
          418,
          191,
          397,
          11,
          WHITE);
      for (int y = 216; y <= 324; y += 27) g.fill(220, y, 615, y + 1, 0xff51394e);
      int px = -1, py = 0;
      for (Tag tag : series) {
        var n = (CompoundTag) tag;
        if (n.getLong("time") < lo) continue;
        int x = 220 + (int) ((n.getLong("time") - lo) * 392 / (48 * days)),
            y =
                max == min
                    ? 270
                    : 324 - (int) ((long) (n.getInt("price") - min) * 108 / (max - min));
        if (px >= 0) {
          g.fill(px, py, x + 1, py + 2, GOLD);
          g.fill(x, Math.min(y, py), x + 1, Math.max(y, py) + 2, GOLD);
        }
        g.fill(x - 2, y - 2, x + 3, y + 3, GREEN);
        px = x;
        py = y;
      }
      if (series.size() == 1) label("Premier relevé • " + cash(min), 414, 259, 302, 11, GRAY);
    }
    text("Cours relevés lors des visites • hors VIP et code promo", 418, 342, 385);
    for (int i = 0; i < 3; i++) {
      int d = new int[] {1, 7, 30}[i];
      btn(
          244 + i * 118,
          365,
          111,
          25,
          d == 1 ? "24 h" : d + " jours",
          -1,
          d == days,
          () -> days = d);
    }
  }

  int track = 1, first = 0, period = 0, sortMode = 0;

  boolean creative() {
    return minecraft.player != null && minecraft.player.isCreative();
  }

  void licenses() {
    var v = data.getCompound("pass");
    int row = 0;
    for (int t : extraTracks ? new int[] {12, 13} : new int[] {1, 2, 3, 4, 5, 6, 8, 9, 10, 11}) {
      int y = 169 + row++ * 23;
      boolean owned = v.getBoolean("own" + t);
      box(200, y, 435, 23, owned ? 0xff609677 : 0xff785080, deep, base);
      item(passIcon(t), 219, y + 11, 19);
      label("Pass " + Pass.names[t], 309, y + 13, 148, 12, WHITE);
      label(
          t == 6 ? fmt(v.getInt("cost6")) + " pts" : cash(v.getInt("cost" + t)),
          446,
          y + 13,
          116,
          12,
          GOLD);
      if (owned || !v.getBoolean("active"))
        label(owned ? "Activé" : "Indisponible", 569, y + 13, 108, 11, owned ? GREEN : GRAY);
      else btn(514, y + 2, 112, 19, "Acheter", -1, true, () -> send("buyPass", t, ""));
    }
  }

  int pendingPath = -1;
  int chapter = -1;

  ItemStack passIcon(int t) {
    return new ItemStack(
        switch (t) {
          case 0 -> Items.IRON_HELMET;
          case 1 -> Starling.items.get("crown").get();
          case 2 -> Starling.items.get("flake").get();
          case 3 -> Starling.items.get("void_ore").get();
          case 4 -> Starling.items.get("sky_fruit").get();
          case 5 -> Starling.items.get("sun_block").get();
          case 6 -> Starling.items.get("stellar_shard").get();
          case 7 -> Items.BEACON;
          case 8 -> Items.DIAMOND_PICKAXE;
          case 9 -> Items.AMETHYST_CLUSTER;
          case 10 -> Items.BRICKS;
          case 12 -> Items.CAKE;
          case 13 -> Items.MAP;
          default -> Items.BELL;
        });
  }

  int cap(CompoundTag v, int t) {
    return t < 7 ? v.getInt("limit") : SpecialPasses.limit(t);
  }

  int level(CompoundTag v, int t) {
    return t < 7 ? v.getInt("level") : v.getCompound("special").getInt("xp" + t) / 1000;
  }

  void selectTrack(int t) {
    go("pass");
    track = t;
    first = Math.max(0, level(data.getCompound("pass"), t) - 4);
  }

  void chooser(CompoundTag v) {
    label("Tous les pass", 482, 115, 600, 19, GOLD);
    trackPage(728, 104, 80, 22);
    for (int t = extraTracks ? 12 : 0; t < (extraTracks ? Pass.names.length : 12); t++) {
      int j = t,
          x = 168 + t % 3 * 214,
          y = 136 + (t % 12) / 3 * 72,
          lv = level(v, t),
          max = cap(v, t);
      boolean owned = v.getBoolean("own" + t), on = track == t;
      box(
          x,
          y,
          207,
          66,
          on ? GOLD : over(x, y, 207, 66) ? WHITE : 0xff745f91,
          on ? 0xff722399 : 0xff392a56,
          0xff100c25);
      item(passIcon(t), x + 27, y + 30, 32);
      label(Pass.names[t], x + 119, y + 17, 137, 14, on ? GOLD : WHITE);
      label("Niv. " + lv + " / " + max, x + 117, y + 36, 125, 11, owned ? GREEN : GRAY);
      bar(x + 13, y + 50, 181, 8, lv, max);
      if (!owned) pic("lock", x + 182, y + 26, 15, 16);
      hit(x, y, 207, 66, () -> selectTrack(j));
    }
    label(
        "Sélectionne un pass pour afficher ses niveaux et ses récompenses",
        484,
        432,
        612,
        11,
        GRAY);
  }

  void restorationPlan(CompoundTag v) {
    var d = v.getCompound("special");
    var plan = Restoration.plan(d);
    int target = 0;
    while (target < 2 && d.getInt("phase" + target) >= plan.goals()[target]) target++;
    label("Restauration   •   " + plan.name(), 485, 120, 615, 18, GOLD);
    String position =
        d.contains("anchor")
            ? "Point de départ   "
                + net.minecraft.core.BlockPos.of(d.getLong("anchor")).toShortString()
                + "   •   Rayon de 16 blocs"
            : d.getBoolean("nearVillage")
                ? "Village à proximité • pose le premier bloc pour commencer"
                : "Approche-toi d’un village ou à 24 blocs d’un villageois";
    label(position, 484, 149, 614, 12, GRAY);
    for (int j = 0; j < 3; j++) {
      int x = 176 + j * 209, count = d.getInt("phase" + j), goal = plan.goals()[j];
      boolean known = j <= target;
      box(
          x,
          172,
          198,
          147,
          j == target ? GOLD : j < target ? GREEN : 0xff625a84,
          j == target ? 0xff612f86 : 0xff2a2248,
          0xff110c25);
      label("Étape " + (j + 1), x + 99, 191, 167, 13, known ? GOLD : GRAY);
      if (known) item(new ItemStack(plan.examples()[j]), x + 99, 230, 47);
      else pic("lock", x + 83, 211, 32, 35);
      label(known ? plan.labels()[j] : "Plan à révéler", x + 99, 267, 178, 14, WHITE);
      if (known) bar(x + 17, 283, 164, 9, count, goal);
      label(
          known ? count + " / " + goal : "Termine l’étape précédente",
          x + 99,
          303,
          179,
          11,
          known ? GREEN : GRAY);
    }
    label(
        "100 XP par position inédite   •   2 000 XP par restauration   •   "
            + d.getInt("todayRepairs")
            + " / 4 aujourd’hui",
        484,
        341,
        616,
        12,
        GOLD);
    label(
        "Conserve les blocs en place. Les positions des anciens plans sont réservées.",
        484,
        366,
        615,
        11,
        GRAY);
    jewel(189, 394, 260, 32, "Retour au pass", true, () -> go("pass"));
    if (d.contains("anchor"))
      jewel(
          498,
          394,
          280,
          32,
          "Recommencer ailleurs",
          false,
          () ->
              ask(
                  "Écris OUI pour effacer ce plan en cours",
                  answer -> {
                    if (answer.equalsIgnoreCase("OUI")) send("psAbandon", 0, "" + v.getInt("id"));
                  }));
  }

  void openChapter(int index) {
    go("passpath");
    chapter = index;
  }

  int nextPath(CompoundTag progress) {
    for (int i = 0; i < 10; i++) if (SpecialPasses.choice(progress, i) < 0) return i;
    return -1;
  }

  record Lot(
      ItemStack main,
      ItemStack extra,
      int more,
      boolean got,
      boolean ready,
      String detail,
      boolean choose) {}

  Lot lot(CompoundTag v, int t, int l) {
    boolean ready =
        v.getBoolean("active")
            && v.getBoolean("own" + t)
            && level(v, t) >= Math.max(l, v.getInt("min" + t));
    if (t < 7) {
      var a = list(v, "items").getCompound(t * cap(v, t) + l - 1);
      var main = ItemStack.of(a);
      var extra = ItemStack.of(a.getCompound("extra"));
      var bonus = ItemStack.of(a.getCompound("mill"));
      return new Lot(
          bonus.isEmpty() ? main : bonus,
          bonus.isEmpty() ? extra : main,
          a.getInt("more"),
          a.getBoolean("got"),
          ready,
          (bonus.isEmpty()
                  ? ""
                  : bonus.getHoverName().getString() + " ×" + bonus.getCount() + " + ")
              + main.getHoverName().getString()
              + " ×"
              + main.getCount()
              + (extra.isEmpty()
                  ? ""
                  : " + " + extra.getHoverName().getString() + " ×" + extra.getCount())
              + a.getString("virtual")
              + (a.getInt("cash") > 0 ? " • " + cash(a.getInt("cash")) : ""),
          false);
    }
    var d = v.getCompound("special");
    int path = SpecialPasses.choice(d, (l - 1) / 10);
    if (t == 9 && path < 0)
      return new Lot(
          new ItemStack(Items.WRITABLE_BOOK),
          ItemStack.EMPTY,
          0,
          false,
          false,
          "Choisir la voie du chapitre " + ((l - 1) / 10 + 1),
          true);
    var prize = SpecialPasses.prize(t, l, path);
    var icons = new ArrayList<ItemStack>();
    var parts = new ArrayList<String>();
    if (!prize.item().isEmpty()) {
      icons.add(prize.item());
      parts.add(prize.item().getHoverName().getString() + " ×" + prize.item().getCount());
    }
    if (prize.egg() >= 0) {
      icons.add(new ItemStack(Starling.items.get(Pets.ids[prize.egg()]).get()));
      parts.add("Œuf " + Pets.titles[prize.egg()]);
    }
    if (prize.cash() > 0) {
      icons.add(new ItemStack(Items.GOLD_INGOT));
      parts.add(cash(prize.cash()));
    }
    if (prize.key() >= 0) {
      icons.add(new ItemStack(Items.TRIPWIRE_HOOK));
      parts.add("Clé " + Crates.types[prize.key()]);
    }
    return new Lot(
        icons.get(0),
        icons.size() > 1 ? icons.get(1) : ItemStack.EMPTY,
        icons.size() - 1,
        d.getBoolean(SpecialPasses.claimKey(t, l)),
        ready,
        String.join("  +  ", parts),
        false);
  }

  void take(CompoundTag v, int t, int l, Lot lot) {
    if (lot.choose) {
      track = t;
      first = l - 1;
      openChapter((l - 1) / 10);
    } else if (lot.ready && !lot.got) {
      if (t < 7) send("psClaim", t * 350 + l - 1, "");
      else send("psTake", t * 1000 + l, "" + v.getInt("id"));
    }
  }

  void allLots(CompoundTag v) {
    int start = Math.min(offset, SpecialPasses.limit(7) - 8);
    String hint = "";
    for (int j = 0; j < 8; j++) label("Niv. " + (start + j + 1), 302 + j * 67, 108, 62, 11, WHITE);
    trackPage(166, 99, 97, 18);
    for (int t = extraTracks ? 12 : 0; t < (extraTracks ? Pass.names.length : 12); t++) {
      int y = 118 + (t % 12) * 23, k = t;
      label(Pass.names[t], 215, y + 11, 100, 11, v.getBoolean("own" + t) ? GOLD : GRAY);
      hit(164, y, 103, 23, () -> selectTrack(k));
      for (int j = 0; j < 8; j++) {
        int l = start + j + 1, x = 270 + j * 67;
        if (l > cap(v, t)) {
          label("—", x + 32, y + 11, 50, 10, GRAY);
          continue;
        }
        Lot a = lot(v, t, l);
        box(x, y, 65, 22, a.got ? GREEN : a.ready ? GOLD : 0xff554768, 0xff2e2247, 0xff100c27);
        item(a.main, x + 14, y + 11, 19);
        label(a.more > 0 ? "+" + a.more : "×" + a.main.getCount(), x + 36, y + 11, 24, 10, WHITE);
        label(
            a.got ? "✔" : a.choose ? "?" : a.ready ? "+" : "-",
            x + 55,
            y + 11,
            14,
            11,
            a.got ? GREEN : GOLD);
        hit(x, y, 65, 22, () -> take(v, k, l, a));
        if (over(x, y, 65, 22)) hint = Pass.names[k] + " • " + a.detail;
      }
    }
    label(
        hint.isEmpty()
            ? "Survole un lot pour voir son contenu • Clique sur un nom pour ouvrir le pass"
            : hint,
        485,
        404,
        625,
        11,
        WHITE);
    jewel(178, 415, 52, 24, "‹", false, () -> offset = Math.max(0, offset - 8));
    jewel(742, 415, 52, 24, "›", false, () -> offset = Math.min(496, offset + 8));
    jewel(297, 415, 364, 24, "Tout récupérer", true, () -> send("psAll"));
  }

  void choosePath(CompoundTag progress, boolean active, int level, int start, String seasonId) {
    boolean previous = chapter == 0 || SpecialPasses.choice(progress, chapter - 1) >= 0;
    boolean eligible = active && previous && level >= start;
    for (int j = 0; j < 3; j++) {
      int x = 173 + j * 212, k = j;
      boolean selected = pendingPath == j;
      int edge = new int[] {0xff75ddff, 0xffd49cff, GOLD}[j];
      box(
          x,
          236,
          202,
          133,
          selected ? WHITE : edge,
          selected ? 0xff7334a1 : 0xff352350,
          0xff0f0b20);
      item(
          new ItemStack(
              j == 0
                  ? Items.DIAMOND_PICKAXE
                  : j == 1 ? Starling.items.get("mystery_egg").get() : Items.GOLD_BLOCK),
          x + 101,
          266,
          42);
      label(SpecialPasses.PATHS[j], x + 101, 299, 181, 16, edge);
      label(
          new String[] {
                "Lingots, outils et armes", "Œufs Mystère à Mythique", "Argent et clés de crates"
              }
              [j],
          x + 101,
          320,
          185,
          11,
          WHITE);
      label(
          selected ? "✔ Sélectionnée" : eligible ? "Sélectionner" : "Verrouillé",
          x + 101,
          350,
          181,
          12,
          selected ? GREEN : GRAY);
      if (eligible) hit(x, 236, 202, 133, () -> pendingPath = k);
    }
    if (eligible && pendingPath >= 0) {
      int request = chapter * 3 + pendingPath;
      jewel(
          270,
          378,
          432,
          26,
          "Confirmer "
              + SpecialPasses.PATHS[pendingPath]
              + " • niveaux "
              + start
              + " à "
              + (start + 9),
          true,
          () -> {
            send("psPath", request, seasonId);
            go("pass");
          });
    } else
      label(
          !previous
              ? "Choisis d’abord la voie du chapitre précédent"
              : level < start
                  ? "Choix disponible au niveau " + start
                  : "Sélectionne une voie puis confirme ton choix",
          486,
          391,
          601,
          12,
          GOLD);
  }

  boolean over(int x, int y, int w, int h) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  void jewel(int x, int y, int w, int h, String s, boolean lit, Runnable fn) {
    boolean hover = over(x, y, w, h);
    int c = lit ? 0xffca79ff : 0xff4d475f;
    if (lit || hover) box(x - 2, y - 2, w + 4, h + 4, 0xff331544, 0xff813ddc, 0xff441775);
    box(
        x,
        y,
        w,
        h,
        hover ? WHITE : lit ? 0xffffb1ff : c,
        lit ? 0xff9337dd : hover ? 0xff533571 : 0xff2b263d,
        lit ? 0xff351467 : 0xff0f0d1d);
    g.fill(x + 6, y + 1, x + w - 6, y + 2, lit ? 0xfffeeaff : 0xff605574);
    g.fill(x + 6, y + h - 2, x + w - 6, y + h - 1, lit ? 0xffbc53f8 : 0xff322842);
    if (!s.isEmpty()) label(s, x + w / 2, y + h / 2, w - 9, 13, WHITE);
    hit(x, y, w, h, fn);
  }

  void bar(int x, int y, int w, int h, int done, int need) {
    box(x, y, w, h, 0xff625d84, 0xff07071c, 0xff11162c);
    int width = (int) ((w - 4) * Math.min(1., done / (double) Math.max(1, need)));
    if (width > 2) {
      g.fillGradient(
          x + 2,
          y + 2,
          x + 2 + width,
          y + h - 2,
          done >= need ? 0xff63ffc2 : 0xffda73ff,
          done >= need ? 0xff178556 : 0xff7320ed);
      g.fill(x + 3, y + 2, x + 1 + width, y + 3, 0xfff0ccff);
    }
  }

  String clock(long millis) {
    long t = Math.max(0, millis / 1000);
    return String.format(Locale.ROOT, "%02d:%02d:%02d", t / 3600, t / 60 % 60, t % 60);
  }

  void quests(CompoundTag v) {
    if (page.equals("passquests")) {
      long time = v.getLong("server") + System.currentTimeMillis() - updated;
      long anchor = v.getLong("server");
      long end =
          period == 0
              ? (anchor / DAY + 1) * DAY
              : period == 1 ? (((anchor / DAY + 3) / 7 + 1) * 7 - 3) * DAY : v.getLong("end");
      box(169, 137, 313, 22, 0xff796098, 0xff312445, 0xff161026);
      label("Prochaine rotation   •   " + clock(end - time), 325, 148, 290, 11, WHITE);
      jewel(
          492,
          137,
          314,
          22,
          "Remplacements   " + v.getInt("left") + " / " + v.getInt("slots") + "     +  Recharger",
          false,
          () -> go("passshop"));
    }
    boolean hist = page.equals("passhistory");
    boolean doubled =
        v.getLong("boost") > v.getLong("server") + System.currentTimeMillis() - updated;
    if (!hist) {
      box(22, 322, 126, 69, 0xff77549a, 0xff30204a, 0xff130f27);
      pic("lock", 29, 329, 15, 16);
      label("Verrouillage", 95, 337, 89, 11, GOLD);
      label("Clique sur une quête", 85, 356, 114, 10, WHITE);
      label("pour la garder après", 85, 369, 114, 10, GRAY);
      label("la rotation.", 85, 381, 114, 10, GRAY);
    }
    var entries = list(v, hist ? "history" : "q" + period);
    if (hist) label("Historique des saisons", 485, 117, 560, 16, GOLD);
    else
      for (int i = 0; i < 3; i++) {
        int t = i;
        jewel(
            170 + i * 214,
            105,
            206,
            28,
            new String[] {"Quotidiennes", "Hebdomadaires", "Saisonnières"}[i]
                + "  •  "
                + Pass.counts[i],
            period == i,
            () -> {
              period = t;
              offset = 0;
            });
      }
    int last = Math.max(0, (entries.size() - 1) / 6 * 6);
    offset = Math.min(offset, last);
    if (entries.isEmpty()) text("Aucune saison terminée", 486, 254, 550);
    for (int i = 0; i < 6 && offset + i < entries.size(); i++) {
      var n = entries.getCompound(offset + i);
      int x = 169 + 323 * (i % 2), y = 164 + i / 2 * 81;
      int count = n.getInt("need"), done = Math.min(count, n.getInt("done"));
      boolean got = n.getBoolean("got"),
          ready = done >= count && !got,
          pin = n.getBoolean("locked");
      box(
          x,
          y,
          314,
          77,
          hist ? GOLD : got ? 0xff45a789 : pin ? 0xffffca65 : ready ? GOLD : 0xff754e96,
          0xff252042,
          0xff0d0e21);
      if (hist) {
        label("Saison " + n.getInt("id"), x + 157, y + 25, 270, 15, GOLD);
        label(fmt(n.getInt("xp")) + " XP", x + 157, y + 53, 262, 13, WHITE);
        continue;
      }
      String[] key = n.getString("key").split(":");
      String name = key.length > 1 ? key[1] : "";
      var icon = Starling.items.get(name);
      var it =
          icon != null
              ? icon.get()
              : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                  new ResourceLocation("minecraft", name.isEmpty() ? "air" : name));
      if (it != null && it != net.minecraft.world.item.Items.AIR)
        item(new ItemStack(it), x + 25, y + 24, 33);
      else
        pic(
            switch (key[0]) {
              case "sell", "buy", "market" -> "i4";
              case "mine" -> "i14";
              case "kill", "boss", "event" -> "i12";
              default -> "i5";
            },
            x + 10,
            y + 9,
            30,
            30);
      label(n.getString("label"), x + 164, y + 17, 226, 12, WHITE);
      if (!got && !ready) {
        hit(x, y, 314, 77, () -> send(pin ? "psUnpin" : "psPin", n.getInt("id"), ""));
        if (pin) pic("lock", x + 283, y + 8, 18, 18);
        else if (over(x, y, 314, 46)) label("◆", x + 292, y + 17, 18, 12, GOLD);
      }
      bar(x + 51, y + 32, 177, 9, done, count);
      label(fmt(done) + " / " + fmt(count), x + 270, y + 36, 71, 10, GRAY);
      int baseXp = n.getInt("points");
      label(
          doubled ? fmt(baseXp) + " × 2 = " + fmt(baseXp * 2) + " XP" : "+" + fmt(baseXp) + " XP",
          x + 88,
          y + 60,
          157,
          12,
          doubled ? 0xff79ffe3 : GOLD);
      if (ready)
        jewel(
            x + 178, y + 49, 125, 22, "Récupérer", true, () -> send("psQuest", n.getInt("id"), ""));
      else if (got) label("Validée", x + 240, y + 60, 116, 11, GREEN);
      else if (pin)
        jewel(
            x + 178,
            y + 48,
            125,
            24,
            over(x + 178, y + 48, 125, 24) ? "Déverrouiller" : "Verrouillée",
            true,
            () -> send("psUnpin", n.getInt("id"), ""));
      else if (v.getInt("left") > 0)
        jewel(
            x + 178,
            y + 48,
            125,
            24,
            "↻   Remplacer",
            false,
            () -> send("psSwap", n.getInt("id"), ""));
      else jewel(x + 178, y + 48, 125, 24, "Recharger", false, () -> go("passshop"));
    }
    jewel(170, 411, 42, 26, "‹", false, () -> offset = Math.max(0, offset - 6));
    jewel(764, 411, 42, 26, "›", false, () -> offset = Math.min(last, offset + 6));
    label(
        "Page "
            + (offset / 6 + 1)
            + " / "
            + (last / 6 + 1)
            + (hist
                ? ""
                : "   •   Quêtes depuis minuit  +"
                    + fmt(v.getInt("questEarned"))
                    + " XP   •   Actions  +"
                    + fmt(v.getInt("earned"))
                    + " XP"),
        487,
        425,
        528,
        11,
        WHITE);
  }

  void seasonUI() {
    var v = data.getCompound("pass");
    int lv = v.getInt("level"),
        xp = v.getInt("xp"),
        limit = v.getInt("limit"),
        prestige = v.getInt("prestige");
    boolean active = v.getBoolean("active");
    pic("pass_frame", 0, 0, 836, 470);
    item(new ItemStack(net.minecraft.world.item.Items.GRASS_BLOCK), 56, 61, 34);
    label("Starling Mod", 128, 61, 101, 14, GRAY);
    button(740, 48, 28, 26, "?", () -> go("passhelp"));
    box(777, 48, 28, 26, 0xffff907f, 0xffa52f46, 0xff510b28);
    label("×", 791, 61, 22, 18, WHITE);
    hit(777, 48, 28, 26, this::onClose);
    g.fill(155, 99, 156, 432, 0xff41345b);
    String[] dest = {"pass", "passlist", "passquests", "passrewards", "passshop", "passadmin"};
    String[] labels = {
      "Pass de saison", "Tous les pass", "Quêtes", "Récompenses", "Boutique", "Administration"
    };
    for (int i = 0; i < (creative() ? 6 : 5); i++) {
      int k = i, y = 102 + i * 46;
      jewel(22, y, 126, 40, "", page.equals(dest[i]), () -> go(dest[k]));
      if (i == 2) item(new ItemStack(Items.WRITABLE_BOOK), 40, y + 20, 24);
      else pic("i" + new int[] {18, 5, 0, 0, 4, 6}[i], 26, y + 8, 24, 24);
      label(labels[i], 97, y + 20, 92, 12, WHITE);
    }
    box(22, 383 - 40, 126, 46, 0xff765993, 0xff362054, base);
    label("Pass sélectionné", 85, 356, 118, 10, GRAY);
    label(Pass.names[track] + "  ›", 85, 375, 116, 13, GOLD);
    hit(22, 343, 126, 46, () -> go("passlist"));
    long server = v.getLong("server") + System.currentTimeMillis() - updated;
    long rem = v.getLong("boost") - server;
    if (rem > 0) {
      box(22, 400, 126, 39, GOLD, 0xff682ca3, 0xff241439);
      pic("i2", 27, 405, 21, 21);
      label("XP ×2  " + clock(rem), 96, 415, 95, 11, GOLD);
      bar(29, 428, 111, 6, (int) Math.min(rem, 900000), 900000);
    }
    var progress = v.getCompound("special");
    if (page.equals("passlist")) {
      chooser(v);
      return;
    }
    if (page.equals("passplan")) {
      restorationPlan(v);
      return;
    }
    if (page.equals("passpath")) {
      label("Pass Évolutif   •   Chapitre " + (chapter + 1), 484, 142, 590, 20, GOLD);
      label(
          "Une voie définitive pour les niveaux "
              + (chapter * 10 + 1)
              + " à "
              + (chapter * 10 + 10),
          484,
          187,
          610,
          13,
          GRAY);
      choosePath(
          progress,
          v.getBoolean("own9") && active,
          level(v, 9),
          chapter * 10 + 1,
          "" + v.getInt("id"));
      jewel(364, 412, 230, 26, "Retour au pass", false, () -> go("pass"));
      return;
    }
    if (page.equals("pass")) {
      boolean special = track >= 7;
      lv = level(v, track);
      limit = cap(v, track);
      if (special) xp = progress.getInt("xp" + track);
      box(163, 98, 649, 80, 0xff94629d, deep, base);
      g.blit(new ResourceLocation(v.getString("banner")), 165, 100, 645, 76, 0f, .19f, 1, 1, 1, 2);
      g.fill(165, 100, 387, 176, 0x850a081a);
      label("Saison actuelle", 244, 112, 159, 12, GOLD);
      label("Saison " + v.getInt("id"), 247, 135, 150, 22, 0xffffdfa1);
      long left = Math.max(0, v.getLong("end") - System.currentTimeMillis()) / 60000;
      label(
          active
              ? "Fin dans " + left / 1440 + " j " + left / 60 % 24 + " h " + left % 60 + " min"
              : "Saison inactive",
          271,
          160,
          197,
          11,
          WHITE);
      jewel(
          545,
          118,
          29,
          32,
          "‹",
          false,
          () -> selectTrack(Math.floorMod(track - 1, Pass.names.length)));
      jewel(580, 118, 185, 32, "Pass " + Pass.names[track] + "  ▼", true, () -> go("passlist"));
      jewel(771, 118, 29, 32, "›", false, () -> selectTrack((track + 1) % Pass.names.length));
      pic("badge", 193, 179, 72, 70);
      label("Niveau", 229, 198, 48, 10, WHITE);
      label("" + lv, 229, 218, 46, 19, WHITE);
      label("XP du pass", 324, 196, 98, 13, WHITE);
      int low = special ? lv * 1000 : v.getInt("low"),
          high = special ? Math.min(limit, lv + 1) * 1000 : v.getInt("high");
      label(fmt(xp) + " / " + fmt(high) + " XP", 517, 196, 196, 12, GRAY);
      bar(282, 207, 335, 12, lv >= limit ? 1 : xp - low, lv >= limit ? 1 : high - low);
      boolean next = !special && lv >= limit && prestige < 5;
      int path = nextPath(progress);
      String action =
          next
              ? "Prestige " + (prestige + 1) + "   +50 niv."
              : track == 11
                  ? "Plan de restauration"
                  : track == 9 && path >= 0
                      ? "Choisir la voie " + (path + 1)
                      : track >= 7 ? "Tous les pass" : "↑  Gagner de l’XP";
      jewel(
          639,
          190,
          161,
          31,
          action,
          true,
          () -> {
            if (next) send("psPrestige");
            else if (track == 11) go("passplan");
            else if (track == 9 && path >= 0) openChapter(path);
            else go(track >= 7 ? "passlist" : "passquests");
          });
      String detail =
          switch (track) {
            case 7 -> "Ma contribution  " + fmt(progress.getInt("given")) + " XP";
            case 8 ->
                "Minerais naturels   •   "
                    + fmt(progress.getInt("today"))
                    + " / "
                    + fmt(progress.getInt("mineCap"))
                    + " XP aujourd’hui";
            case 9 ->
                "XP de saison   •   "
                    + (path < 0
                        ? "Toutes les voies choisies"
                        : "Choisis une voie tous les 10 niveaux");
            case 10 ->
                SpecialPasses.projectText(progress)
                    + "   •   "
                    + progress.getInt("built")
                    + "/400 poses";
            case 12 -> "Cuisine 10 plats différents par jour • 500 XP chacun";
            case 13 -> "Carte ouverte en main • 10 biomes distincts par jour • 1 000 XP chacun";
            case 11 ->
                Restoration.plan(progress).name()
                    + "   •   "
                    + progress.getInt("repairs")
                    + " restaurations   •   "
                    + progress.getInt("todayRepairs")
                    + " / 4 aujourd’hui";
            default ->
                "Prestige "
                    + prestige
                    + " / 5"
                    + (v.getInt("reserve") > 0
                        ? "   •   " + fmt(v.getInt("reserve")) + " XP en réserve"
                        : "");
          };
      label(
          detail + (v.getBoolean("own" + track) ? "" : "   •   Pass verrouillé"),
          540,
          235,
          520,
          11,
          GOLD);
      rewards(v, lv, limit);
    } else if (page.equals("passrewards")) {
      allLots(v);
    } else if (page.equals("passshop")) {
      label("Atelier du pass    •    " + cash(me.getLong("money")), 485, 127, 580, 18, GOLD);
      for (int k = 0; k < 3; k++) {
        int j = k, x = 178 + k * 208;
        box(x, 160, 197, 225, k == 0 ? GOLD : 0xff9a74f2, 0xff3e2669, 0xff100c25);
        item(
            new ItemStack(
                new net.minecraft.world.item.Item[] {
                      Starling.items.get("xp_booster").get(),
                      net.minecraft.world.item.Items.CLOCK,
                      net.minecraft.world.item.Items.NETHER_STAR
                    }
                    [k]),
            x + 98,
            215,
            64);
        label(
            new String[] {"Double XP", "Recharge complète", "Capacité +5"}[k],
            x + 98,
            273,
            175,
            15,
            GOLD);
        label(
            new String[] {
                  "15 minutes",
                  "Restants  " + v.getInt("left") + " / " + v.getInt("slots"),
                  "Permanent • maximum 50"
                }
                [k],
            x + 98,
            300,
            175,
            11,
            WHITE);
        jewel(
            x + 17,
            329,
            163,
            35,
            cash(new int[] {1500, 15000, 50000}[k]),
            true,
            () -> send("psShop", j, ""));
      }
    } else if (page.equals("passquests") || page.equals("passhistory")) {
      quests(v);
    } else if (page.equals("passadmin") && admin) {
      label("Administration • Saison " + v.getInt("id"), 486, 122, 590, 18, GOLD);
      text(
          "Du "
              + new java.util.Date(v.getLong("start"))
              + " au "
              + new java.util.Date(v.getLong("end")),
          485,
          150,
          590);
      btn(
          216,
          177,
          540,
          32,
          "Recharger config/starling-pass-09.properties",
          6,
          true,
          () -> send("psAdmin", 0, "reload"));
      button(216, 220, 540, 32, "Arrêter la saison", () -> send("psAdmin", 0, "stop"));
      button(
          216,
          263,
          540,
          32,
          "Nouvelle saison • remise à zéro",
          () ->
              ask(
                  "Écris START pour lancer la saison suivante",
                  s -> {
                    if (s.equals("START")) send("psAdmin", 0, "start");
                  }));
      for (int i = 0; i < 3; i++)
        text(
            "/pass admin " + new String[] {"addxp <XP>", "setlevel <niveau>", "premium"}[i],
            487,
            329 + 28 * i,
            570);
    } else {
      label("Gagner de l’expérience", 486, 130, 530, 18, GOLD);
      int y = 165;
      for (String line :
          List.of(
              "Minerai naturel +5 • Monstre +10 • Fabrication saisonnière +25",
              "Émissaire stellaire +50 • Générateur de donjon détruit +250 • Boss +500",
              "Quêtes • XP selon la difficulté. Le booster double les gains durant 15 min.",
              "Communautaire • XP du monde. Mineur • minerais. Évolutif • XP de saison.",
              "À partir du niveau 100, confirme chaque prestige pour ouvrir 50 niveaux.",
              "Plafond quotidien • " + v.getInt("cap") + " XP")) {
        label(line, 485, y, 590, 12, WHITE);
        y += 36;
      }
      btn(279, 391, 415, 30, "Voir les quêtes", 5, true, () -> go("passquests"));
    }
  }

  void rewards(CompoundTag v, int lv, int limit) {
    first = Math.max(0, Math.min(first, limit - 7));
    String hint = "";
    for (int row = 0; row < 2; row++) {
      int y = 274 + row * 61, t = row == 0 ? 0 : Math.max(1, track);
      boolean premium = row == 1;
      box(
          187,
          y,
          70,
          60,
          premium ? 0xffbe7395 : 0xff666a93,
          premium ? 0xff7c356d : 0xff384572,
          premium ? 0xff2a1835 : 0xff171933);
      item(passIcon(t), 222, y + 15, 24);
      label("Pass", 222, y + 34, 62, 11, WHITE);
      label(Pass.names[t] + (premium ? " ›" : ""), 222, y + 48, 65, 11, premium ? GOLD : WHITE);
      hit(187, y, 70, 60, () -> go("passlist"));
      for (int j = 0; j < 7; j++) {
        int x = 258 + j * 74, l = first + j + 1;
        boolean cur = l == Math.max(1, level(v, t)), hover = over(x, y, 73, 60);
        if (!premium) {
          box(
              x,
              251,
              73,
              22,
              l == Math.max(1, lv) ? GOLD : 0xff45435d,
              cur ? 0xff835033 : 0xff252945,
              cur ? 0xff311e21 : 0xff10132a);
          label("Niv. " + l, x + 36, 262, 68, 11, cur ? GOLD : WHITE);
        }
        if (l > cap(v, t)) {
          box(x, y, 73, 60, 0xff38344b, 0xff180f25, base);
          label("—", x + 36, y + 30, 50, 13, GRAY);
          continue;
        }
        var a = lot(v, t, l);
        var main = a.main;
        var extra = a.extra;
        boolean got = a.got, open = a.ready;
        box(
            x,
            y,
            73,
            60,
            hover ? WHITE : cur ? GOLD : premium ? 0xff624053 : 0xff393752,
            premium ? 0xff3d1c30 : 0xff201c36,
            premium ? 0xff1a0e20 : 0xff0f0d1d);
        box(x + 12, y + 7, 49, 44, cur ? GOLD : 0xff534463, 0xff0d0a19, 0xff241a30);
        item(main, x + (extra.isEmpty() ? 36 : 28), y + 26, extra.isEmpty() ? 29 : 23);
        if (!extra.isEmpty()) item(extra, x + 49, y + 32, 18);
        if (main.getCount() > 1) label("×" + main.getCount(), x + 49, y + 43, 29, 9, WHITE);
        if (a.more > 0) {
          box(x + 1, y + 2, 21, 14, GOLD, 0xff823d0e, 0xff2e1635);
          label("+" + a.more, x + 11, y + 9, 18, 9, GOLD);
        }
        if (got) label("✓", x + 61, y + 10, 17, 14, GREEN);
        else if (a.choose) {
          label("Voie " + ((l - 1) / 10 + 1), x + 36, y + 51, 61, 10, GOLD);
          hit(x, y, 73, 60, () -> take(v, t, l, a));
        } else if (!open) pic("lock", x + 54, y + 4, 15, 16);
        else {
          box(x + 7, y + 44, 59, 15, 0xff92f179, 0xff56943a, 0xff195020);
          label("Récupérer", x + 36, y + 51, 54, 9, WHITE);
          hit(x, y, 73, 60, () -> take(v, t, l, a));
        }
        if (hover)
          hint =
              a.detail
                  + "    •    "
                  + (got
                      ? "Reçu"
                      : open
                          ? "Disponible"
                          : !v.getBoolean("own" + t)
                              ? "Pass verrouillé"
                              : "Niveau " + Math.max(l, v.getInt("min" + t)));
      }
    }
    jewel(162, 306, 20, 40, "‹", false, () -> first--);
    jewel(783, 306, 22, 40, "›", false, () -> first++);
    jewel(283, 414, 38, 25, "‹", false, () -> first -= 7);
    jewel(470, 414, 38, 25, "›", false, () -> first += 7);
    label("Niv. " + (first + 1) + " – " + (first + 7) + " / " + limit, 395, 427, 140, 12, GRAY);
    jewel(571, 413, 229, 27, "Tout récupérer", true, () -> send("psAll"));
    pic("i18", 585, 416, 21, 21);
    if (!hint.isEmpty()) {
      g.pose().pushPose();
      g.pose().translate(0, 0, 500);
      box(171, 411, 634, 30, GOLD, deep, base);
      label(hint, 488, 426, 622, 12, WHITE);
      g.pose().popPose();
    }
  }
}
