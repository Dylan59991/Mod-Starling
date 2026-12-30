package fr.dylan59991.starling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;

import java.awt.*;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.text.AttributedString;
import java.util.ArrayList;

/** One transient texture per open screen. Moving the pointer only moves the quad. */
final class HoverCard {
    private static final int WIDTH = 468, HEIGHT = 224, PAD = 13;
    private static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    private static final Font DETAIL = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    private static final Color LILAC = new Color(0xe4baff), WHITE = new Color(0xede4ff);
    private DynamicTexture texture;
    private ResourceLocation location;
    private String cached = "";
    private int w, h;
    private String feedback = "", origin;
    private long until;

    void message(String text, int duration) {
        feedback = text;
        origin = null;
        until = System.currentTimeMillis() + duration;
    }

    void dismiss() {
        feedback = "";
    }

    String content(String hint, long now) {
        // A confirmation follows the current target, never the next item hovered.
        if (origin == null) origin = hint;
        if (now >= until || !origin.equals(hint)) dismiss();
        return feedback.isEmpty() ? hint : feedback;
    }

    void release() {
        if (location != null) Minecraft.getInstance().getTextureManager().release(location);
        location = null;
        texture = null;
        cached = "";
        dismiss();
    }

    static String prize(Catalog.Prize prize, int track, int level) {
        String detail = prize.amount()>1 ? "Quantité : "+prize.amount()
                : track==0 ? "Récompense gratuite" : "Pass "+Catalog.TRACKS[track];
        return Loot.name(prize.item())+"\n"+detail+" • Niveau "+level;
    }

    static int position(int pointer, int extent, int space, int gap) {
        int near = pointer + gap;
        if (near + extent > space - 3) near = pointer - gap - extent;
        return Math.max(3, Math.min(near, space - extent - 3));
    }

    void render(GuiGraphics gg, int mx, int my, int width, int height, float scale, String hint) {
        String text = content(hint, System.currentTimeMillis());
        if (text.isBlank()) return;
        if (!text.equals(cached)) update(text);
        // Keep the text readable even with a large Minecraft GUI scale.
        float k = Math.max(scale, (float)(0.75 / Minecraft.getInstance().getWindow().getGuiScale()));
        k = Math.min(k, Math.min((width-6f)/w, (height-6f)/h));
        if (k <= 0) return;
        int x = position(mx, (int)Math.ceil(w*k), width, Math.round(19*k));
        int y = position(my, (int)Math.ceil(h*k), height, Math.round(23*k));
        gg.pose().pushPose();
        gg.pose().translate(x,y,300);
        gg.pose().scale(k,k,1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        gg.blit(location,0,0,0,0,w,h,WIDTH,HEIGHT);
        RenderSystem.disableBlend();
        gg.pose().popPose();
    }

    private void update(String text) {
        BufferedImage image = new BufferedImage(WIDTH,HEIGHT,BufferedImage.TYPE_INT_ARGB);
        Dimension size = paint(image,text);
        w = size.width;
        h = size.height;
        if (texture == null) {
            texture = new DynamicTexture(WIDTH,HEIGHT,true);
            location = Minecraft.getInstance().getTextureManager().register("starling_hover",texture);
        }
        var pixels = texture.getPixels();
        for (int y=0;y<h;y++) for (int x=0;x<w;x++) {
            int c = image.getRGB(x,y);
            pixels.setPixelRGBA(x,y,(c&0xff00ff00) | ((c>>16)&255) | ((c&255)<<16));
        }
        texture.upload();
        texture.setFilter(true,false);
        cached = text;
    }

    static Dimension paint(BufferedImage image, String text) {
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (!text.contains("\n")) text = text.replaceFirst(" • ", "\n");
            var lines = new ArrayList<TextLayout>();
            int widest=0, titleLines=0, height=18;
            for (String part : text.split("\n")) {
                if (part.isBlank()) continue;
                boolean title = lines.isEmpty();
                var words = new AttributedString(part);
                words.addAttribute(TextAttribute.FONT, title ? TITLE : DETAIL);
                var measurer = new LineBreakMeasurer(words.getIterator(),g.getFontRenderContext());
                while (measurer.getPosition() < part.length()) {
                    int step = title ? 25 : 21;
                    if (height + step > HEIGHT) break;
                    var line = measurer.nextLayout(WIDTH - 2*PAD - 4);
                    widest = Math.max(widest,(int)Math.ceil(line.getVisibleAdvance()));
                    lines.add(line);
                    height += step;
                    if (title) titleLines++;
                }
            }
            int width = Math.min(WIDTH, widest + 2*PAD + 4);
            g.setColor(new Color(0x99000000,true));
            g.fillRoundRect(3,4,width-3,height-4,9,9);
            g.setColor(new Color(0x160925));
            g.fillRoundRect(1,1,width-6,height-6,9,9);
            g.setColor(new Color(0xf4c26c));
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(1,1,width-6,height-6,9,9);
            g.setColor(new Color(0x72429a));
            g.setStroke(new BasicStroke(1));
            g.drawRoundRect(4,4,width-12,height-12,5,5);
            int y = 6;
            for (int i=0;i<lines.size();i++) {
                boolean title = i<titleLines;
                g.setColor(title ? LILAC : WHITE);
                lines.get(i).draw(g,PAD,y+(title?20:16));
                y += title ? 25 : 21;
            }
            return new Dimension(width,height);
        } finally {
            g.dispose();
        }
    }
}
