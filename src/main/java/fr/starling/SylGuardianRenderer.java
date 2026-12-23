package fr.starling;

import static fr.starling.SylMesh.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

class SylGuardianRenderer extends EntityRenderer<SylGuardian> {
  static final SylMesh tree = new SylMesh(),
      arm = new SylMesh(),
      spider = new SylMesh(),
      leg = new SylMesh(),
      dragon = new SylMesh(),
      wing = new SylMesh(),
      tail = new SylMesh();
  static final int gold = 0xffc553,
      ivory = 0xffe6a3,
      bark = 0x613720,
      heart = GLOW | 0xaaff28,
      shell = 0x2d153d,
      violet = 0x8634b4,
      pink = GLOW | 0xff54ff,
      jade = 0x00874c,
      pine = 0x064537;
  static final int[] sides = {-1, 1};

  static {
    malakar();
    arachne();
    vaelthar();
  }

  private static void leaves(SylMesh m, Random r, double x, double y, double z, int n) {
    for (int j = 0; j < n; j++) {
      double a = x + r.nextInt(9) - 4, b = y + r.nextInt(5) - 2, c = z + r.nextInt(9) - 4;
      m.box(
          a, b, c, 3 + r.nextInt(4), 2 + r.nextInt(3), 4, shade(0x71a510, .6 + .24 * (b - y + 2)));
      if (j % 4 == 0)
        m.limb(
            a, b, c, a + .5, b - 3 - r.nextInt(6), c, .95, .32, j % 8 == 0 ? 0x99cc23 : 0x436914);
      if (j % 5 == 1) m.box(a, b - 2, c - 1, 1.3, 1.3, 1.3, heart);
    }
  }

  static void malakar() {
    Random r = new Random(122);
    tree.limb(0, 12, 0, 0, 31, 0, 11, 16, bark);
    tree.box(0, 32, -1, 14, 10, 12, 0x391f19);
    for (int s : sides) {
      tree.limb(5 * s, 16, 0, 8 * s, 2, 1, 7, 9, 0x49271c);
      for (int j = 0; j < 5; j++) {
        double x = 3 + j * 1.6;
        tree.limb(s * x, 15 + j % 3, -1, s * (x + 1), 3, -4.23, .58, .67, 0xd18c49);
        tree.limb(s * (1.3 + j), 14, -5, s * (3 + 1.6 * j), 28 + j % 2, -7.8, .4, .52, 0xc48247);
        tree.limb(s * x, 15 + j % 3, 0, s * (x + 1), 3, -3, 2.4, 2.6, shade(bark, 1 + j * .16));
        tree.limb(
            s * (x + 1), 5, -3, s * (x + 2), .6, -6 - j % 3, 2.7, .8, shade(bark, 1.7 - j * .15));
        tree.limb(
            s * (1.3 + j),
            14,
            -4,
            s * (3 + 1.6 * j),
            28 + j % 2,
            -6.5,
            1.8,
            2.5,
            shade(bark, .85 + (j % 3) * .4));
        tree.limb(
            s * (2 + j),
            30,
            -7,
            s * (1 + j),
            24 - r.nextInt(4),
            -8,
            1.9,
            .45,
            shade(bark, 1 + j * .14));
      }
      tree.limb(s, 32, -7.2, 5.6 * s, 33, -7.2, 1.6, 1.3, heart);
      tree.limb(1 * s, 33, -7.6, 8 * s, 36, -6.6, 1.4, 2.5, 0xa76c35);
      tree.limb(s * 5, 34, 0, s * 13, 37, 1, 4, 3, bark);
      tree.limb(s * 13, 36, 1, s * 17, 43, 0, 3.8, 1.4, bark);
      tree.limb(s * 12, 36, 1, s * 21, 39, -1, 2.6, 1.2, bark);
      tree.limb(s * 6, 33, 1, s * 8, 45, 2, 3.2, 1.5, bark);
      leaves(tree, r, 17 * s, 43, 0, 18);
      leaves(tree, r, 9 * s, 45, 1, 17);
      leaves(tree, r, s * 8, 29, 1, 10);
      leaves(tree, r, 6 * s, 14, 0, 8);
      for (int j = 0; j < 3; j++)
        tree.limb(s * 1.5, 19 + j * 3, -7, 4 * s, 21 + j * 3, -7, .6, .35, heart);
    }
    leaves(tree, r, 0, 44, 0, 21);
    leaves(tree, r, 0, 39, -4, 10);
    tree.limb(0, 35, 0, 0, 44, 0, 11, 7, bark);
    tree.limb(0, 35, -7, 0, 29, -9, 2.3, 1.3, 0xa66938);
    tree.limb(0, 17, -6, 0, 27, -7, 1.1, 1.4, heart);
    tree.box(0, 23, -7.7, 2.4, 3, 1.8, GLOW | 0xfff99a);
    arm.limb(-4, 0, 1, 4, -9, 0, 6, 5, bark);
    arm.limb(4, -8, 0, 7, -16, -4, 6, 8, 0x49261e);
    for (int j = -1; j < 2; j++) {
      arm.limb(4 + j * 2, -7, -3, 7 + j * 2, -14, -8, 2, 2.8, shade(0x946035, 1 + j * .28));
      arm.limb(7 + j * 2, -15, -5, 6 + j * 2, -21 + j, -7, 2.4, 1.7, 0x9a623b);
      arm.limb(6 + j * 2, -21 + j, -7, 5 + j * 2, -23 + j, -5, 1.7, .45, bark);
    }
    arm.limb(4, -15, -6, 1, -18, -8, 2.5, 1.5, bark);
    leaves(arm, r, 0, 1, 0, 9);
  }

  static void arachne() {
    for (int k = -4; k <= 4; k++) {
      double r = Math.sqrt(26 - k * k);
      spider.box(0, 13 + k * .66, 9 + k * 2, 4 * r, 3.6 * r, 2.2, shade(0x43195a, 1 + .11 * k));
      for (int s : sides) {
        spider.box(
            s * r, 13 + k * .66 + r * 1.64, 9 + k * 2, 3, 1.6, 2.4, k % 2 == 0 ? pink : violet);
        spider.box(s * r * 2, 14 + k * .66, 9 + k * 2, 1.4, 5, 2.2, k % 3 == 0 ? 0xad49ec : shell);
      }
    }
    spider.box(0, 10, -3, 15, 10, 14, shell);
    spider.box(0, 10, -10, 12, 8, 7, 0x200f2e);
    for (int s : sides) {
      for (int j = 0; j < 3; j++) {
        double x = s * (1.6 + 1.9 * j), y = 10 + j;
        spider.box(x, y, -13.7, 2.5 - j * .33, 2.8 - j * .48, 1.7, violet);
        spider.box(x, y, -14.5, 1.7 - j * .31, 2 - j * .27, .6, pink);
        spider.box(x - .28, y + .42, -14.86, .52, .52, .2, GLOW | 0xffefff);
        spider.limb(s * (1 + j * 2), 13, -10, s * (3 + j * 2), 17 + j, -7, 2.3, .25, 0xaf55c6);
      }
      spider.limb(s * 4, 8, -11, s * 3, 5, -15, 2.9, 1.65, 0xac3dd8);
      spider.limb(s * 3, 5, -15, s * 1.7, 2, -14, 1.7, .15, pink);
      spider.limb(s * 6, 10, -8, s * 9, 8, -13, 2.5, 1.7, violet);
      spider.limb(s * 9, 8, -13, s * 8, 5, -15, 1.7, .1, ivory);
    }
    leg.limb(0, 0, 0, 8, 7, 0, 2.5, 3.6, 0x58206b);
    leg.limb(0, 1.2, -1, 8, 8.5, -1, .7, .8, pink);
    leg.limb(8, 7, 0, 15, 0, 0, 4.2, 2.6, 0x491b5c);
    leg.limb(8, 7, -1.7, 14, .2, -1.35, 1.3, .8, violet);
    leg.limb(15, 0, 0, 18, -7, 0, 3.1, 1.4, shell);
    leg.limb(18, -7, 0, 17, -10, 0, 1.5, .1, 0xbd60eb);
    leg.box(8, 7, 0, 4, 4, 4, violet);
    leg.limb(8, 7, 0, 10.5, 11, 0, 2.5, .1, pink);
    leg.limb(15, 0, 0, 19, 1, 0, 2.2, .15, 0xad64ba);
    for (int j = 0; j < 3; j++) leg.box(15 + j, -j * 2, -1.1, 1.5, .65, 1.2, 0x9e55ad);
  }

  static void vaelthar() {
    dragon.limb(0, 13, 9, 0, 18, -5, 9, 14, pine);
    dragon.limb(0, 18, -5, 0, 29, -11, 11, 7, jade);
    for (int j = 0; j < 9; j++) {
      dragon.box(0, 10 + j * 2, 4 - j * 2.35, 7 - j * .36, 2.3, 4, j % 2 == 0 ? ivory : 0xe9b968);
      dragon.limb(0, 18 + j * 1.4, 8 - j * 1.8, 0, 22 + j * 1.4, 11 - j * 1.8, 3, .1, gold);
    }
    for (int j = 0; j < 7; j++) {
      dragon.box(
          0, 11 + j * 2.2, -1 - j * 1.95, 6.6 - j * .35, 2.19, 3.5, j % 2 == 0 ? 0xffdb82 : ivory);
    }
    dragon.box(0, 29, -12, 10, 8, 10, 0x066548);
    dragon.box(0, 28, -19, 8, 4, 7, jade);
    dragon.box(0, 25, -18, 6, 1.3, 8.5, 0x410f18);
    dragon.box(0, 23.7, -18, 7.6, 1.2, 9, ivory);
    for (int s : sides) {
      dragon.box(s * 2.35, 30.65, -17.8, 2.67, 1.82, 1, GLOW | 0xffde15);
      dragon.box(s * 2.35, 30.65, -18.42, .6, 1.85, .4, 0x3e1700);
      dragon.limb(s * 3.1, 25.9, -21.5, s * 3.1, 24.3, -22, 1.13, .14, ivory);
      dragon.limb(s * 1, 26, -22, s, 25, -22.3, .8, .13, ivory);
      dragon.limb(s * 4, 28, -19, s * 5.4, 31, -13, .75, .81, gold);
      dragon.box(s * 2.4, 28.7, -22.6, 1.1, 1, .4, 0x002f29);
      dragon.limb(s * .6, 30.7, -17.6, s * 6.5, 33, -13, 1.2, 2.2, gold);
      dragon.limb(s * 3.4, 32, -10, s * 7, 37, -6, 2.7, 1.7, gold);
      dragon.limb(s * 7, 37, -6, s * 9.5, 39.5, 1, 1.7, .12, ivory);
      for (int k = 0; k < 4; k++) {
        dragon.limb(
            3.5 * s, 26, -21 + k * 1.4, 3.5 * s, 24.3 + k % 2 * .5, -21 + k * 1.4, 1, .1, ivory);
        dragon.limb(
            4 * s,
            27 + k * 1.6,
            -11,
            s * (8 + k * .7),
            27 + k * 2.4,
            -5,
            2.4,
            .15,
            k % 2 == 0 ? gold : 0x48cb78);
        dragon.limb(
            s * 4, 16 + k * 3, -7 - k * 1.8, s * 6, 18 + k * 3, -1 - k * 2, 2, .4, 0x24b866);
      }
      for (int k = 0; k < 2; k++) {
        double z = k == 0 ? -5 : 7;
        dragon.limb(4 * s, 17 - k * 4, z, 9 * s, 11 - k * 4, z + 2, 5.3, 3.6, jade);
        dragon.limb(9 * s, 11 - k * 4, z + 2, 10 * s, 6 - k * 4, z - 3, 3.8, 3, pine);
        for (int j = -1; j <= 1; j++)
          dragon.limb(
              10 * s + j, 6 - k * 4, z - 3, 10 * s + j * 1.6, 4 - k * 4, z - 6, 1.25, .1, ivory);
      }
    }
    for (int i = 0; i < 9; i++) {
      double x = 9 * Math.sin(i * .4), y = 14 - i * 1.3;
      tail.limb(
          x,
          y,
          i * 3,
          9 * Math.sin((i + 1) * .4),
          y - 1.3,
          (i + 1) * 3,
          8 - i * .8,
          7.2 - i * .8,
          jade);
      tail.limb(x, y + 2, i * 3, x, y + 7 - i * .5, i * 3 + 2, 2, .12, gold);
    }
    // A fan of folded membranes, with a second rib in the middle of each scallop.
    var wrist = point(22, 17, 0);
    var edge =
        new org.joml.Vector3f[] {
          point(0, -6, 3),
          point(13, -11, 10),
          point(25, -10, 10),
          point(36, -12, 9),
          point(41, 1, 6),
          point(41, 11, 3)
        };
    for (int j = 1; j < edge.length; j++) {
      var a = edge[j - 1];
      var b = edge[j];
      var mid = a.lerp(b, .5f, new org.joml.Vector3f()).lerp(wrist, .14f).add(0, 0, 1);
      var root = wrist.lerp(mid, .22f, new org.joml.Vector3f());
      wing.panel(0x22b764, a, mid, root, wrist);
      wing.panel(0x67d943, b, wrist, root, mid);
      wing.limb(wrist.x, wrist.y, 0, b.x, b.y, b.z, 2.1, .38, pine);
      wing.limb(b.x, b.y, b.z, b.x + 1, b.y - 2, b.z, 1, .1, ivory);
    }
    wing.limb(0, 0, 0, 10, 4, 0, 4, 3, pine);
    wing.limb(10, 4, 0, 22, 17, 0, 3.7, 2.6, jade);
    wing.limb(22, 17, 0, 41, 11, 3, 3, .5, pine);
    wing.limb(22, 18, -1, 41, 11, 3, 1.3, .2, gold);
    wing.limb(10, 5, -1.5, 22, 18, -1, 1.3, .8, gold);
    wing.limb(22, 17, 0, 26, 22, -1, 2.1, .15, ivory);
  }

  SylGuardianRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    shadowRadius = 1.2f;
  }

  public ResourceLocation getTextureLocation(SylGuardian e) {
    return CompanionRenderer.TEX;
  }

  public void render(
      SylGuardian e, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i = e.index();
    float age = e.tickCount + dt,
        swing = Mth.sin(age * .17f),
        walk = Math.min(1, e.walkAnimation.speed(dt) * 4);
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - yaw));
    float size = i == 0 ? .081f : i == 1 ? .075f : .083f;
    ps.scale(size, size, size);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    if (i == 2) ps.translate(0, 2 + swing, 0);
    if (i == 1) ps.translate(0, .35 * swing, 0);
    (i == 0 ? tree : i == 1 ? spider : dragon).draw(ps, out, light);
    if (i == 2) {
      ps.pushPose();
      ps.translate(0, 0, 8);
      ps.mulPose(Axis.YP.rotation(.3f * swing));
      tail.draw(ps, out, light);
      ps.popPose();
    }
    for (int s : sides)
      for (int j = 0; j < (i == 1 ? 4 : 1); j++) {
        ps.pushPose();
        ps.scale(s, 1, 1);
        if (i == 0) {
          ps.translate(12, 28, 0);
          ps.mulPose(
              Axis.XP.rotation(.1f + s * (.08f + .35f * walk) * swing + e.getAttackAnim(dt)));
          arm.draw(ps, out, light);
        } else if (i == 1) {
          float stride = Mth.sin(age * .45f + j * 3 + s * 1.6f) * walk;
          ps.translate(5, 10 + Math.max(0, stride) * 2, -7 + j * 4);
          ps.mulPose(Axis.YP.rotationDegrees(51 - j * 34 + stride * 9));
          leg.draw(ps, out, light);
        } else {
          ps.translate(4, 21, -2);
          ps.mulPose(Axis.ZP.rotation(.27f * swing));
          wing.draw(ps, out, light);
        }
        ps.popPose();
      }
    ps.popPose();
  }
}
