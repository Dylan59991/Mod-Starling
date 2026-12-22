package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class SiegeRenderer extends EntityRenderer<SiegeLord> {
  static final float[][][] bodies = new float[4][][], glow = new float[4][][];

  static {
    for (int i = 0; i < 4; i++) {
      var b = new MillerRenderer.Part();
      var g = new MillerRenderer.Part();
      int skin = new int[] {0x689126, 0x523b69, 0xb2cbd8, 0x281438}[i],
          metal = new int[] {0x643329, 0x352345, 0x182940, 0x241038}[i],
          trim = new int[] {0xf7b639, 0x9f4ab9, 0x518698, 0x662a99}[i],
          fire = new int[] {0xff4312, 0xee39ff, 0x40f9ff, 0xcb36ff}[i];
      b.add(0, 16, 0, 13, 13, 8, metal);
      b.add(0, 25, 0, 11, 9, 10, skin);
      b.add(0, 12, 0, 14, 2, 9, trim);
      b.add(0, 19, -4, 6, 6, 1, trim);
      g.add(0, 19, -5, 3, 3, 1, fire);
      if (i != 3) b.add(0, 29, 0, 12, 2, 11, trim);
      if (i == 2) b.add(0, 12, 5, 16, 21, 2, metal);
      if (i == 3) b.add(0, 23, -7, 7, 5, 7, skin);
      for (int s : new int[] {-1, 1}) {
        b.add(s * 3.4, 6, 0, 6, 12, 7, metal);
        b.add(s * 3.4, 2, -1, 6.5, 4, 9, trim);
        b.add(s * 9, 16, 0, 5, 13, 6, skin);
        b.add(s * 9, 21, 0, 6, 5, 7, trim);
        b.add(s * 9, 12, 0, 6, 2, 7, metal);
        g.add(s * 2.9, 25, -5, 3.8, 1.4, 1, fire);
        if (i == 0) {
          b.add(s * 6, 25, 0, 3, 3, 2, skin);
          b.add(s * 3, 22, -5, 1.3, 2.1, 1.9, 0xfef1d4);
        }
        if (i == 1) {
          b.add(s * 11, 15, 0, 6, 11, 8, metal);
          g.add(s * 11, 15, -4, 1, 9, 1, fire);
        }
        if (i == 3)
          for (int j = 0; j < 10; j++) {
            b.add(s * (7 + j * 2), 24 + j, 4 + j, 2.5, 3, 3, trim);
            b.add(s * (7 + j * 2), 18 + j * 1.25, 4 + j, 2.2, 12 - j * .5, 1, 0x57206e);
          }
        for (int j = 0; j < 3; j++) b.add(s * (2 + j * 1.6), 30 + j, 0, 1.6, 3 + j, 2, trim);
      }
      if (i == 0 || i == 2) {
        b.add(-10, 19, -4, 1.6, 25, 1.5, metal);
        b.add(-10, 30, -4, 8, 5, 4, trim);
        g.add(-10, 30, -6, 2.5, 2.5, 1, fire);
      }
      bodies[i] = b.boxes();
      glow[i] = g.boxes();
    }
  }

  SiegeRenderer(EntityRendererProvider.Context c) {
    super(c);
    shadowRadius = 1;
  }

  public ResourceLocation getTextureLocation(SiegeLord e) {
    return CompanionRenderer.TEX;
  }

  public void render(
      SiegeLord e, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(dt, e.yBodyRotO, e.yBodyRot)));
    ps.scale(.093f, .093f, .093f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    CompanionRenderer.draw(bodies[e.kind()], 0, e.tickCount + dt, 0, ps, out, light);
    CompanionRenderer.draw(
        glow[e.kind()], 0, e.tickCount + dt, 0, ps, out, LightTexture.FULL_BRIGHT);
    ps.popPose();
  }
}
