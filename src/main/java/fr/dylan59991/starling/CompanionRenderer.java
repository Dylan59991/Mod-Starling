package fr.dylan59991.starling;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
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

    // Render in the animated bone's coordinate system, including for species with
    // no separate head or torso. Keep the pet's original buffer active for children.
    private static final ResourceLocation[] GEAR_MODELS=new ResourceLocation[PetGear.SIZE];
    private static final ResourceLocation[] GEAR_SKINS=new ResourceLocation[PetGear.SIZE];
    static {
        for(int p=Holiday.FIRST;p<PetGear.SIZE;p++) {
            GEAR_MODELS[p]=Model.resource("geo/gear/"+p+".geo.json");
            GEAR_SKINS[p]=Model.resource("textures/entity/gear/"+p+".png");
        }
    }

    @Override public void applyRenderLayersForBone(PoseStack pose,Companion pet,GeoBone bone,RenderType type,
            MultiBufferSource source,VertexConsumer buffer,float partial,int light,int overlay) {
        super.applyRenderLayersForBone(pose,pet,bone,type,source,buffer,partial,light,overlay);
        if(pet.outfit()==0 || bone.getCubes().isEmpty()) return;
        boolean head=bone.getName().equals("head");
        if(!head && !bone.getName().equals("body")) return;
        boolean hasHead=getGeoModel().getBone("head").isPresent();
        boolean hasBody=getGeoModel().getBone("body").filter(b->!b.getCubes().isEmpty()).isPresent();
        // The first box of each rig is the skull or the torso, in blocks.
        float low=Float.MAX_VALUE,high=-Float.MAX_VALUE,front=Float.MAX_VALUE,back=-Float.MAX_VALUE;
        for(var face:bone.getCubes().get(0).quads()) for(var vertex:face.vertices()) {
            var v=vertex.position();
            low=Math.min(low,v.y()); high=Math.max(high,v.y());
            front=Math.min(front,v.z()); back=Math.max(back,v.z());
        }
        for(int slot=0;slot<5;slot++) {
            int p=(int)(pet.outfit()>>>(slot*8)&255);
            if(p<Holiday.FIRST || p>=PetGear.SIZE) continue;
            boolean onHead=slot==0 || slot==3;
            if(head!=(onHead?hasHead:!hasBody)) continue;
            var model=GeckoLibCache.getBakedModels().get(GEAR_MODELS[p]);
            if(model==null) continue;
            pose.pushPose();
            float z=(front+back)/2;
            switch(slot) {
                case 0 -> pose.translate(0,low,z);
                case 1 -> pose.translate(0,(low+high)/2,z);
                case 2 -> pose.translate(0,high,back-.08f);
                case 3 -> pose.translate(0,high-.005f,z);
                case 4 -> pose.translate(0,high,z);
            }
            if(slot<2) pose.scale(1.09f,1,Math.max(1,(back-front)*2.5f));
            var target=source.getBuffer(RenderType.entityCutoutNoCull(GEAR_SKINS[p]));
            for(var layer:model.topLevelBones()) renderCubesOfBone(pose,layer,target,light,overlay,1,1,1,1);
            source.getBuffer(type);
            pose.popPose();
        }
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
