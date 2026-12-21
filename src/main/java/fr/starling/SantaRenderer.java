package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

class SantaRenderer extends EntityRenderer<Santa> {
  static final float[][][] shapes = CompanionRenderer.read("santa");
  static final float[][][] parts = new float[7][][];

  static {
    for (int k = 0; k < parts.length; k++) {
      final int id = k;
      parts[k] =
          Arrays.stream(shapes[0])
              .filter(v -> v[7] == id)
              .map(
                  v -> {
                    var q = v.clone();
                    q[7] = 0;
                    return q;
                  })
              .toArray(float[][]::new);
    }
  }

  SantaRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    shadowRadius = 1.1f;
  }

  public ResourceLocation getTextureLocation(Santa m) {
    return CompanionRenderer.TEX;
  }

  public void render(Santa m, float yaw, float dt, PoseStack ps, MultiBufferSource bs, int light) {
    int i =
        m.boss() ? 0 : m.getType() == Santa.elf.get() ? 1 : m.getType() == Santa.deer.get() ? 2 : 3;
    float f = i == 0 ? .060f : i == 1 ? .034f : i == 2 ? .093f : .08f;
    float age = m.tickCount + dt, body = Mth.rotLerp(dt, m.yBodyRotO, m.yBodyRot);
    ps.pushPose();
    ps.mulPose(Axis.YP.rotationDegrees(180 - body));
    ps.scale(f, f, f);
    var vertex = bs.getBuffer(RenderType.entityCutoutNoCull(CompanionRenderer.TEX));
    if (i != 0)
      CompanionRenderer.draw(shapes[i], 0, age, m.walkAnimation.speed(dt) * 2, ps, vertex, light);
    else {
      float stride = Mth.sin(m.walkAnimation.position(dt) * .55f) * m.walkAnimation.speed(dt);
      float swing = Mth.sin((float) Math.PI * m.getAttackAnim(dt));
      for (int k = 0; k < parts.length; k++) {
        ps.pushPose();
        if (k == 1 || k == 2) {
          ps.translate(0, 17, 0);
          ps.mulPose(Axis.XP.rotation(stride * (k == 1 ? .65f : -.65f)));
          ps.translate(0, -17, 0);
        } else if (k == 3 || k == 4) {
          ps.translate(0, 47, 0);
          ps.mulPose(
              Axis.XP.rotation(
                  k == 4
                      ? .1f * stride + swing * 1.14f + Mth.sin(age * .08f) * .03f
                      : -.3f * stride));
          ps.translate(0, -47, 0);
        } else if (k >= 5) {
          ps.translate(0, 51, -3);
          ps.mulPose(
              Axis.YP.rotationDegrees(
                  -Mth.clamp(
                      Mth.wrapDegrees(Mth.rotLerp(dt, m.yHeadRotO, m.yHeadRot) - body), -30, 30)));
          ps.mulPose(Axis.XP.rotationDegrees(-Mth.clamp(m.getXRot(), -12, 16)));
          ps.translate(0, -51, 3);
        }
        CompanionRenderer.draw(
            parts[k], 0, age, 0, ps, vertex, k == 6 ? LightTexture.FULL_BRIGHT : light);
        ps.popPose();
      }
    }
    ps.popPose();
  }
}
