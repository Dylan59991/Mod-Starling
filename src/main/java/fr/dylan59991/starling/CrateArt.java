package fr.dylan59991.starling;

import java.awt.image.BufferedImage;
import java.util.*;

final class CrateArt {
    private static final Map<String,BufferedImage> CACHE=new HashMap<>();
    static BufferedImage sheet(String name){return CACHE.computeIfAbsent("update/"+name,PassArt::load);}
    static void icon(PassArt a,int i,int x,int y,int size){
        if(i>=820){
            var texture=CACHE.computeIfAbsent(Catalog.VANILLA[i-820],name->{
                var path=new net.minecraft.resources.ResourceLocation("minecraft","textures/item/"+(name.equals("crossbow")?"crossbow_standby":name)+".png");
                try(var in=net.minecraft.client.Minecraft.getInstance().getResourceManager().open(path)){
                    return javax.imageio.ImageIO.read(in);
                }catch(java.io.IOException e){return PassArt.load("0");}
            });
            a.g.drawImage(texture,x-size/2,y-size/2,size,size,null);
            return;
        }
        if(i<226){a.icon(i,x,y,size);return;}
        if(i==Loot.BIRTHDAY_KEY || i==Loot.BIRTHDAY_TOKEN) {
            a.g.drawImage(CACHE.computeIfAbsent("../item/cle_crate_12",PassArt::load),x-size/2,y-size/2,size,size,null);
        }else if(i<400){
            String path="../item/"+(i<250?"cle_crate_"+(i-226)%12:"relique_"+(i-250));
            a.g.drawImage(CACHE.computeIfAbsent(path,PassArt::load),x-size/2,y-size/2,size,size,null);
        }else if(i<750)PetArt.pet(a,i-400,x,y,size);
        else if(i<810)PetArt.tile(a,PetArt.gearIcon(i-750),x,y,size);
        else if(i<=811)PetArt.tile(a,PetArt.eggIcon(i-802),x,y,size);
        else a.icon(new int[]{26,103,19,1,4}[i-812],x,y,size);
    }
}
