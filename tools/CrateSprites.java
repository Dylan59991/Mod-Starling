import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;

/** Run java tools/CrateSprites.java <collection.png> from the project root. */
class CrateSprites {
    static final Path ROOT=Path.of("src/main/resources/assets/starling");
    static void export(BufferedImage out,String name) throws Exception {
        ImageIO.write(out,"png",ROOT.resolve("textures/item/"+name+".png").toFile());
        Files.writeString(ROOT.resolve("models/item/"+name+".json"),
            "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"starling:item/"+name+"\"}}\n");
    }
    // Read each atlas tile at pixel centres, excluding the label and the frame.
    static void relic(BufferedImage src,int id) throws Exception {
        int x=(int)(210+id%15*91.7), y=(int)(128+id/15*90.4);
        var out=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        for(int v=0;v<32;v++) for(int u=0;u<32;u++) {
            int color=src.getRGB(x+(2*u-31)*70/64,y+(2*v-31)*70/64);
            int r=color>>16&255,g=color>>8&255,b=color&255;
            if(Math.max(r,Math.max(g,b))>94 && (u>10 || v>8)) out.setRGB(u,v,color);
        }
        export(out,"relique_"+id);
    }

    // Distinct key palettes with a cut stone, a bevelled shaft and two teeth.
    static final int[] METAL={0xc98a56,0x52d663,0x439ffd,0xbd55f4,0xffb52c,0xf1383e,
            0xb9dbff,0x754eff,0xff6ba5,0xffba39,0x58c26b,0x9d8abc};
    static final int[] STONE={0x573623,0xb6ff88,0x9bffff,0xffa5fd,0xff351d,0xffb32c,
            0xffc635,0x59d8ff,0xffe6fc,0x439ffd,0xff1520,0xffdb29};
    static int shade(int rgb,int n) {
        int result=0xff000000;
        for(int i=0;i<24;i+=8)result|=Math.max(0,Math.min(255,((rgb>>i)&255)+n))<<i;
        return result;
    }
    static void key(int id) throws Exception {
        var out=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<32;y++)for(int x=0;x<32;x++){
            int u=x+30-y,v=x+y-30;
            int k=Math.abs(x-22),l=Math.abs(y-8),d=k+l;
            int color=0;
            if(u>=5 && u<39 && Math.abs(v)<=3 || (u>=6 && u<=10 || u>=14 && u<=17) && v>=3 && v<=9)
                color=shade(METAL[id],v==-1?110:v<-1?35:v>1?-85:0);
            if((u>=28 && u<=30 || u>=32 && u<=34) && Math.abs(v)<=6)
                color=shade(METAL[id],u%4==0?107:-46);
            if(d<=8 || d<=10 && k>=3 && l>=3)
                color=shade(METAL[id],d>=8?-80:y<8?95:-18);
            if(d<=5)color=shade(STONE[id],d==5?-85:x+y<30?75:-20);
            if(x==21 && y==6 || x==20 && y==7)color=0xffffffff;
            out.setRGB(x,y,color);
        }
        export(out,"cle_crate_"+id);
    }
    public static void main(String[] args) throws Exception {
        var sheet=ImageIO.read(new File(args[0]));
        for(int i=0;i<150;i++)relic(sheet,i);
        for(int i=0;i<12;i++)key(i);
    }
}
