package fr.dylan59991.starling;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Input shared by the 1280-wide menus. Only rails painted on this page receive events. */
abstract class StarlingScreen extends Screen {
    protected final TabScroll sidebar=new TabScroll(), sections=new TabScroll();
    protected boolean dirty=true;
    private final int artHeight;
    private final java.util.List<TabScroll> rails=new java.util.ArrayList<>(2);

    StarlingScreen(Component title,int artHeight) {
        super(title);
        this.artHeight=artHeight;
    }

    protected final float scale() { return Math.min(width/1280f,height/(float)artHeight); }
    protected final double artX(double x) { return (x-width*.5)/scale()+640; }
    protected final double artY(double y) { return (y-height*.5)/scale()+artHeight*.5; }
    protected final void beginMenu() { rails.clear(); }
    protected final void paintRail(PassArt art,TabScroll rail) {
        rails.add(rail);
        rail.paint(art);
    }

    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button!=0) return false;
        // A wheel event and a click can arrive before the next rendered frame.
        if(dirty) compose();
        for(TabScroll rail:rails) if(rail.press(artX(x),artY(y))) {
            dirty=true;
            return true;
        }
        return clickContent(x,y);
    }

    @Override public boolean mouseScrolled(double x,double y,double delta) {
        for(TabScroll rail:rails) if(rail.wheel(artX(x),artY(y),delta)) {
            dirty=true;
            return true;
        }
        return scrollContent(delta);
    }

    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        if(button==0) for(TabScroll rail:rails) if(rail.drag(artY(y))) {
            dirty=true;
            return true;
        }
        return false;
    }

    @Override public boolean mouseReleased(double x,double y,int button) {
        if(button==0) {
            sidebar.release();
            sections.release();
        }
        return super.mouseReleased(x,y,button);
    }

    protected abstract void compose();
    protected abstract boolean clickContent(double x,double y);
    protected abstract boolean scrollContent(double delta);
}
