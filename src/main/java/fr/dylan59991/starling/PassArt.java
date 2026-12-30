package fr.dylan59991.starling;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Client-only artwork, composed at the reference resolution on state changes. */
final class PassArt {
    static BufferedImage load(String name) {
        try (var stream = PassArt.class.getResourceAsStream("/assets/starling/textures/" + (name.startsWith("../")?name.substring(3):"gui/"+name) + ".png")) {
            return ImageIO.read(stream);
        } catch (IOException e) {
            throw new IllegalStateException(name, e);
        }
    }

    private static final BufferedImage[] ICONS = new BufferedImage[98];
    static {
        for (int i = 0; i < ICONS.length; i++) ICONS[i] = load(Integer.toString(i));
    }

    static final int GOLD = 0xffdc83, WHITE = 0xfff8ff, LILAC = 0xdec3ff, GREEN = 0xb5ff6d;
    final BufferedImage image;
    final Graphics2D g;

    PassArt() { this(720); }

    PassArt(int height) {
        image = new BufferedImage(1280,height,BufferedImage.TYPE_INT_ARGB);
        g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    void icon(int id, int x, int y, int size) {
        if(id>=226){CrateArt.icon(this,id,x,y,size);return;}
        g.drawImage(id >= 98 ? PetArt.prize(id) : ICONS[id], x-size/2, y-size/2, size, size, null);
    }

    void text(String s, int x, int y, int size, int color, int maxWidth) {
        var font = new Font(Font.SERIF, Font.BOLD, size);
        var metrics = g.getFontMetrics(font);
        var old = g.getTransform();
        g.translate(x, y);
        int width = Math.max(1, metrics.stringWidth(s));
        g.scale(Math.min(1, (double)maxWidth / width), 1);
        g.setFont(font);
        int baseline = (metrics.getAscent() - metrics.getDescent()) / 2;
        g.setColor(new Color(0x140620));
        g.drawString(s, -width/2 + 1, baseline+2);
        g.setColor(new Color(color));
        g.drawString(s, -width/2, baseline);
        g.setTransform(old);
    }

    enum Style {
        PANEL(0x261437,0x12091e,0x653683,0xb18cc9),
        TILE(0x150b25,0x382048,0x9454d1,0xe5c2ff),
        PURPLE(0x431876,0x791ab0,0xcc72ff,0xffe6ff),
        AMBER(0x713304,0xba5506,0xffac27,0xfff5bc),
        LUXE(0x201020,0x4d260e,0xe09632,0xffefa8),
        READY(0x223809,0x548512,0xb7e947,0xf8ff9c);
        final int top, bottom, rim, shine;
        Style(int top, int bottom, int rim, int shine) {
            this.top = top; this.bottom = bottom; this.rim = rim; this.shine = shine;
        }
    }

    private static Polygon outline(int x, int y, int w, int h, int r) {
        return new Polygon(new int[]{x+r,x+w-r,x+w,x+w,x+w-r,x+r,x,x},
                new int[]{y,y,y+r,y+h-r,y+h,y+h,y+h-r,y+r},8);
    }

    void box(int x, int y, int w, int h, Style s) {
        int r = Math.min(12, Math.min(w,h)/5);
        var path = outline(x,y,w,h,r);
        if (s == Style.PURPLE || s == Style.AMBER || s == Style.READY) {
            for (int i = 18; i > 0; i -= 3) {
                g.setStroke(new BasicStroke(i));
                g.setColor(new Color(s.rim | 0x18_000000, true));
                g.draw(path);
            }
        }
        g.setStroke(new BasicStroke(6));
        g.setColor(new Color(0x10071a));
        g.draw(path);
        gradient(y,h,s.top,s.bottom);
        g.fill(path);
        g.setStroke(new BasicStroke(3));
        g.setPaint(new LinearGradientPaint(0,y,0,y+h,new float[]{0,.25f,.76f,1},
                new Color[]{new Color(s.shine),new Color(s.rim),new Color(s.rim).darker(),new Color(s.shine)}));
        g.draw(path);
        g.setStroke(new BasicStroke(1));
        g.draw(outline(x+3,y+3,w-6,h-6,r-1));
        g.setColor(new Color(255,230,255,36));
        g.fillPolygon(new int[]{x+5,x+r,x+w-r,x+w-5},new int[]{y+10,y+4,y+4,y+10},4);
    }

    void tab(int x,int y,int width,int height,int icon,String title,boolean selected) {
        box(x,y,width,height,selected?Style.PURPLE:Style.PANEL);
        int size=Math.min(height-11,42);
        PetArt.tile(this,icon,x+size/2+6,y+height/2,size);
        text(title,x+(width+size)/2,y+height/2,22,selected?GOLD:WHITE,width-size-13);
    }

    void gradient(int y, int h, int a, int b) {
        g.setPaint(new GradientPaint(0,y,new Color(a),0,y+h,new Color(b)));
    }

    void bar(int x, int y, int width, int n, int target, int color) {
        g.setColor(new Color(0xcab2df));
        g.fillRoundRect(x,y,width,19,18,18);
        g.setColor(new Color(0x10071c));
        g.fillRoundRect(x+2,y+2,width-4,15,14,14);
        int w = (int)((long)Math.min(target, n) * (width-8) / target);
        if (w <= 0) return;
        gradient(y+4,11,0xffedbb,color);
        g.fillRoundRect(x+4,y+4,w,11,10,10);
        g.setColor(new Color(color));
        g.fillRoundRect(x+5,y+9,w-1,5,6,6);
    }

    void diamond(int x, int y, String label, boolean active) {
        var old = g.getTransform();
        g.rotate(Math.PI/4,x,y);
        int r = active ? 20 : 17;
        box(x-r,y-r,r*2,r*2,active ? Style.AMBER : Style.TILE);
        g.setTransform(old);
        text(label,x,y,20,WHITE,37);
    }
}
