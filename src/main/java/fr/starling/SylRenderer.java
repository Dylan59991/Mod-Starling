package fr.starling;

import static fr.starling.SylMesh.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
  static final int gold = 0xffc35d, silk = 0xfff1d3, skin = 0xffceac, leather = 0x5c3025;
  static final int[] sides = {-1, 1};
  static final SylMesh[] body = new SylMesh[16],
      face = new SylMesh[16],
      eyes = new SylMesh[16],
      sleeve = new SylMesh[16],
      tool = new SylMesh[16];

  static {
    for (int i = 0; i < 16; i++) {
      var b = body[i] = new SylMesh();
      var f = face[i] = new SylMesh();
      var a = sleeve[i] = new SylMesh();
      var e = eyes[i] = new SylMesh();
      var t = tool[i] = new SylMesh();
      int c = cloth[i], h = hair[i], accent = i == 0 || i == 7 || i == 12 ? silk : shade(c, .52);
      boolean gown = i == 0 || i == 3 || i == 4 || i == 7 || i == 11 || i == 12 || i == 14;
      boolean hood = i == 10 || i == 14;
      boolean circlet = i == 0 || i == 6 || i == 7 || i == 15;
      boolean armored = i == 1 || i == 5 || i == 10;
      int gem =
          GLOW
              | (i == 3 || i == 10 || i == 15 ? 0x47eeff : i == 14 || i == 4 ? 0xfc66ff : 0x47f5a1);
      b.box(0, 14.4, 0, 7.8, 11.8, 4.7, c);
      b.box(0, 16, -2.42, 3.8, 8, .35, accent);
      b.box(0, 10.6, 0, 8.5, 1.7, 5.5, leather);
      b.box(0, 10.6, -2.9, 2, 1.9, .45, gold);
      b.box(0, 10.6, -3.15, 1.2, 1, .25, c);
      b.box(0, 18, -2.9, 2.4, 2.3, .8, gold);
      b.box(0, 18, -3.36, 1.45, 1.45, .38, gem);
      b.box(0, 17, -3.24, .7, 1.9, .2, gold);
      for (int s : sides) {
        b.box(2 * s, 5, 0, 3.8, 10, 4, 0x382331);
        b.box(2 * s, 2.6, 0, 4, 4.8, 4.2, leather);
        b.box(2 * s, 1, -.8, 4, 1.8, 6, 0x3e201c);
        b.box(2 * s, 4.6, 0, 4.2, .7, 4.5, gold);
        b.limb(s * 3.4, 19.5, -2.57, s * .2, 16.9, -2.57, .82, .6, gold);
        b.limb(s * 3.3, 18.3, -2.56, s * 2.15, 11.3, -2.56, .42, .3, gold);
        for (int j = 0; j < 3; j++) {
          b.box(s, 15.7 - j * 1.6, -2.71, .48, .48, .24, gold);
          b.box(
              s * (.85 + j * 1.6), 10, 3 + j * .26, 1.75, 16 - j * 1.6, 1, shade(c, .58 + j * .16));
          b.box(s * (.85 + j * 1.6), 2 + j * .8, 3 + j * .26, 1.8, .65, 1.1, gold);
        }
        if (gown) {
          b.prism(point(s * 2.6, 1, 0), point(s * 2, 9.9, 0), 5.2, 7, 4, 5, c);
          b.limb(s * 1.25, 9.7, -2.58, s * 2.4, 1, -3.6, .65, .76, gold);
          b.box(s * 2.65, 1.6, 0, 5.35, .8, 7.1, silk);
        }
      }
      if (gown) b.prism(point(0, 1, -3.5), point(0, 9.8, -2.5), 4.6, .42, 2.4, .42, accent);
      else {
        b.limb(-3.9, 18, -2.8, 3.7, 11.3, -2.8, 1, 1, leather);
        b.box(-3.8, 10, -2.3, 2.4, 2.5, 1.8, 0x8c4c28);
        b.box(-3.8, 10.4, -3.3, .65, .65, .3, gold);
      }
      a.box(0, -4, 0, 3.3, 9, 3.7, accent);
      a.box(0, -9, 0, 3.15, 3.3, 3.25, armored ? leather : skin);
      a.box(0, -6, 0, 3.7, 3.4, 4, c);
      for (int j = 0; j < 2; j++) {
        a.box(0, -4.5 - j * 2.7, 0, 3.8, .55, 4.15, gold);
        a.box(0, -2 + j * 1.9, 0, 4.3 - j * .5, 2.1, 4.7 - j * .4, armored ? 0x586673 : accent);
        a.box(0, -2.8 + j * 1.9, 0, 4.45 - j * .5, .53, 4.85 - j * .4, gold);
      }
      f.box(0, 24, 0, 8, 7.9, 7.8, skin);
      f.box(0, 21.52, -3.94, 1.43, .32, .2, 0xce7763);
      f.box(0, 24.5, 3.7, 8.5, 9, 1.9, h);
      f.box(0, 27.7, 0, 9, 2.3, 9, h);
      for (int s : sides) {
        // Tapered ears, lower rim, inset and drop earring.
        f.limb(3.55 * s, 23.5, 0, 7.45 * s, 25.25, .9, 2, .19, skin);
        f.limb(4.1 * s, 23.5, -.88, 6.6 * s, 24.95, .36, .95, .16, 0xd78b70);
        f.box(4.87 * s, 22.94, -.66, .35, 1.54, .45, gold);
        f.box(4.87 * s, 22.12, -.66, .49, .59, .5, gem);
        f.box(2.5 * s, 22.43, -3.94, 1.42, .4, .15, 0xf5a790);
        f.box(1.97 * s, 25.24, -3.98, 2.22, .33, .2, shade(h, .52));
        e.box(2 * s, 23.83, -4, 2.18, 1.78, .23, 0xfffcf8);
        e.box(
            1.68 * s,
            23.84,
            -4.16,
            1.22,
            1.78,
            .16,
            i == 14 ? 0x9146d6 : i == 3 || i == 8 ? 0x37a6c5 : 0x1e9262);
        e.box(1.68 * s, 24.16, -4.26, .78, 1.17, .16, 0x0d2931);
        e.box(1.83 * s, 24.39, -4.38, .42, .42, .12, GLOW | 0xffffff);
        e.box(2.11 * s, 24.7, -4.23, 2.39, .31, .25, 0x442732);
        if (i == 8) {
          f.box(s * 2, 22.78, -4.34, 2.8, .2, .17, gold);
          f.box(s * 3.32, 23.83, -4.34, .2, 2, .17, gold);
          f.box(0, 24.1, -4.34, 1.5, .2, .17, gold);
        }
        for (int j = 0; j < 4; j++) {
          double len = (gown || i == 2 || i == 6 ? 11 : 6) + ((i + j) % 3) - 1;
          f.box(
              (3.7 + .3 * j) * s,
              28 - len / 2,
              1 + j * .94,
              1.27,
              len,
              1.5,
              shade(h, .7 + j * .09));
        }
        f.box(4.05 * s, 25, -2, 1.36, 6.5, 3.32, h);
        f.limb(
            (i % 2 == 0 ? 1 : 0) * s, 28.35, -4.1, 4 * s, 25.4, -4.1, 1.65, 1.12, shade(h, 1.09));
        if (gown || i == 2 || i == 6) {
          f.limb(3.84 * s, 26, -3.36, 4.06 * s, 19.8, -3.29, 1.38, 1.08, h);
          f.limb(4.06 * s, 20, -3.29, 3.2 * s, 16 - i % 3, -3.45, 1.07, .38, shade(h, .89));
        }
        if (hood) {
          f.box(s * 4.74, 24.8, 0, 1.6, 9, 10, c);
          f.limb(0, 30, -5, 5 * s, 26, -5, 1.55, 1.3, gold);
          f.box(0, 29, 0, 10.4, 2.35, 10.4, c);
        } else if (circlet) {
          f.box(s * 4.63, 27.3, .3, .43, .84, 8.8, gold);
          f.limb(0, 26.5, -4.82, s * 4.66, 27.38, -4.36, .74, .62, gold);
          for (int k = 0; k < 3; k++)
            f.limb(
                (1.25 + 1.4 * k) * s,
                27,
                -4.6,
                (1.7 + 1.36 * k) * s,
                28.2 + k * .6,
                -4.56,
                .77,
                .1,
                gold);
        } else if (i == 2 || i == 4 || i == 11 || i == 12) {
          for (int j = 0; j < 3; j++) {
            f.box((2.3 + j) * s, 28 - j * .52, -4, 1.6, 1.33, 1.7, 0x557521);
            f.box(
                (2.3 + j) * s,
                28.42 - j * .52,
                -4.68,
                1.01,
                1.02,
                .86,
                i == 2 ? gold : j % 2 == 0 ? 0xff94d0 : silk);
          }
        }
      }
      if (circlet || hood) {
        f.limb(0, 26.6, -4.97, 0, i == 0 ? 31.5 : 29.4, -5, 2, .15, gold);
        f.box(0, 27.11, -5.61, 1.22, 1.7, .42, gem);
      }
      switch (i) {
        case 0, 3, 7, 14, 15 -> {
          t.box(0, -5, -2, .8, 22, .8, leather);
          for (int s : sides) {
            t.limb(0, 2, -2, s * 2, 5, -2, .7, .5, gold);
            t.limb(s * 2, 5, -2, 0, 9, -2, .57, .1, gold);
          }
          t.limb(0, 3, -2, 0, 6, -2, .3, 2.1, gem);
          t.limb(0, 6, -2, 0, 8, -2, 2.1, .2, gem);
        }
        case 1, 10 -> {
          t.box(0, -7, -2, 4.7, .8, 1.2, gold);
          t.limb(0, -7, -2, 0, 3.8, -2, 1.85, .18, 0xc0e0ec);
          t.box(0, -9, -2, .8, 4, 1, gold);
        }
        case 2 -> {
          for (int s : sides) t.limb(0, -9, -3, 0, -9 + s * 8, 0, .9, .42, 0xc59544);
          t.box(0, -9, 0, .15, 16, .15, silk);
        }
        case 4, 12 -> {
          t.box(0, -8, -2.5, 2.73, 3, 2.8, gem);
          t.box(0, -6, -2.5, 1.4, 1.2, 1.4, silk);
          t.box(0, -5, -2.5, 1.7, .65, 1.6, leather);
        }
        case 5 -> {
          t.box(0, -7, -2, 1, 9, 1, leather);
          t.box(0, -3, -2, 4, 3.2, 5, 0x6a7281);
          t.box(0, -3, -2, 4.15, 3.3, 1, gold);
        }
        default -> {
          t.box(0, -8, -2.7, 4.4, 5, 1.3, leather);
          t.box(0, -8, -3.4, 3.6, 4.2, .42, i == 13 ? silk : c);
          t.box(0, -8, -3.72, 1.25, 1.25, .32, gold);
        }
      }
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
      Syl.Elf elf, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i = elf.index();
    float age = elf.tickCount + dt + i * 11;
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(dt, elf.yRotO, elf.getYRot())));
    ps.scale(.065f, .065f, .065f);
    var out = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    body[i].draw(ps, out, light);
    for (int s : sides) {
      ps.pushPose();
      ps.translate(6 * s, 19, 0);
      ps.mulPose(Axis.XP.rotation((s > 0 ? .31f : .12f) + s * .05f * Mth.sin(age * .1f)));
      ps.mulPose(Axis.ZP.rotation(s * .09f));
      sleeve[i].draw(ps, out, light);
      if (s > 0) tool[i].draw(ps, out, light);
      ps.popPose();
    }
    ps.translate(0, 20, 0);
    ps.mulPose(Axis.YP.rotation(.11f * Mth.sin(age * .055f)));
    ps.mulPose(Axis.XP.rotation(.035f * Mth.sin(age * .1f)));
    ps.translate(0, -20, 0);
    face[i].draw(ps, out, light);
    if (age % 105 > 2.5f) eyes[i].draw(ps, out, light);
    ps.popPose();
    super.render(elf, yaw, dt, ps, bs, light);
  }
}
