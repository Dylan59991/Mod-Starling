package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.starling.MillerRenderer.Part;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

class SylRenderer extends EntityRenderer<Syl.Elf> {
  static final int[] cloth = {
    0x1b9960, 0x184746, 0x687a25, 0x244989, 0xb85242, 0x683221, 0x8c4e27, 0x388b35, 0x343862,
    0x727c2b, 0x284d65, 0xa73566, 0x4c8f4e, 0x345337, 0x613885, 0x0d8096
  };
  static final int[] hair = {
    0xffe6a3, 0xeaf0ed, 0xe6b574, 0xffffff, 0x623720, 0x553828, 0xd78d3e, 0xedc389, 0x352829,
    0x563722, 0x263344, 0x7d3826, 0xa4612a, 0x894722, 0x291242, 0xf5ebd7
  };
  static final int gold = 0xffbd38, skin = 0xffc591;
  static final float[][][] body = new float[16][][],
      head = new float[16][][],
      arms = new float[16][][];

  static {
    for (int i = 0; i < 16; i++) {
      int c = cloth[i], h = hair[i];
      Part b = new Part(), a = new Part(), f = new Part();
      for (int s : new int[] {-1, 1}) {
        b.add(s * 2, 5, 0, 3.8, 10, 4, 0x452a24);
        b.add(s * 2, 1, -1, 4, 2, 6, 0x271827);
        b.add(s * 2, 4, 0, 4, .8, 4.2, gold);
        b.add(s * 3, 17, -2.5, 1, 7, .6, gold);
        f.add(s * 2, 24, -4.05, 2, 1.8, .4, 0xfffcf8);
        f.add(s * 1.72, 24, -4.28, 1, 1.8, .3, 0x206559);
        f.add(s * 1.72, 25.4, -4.17, 2.4, .4, .4, h);
        for (int j = 0; j < 3; j++)
          f.add(s * (4.4 + j), 24 + j * .67, 0, 1.5, 2.4 - j * .55, 1.5, skin);
        f.add(s * 4.2, 22, 2, 1.7, i % 3 == 0 ? 13 : 7, 5, h);
        f.add(s * 4.2, 25, -3, 1.3, 5, 2, h);
        f.add(s * 3, 28, -4, .9, 2, 1, gold);
      }
      b.add(0, 14, 0, 8, 12, 5, c);
      b.add(0, 11, 0, 8.5, 1.6, 5.5, 0x572f22);
      b.add(0, 11, -3, 2, 2, 1, gold);
      b.add(0, 18, -2.8, 3, 3, 1, gold);
      b.add(0, 18, -3.3, 1.7, 1.8, .5, 0x23ffac);
      b.add(0, 10, 3.6, 9, 17, 1, c);
      b.add(0, 2, 3.6, 9, 1, 1, gold);
      if (i % 3 == 0 || i == 7 || i == 14) {
        b.add(0, 6, 0, 9, 8, 6, c);
        b.add(0, 2, 0, 9.3, .8, 6.2, gold);
      }
      a.add(0, 15, 0, 3.4, 10, 4, c);
      a.add(0, 19, 0, 4, 2, 4.6, gold);
      a.add(0, 10, 0, 3.8, 1.3, 4.1, gold);
      a.add(0, 8, 0, 3, 3, 3, skin);
      f.add(0, 24, 0, 8, 8, 8, skin);
      f.add(0, 28, 0, 9, 2, 9, h);
      f.add(0, 24, 4, 8.5, 10, 1.3, h);
      f.add(0, 27, -4.48, 9, .9, .8, gold);
      f.add(0, 27, -5, 1.7, 1.6, .6, c);
      if (i == 0 || i == 7 || i == 14)
        for (int j = -2; j <= 2; j++) f.add(j * 1.7, 28, -4.5, 1, 4 - Math.abs(j), 1, gold);
      if (i == 3 || i == 7 || i == 15) {
        b.add(6, 14, -3, .9, 25, .9, gold);
        b.add(6, 27, -3, 3, 4, 3, 0x35feef);
      }
      body[i] = b.boxes();
      head[i] = f.boxes();
      arms[i] = a.boxes();
    }
  }

  SylRenderer(EntityRendererProvider.Context c) {
    super(c);
    shadowRadius = .4f;
  }

  public ResourceLocation getTextureLocation(Syl.Elf e) {
    return CompanionRenderer.TEX;
  }

  public void render(
      Syl.Elf e, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i = e.index();
    float age = e.tickCount + dt;
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(dt, e.yRotO, e.getYRot())));
    ps.scale(.065f, .065f, .065f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    CompanionRenderer.draw(body[i], 0, age, 0, ps, out, light);
    for (int s : new int[] {-1, 1}) {
      ps.pushPose();
      ps.translate(6 * s, 19, 0);
      ps.mulPose(Axis.XP.rotation(.16f + s * .12f * Mth.sin(age * .1f)));
      ps.translate(0, -19, 0);
      CompanionRenderer.draw(arms[i], 0, age, 0, ps, out, light);
      ps.popPose();
    }
    ps.translate(0, 20, 0);
    ps.mulPose(Axis.XP.rotation(.04f * Mth.sin(age * .1f)));
    ps.translate(0, -20, 0);
    CompanionRenderer.draw(head[i], 0, age, 0, ps, out, light);
    ps.popPose();
    super.render(e, yaw, dt, ps, bs, light);
  }
}
