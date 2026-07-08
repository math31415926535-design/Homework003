
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;

public class PreviewAllAtlases {
    static class Atlas {String name; int cols, rows, cell; Atlas(String n,int c,int r,int ce){name=n;cols=c;rows=r;cell=ce;}}
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        Atlas[] list = new Atlas[]{
            new Atlas("equipment-icons.png",5,5,250),
            new Atlas("equipment-icons-02.png",8,6,181),
            new Atlas("item-icons.png",4,4,300),
            new Atlas("item-icons-02.png",4,4,300),
            new Atlas("skill-icons-01.png",4,4,300),
            new Atlas("skill-icons-02.png",4,4,300),
            new Atlas("skill-icons-03.png",4,4,300),
            new Atlas("monster-icons.png",4,4,300)
        };
        int icon=44, gap=6, title=26, margin=12;
        int width=760;
        int height=margin;
        for(Atlas a:list){height += title + a.rows*(icon+gap)+gap + 12;}
        BufferedImage out = new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(30,21,16)); g.fillRect(0,0,width,height);
        g.setFont(new Font("Serif",Font.BOLD,16));
        int y=margin;
        for(Atlas a:list){
            BufferedImage src=ImageIO.read(new File(dir,a.name));
            g.setColor(new Color(255,232,170));
            g.drawString(a.name, margin, y+16);
            y += title;
            int x = margin;
            for(int r=0;r<a.rows;r++){
                for(int c=0;c<a.cols;c++){
                    int sx=c*a.cell+4, sy=r*a.cell+4, sw=a.cell-8, sh=a.cell-8;
                    int dx=x+c*(icon+gap), dy=y+r*(icon+gap);
                    g.drawImage(src,dx,dy,dx+icon,dy+icon,sx,sy,sx+sw,sy+sh,null);
                }
            }
            y += a.rows*(icon+gap)+gap+12;
        }
        g.dispose();
        ImageIO.write(out,"png",new File(args[1]));
    }
}
