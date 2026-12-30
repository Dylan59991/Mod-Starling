package fr.dylan59991.starling;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Whole rows in the artwork's coordinate space. Scrolling never selects a tab. */
final class TabScroll {
    private static final int WIDTH=22, END=24;
    private final Rectangle bounds=new Rectangle();
    private int first, max, visible, selection=-1;
    private double grip;
    private boolean dragging;

    void layout(int x,int y,int width,int height,int count,int rows,int selected) {
        bounds.setBounds(x,y,width,height);
        visible=Math.min(count,rows);
        max=count-visible;
        // A shortcut may take us outside the visible range. Refreshes on the
        // same page must leave the player's manually scrolled position alone.
        if(selected!=selection && selected>=0 && selected<count) {
            first=Math.max(selected-visible+1,Math.min(first,selected));
        }
        selection=selected;
        move(first);
    }

    int first() { return first; }
    int end() { return first+visible; }
    private void move(int index) { first=Math.max(0,Math.min(max,index)); }
    private int left() { return bounds.x+bounds.width-WIDTH; }
    private int track() { return bounds.height-2*END; }
    private int thumb() { return Math.max(34,track()*visible/(visible+max)); }
    private int top() { return bounds.y+END+Math.round((track()-thumb())*first/(float)max); }

    boolean wheel(double x,double y,double delta) {
        if(max==0 || !bounds.contains(x,y) || delta==0) return false;
        move(first+(delta<0?1:-1));
        return true;
    }

    boolean press(double x,double y) {
        if(max==0 || !bounds.contains(x,y) || x<left()) return false;
        if(y<bounds.y+END) move(first-1);
        else if(y>=bounds.y+bounds.height-END) move(first+1);
        else {
            dragging=true;
            grip=y>=top() && y<top()+thumb()?y-top():thumb()/2.0;
            drag(y);
        }
        return true;
    }

    boolean drag(double y) {
        if(!dragging || max==0) return false;
        move((int)Math.round((y-bounds.y-END-grip)*max/(track()-thumb())));
        return true;
    }

    void release() { dragging=false; }

    void paint(PassArt art) {
        if(max==0) return;
        int x=left()+WIDTH/2,y=bounds.y,h=bounds.height;
        Graphics2D g=art.g;
        g.setColor(new Color(0x10071c));
        g.fillRoundRect(x-9,y,18,h,12,12);
        g.setColor(new Color(0x8658a3));
        g.drawRoundRect(x-9,y,18,h,12,12);
        for(int dir:new int[]{-1,1}) {
            int cy=dir<0?y+12:y+h-12;
            g.setColor(new Color((dir<0?first==0:first==max)?0x765887:PassArt.GOLD));
            g.fillPolygon(new int[]{x-6,x,x+6},new int[]{cy-dir*4,cy+dir*4,cy-dir*4},3);
        }
        int ty=top(),th=thumb();
        art.gradient(ty,th,0xd584ff,0x7326b3);
        g.fillRoundRect(x-7,ty,14,th,10,10);
        g.setColor(new Color(PassArt.GOLD));
        g.drawRoundRect(x-7,ty,14,th,10,10);
        for(int i=-1;i<=1;i++) g.drawLine(x-4,ty+th/2+i*4,x+4,ty+th/2+i*4);
    }
}
