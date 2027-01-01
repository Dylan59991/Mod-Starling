package fr.dylan59991.starling;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Preview only. Never adds a stack to the player or triggers a claim. */
final class PrizePreview {
    private static ItemStack model(int id) {
        if(id<13) return Rewards.TYPES.get(id).get().getDefaultInstance();
        if(id>=32 && id<82) return CollectionItems.TYPES.get(id-32).get().getDefaultInstance();
        if(id>=226 && id<250) return CrateItems.KEYS.get((id-226)%12).get().getDefaultInstance();
        if(id>=250 && id<400) return CrateItems.RELICS.get(id-250).get().getDefaultInstance();
        if(id==Loot.BIRTHDAY_KEY || id==Loot.BIRTHDAY_TOKEN) return CrateItems.KEYS.get(Loot.BIRTHDAY).get().getDefaultInstance();
        if(id>=820) return BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft",Catalog.VANILLA[id-820])).getDefaultInstance();
        return ItemStack.EMPTY;
    }

    static void render(GuiGraphics gg,int id,float yaw) {
        render(gg,model(id),id,yaw);
    }
    static void render(GuiGraphics gg,ItemStack item,int id,float yaw) {
        var mc=Minecraft.getInstance();
        var pose=gg.pose();
        gg.flush();
        pose.pushPose();
        try {
            pose.translate(1000,360,190);
            pose.mulPose(Axis.XP.rotationDegrees(14));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            if(!item.isEmpty()) {
                pose.scale(162,-162,162);
                var buffers=mc.renderBuffers().bufferSource();
                mc.getItemRenderer().renderStatic(item,ItemDisplayContext.GUI,LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY,pose,buffers,mc.level,0);
                buffers.endBatch();
            } else {
                // Virtual rewards have no registered item. Show their artwork on a display cube.
                String path=id<104?"pets/"+(id+56):id<106?"festive/egg"+(id-98):
                        id<226?"festive/gear"+Holiday.piece(id):"pets/"+PetArt.eggIcon(id-802);
                var icon=new ResourceLocation("starling","textures/gui/"+path+".png");
                for(int face=0;face<6;face++) {
                    pose.pushPose();
                    if(face<4) pose.mulPose(Axis.YP.rotationDegrees(face*90));
                    else pose.mulPose(Axis.XP.rotationDegrees(face==4?90:-90));
                    pose.translate(0,0,66);
                    gg.fill(-66,-66,66,66,0xffffcc69);
                    gg.flush();
                    pose.translate(0,0,1);
                    gg.fill(-63,-63,63,63,0xff31144a);
                    gg.flush();
                    pose.translate(0,0,1);
                    gg.blit(icon,-60,-60,0,0,120,120,120,120);
                    pose.popPose();
                }
            }
        } finally { pose.popPose(); }
    }
}
