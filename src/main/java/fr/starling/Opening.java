package fr.starling;

import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;

final class Opening {
  static int shade(int c, int fraction) {
    return 0xff000000
        | (((c >> 16) & 255) * fraction / 100) << 16
        | (((c >> 8) & 255) * fraction / 100) << 8
        | (c & 255) * fraction / 100;
  }

  static void box(GuiGraphics g, int x, int y, int z, int w, int h, int d, int c) {
    var ps = g.pose();
    ps.pushPose();
    ps.translate(x, y, z);
    for (int sign : new int[] {1, -1}) {
      ps.pushPose();
      ps.translate(0, 0, sign * d);
      g.fill(-w, -h, w, h, c);
      ps.popPose();
      ps.pushPose();
      ps.translate(sign * w, 0, 0);
      ps.mulPose(Axis.YP.rotationDegrees(90));
      g.fill(-d, -h, d, h, shade(c, 67));
      ps.popPose();
      ps.pushPose();
      ps.translate(0, sign * h, 0);
      ps.mulPose(Axis.XP.rotationDegrees(90));
      g.fill(-w, -d, w, d, shade(c, sign < 0 ? 95 : 45));
      ps.popPose();
    }
    ps.popPose();
  }

  static void chest(GuiGraphics g, int type, long elapsed, int shake) {
    var ps = g.pose();
    g.flush();
    ps.pushPose();
    ps.translate(480, 266 + shake, 95);
    ps.scale(.86f, .86f, .86f);
    ps.mulPose(Axis.XP.rotationDegrees(-19));
    ps.mulPose(Axis.YP.rotationDegrees((float) (-24 + 10 * Math.sin(elapsed * .005))));
    int c = CrateScreen.hue[type], trim = 0xffefa736;
    box(g, 0, 0, 0, 74, 35, 42, shade(c, 49));
    for (int i = -2; i <= 2; i++) box(g, 0, 14 * i, 43, 72, 6, 1, shade(c, 56 + i * 5));
    for (int i : new int[] {-1, 1}) {
      box(g, 0, 32 * i, 0, 78, 5, 45, trim);
      box(g, 63 * i, 0, 0, 6, 34, 46, trim);
      for (int j : new int[] {-1, 1}) box(g, 63 * i, j * 24, 47, 3, 3, 2, 0xffffef99);
    }
    box(g, 0, 0, 46, 16, 17, 3, trim);
    box(g, 0, 0, 50, 12, 12, 2, 0xff492b19);
    box(g, 0, 0, 53, 8, 8, 1, c);
    box(g, 0, 0, 55, 4, 4, 1, 0xffffefb9);
    box(g, 0, -36, 0, 68, 2, 37, elapsed > 400 ? 0xffffef8c : 0xff2e1b31);
    ps.translate(0, -38, -43);
    ps.mulPose(
        Axis.XP.rotationDegrees((float) (102 * Math.min(1, Math.max(0, (elapsed - 300) / 420.0)))));
    box(g, 0, -15, 43, 75, 15, 43, shade(c, 68));
    box(g, 0, -32, 43, 77, 4, 45, trim);
    for (int i : new int[] {-1, 1}) box(g, 63 * i, -18, 43, 6, 19, 46, trim);
    box(g, 0, 0, 90, 14, 15, 4, trim);
    box(g, 0, 0, 95, 9, 10, 2, c);
    box(g, 0, -2, 98, 4, 4, 2, 0xffffffff);
    ps.popPose();
    g.flush();
  }
}
