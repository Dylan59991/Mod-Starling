package fr.dylan59991.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mod.EventBusSubscriber(modid=Starling.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class CompanionRenderer extends GeoEntityRenderer<Companion> {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Companion.TYPE.get(),CompanionRenderer::new);
    }

    private CompanionRenderer(EntityRendererProvider.Context ctx) {
        super(ctx,new Model());
        shadowRadius=.28f;
        withScale(.78f);
    }

    @Override protected void applyRotations(Companion pet,PoseStack pose,float age,float yaw,float partial) {
        // The companion follows the owner 0.12 blocks above the ground.
        pose.translate(0,-.12/.78,0);
        super.applyRotations(pet,pose,age,Mth.rotLerp(partial,pet.yRotO,pet.getYRot()),partial);
    }

    private static final class Model extends GeoModel<Companion> {
        private record Assets(ResourceLocation geometry,ResourceLocation texture,ResourceLocation animation) {}
        private static final Assets[] SPECIES=new Assets[Bestiary.COUNT];
        static {
            for(int i=0;i<SPECIES.length;i++) {
                SPECIES[i]=new Assets(resource("geo/pets/"+i+".geo.json"),
                        resource("textures/entity/pets/"+i+".png"),
                        resource("animations/pets/"+i+".animation.json"));
            }
        }
        private static ResourceLocation resource(String path) {
            return ResourceLocation.fromNamespaceAndPath(Starling.MOD_ID,path);
        }
        @Override public ResourceLocation getModelResource(Companion pet) { return SPECIES[pet.species()].geometry(); }
        @Override public ResourceLocation getTextureResource(Companion pet) { return SPECIES[pet.species()].texture(); }
        @Override public ResourceLocation getAnimationResource(Companion pet) { return SPECIES[pet.species()].animation(); }
    }
}
