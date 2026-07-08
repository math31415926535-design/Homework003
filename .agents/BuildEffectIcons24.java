
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;

public class BuildEffectIcons24 {
    static final int COLS = 6;
    static final int ROWS = 4;
    static final int CELL = 181;
    public static void main(String[] args) throws Exception {
        BufferedImage out = new BufferedImage(COLS * CELL, ROWS * CELL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        for(int i = 0; i < 24; i++) {
            int x = (i % COLS) * CELL;
            int y = (i / COLS) * CELL;
            cell(g, x, y);
            draw(g, i + 1, x, y);
            frame(g, x, y);
        }
        g.dispose();
        ImageIO.write(out, "png", new File(args[0]));
    }
    static void cell(Graphics2D g, int x, int y) {
        g.setPaint(new GradientPaint(x, y, new Color(30,20,12), x + CELL, y + CELL, new Color(4,4,3)));
        g.fillRect(x, y, CELL, CELL);
        g.setColor(new Color(0,0,0,135));
        g.fillRoundRect(x + 14, y + 14, CELL - 28, CELL - 28, 24, 24);
    }
    static void frame(Graphics2D g, int x, int y) {
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(78,45,8)); g.drawRect(x + 4, y + 4, CELL - 9, CELL - 9);
        g.setColor(new Color(200,139,30)); g.drawRect(x + 7, y + 7, CELL - 15, CELL - 15);
        g.setColor(new Color(255,220,100,170)); g.drawRect(x + 10, y + 10, CELL - 21, CELL - 21);
        corner(g, x + 14, y + 14, 1, 1); corner(g, x + CELL - 15, y + 14, -1, 1);
        corner(g, x + 14, y + CELL - 15, 1, -1); corner(g, x + CELL - 15, y + CELL - 15, -1, -1);
    }
    static void corner(Graphics2D g, int x, int y, int sx, int sy) {
        g.setColor(new Color(250,210,78));
        Path2D p = new Path2D.Double();
        p.moveTo(x, y + sy * 23); p.lineTo(x + sx * 9, y + sy * 9); p.lineTo(x + sx * 23, y);
        g.draw(p);
    }
    static void draw(Graphics2D g, int id, int x, int y) {
        int cx = x + CELL / 2, cy = y + CELL / 2;
        switch(id) {
            case 1: sword(g,cx,cy,new Color(255,210,80)); break;
            case 2: multiSlash(g,cx,cy); break;
            case 3: pierce(g,cx,cy); break;
            case 4: crit(g,cx,cy); break;
            case 5: execute(g,cx,cy); break;
            case 6: sword(g,cx,cy,new Color(255,245,210)); break;
            case 7: heart(g,cx,cy,new Color(80,240,60)); break;
            case 8: orb(g,cx,cy,new Color(70,170,255)); plus(g,cx+36,cy-34,new Color(100,200,255)); break;
            case 9: sword(g,cx-10,cy,new Color(220,220,220)); plus(g,cx+36,cy-36,new Color(80,240,60)); break;
            case 10: sword(g,cx-10,cy,new Color(220,220,220)); plus(g,cx+36,cy-36,new Color(70,170,255)); break;
            case 11: shield(g,cx,cy,new Color(80,180,255),false); break;
            case 12: shield(g,cx,cy,new Color(150,220,255),true); break;
            case 13: hammer(g,cx,cy); shield(g,cx-25,cy+15,new Color(90,170,255),true); break;
            case 14: lightning(g,cx,cy,new Color(255,210,50)); arrow(g,cx+35,cy-10,true,new Color(120,240,255)); break;
            case 15: lightning(g,cx,cy,new Color(180,180,180)); arrow(g,cx+35,cy-10,false,new Color(240,70,70)); break;
            case 16: gauge(g,cx,cy,new Color(255,210,60)); break;
            case 17: loop(g,cx,cy,new Color(255,210,60)); break;
            case 18: person(g,cx,cy,new Color(120,240,80)); arrow(g,cx+40,cy-18,true,new Color(120,240,80)); break;
            case 19: person(g,cx,cy,new Color(180,60,220)); arrow(g,cx+40,cy-18,false,new Color(240,70,220)); break;
            case 20: sparkle(g,cx,cy,new Color(220,250,255)); break;
            case 21: brokenRing(g,cx,cy,new Color(220,120,255)); break;
            case 22: crossGlow(g,cx,cy,new Color(220,250,255)); break;
            case 23: drop(g,cx,cy,new Color(220,30,30)); break;
            case 24: drop(g,cx,cy,new Color(45,145,255)); break;
        }
    }
    static void glow(Graphics2D g, Shape s, Color c) { g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),70)); g.setStroke(new BasicStroke(12f)); g.draw(s); g.setColor(c); g.setStroke(new BasicStroke(5f)); g.draw(s); }
    static void sword(Graphics2D g,int cx,int cy,Color c){ g.setStroke(new BasicStroke(8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND)); g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),80)); g.drawLine(cx-45,cy+48,cx+42,cy-42); g.setColor(c); g.setStroke(new BasicStroke(5f)); g.drawLine(cx-45,cy+48,cx+42,cy-42); g.setStroke(new BasicStroke(8f)); g.drawLine(cx-30,cy+22,cx-6,cy+48); }
    static void multiSlash(Graphics2D g,int cx,int cy){ g.setStroke(new BasicStroke(6f)); g.setColor(new Color(255,205,55)); for(int i=-30;i<=30;i+=30) g.drawLine(cx-45,cy+i+35,cx+45,cy+i-35); }
    static void pierce(Graphics2D g,int cx,int cy){ g.setStroke(new BasicStroke(7f)); g.setColor(new Color(255,230,120)); g.drawLine(cx-55,cy+45,cx+55,cy-45); g.drawLine(cx+25,cy-20,cx+55,cy-45); g.drawLine(cx+20,cy-50,cx+55,cy-45); }
    static void crit(Graphics2D g,int cx,int cy){ sword(g,cx,cy,new Color(255,240,180)); g.setStroke(new BasicStroke(5f)); g.setColor(new Color(255,190,50)); g.drawOval(cx+18,cy-48,38,38); g.drawLine(cx+37,cy-60,cx+37,cy+5); g.drawLine(cx+5,cy-29,cx+70,cy-29); }
    static void execute(Graphics2D g,int cx,int cy){ person(g,cx,cy+18,new Color(220,40,35)); arrow(g,cx,cy-30,false,new Color(255,70,40)); }
    static void heart(Graphics2D g,int cx,int cy,Color c){ g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90)); g.fillOval(cx-45,cy-35,45,45); g.fillOval(cx,cy-35,45,45); Polygon p=new Polygon(new int[]{cx-48,cx+48,cx},new int[]{cy-10,cy-10,cy+60},3); g.fillPolygon(p); g.setColor(c); g.setStroke(new BasicStroke(5f)); g.drawOval(cx-45,cy-35,45,45); g.drawOval(cx,cy-35,45,45); g.drawPolygon(p); }
    static void orb(Graphics2D g,int cx,int cy,Color c){ g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90)); g.fillOval(cx-42,cy-42,84,84); g.setColor(c); g.setStroke(new BasicStroke(5f)); g.drawOval(cx-42,cy-42,84,84); }
    static void plus(Graphics2D g,int cx,int cy,Color c){ g.setStroke(new BasicStroke(8f)); g.setColor(c); g.drawLine(cx-16,cy,cx+16,cy); g.drawLine(cx,cy-16,cx,cy+16); }
    static void shield(Graphics2D g,int cx,int cy,Color c,boolean crack){ Path2D p=new Path2D.Double(); p.moveTo(cx,cy-58); p.lineTo(cx+48,cy-35); p.lineTo(cx+35,cy+42); p.lineTo(cx,cy+65); p.lineTo(cx-35,cy+42); p.lineTo(cx-48,cy-35); p.closePath(); g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),80)); g.fill(p); g.setStroke(new BasicStroke(5f)); g.setColor(c); g.draw(p); if(crack){g.setColor(new Color(230,250,255)); g.setStroke(new BasicStroke(4f)); g.drawLine(cx-8,cy-48,cx+6,cy-8); g.drawLine(cx+6,cy-8,cx-10,cy+25); g.drawLine(cx+6,cy-8,cx+25,cy+6);} }
    static void hammer(Graphics2D g,int cx,int cy){ g.setStroke(new BasicStroke(8f)); g.setColor(new Color(230,190,80)); g.drawLine(cx+35,cy-40,cx-40,cy+45); g.drawLine(cx+15,cy-58,cx+55,cy-20); }
    static void lightning(Graphics2D g,int cx,int cy,Color c){ Polygon p=new Polygon(new int[]{cx+5,cx-25,cx,cx-18,cx+28,cx+5},new int[]{cy-62,cy+5,cy+5,cy+62,cy-10,cy-10},6); g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90)); g.fillPolygon(p); g.setColor(c); g.setStroke(new BasicStroke(4f)); g.drawPolygon(p); }
    static void arrow(Graphics2D g,int cx,int cy,boolean up,Color c){ g.setStroke(new BasicStroke(7f)); g.setColor(c); if(up){g.drawLine(cx,cy+30,cx,cy-30); g.drawLine(cx,cy-30,cx-18,cy-8); g.drawLine(cx,cy-30,cx+18,cy-8);} else {g.drawLine(cx,cy-30,cx,cy+30); g.drawLine(cx,cy+30,cx-18,cy+8); g.drawLine(cx,cy+30,cx+18,cy+8);} }
    static void gauge(Graphics2D g,int cx,int cy,Color c){ g.setColor(c); g.setStroke(new BasicStroke(7f)); g.drawArc(cx-55,cy-55,110,110,210,300); lightning(g,cx,cy,c); }
    static void loop(Graphics2D g,int cx,int cy,Color c){ g.setColor(c); g.setStroke(new BasicStroke(7f)); g.drawArc(cx-55,cy-55,110,110,30,290); arrow(g,cx+38,cy-8,true,c); }
    static void person(Graphics2D g,int cx,int cy,Color c){ g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90)); g.fillOval(cx-18,cy-55,36,36); g.fillRoundRect(cx-28,cy-15,56,70,24,24); g.setColor(c); g.setStroke(new BasicStroke(4f)); g.drawOval(cx-18,cy-55,36,36); g.drawRoundRect(cx-28,cy-15,56,70,24,24); }
    static void sparkle(Graphics2D g,int cx,int cy,Color c){ g.setColor(c); g.setStroke(new BasicStroke(6f)); g.drawLine(cx,cy-62,cx,cy+62); g.drawLine(cx-62,cy,cx+62,cy); g.drawLine(cx-42,cy-42,cx+42,cy+42); g.drawLine(cx-42,cy+42,cx+42,cy-42); }
    static void brokenRing(Graphics2D g,int cx,int cy,Color c){ g.setColor(c); g.setStroke(new BasicStroke(8f)); g.drawArc(cx-52,cy-52,104,104,25,120); g.drawArc(cx-52,cy-52,104,104,205,110); g.drawLine(cx+15,cy-52,cx+38,cy-25); g.drawLine(cx-15,cy+52,cx-38,cy+25); }
    static void crossGlow(Graphics2D g,int cx,int cy,Color c){ sparkle(g,cx,cy,c); g.setStroke(new BasicStroke(5f)); g.drawOval(cx-42,cy-42,84,84); }
    static void drop(Graphics2D g,int cx,int cy,Color c){ Path2D p=new Path2D.Double(); p.moveTo(cx,cy-60); p.curveTo(cx+50,cy-5,cx+42,cy+55,cx,cy+65); p.curveTo(cx-42,cy+55,cx-50,cy-5,cx,cy-60); g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90)); g.fill(p); g.setColor(c); g.setStroke(new BasicStroke(5f)); g.draw(p); }
}
