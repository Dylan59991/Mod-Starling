package fr.starling;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
    modid = "starling",
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.MOD)
public class CompanionRenderer extends EntityRenderer<Companion> {
  static final ResourceLocation TEX = new ResourceLocation("starling", "textures/entity/fur.png");
  static final float[][][] boxes = read("companions"), gear = read("costumes");

  static float[][][] read(String file) {
    try (var stream =
        CompanionRenderer.class.getResourceAsStream("/assets/starling/" + file + ".json")) {
      return new Gson()
          .fromJson(
              new InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8),
              float[][][].class);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  static final int[][] sides = {
    {0, 2, 3, 1, 0, 0, -1},
    {4, 5, 7, 6, 0, 0, 1},
    {0, 4, 6, 2, -1, 0, 0},
    {1, 3, 7, 5, 1, 0, 0},
    {2, 6, 7, 3, 0, 1, 0},
    {0, 1, 5, 4, 0, -1, 0}
  };
  static final float[] shades = {1f, .87f, .89f, .83f, 1.12f, .72f};

  @SubscribeEvent
  public static void setupMachines(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) {
    e.enqueueWork(
        () -> {
          for (var machine : SylGarden.machines)
            net.minecraft.client.renderer.item.ItemProperties.register(
                machine.get().asItem(),
                new ResourceLocation("starling", "tier"),
                (stack, world, entity, seed) -> {
                  var tag = stack.getTagElement("BlockStateTag");
                  if (tag == null) return 0f;
                  return switch (tag.getString("tier")) {
                    case "2" -> .25f;
                    case "3" -> .5f;
                    case "4" -> .75f;
                    case "5" -> 1f;
                    default -> 0f;
                  };
                });
        });
  }

  @SubscribeEvent
  public static void register(EntityRenderersEvent.RegisterRenderers e) {
    for (var t : List.of(Santa.type, Santa.elf, Santa.deer, Santa.gift))
      e.registerEntityRenderer(t.get(), SantaRenderer::new);
    e.registerEntityRenderer(Pets.type.get(), CompanionRenderer::new);
    for (var id : java.util.List.of(SylGuardian.TREE, SylGuardian.SPIDER, SylGuardian.DRAGON))
      e.registerEntityRenderer(id.get(), SylGuardianRenderer::new);
    e.registerEntityRenderer(Syl.ELF.get(), SylRenderer::new);
    e.registerEntityRenderer(Sky.TYPE.get(), SkyRenderer::new);
    e.registerBlockEntityRenderer(SylGarden.TYPE.get(), GardenRenderer::new);
    e.registerEntityRenderer(Miller.TYPE.get(), MillerRenderer::new);
  }

  CompanionRenderer(EntityRendererProvider.Context c) {
    super(c);
    shadowRadius = .32f;
  }

  public ResourceLocation getTextureLocation(Companion c) {
    return TEX;
  }

  public void render(
      Companion c, float yaw, float dt, PoseStack pose, MultiBufferSource buffers, int light) {
    int code = c.getEntityData().get(Companion.LOOK), n = code % 65536, g = code / 65536;
    float age = c.tickCount + dt;
    float step =
        Mth.sin(age * .61f)
            * (float) Math.min(1, Math.hypot(c.getX() - c.xo, c.getZ() - c.zo) * 12);
    boolean flying =
        Set.of("dragon", "bird", "bee", "ghost", "squid", "pegasus", "bat", "griffin")
            .contains(Pets.roster[n].type());
    pose.pushPose();
    pose.translate(0, flying ? .36 + Math.sin(age * .13) * .055 : .026 + Math.abs(step) * .04, 0);
    pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
    float size = .046f + g * .002f;
    pose.scale(size, size, size);
    model(
        n,
        g,
        c.getEntityData().get(Companion.OUTFIT),
        c.getEntityData().get(Companion.TINT),
        age,
        step,
        pose,
        buffers,
        light);
    pose.popPose();
    if (Minecraft.getInstance().crosshairPickEntity == c && c.hasCustomName())
      renderNameTag(c, c.getDisplayName(), pose, buffers, light);
  }

  static void model(
      int n,
      int g,
      int mask,
      int tint,
      float age,
      float step,
      PoseStack pose,
      MultiBufferSource buffers,
      int light) {
    var vertex = buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
    draw(boxes[n], g, age, step, pose, vertex, n == FieldPets.FIREFLY ? 15728880 : light, tint);
    String kind = Pets.roster[n].type();
    boolean
        low =
            Set.of("crab", "chameleon", "turtle", "frog", "axolotl", "spider", "hog")
                .contains(kind),
        big = kind.equals("golem"),
        bird = Set.of("bird", "griffin", "bat").contains(kind),
        round = Set.of("bee", "pumpkin", "ghost", "squid", "duck", "owl").contains(kind);
    float h =
        big
            ? 18
            : low
                ? 7.6f
                : bird || kind.equals("snake")
                    ? 14
                    : round ? 11.5f : Set.of("deer", "pegasus").contains(kind) ? 15 : 13;
    float z = big || round ? 0 : low ? -5 : bird || kind.equals("snake") ? -1.6f : -4;
    for (int k = 0; k < 16; k++)
      if ((mask & (1 << k)) != 0) {
        pose.pushPose();
        boolean glasses = k == 1 || k == 8, neck = Wardrobe.slot[k] == 2;
        float y =
            glasses
                ? h - (low ? 2 : big || bird ? 3 : 3.85f)
                : neck
                    ? h - (low ? 4 : big ? 6 : 7)
                    : k == 12 ? h + 4 : Wardrobe.slot[k] == 1 || k == 14 ? h - 5 : h;
        pose.translate(0, y, Wardrobe.slot[k] == 1 || k == 14 ? 2.45f : z);
        float scale = big ? .88f : round ? 1.13f : bird ? .82f : 1;
        pose.scale(scale, low ? .77f : 1, kind.equals("bee") ? 1.4f : low ? .76f : scale);
        draw(gear[k], 0, age, 0, pose, vertex, light, 0);
        pose.popPose();
      }
  }

  static void draw(
      float[][] parts,
      int g,
      float age,
      float step,
      PoseStack pose,
      VertexConsumer vertex,
      int light) {
    draw(parts, g, age, step, pose, vertex, light, 0);
  }

  static void draw(
      float[][] parts,
      int g,
      float age,
      float step,
      PoseStack pose,
      VertexConsumer vertex,
      int light,
      int tint) {
    for (float[] a : parts) {
      pose.pushPose();
      int part = (int) a[7];
      if (part == 3 || part == 4) {
        int s = part == 3 ? -1 : 1;
        pose.translate(s * 3, 9, 0);
        pose.mulPose(Axis.ZP.rotation(s * .25f * Mth.sin(age * .26f)));
        pose.translate(-s * 3, -9, 0);
      } else if (part == 5) {
        pose.translate(0, 0, 5);
        pose.mulPose(Axis.YP.rotation(Mth.sin(age * .23f) * .18f));
        pose.translate(0, 0, -5);
      } else if (part != 0)
        pose.translate(0, Math.max(0, step * (part == 1 ? 1 : -1)), step * (part == 1 ? 1 : -1));
      int color = (int) a[6];
      if (color == 0x63d429 && tint != 0) color = tint;
      if (g > 0) {
        int custom =
            switch (g) {
              case 1 -> 0x73ffcf;
              case 2 -> 0xffd341;
              case 3 -> Mth.hsvToRgb((age * .006f + a[1] * .031f) % 1, .86f, 1);
              default -> 0x97eaff;
            };
        if ((color & 255) + (color >> 8 & 255) + (color >> 16) > 126)
          color =
              net.minecraft.util.FastColor.ARGB32.lerp(
                  g == 1 ? .18f : g == 3 ? .6f : .36f, color, custom);
      }
      var last = pose.last();
      for (int f = 0; f < 6; f++) {
        var face = sides[f];
        float l = shades[f];
        int r = Math.min(255, (int) ((color >> 16 & 255) * l)),
            b = Math.min(255, (int) ((color & 255) * l)),
            green = Math.min(255, (int) ((color >> 8 & 255) * l));
        for (int j = 0; j < 4; j++) {
          int z = face[j];
          float x = (z & 1) == 0 ? -.5f : .5f,
              y = (z & 2) == 0 ? -.5f : .5f,
              t = (z & 4) == 0 ? -.5f : .5f;
          float u = (f == 2 || f == 3 ? (t + .5f) * a[5] : (x + .5f) * a[3]) / 12f;
          float v = (f >= 4 ? (t + .5f) * a[5] : (y + .5f) * a[4]) / 12f;
          vertex
              .vertex(last.pose(), a[0] + x * a[3], a[1] + y * a[4], a[2] + t * a[5])
              .color(r, green, b, 255)
              .uv(u, v)
              .overlayCoords(OverlayTexture.NO_OVERLAY)
              .uv2(g >= 2 ? LightTexture.FULL_BRIGHT : light)
              .normal(last.normal(), face[4], face[5], face[6])
              .endVertex();
        }
      }
      pose.popPose();
    }
  }
}
