package fr.starling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A short greeting on approach. Only the normal interaction opens the shop. */
@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public final class MillerWelcome {
  static final int DURATION = 160;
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
        if (mc.screen instanceof MillerScreen) remaining = 0;
        if (remaining > 0) remaining--;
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
        remaining = DURATION;
        break;
      }
    }
  }

  @SubscribeEvent
  public static void render(RenderGuiEvent.Post event) {
    var mc = Minecraft.getInstance();
    if (remaining <= 0 || mc.screen != null || mc.options.hideGui) return;
    GuiGraphics g = event.getGuiGraphics();
    String[] lines = {
      I18n.get("entity.starling.arcane_miller"),
      I18n.get("starling.miller.welcome"),
      I18n.get("starling.miller.sails"),
      I18n.get("starling.miller.invite")
    };
    int width = 300;
    for (String line : lines) width = Math.max(width, mc.font.width(line) + 73);
    float scale = Math.min(1.25f, (g.guiWidth() - 10f) / width);
    g.pose().pushPose();
    g.pose().translate((g.guiWidth() - width * scale) / 2, g.guiHeight() - 65 - 58 * scale, 0);
    g.pose().scale(scale, scale, 1);
    g.fill(3, 3, width + 2, 60, 0x990c0610);
    g.fill(2, 0, width - 2, 58, 0xffdba055);
    g.fill(0, 2, width, 56, 0xffdba055);
    g.fillGradient(2, 2, width - 2, 56, 0xff391939, 0xff180f25);
    g.fill(5, 5, 53, 53, 0xff9654aa);
    g.blit(MillerScreen.ART, 6, 6, 46, 46, 34f, 69f, 99, 99, 480, 320);
    g.drawString(mc.font, lines[0], 60, 7, MillerScreen.GOLD);
    g.drawString(mc.font, lines[1], 60, 19, MillerScreen.CREAM);
    g.drawString(mc.font, lines[2], 60, 29, MillerScreen.CREAM);
    g.drawString(mc.font, lines[3], 60, 42, MillerScreen.PINK);
    g.fill(3, 55, 3 + (width - 6) * remaining / DURATION, 56, 0xffd899ff);
    g.pose().popPose();
  }
}
