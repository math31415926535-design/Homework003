
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;

public class RebuildCleanAtlas {
    static int cols, rows, cell, inset;
    public static void main(String[] args) throws Exception {
        File source_file = new File(args[0]);
        File output_file = new File(args[1]);
        cols = Integer.parseInt(args[2]);
        rows = Integer.parseInt(args[3]);
        cell = Integer.parseInt(args[4]);
        inset = Integer.parseInt(args[5]);
        BufferedImage src = ImageIO.read(source_file);
        BufferedImage out = new BufferedImage(cols * cell, rows * cell, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double src_cell_w = src.getWidth() / (double) cols;
        double src_cell_h = src.getHeight() / (double) rows;
        for(int row = 0; row < rows; row++) {
            for(int col = 0; col < cols; col++) {
                int dx = col * cell;
                int dy = row * cell;
                paintCellBackground(g, dx, dy);
                int sx = (int)Math.round(col * src_cell_w);
                int sy = (int)Math.round(row * src_cell_h);
                int sw = (int)Math.round((col + 1) * src_cell_w) - sx;
                int sh = (int)Math.round((row + 1) * src_cell_h) - sy;
                int sx2 = Math.min(src.getWidth() - 1, sx + inset);
                int sy2 = Math.min(src.getHeight() - 1, sy + inset);
                int sw2 = Math.max(1, sw - inset * 2);
                int sh2 = Math.max(1, sh - inset * 2);
                int inner = cell - 32;
                int ix = dx + 16;
                int iy = dy + 16;
                g.drawImage(src, ix, iy, ix + inner, iy + inner, sx2, sy2, sx2 + sw2, sy2 + sh2, null);
                paintFrame(g, dx, dy);
            }
        }
        g.dispose();
        ImageIO.write(out, "png", output_file);
    }
    static void paintCellBackground(Graphics2D g, int x, int y) {
        GradientPaint bg = new GradientPaint(x, y, new Color(29, 20, 14), x + cell, y + cell, new Color(9, 8, 6));
        g.setPaint(bg);
        g.fillRect(x, y, cell, cell);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(x + 12, y + 12, cell - 24, cell - 24);
    }
    static void paintFrame(Graphics2D g, int x, int y) {
        Color gold = new Color(196, 139, 32);
        Color bright = new Color(255, 216, 94);
        Color dark = new Color(80, 48, 10);
        g.setStroke(new BasicStroke(2f));
        g.setColor(dark);
        g.drawRect(x + 4, y + 4, cell - 9, cell - 9);
        g.setColor(gold);
        g.drawRect(x + 7, y + 7, cell - 15, cell - 15);
        g.setColor(new Color(255, 223, 110, 170));
        g.drawRect(x + 10, y + 10, cell - 21, cell - 21);
        drawCorner(g, x + 12, y + 12, 1, 1, bright, dark);
        drawCorner(g, x + cell - 13, y + 12, -1, 1, bright, dark);
        drawCorner(g, x + 12, y + cell - 13, 1, -1, bright, dark);
        drawCorner(g, x + cell - 13, y + cell - 13, -1, -1, bright, dark);
    }
    static void drawCorner(Graphics2D g, int x, int y, int sx, int sy, Color bright, Color dark) {
        g.setColor(dark);
        Path2D p1 = new Path2D.Double();
        p1.moveTo(x, y + sy * 31);
        p1.lineTo(x, y);
        p1.lineTo(x + sx * 31, y);
        g.draw(p1);
        g.setColor(bright);
        Path2D p2 = new Path2D.Double();
        p2.moveTo(x, y + sy * 22);
        p2.lineTo(x + sx * 9, y + sy * 9);
        p2.lineTo(x + sx * 22, y);
        g.draw(p2);
    }
}
