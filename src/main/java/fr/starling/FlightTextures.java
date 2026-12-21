package fr.starling;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Use the vanilla elytra model, including its crouch and flight poses. */
@Mod.EventBusSubscriber(modid="starling",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class FlightTextures {
  private static final ResourceLocation AURORA = new ResourceLocation("starling","textures/entity/aurora_wings.png");
  private static final ResourceLocation ARCANE = new ResourceLocation("starling","textures/entity/arcane_wings.png");

  @SubscribeEvent
  public static void addLayers(EntityRenderersEvent.AddLayers event) {
    for (String skin : event.getSkins()) {
      PlayerRenderer renderer = event.getSkin(skin);
      if (renderer == null) continue;
      renderer.addLayer(new ElytraLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>(renderer,event.getEntityModels()) {
        @Override public boolean shouldRender(ItemStack wings, AbstractClientPlayer player) {
          return wings.is(Starling.items.get("aurora_wings").get())
              || wings.is(Starling.items.get("arcane_wings").get());
        }
        @Override public ResourceLocation getElytraTexture(ItemStack wings, AbstractClientPlayer player) {
          return wings.is(Starling.items.get("aurora_wings").get()) ? AURORA : ARCANE;
        }
      });
    }
  }
}
