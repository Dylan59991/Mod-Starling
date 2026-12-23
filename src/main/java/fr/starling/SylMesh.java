package fr.starling;

import com.mojang.blaze3d.vertex.*;
import java.util.ArrayList;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Local geometry is baked once. +Y is up and -Z faces the viewer. */
final class SylMesh {
  private record Face(Vector3f[] points, Vector3f normal, int color, float u, float v) {}

  private final ArrayList<Face> faces = new ArrayList<>();
  static final int GLOW = 1 << 24;

  static Vector3f point(double x, double y, double z) {
    return new Vector3f((float) x, (float) y, (float) z);
  }

  static int shade(int c, double k) {
    return (c & GLOW)
        | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16
        | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8
        | Math.min(255, (int) ((c & 255) * k));
  }

  void panel(int c, Vector3f a, Vector3f b, Vector3f d, Vector3f e) {
    Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a)).normalize();
    faces.add(
        new Face(
            new Vector3f[] {a, b, d, e},
            n,
            shade(c, .93 + n.y * .13 - n.x * .06 - n.z * .07),
            Math.min(1, a.distance(b) / 10),
            Math.min(1, b.distance(d) / 10)));
  }

  void box(double x, double y, double z, double w, double h, double d, int c) {
    prism(point(x, y - h / 2, z), point(x, y + h / 2, z), w, d, w, d, c);
  }

  void limb(double x, double y, double z, double u, double v, double w, double a, double b, int c) {
    prism(point(x, y, z), point(u, v, w), a, a, b, b, c);
  }

  void prism(Vector3f a, Vector3f b, double w, double d, double endW, double endD, int c) {
    var q = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(b).sub(a));
    var p = new Vector3f[8];
    for (int j = 0; j < 8; j++) {
      boolean top = (j & 2) != 0;
      p[j] =
          point(((j & 1) - .5) * (top ? endW : w), 0, ((j >> 2) - .5) * (top ? endD : d))
              .rotate(q)
              .add(top ? b : a);
    }
    for (var f : CompanionRenderer.sides) panel(c, p[f[0]], p[f[1]], p[f[2]], p[f[3]]);
  }

  void draw(PoseStack pose, VertexConsumer out, int light) {
    var last = pose.last();
    for (var f : faces) {
      int c = f.color;
      for (int j = 0; j < 4; j++) {
        var v = f.points[j];
        out.vertex(last.pose(), v.x, v.y, v.z)
            .color(c >> 16 & 255, c >> 8 & 255, c & 255, 255)
            .uv(j == 1 || j == 2 ? f.u : 0, j >= 2 ? f.v : 0)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2((c & GLOW) != 0 ? LightTexture.FULL_BRIGHT : light)
            .normal(last.normal(), f.normal.x, f.normal.y, f.normal.z)
            .endVertex();
      }
    }
  }
}
