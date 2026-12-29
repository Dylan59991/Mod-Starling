package fr.dylan59991.starling;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Starling.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class CompanionRenderer extends EntityRenderer<Companion> {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Companion.TYPE.get(),CompanionRenderer::new);
    }
    private CompanionRenderer(EntityRendererProvider.Context ctx) { super(ctx); shadowRadius=.28f; }

    @Override public ResourceLocation getTextureLocation(Companion pet) {
        return new ResourceLocation("starling","textures/gui/pets/"+pet.species()+".png");
    }
    @Override public void render(Companion pet,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.translate(0,.05*Math.sin((pet.tickCount+partial)*.14),0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(pet)));
        for(int i=0;i<4;i++) {
            int u=i==0 || i==3?0:1, y=i<2?0:1;
            v.vertex(pose.last().pose(),u-.5f,y,0).color(255,255,255,255).uv(u,1-y)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.last().normal(),0,1,0).endVertex();
        }
        pose.popPose();
    }
}
