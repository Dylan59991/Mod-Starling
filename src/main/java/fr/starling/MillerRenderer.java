package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Pixel-sized parts in local space, boots at y=0, face towards -Z. */
final class MillerRenderer extends EntityRenderer<Miller> {
  private static final int PLUM = 0x612455,
      PURPLE = 0x8c357e,
      VELVET = 0x39162f,
      GOLD = 0xf5a239,
      LIGHT = 0xffdb73,
      BRASS = 0xb35c22,
      LEATHER = 0x642e20,
      HIDE = 0x3f1e20,
      SKIN = 0xf2a36a,
      WHITE = 0xffefdf,
      GREY = 0xbdaaae,
      BEARD = 0xe6d4ca;

  static final class Part extends ArrayList<float[]> {
    void add(double x, double y, double z, double w, double h, double d, int color) {
      add(new float[] {(float) x, (float) y, (float) z, (float) w, (float) h, (float) d, color, 0});
    }

    float[][] boxes() {
      return toArray(float[][]::new);
    }
  }

  static final float[][] body, head, arm, shine, flask;

  static {
    Part b = new Part(), h = new Part(), a = new Part(), g = new Part(), v = new Part();
    for (int s : new int[] {-1, 1}) {
      b.add(s * 2.15, 5, 0, 4, 10, 4, VELVET);
      b.add(s * 2.15, 2, -.55, 4.1, 4, 5.3, LEATHER);
      b.add(s * 2.15, .42, -.6, 4.22, .84, 5.42, HIDE);
      b.add(s * 2.15, 4.3, 0, 4.18, 1, 4.4, BRASS);
      b.add(s * 2.15, 5.25, 0, 4.3, .96, 4.4, GOLD);
      b.add(s * 2.15, 9.5, 0, 4.25, 7.6, 4.72, PLUM);
      b.add(s * 3.85, 9.3, 0, 1.08, 7, 5.1, VELVET);
      b.add(s * 2.15, 6.1, 0, 4.38, .8, 5.12, BRASS);
    }
    b.add(0, 17.4, 0, 8.35, 11.3, 5, PLUM);
    b.add(0, 19, -2.57, 5, 7.2, .36, VELVET);
    b.add(0, 20.8, -2.86, 3, 4, .28, BEARD);
    b.add(0, 19, -2.94, 1.65, 2, .25, WHITE);
    for (int s : new int[] {-1, 1}) {
      b.add(3.12 * s, 21.6, -2.76, .81, 3.8, .72, BRASS);
      b.add(2.36 * s, 20, -2.84, .93, 2.7, .73, GOLD);
      b.add(1.47 * s, 18.7, -2.94, 1, 1, .75, LIGHT);
      b.add(3 * s, 16.9, -2.65, .71, .72, .44, GOLD);
    }
    b.add(0, 14.6, 0, 8.8, 2.32, 5.46, LEATHER);
    b.add(0, 13.6, 0, 8.83, .47, 5.58, HIDE);
    b.add(0, 14.55, -3.04, 3.2, 2.84, .67, GOLD);
    b.add(0, 14.55, -3.44, 1.64, 1.46, .24, HIDE);
    b.add(1, 10.48, -2.76, 3.58, 5.74, .44, VELVET);
    b.add(-.83, 10.48, -2.83, .46, 5.76, .52, GOLD);
    for (int i = 0; i < 4; i++) b.add(i, 7.7 + .55 * i, -2.78, 1.08, .72, .54, GOLD);
    b.add(3.96, 12.7, -1.96, 2.9, 3.55, 2.46, LEATHER);
    b.add(3.96, 13.46, -3.29, 3.12, 1.32, .56, 0x985032);
    b.add(3.96, 12.99, -3.65, .64, .65, .25, LIGHT);
    b.add(-4.37, 13.65, -2.54, .56, 2.2, .67, LEATHER);
    b.add(-4.37, 12.58, -2.77, .91, .93, .91, BRASS);
    v.add(-4.37, 10.85, -2.85, 1.89, 2.32, 1.77, 0x9721c1);
    v.add(-4.37, 12, -2.85, 1.27, .64, 1.19, 0xf5beff);
    v.add(-4.37, 10.83, -3.78, 1.54, 1.6, .18, 0xed62ff);
    v.add(-4.11, 11.17, -3.89, .52, .73, .15, 0xffecff);
    // Cape with wheat embroidery.
    b.add(0, 15.4, 2.89, 8.27, 14.8, .64, VELVET);
    for (int s : new int[] {-1, 1}) {
      b.add(s * 3.91, 15.42, 3.23, .54, 14.95, .32, GOLD);
      for (int i = 0; i < 4; i++) {
        b.add(s * (i + .48), 7.68 + .54 * i, 3, 1, .87, .78, GOLD);
        b.add(s * .89, 13.17 + 1.4 * i, 3.39, 1.23, .78, .28, GOLD);
        b.add(s * 1.65, 13.76 + 1.4 * i, 3.39, .67, .67, .28, LIGHT);
      }
    }
    b.add(0, 15.34, 3.37, .52, 8.4, .32, BRASS);
    b.add(0, 18.52, 3.52, .88, 1.78, .42, LIGHT);

    a.add(0, 20.55, 0, 3.63, 5.03, 4.43, PLUM);
    a.add(0, 21.4, -.17, 3.8, 3.22, 4.53, PURPLE);
    a.add(0, 18.25, 0, 3.78, .82, 4.61, GOLD);
    a.add(0, 16.68, 0, 3.32, 2.48, 3.98, SKIN);
    a.add(0, 15.28, 0, 3.67, 1.42, 4.34, WHITE);
    a.add(0, 13.12, -.1, 3.52, 3.1, 4.14, LEATHER);
    a.add(0, 14.14, -.11, 3.64, .72, 4.28, HIDE);
    a.add(0, 14.14, -2.3, .76, .76, .32, GOLD);
    // Cheeks, hair, eyebrows and stepped beard.
    h.add(0, 26.86, 0, 8.92, 8.17, 8, SKIN);
    h.add(0, 26.97, 1.67, 9.23, 8.34, 5.53, GREY);
    h.add(0, 25.39, 3, 9.45, 5.99, 3.17, BEARD);
    for (int s : new int[] {-1, 1}) {
      h.add(s * 4.4, 26, -1.6, 1.47, 2.27, 2.12, SKIN);
      h.add(s * 4.11, 27.8, -3.19, 1.15, 4.2, 1.95, BEARD);
      h.add(s * 2, 27.1, -4.07, 2.47, 1.66, .35, WHITE);
      h.add(s * 1.65, 27.09, -4.29, 1.23, 1.7, .29, 0x214777);
      h.add(s * 1.62, 27.51, -4.46, .7, .8, .24, 0x17213b);
      h.add(s * 1.86, 27.82, -4.59, .36, .33, .13, WHITE);
      h.add(s * 2.41, 28.59, -4.37, 3.2, .89, 1, BEARD);
      h.add(s * 3.45, 28.23, -4.63, 1.12, .8, .82, WHITE);
      h.add(s * 3.57, 24.26, -3.18, 2, 3.14, 2.48, BEARD);
      h.add(s * 2, 24.93, -4.77, 2.3, 1.28, 1.27, WHITE);
      h.add(s * 2.9, 24.45, -4.47, 1.06, 1.26, 1.22, WHITE);
    }
    h.add(0, 25.83, -4.56, 1.92, 1.53, 1.47, 0xe68c55);
    h.add(0, 23.36, -3.49, 6.5, 2.4, 2.63, BEARD);
    h.add(0, 24.06, -4.94, 2.18, .69, .34, 0x8c4c43);
    h.add(0, 22.17, -4.42, 3.52, 2.09, 1.45, WHITE);
    h.add(0, 21.14, -4.54, 1.87, 1.48, 1.38, BEARD);
    // Broad brim, bent crown, feather and jewel.
    h.add(0, 30, 0, 15.4, 1.14, 11.2, HIDE);
    h.add(0, 30, 0, 12.39, 1.18, 13.64, HIDE);
    h.add(0, 30.58, 0, 15.37, .46, 11.12, 0x97433e);
    h.add(0, 30.58, 0, 12.3, .49, 13.6, 0x97433e);
    h.add(0, 32.41, 0, 10.72, 3.57, 9.33, VELVET);
    h.add(.31, 34.92, 0, 9.37, 2.2, 8.53, 0x54223c);
    h.add(1.14, 36.37, 0, 7.94, 1.1, 7.46, 0x6a2c46);
    h.add(0, 32, 0, 10.89, 1.46, 9.56, GOLD);
    h.add(0, 32.43, -5.27, 3.73, 3.79, 1.39, 0x7d2789);
    g.add(0, 32.4, -6, 2.85, 2.86, .48, 0xb728ed);
    g.add(0, 32.4, -6.27, .8, 2.36, .18, 0xffe1ff);
    g.add(0, 32.4, -6.28, 1.96, .89, .21, 0xffadff);
    for (int i = 0; i < 7; i++) {
      double x = 4.76 + .74 * i, y = 32.4 + i * .99;
      h.add(x, y, -1.82, 1.18, 1.25, 1.23, BEARD);
      if (i > 0 && i < 6) h.add(x - .69, y + .53, -1.85, 1.66, 1.47, 1.16, WHITE);
      if (i > 1 && i < 5) h.add(x + 1.11, y - .46, -1.9, 1.46, 1.1, 1.18, 0xffdfbf);
    }
    body = b.boxes();
    head = h.boxes();
    arm = a.boxes();
    shine = g.boxes();
    flask = v.boxes();
  }

  MillerRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    shadowRadius = .42f;
  }

  public ResourceLocation getTextureLocation(Miller npc) {
    return CompanionRenderer.TEX;
  }

  @Override
  public void render(
      Miller npc, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    float age = npc.tickCount + dt;
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(dt, npc.yRotO, npc.getYRot())));
    ps.scale(.051f, .051f, .051f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    CompanionRenderer.draw(body, 0, age, 0, ps, out, light);
    CompanionRenderer.draw(flask, 0, age, 0, ps, out, LightTexture.FULL_BRIGHT);
    for (int s : new int[] {-1, 1}) {
      ps.pushPose();
      ps.translate(s * 6, 22, 0);
      ps.mulPose(Axis.XP.rotation(.065f + s * .033f * Mth.sin(age * .072f)));
      ps.translate(0, -22, 0);
      CompanionRenderer.draw(arm, 0, age, 0, ps, out, light);
      ps.popPose();
    }
    ps.translate(0, 23, 0);
    ps.mulPose(Axis.XP.rotation(.022f * Mth.sin(age * .093f)));
    ps.translate(0, -23, 0);
    CompanionRenderer.draw(head, 0, age, 0, ps, out, light);
    CompanionRenderer.draw(shine, 0, age, 0, ps, out, LightTexture.FULL_BRIGHT);
    ps.popPose();
    renderNameTag(npc, npc.getDisplayName(), ps, bs, light);
  }
}
