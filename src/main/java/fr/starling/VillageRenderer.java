package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Pixel volumes using the Starling companion palette and separate job attire. */
class VillageRenderer extends EntityRenderer<Townsfolk> {
  static final int GOLD = 0xffb52c, BROWN = 0x5c3022, WHITE = 0xfff0da;
  static final int[] COAT = {
    0x353975, 0x356981, 0xaf773a, 0x71351c, 0x7031ab, 0x50852d, 0x526286, 0x531891, 0x183e89,
    0x84251a, 0x764238, 0x448832, 0xfff7dc, 0x412063, 0x763c26
  };
  static final int[] HAIR = {
    0xe4ddca, 0x713c26, 0x853819, 0x361a15, 0xeeeefe, 0xe27522, 0x492922, 0x7d3523, 0x59311b,
    0x472015, 0xa5481a, 0xb57731, 0xcd8944, 0x271235, 0x723a1a
  };
  static final float[][][] skins = new float[15][][];

  static {
    for (int i = 0; i < 15; i++) {
      var b = new MillerRenderer.Part();
      int cloth = COAT[i], hair = HAIR[i], trim = i == 6 || i == 10 ? 0xbbc5d6 : GOLD;
      b.add(0, 15, 0, 8, 12, 5, cloth);
      b.add(0, 13, 0, 8.35, 1.7, 5.4, BROWN);
      b.add(0, 13, -2.9, 2, 1.5, .4, GOLD);
      b.add(0, 17, -2.61, .6, 6, .45, trim);
      b.add(0, 24, 0, 8, 8, 8, 0xf7b076);
      b.add(0, 27, 0, 8.5, 2.7, 8.4, hair);
      b.add(0, 24, 3.8, 8.5, 7, 1, hair);
      b.add(0, 21.5, -4, 2, .48, .3, 0x9c4337);
      for (int s : new int[] {-1, 1}) {
        b.add(s * 2, 6, 0, 3.9, 11, 4, 0x382336);
        b.add(s * 2, 2, -.4, 4, 4, 5, BROWN);
        b.add(s * 2, 4, 0, 4, .65, 4.2, trim);
        b.add(s * 6, 16, 0, 3.7, 9, 4, cloth);
        b.add(s * 6, 11, 0, 3.6, 3.5, 4, 0xef9f66);
        b.add(s * 6, 13, 0, 3.9, 1, 4.2, trim);
        b.add(s * 6, 20, 0, 4.2, 1.55, 4.6, trim);
        b.add(s * 2, 24, -4.1, 2, 1.53, .3, WHITE);
        b.add(s * 1.72, 24, -4.36, 1.18, 1.56, .36, i == 5 ? 0x277759 : 0x15162b);
        b.add(s * 4, 25, 0, .92, 3.6, 8.15, hair);
        if (i == 4 || i == 7 || i == 12 || i == 13) {
          b.add(s * 4.6, 24, 0, 1.44, 10, 9.3, cloth);
          b.add(0, 28.5, 0, 10, 2, 10, cloth);
          b.add(0, 29.8, 1, 7, 1.1, 7, cloth);
          b.add(s * 4.6, 24, -4.7, .58, 10, .5, trim);
        }
        if (i == 5 || i == 12 || i == 4) b.add(s * 3.5, 21, -3.6, 1.42, 8, 1.4, hair);
      }
      if (i == 0 || i == 2 || i == 3 || i == 6 || i == 8 || i == 10 || i == 14) {
        b.add(0, 21, -3.1, 8.45, 3.7, 2.5, hair);
        b.add(0, 19, -3.2, 5, 1.7, 2, hair);
        b.add(0, 21.5, -4.5, 3, .75, .45, 0x482519);
      }
      if (i == 0) {
        b.add(0, 28, 0, 9, 2, 9, GOLD);
        for (int x = -4; x <= 4; x += 2) b.add(x, 29.5, -4, 1.1, 2, 1, GOLD);
        b.add(0, 28, -4.65, 2, 2, .81, 0x1e8cff);
      }
      if (i == 2 || i == 8 || i == 11) {
        int c = i == 8 ? 0x213d86 : 0xd49734;
        b.add(0, 27, 0, 14, 1.23, 12, c);
        b.add(0, 28.9, 0, 9, 3, 9, c);
        b.add(0, 28, 0, 9.25, 1.25, 9.25, BROWN);
      }
      if (i == 1 || i == 14)
        for (int x = 0; x < (i == 14 ? 1 : 2); x++) {
          b.add(x * 4 - 2, i == 1 ? 27 : 24, -4.6, 3.55, 3.45, 1, GOLD);
          b.add(x * 4 - 2, i == 1 ? 27 : 24, -5.2, 2.65, 2.6, .4, 0x3697ae);
        }
      if (i == 6 || i == 10) {
        b.add(0, 27.7, 0, 9, 3.9, 9, 0x65697c);
        b.add(0, 27.5, -4.8, 2, 2, .92, i == 6 ? GOLD : WHITE);
      }
      if (i == 5)
        for (int x = -4; x <= 4; x++)
          b.add(x, 27 + (x % 2), -4.45, 1.3, 1.7, .9, x % 2 == 0 ? 0xe150a5 : 0x65943e);
      if (i == 9) b.add(0, 20, 0, 9, 2, 7, 0xc22319);
      if (i == 0 || i == 4 || i == 12 || i == 13) {
        b.add(-6, 13, -3, 1, 22, 1, BROWN);
        b.add(-6, 24, -3, 2.8, 3, 2.8, i == 0 || i == 12 ? GOLD : 0xd141ff);
      }
      skins[i] = b.boxes();
    }
  }

  VillageRenderer(EntityRendererProvider.Context c) {
    super(c);
    shadowRadius = .4f;
  }

  public ResourceLocation getTextureLocation(Townsfolk n) {
    return CompanionRenderer.TEX;
  }

  public void render(
      Townsfolk n, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(dt, n.yRotO, n.getYRot())));
    ps.scale(.064f, .064f, .064f);
    CompanionRenderer.draw(
        skins[n.role()],
        0,
        n.tickCount + dt,
        0,
        ps,
        bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX)),
        light);
    ps.popPose();
    if (entityRenderDispatcher.distanceToSqr(n) < 42)
      renderNameTag(n, n.getDisplayName(), ps, bs, light);
  }
}
