package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.starling.MillerRenderer.Part;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

class SylGuardianRenderer extends EntityRenderer<SylGuardian> {
  static final float[][] oak, spider, eyes, heart, leg;

  static {
    Part a = new Part(), b = new Part(), c = new Part(), d = new Part(), l = new Part();
    int bark = 0x543223, moss = 0x46771c, violet = 0xb63bea;
    for (int s : new int[] {1, -1}) {
      for (int step = 0; step < 3; step++) {
        a.add(s * 5, 4 + step * 5, 0, 9 - step, 7, 9, step == 0 ? bark : 0x684323);
        a.add(s * (13 + step), 25 - step * 5, 0, 9, 8, 11, step == 0 ? moss : bark);
        a.add(s * (14 + step), 25 - step * 5, -5.7, 1.7, 8, 1, 0x966b44);
        a.add(s * 6, 10 + step * 7, -5, 2, 5, 2, moss);
      }
      for (int j = 0; j < 6; j++) {
        a.add(s * (5 + j * 1.6), 35 + j * 1.5, 0, 3.2, 4, 3.4, bark);
        a.add(s * (3 + j), 35 + j * 1.25, -3, 3, 4, 3, moss);
        if (j == 3) a.add(s * 10, 44, 0, 2, 6, 2, bark);
      }
      d.add(s * 3, 32, -6.2, 3.6, 1.4, 1, 0x96ff71);
      b.add(s * 4, 7, -14, 2, 6, 2, 0xdfc9ac);
      b.add(s * 4, 5, -15, 2, 3, 2, 0x893fbb);
      for (int j = 0; j < 3; j++) c.add(s * (1.5 + j * 2), 9 + j, -14, 1.8, 2, 1, 0xff51f4);
      for (int j = 0; j < 4; j++) b.add(s * 6, 13 + j, 1 + j * 2, 4, 3, 4, violet);
    }
    a.add(0, 20, 0, 19, 17, 11, bark);
    for (int j = -3; j <= 3; j++)
      a.add(j * 2.7, 21, -5.8, 1.9, 14, 1, (j & 1) == 0 ? 0x865239 : 0x3f261c);
    a.add(0, 32, 0, 13, 10, 12, 0x483126);
    a.add(0, 37, 0, 16, 4, 14, moss);
    d.add(0, 20, -7, 7, 5, 2, violet);
    d.add(0, 20, -7, 4, 9, 2, violet);
    d.add(0, 20, -8.2, 2, 4, 1, 0xffd0ff);
    b.add(0, 10, 6, 17, 14, 18, 0x351e47);
    b.add(0, 9, -7, 13, 9, 13, 0x23182e);
    for (int j = 0; j < 5; j++) {
      l.add(3 + j * 2.5, 1 + j * 1.6, 0, 4, 3, 3, j == 4 ? violet : 0x493153);
      l.add(15 + j * .9, 6 - j * 3.4, 0, 2.7, 5, 2.5, j == 4 ? 0x9c69bd : 0x23182e);
    }
    oak = a.boxes();
    spider = b.boxes();
    eyes = c.boxes();
    heart = d.boxes();
    leg = l.boxes();
  }

  SylGuardianRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    shadowRadius = 1.2f;
  }

  public ResourceLocation getTextureLocation(SylGuardian entity) {
    return CompanionRenderer.TEX;
  }

  public void render(
      SylGuardian e, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i = e.index();
    float age = e.tickCount + dt;
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - yaw));
    ps.scale(.09f, .09f, .09f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    if (i == 2) ps.translate(0, 3 + Mth.sin(age * .12f) * 2, 0);
    CompanionRenderer.draw(
        i == 0 ? oak : i == 1 ? spider : SkyRenderer.body[5], 0, age, 0, ps, out, light);
    if (i != 2)
      CompanionRenderer.draw(i == 0 ? heart : eyes, 0, age, 0, ps, out, LightTexture.FULL_BRIGHT);
    if (i != 0)
      for (int s : new int[] {-1, 1})
        for (int j = 0; j < (i == 1 ? 4 : 1); j++) {
          ps.pushPose();
          ps.translate(4 * s, 10, i == 1 ? -7 + 5 * j : 0);
          if (i == 1) ps.mulPose(Axis.YP.rotationDegrees(s * (47 - 29 * j)));
          ps.mulPose(Axis.ZP.rotation(s * (i == 1 ? .08f : .53f) * Mth.sin(age * .31f + j * 3)));
          ps.scale(s, 1, 1);
          CompanionRenderer.draw(i == 1 ? leg : SkyRenderer.wing[5], 0, age, 0, ps, out, light);
          ps.popPose();
        }
    ps.popPose();
  }
}
