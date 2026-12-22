package fr.starling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** A non-blocking tour on approach. Only the normal interaction opens the shop. */
@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public final class MillerWelcome {
  static final int DURATION = 160;
  static final String[] TOPICS = {
    "welcome",
    "building",
    "loot",
    "crate",
    "controller",
    "blueprint",
    "repair",
    "walls",
    "guide",
    "parts",
    "start",
    "study",
    "inventory",
    "hoppers",
    "wind",
    "storm",
    "seeds",
    "flour",
    "sweet",
    "powder",
    "bread",
    "tiers",
    "upgrade",
    "stats",
    "wear",
    "oil",
    "faults",
    "kit",
    "quests",
    "delivery",
    "validate",
    "coins",
    "deals",
    "plans",
    "pass"
  };
  static int page;
  static boolean paused;
  private static int speaker = -1;
  static int remaining;

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    var mc = Minecraft.getInstance();
    var player = mc.player;
    if (player == null || mc.level == null || player.isSpectator() || !player.isAlive()) {
      speaker = -1;
      remaining = 0;
      return;
    }
    if (mc.isPaused()) return;
    if (speaker != -1) {
      var npc = mc.level.getEntity(speaker);
      if (!(npc instanceof Miller)
          || npc.distanceToSqr(player) > 81
          || Math.abs(npc.getY() - player.getY()) > 4) {
        speaker = -1;
        remaining = 0;
      } else {
        if (mc.screen instanceof MillerScreen
            || Math.abs(npc.getY() - player.getY()) > 2
            || npc.distanceToSqr(player) > 49) remaining = 0;
        if (visible(mc) && !paused && --remaining == 0 && page + 1 < TOPICS.length) {
          page++;
          remaining = DURATION;
        }
        return;
      }
    }
    if (mc.screen instanceof MillerScreen shop) {
      speaker = shop.data.getInt("actor");
      return;
    }
    if (mc.screen != null || mc.options.hideGui || player.tickCount % 5 != 0) return;
    for (var npc :
        mc.level.getEntitiesOfClass(Miller.class, player.getBoundingBox().inflate(5, 2, 5))) {
      if (Math.abs(npc.getY() - player.getY()) <= 1.5
          && npc.distanceToSqr(player) <= 25
          && player.hasLineOfSight(npc)) {
        speaker = npc.getId();
        page = 0;
        paused = false;
        remaining = DURATION;
        break;
      }
    }
  }

  private static boolean visible(Minecraft mc) {
    return remaining > 0 && mc.screen == null && !mc.options.hideGui && mc.getOverlay() == null;
  }

  @SubscribeEvent
  public static void key(InputEvent.Key event) {
    if (event.getAction() != GLFW.GLFW_PRESS || !visible(Minecraft.getInstance())) return;
    switch (event.getKey()) {
      case GLFW.GLFW_KEY_UP -> paused = !paused;
      case GLFW.GLFW_KEY_DOWN -> remaining = 0;
      case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
        int step = event.getKey() == GLFW.GLFW_KEY_LEFT ? -1 : 1;
        page = Math.floorMod(page + step, TOPICS.length);
        remaining = DURATION;
      }
    }
  }

  @SubscribeEvent
  public static void render(RenderGuiEvent.Post event) {
    var mc = Minecraft.getInstance();
    if (!visible(mc)) return;
    GuiGraphics g = event.getGuiGraphics();
    String[] lines = I18n.get("starling.miller.tour." + TOPICS[page]).split("\n", 4);
    String heading = I18n.get("entity.starling.arcane_miller") + "  •  " + lines[0];
    String count = (page + 1) + " / " + TOPICS.length;
    String controls = I18n.get(paused ? "starling.miller.paused" : "starling.miller.controls");
    int width = Math.max(356, 80 + mc.font.width(heading) + mc.font.width(count));
    width = Math.max(width, 70 + mc.font.width(controls));
    for (String line : lines) width = Math.max(width, mc.font.width(line) + 70);
    float scale = Math.min(1.25f, (g.guiWidth() - 10f) / width);
    g.pose().pushPose();
    g.pose().translate((g.guiWidth() - width * scale) / 2, g.guiHeight() - 65 - 68 * scale, 0);
    g.pose().scale(scale, scale, 1);
    g.fill(3, 3, width + 2, 70, 0x990c0610);
    g.fill(2, 0, width - 2, 68, 0xffdba055);
    g.fill(0, 2, width, 66, 0xffdba055);
    g.fillGradient(2, 2, width - 2, 66, 0xff391939, 0xff180f25);
    g.fill(5, 10, 53, 58, 0xff9654aa);
    g.blit(MillerScreen.ART, 6, 11, 46, 46, 34f, 69f, 99, 99, 480, 320);
    g.drawString(mc.font, heading, 60, 7, MillerScreen.GOLD);
    g.drawString(mc.font, count, width - 9 - mc.font.width(count), 7, MillerScreen.GOLD);
    for (int i = 1; i < lines.length; i++)
      g.drawString(mc.font, lines[i], 60, 9 + 10 * i, MillerScreen.CREAM);
    g.drawString(mc.font, controls, 60, 53, MillerScreen.PINK);
    g.fill(3, 65, 3 + (width - 6) * remaining / DURATION, 66, 0xffd899ff);
    g.pose().popPose();
  }
}
