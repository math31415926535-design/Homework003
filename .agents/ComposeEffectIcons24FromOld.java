
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;

public class ComposeEffectIcons24FromOld {
    static final int OUT_COLS = 6;
    static final int OUT_ROWS = 4;
    static final int OUT_CELL = 181;
    public static void main(String[] args) throws Exception {
        BufferedImage effect = ImageIO.read(new File(args[0]));
        BufferedImage buff = ImageIO.read(new File(args[1]));
        BufferedImage out = new BufferedImage(OUT_COLS * OUT_CELL, OUT_ROWS * OUT_CELL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // srcType: 0 = old effect 4x3, 1 = buff 4x3
        int[][] map = new int[][]{
            {0,1}, {0,2}, {0,3}, {0,4}, {0,5}, {0,6},
            {0,7}, {1,1}, {1,2}, {0,8}, {0,9}, {1,9},
            {0,10}, {1,10}, {0,10}, {0,12}, {1,1}, {1,7},
            {0,12}, {1,8}, {0,12}, {0,11}, {0,5}, {1,8}
        };
        for(int i = 0; i < 24; i++) {
            BufferedImage src = map[i][0] == 0 ? effect : buff;
            int srcIndex = map[i][1] - 1;
            drawCell(g, src, 4, 3, srcIndex, i);
        }
        g.dispose();
        ImageIO.write(out, "png", new File(args[2]));
    }
    static void drawCell(Graphics2D g, BufferedImage src, int cols, int rows, int srcIndex, int outIndex) {
        double srcCellW = src.getWidth() / (double) cols;
        double srcCellH = src.getHeight() / (double) rows;
        int sc = srcIndex % cols;
        int sr = srcIndex / cols;
        int sx = (int)Math.round(sc * srcCellW);
        int sy = (int)Math.round(sr * srcCellH);
        int sx2 = (int)Math.round((sc + 1) * srcCellW);
        int sy2 = (int)Math.round((sr + 1) * srcCellH);
        int dx = (outIndex % OUT_COLS) * OUT_CELL;
        int dy = (outIndex / OUT_COLS) * OUT_CELL;
        g.drawImage(src, dx, dy, dx + OUT_CELL, dy + OUT_CELL, sx, sy, sx2, sy2, null);
    }
}
