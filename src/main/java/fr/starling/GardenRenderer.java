package fr.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.*;

final class GardenRenderer implements BlockEntityRenderer<SylGarden.Field> {
  final ItemRenderer renderer;
  final ItemStack axle = new ItemStack(Items.GOLD_BLOCK);
  final ItemStack brace = new ItemStack(Items.DEEPSLATE_TILES);
  final ItemStack gear = Syl.stack("iron_gear");

  GardenRenderer(BlockEntityRendererProvider.Context context) {
    renderer = context.getItemRenderer();
  }

  public void render(
      SylGarden.Field field,
      float partial,
      PoseStack pose,
      MultiBufferSource buffer,
      int light,
      int overlay) {
    var world = field.getLevel();
    if (world == null || world.getGameTime() >= field.runningUntil) return;
    int tier = field.getBlockState().getValue(SylGarden.TIER);
    float angle = ((world.getGameTime() % 360) + partial) * (4 + tier);
    pose.pushPose();
    pose.translate(.53, .52, .085);
    pose.scale(.62f, .16f, .16f);
    renderer.renderStatic(
        brace, ItemDisplayContext.NONE, light, overlay, pose, buffer, field.getLevel(), 0);
    pose.popPose();
    wheel(field, pose, buffer, light, overlay, .39f, .49f, .42f, angle);
    wheel(field, pose, buffer, light, overlay, .67f, .55f, .21f, 22.5f - 2 * angle);
  }

  void wheel(
      SylGarden.Field field,
      PoseStack pose,
      MultiBufferSource buffer,
      int light,
      int overlay,
      float x,
      float y,
      float size,
      float spin) {
    pose.pushPose();
    pose.translate(x, y, .053);
    pose.pushPose();
    pose.scale(size * .21f, size * .21f, .27f);
    renderer.renderStatic(
        axle, ItemDisplayContext.NONE, light, overlay, pose, buffer, field.getLevel(), 0);
    pose.popPose();
    pose.translate(0, 0, -.085);
    pose.mulPose(Axis.ZP.rotationDegrees(spin));
    pose.scale(size, size, size);
    renderer.renderStatic(
        gear, ItemDisplayContext.NONE, light, overlay, pose, buffer, field.getLevel(), 0);
    pose.popPose();
  }

  public int getViewDistance() {
    return 32;
  }
}
