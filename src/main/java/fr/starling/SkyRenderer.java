package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.starling.MillerRenderer.Part;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

class SkyRenderer extends EntityRenderer<Sky> {
  static final int[] colors = {
    0x965736, 0xf5f2e4, 0xfaf3dc, 0xc38932, 0x5438a6, 0x109657, 0xe8380c, 0x378dde
  };
  static final int[] trim = {
    0xffdb9e, 0x739cde, 0x45ffab, 0xfff0a3, 0xd087ff, 0xd1ff63, 0xffb716, 0xf1fffa
  };
  static float[][][] body = new float[16][][], wing = new float[16][][];

  static {
    for (int i = 0; i < 16; i++) {
      int k = i % 8, c = colors[k], g = i > 7 ? 0xffcc37 : trim[k];
      Part a = new Part(), b = new Part();
      a.add(0, 9, 0, 13, 12, 25, c);
      a.add(0, 6, -3, 11, 8, 16, g);
      a.add(0, 15, 0, 13, 2, 10, 0x683723);
      a.add(0, 15, -11, 9, 15, 8, c);
      a.add(0, 21, -14, 11, 10, 10, k == 0 || k == 3 ? 0xfff1de : c);
      a.add(0, 19, -21, 6, 4, k >= 4 ? 11 : 6, k >= 4 ? c : 0xff9b13);
      for (int s : new int[] {-1, 1}) {
        a.add(s * 3, 22, -19, 2, 2, 1, 0x141322);
        a.add(s * 3, 22.5, -19.5, .9, .9, .5, g);
        a.add(s * 4, 4, 7, 3, 8, 4, c);
        a.add(s * 4, 1, 6, 3, 2, 6, 0xe7a83d);
        if (k >= 4 || k == 2)
          for (int j = 0; j < 5; j++) a.add(s * (4 + j * .7), 26 + j, -11 + j, 1.8, 2, 2, g);
      }
      for (int j = 0; j < 9; j++) {
        a.add(0, 9 - j * .42, 12 + j * 2.7, 9 - j * .8, 6 - j * .45, 4, j % 3 == 0 ? g : c);
        b.add(5 + j * 3, 3 - j * .17, -4 + j * 1.2, 4, 2, 17 - j * .83, c);
        b.add(5 + j * 3, 3 - j * .17, 6 + j * .67, 3, 1.8, 8, g);
      }
      body[i] = a.boxes();
      wing[i] = b.boxes();
    }
  }

  SkyRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    shadowRadius = .9f;
  }

  public ResourceLocation getTextureLocation(Sky m) {
    return CompanionRenderer.TEX;
  }

  public void render(Sky m, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i = m.getEntityData().get(Sky.KIND);
    float age = m.tickCount + dt;
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - m.getYRot()));
    ps.scale(.068f, .068f, .068f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    CompanionRenderer.draw(body[i], 0, age, 0, ps, out, light);
    for (int s : new int[] {-1, 1}) {
      ps.pushPose();
      ps.translate(4 * s, 10, 0);
      ps.mulPose(Axis.ZP.rotation(s * .48f * Mth.sin(age * .32f)));
      ps.scale(s, 1, 1);
      CompanionRenderer.draw(wing[i], 0, age, 0, ps, out, light);
      ps.popPose();
    }
    ps.popPose();
  }
}
