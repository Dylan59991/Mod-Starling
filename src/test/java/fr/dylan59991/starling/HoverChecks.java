package fr.dylan59991.starling;

import java.awt.image.BufferedImage;
import static fr.dylan59991.starling.Catalog.*;

final class HoverChecks {
    static void run() {
        assert HoverCard.prize(new Prize(3,63),0,19).equals("Minerai astral\nQuantité : 63 • Niveau 19");
        assert HoverCard.prize(new Prize(824,1),0,21).equals("Pomme dorée\nRécompense gratuite • Niveau 21");
        for (int track=0;track<TRACKS.length;track++) {
            for (int level=1;level<=trackLength(track);level++) {
                for (Prize p:bundle(TRACK_START[track]+level-1)) {
                    String tip=HoverCard.prize(p,track,level);
                    assert tip.startsWith(Loot.name(p.item())+"\n");
                    assert tip.endsWith("Niveau "+level);
                    if (p.amount()>1) assert tip.contains("Quantité : "+p.amount());
                    else if (track>0) assert tip.contains(TRACKS[track]);
                }
            }
        }
        for (int screen:new int[]{240,360,540,720,1280,1920}) {
            int extent=screen/3;
            for (int cursor=0;cursor<screen;cursor++) {
                int pos=HoverCard.position(cursor,extent,screen,12);
                assert pos>=3 && pos+extent<=screen-3;
                assert cursor<pos || cursor>=pos+extent;
            }
        }
        var card=new HoverCard();
        card.message("Validation",3000);
        assert card.content("Palier A",0).equals("Validation");
        assert card.content("Palier B",0).equals("Palier B");
        assert card.content("",0).isEmpty();
        card.message("Confirmation",3000);
        assert card.content("Palier C",Long.MAX_VALUE).equals("Palier C");

        var image=new BufferedImage(468,224,BufferedImage.TYPE_INT_ARGB);
        var shortTip=HoverCard.paint(image,"Minerai astral\nQuantité : 63 • Niveau 19");
        var wrapped=HoverCard.paint(image,"Défi communautaire\n"+"Récompenses de la saison ".repeat(5));
        assert wrapped.width<=image.getWidth() && wrapped.height<=image.getHeight();
        assert wrapped.height>shortTip.height;
        System.out.println("OK: hover content, wrapping, feedback and screen edges.");
    }
}
