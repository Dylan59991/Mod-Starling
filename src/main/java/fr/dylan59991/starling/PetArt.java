package fr.dylan59991.starling;

import java.awt.*;
import java.awt.image.BufferedImage;
import static fr.dylan59991.starling.PassArt.*;

/** Indexed art shared by the pet menus, carousel and pass rewards. */
final class PetArt {
    private static final BufferedImage[] TILES=new BufferedImage[196];
    private static final BufferedImage[] PORTRAITS=new BufferedImage[Bestiary.COUNT];
    private static final BufferedImage[] FESTIVE=new BufferedImage[122];
    private static final BufferedImage SCENES=load("pets/scenes");
    static final int[] COLORS={0xe5daf2,0xa0f656,0x68ceff,0xd78aff,0xffbb39,0xff6272};
    static final int[] ELEMENTS={0xff7339,0x76daff,0x97e558,0xc17aff,0xffd966,0xffa4ef};

    static String portraitPath(int id) {
        return (id<Bestiary.ORIGINAL?"pets/":"festive/")+id;
    }
    static BufferedImage portrait(int id) {
        if(PORTRAITS[id]==null) PORTRAITS[id]=load(portraitPath(id));
        return PORTRAITS[id];
    }
    static BufferedImage icon(int id) {
        int index=150+id;
        if(TILES[index]==null) TILES[index]=load("pets/"+index);
        return TILES[index];
    }
    static BufferedImage prize(int id) {
        if(id<104) return icon(id-94);
        int index=id-104;
        if(FESTIVE[index]==null) FESTIVE[index]=load("festive/"+(index<2?"egg"+(6+index):"gear"+Holiday.piece(id)));
        return FESTIVE[index];
    }
    static int gearIcon(int piece) { return piece<Holiday.FIRST?166+piece%30:200+piece-Holiday.FIRST; }
    static int eggIcon(int egg) { return egg>=8?(egg==8?26:19):egg<6?154+egg:198+egg-6; }
    static void tile(PassArt a,int id,int x,int y,int size) {
        if(id<150) a.icon(id,x,y,size);
        else a.g.drawImage(id>=198?prize(id-94):icon(id-150),x-size/2,y-size/2,size,size,null);
    }
    static void scene(PassArt a,int id,int x,int y,int w,int h) {
        int u=id%2*627+4,v=id/2*627+4;
        a.g.drawImage(SCENES,x,y,x+w,y+h,u,v,u+619,v+619,null);
    }
    static void pet(PassArt a,int id,int x,int y,int size) {
        a.g.drawImage(portrait(id),x-size/2,y-size/2,size,size,null);
    }
    static void ribbon(PassArt a,int x,int y,int w,int h,String text,int size) {
        for(int s:new int[]{-1,1}) for(int i=0;i<3;i++) {
            int b=x+s*(w/2-9),top=y-h/2+5+i*14;
            a.gradient(top,23,0xfff0a2,0x9b4917);
            a.g.fillPolygon(new int[]{b,b+s*(62-10*i),b+s*(40-10*i),b},new int[]{top,top-6,top+14,top+20},4);
        }
        a.box(x-w/2,y-h/2,w,h,Style.LUXE);
        a.gradient(y-h/2,h,0x672581,0x250f38);
        a.g.fillRoundRect(x-w/2+5,y-h/2+5,w-10,h-10,15,15);
        a.text(text,x,y,size,0xffe6aa,w-28);
    }
    static void card(PassArt a,int id,int x,int y,int w,int h,boolean selected,boolean locked) {
        a.box(x,y,w,h,selected?Style.AMBER:Style.PANEL);
        a.g.setColor(new Color(selected?0xffef99:COLORS[Bestiary.rarity(id)]));
        a.g.setStroke(new BasicStroke(selected?4:2));
        a.g.drawRoundRect(x+4,y+4,w-8,h-8,15,15);
        pet(a,id,x+w/2,y+h/2,Math.min(w,h)-7);
        if(locked) {
            a.g.setColor(new Color(15,5,24,195));
            a.g.fillRoundRect(x+4,y+4,w-8,h-8,12,12);
            a.icon(17,x+w/2,y+h/2,40);
        }
    }
}
