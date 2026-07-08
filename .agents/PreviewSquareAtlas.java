
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
public class PreviewSquareAtlas {
 public static void main(String[] args)throws Exception{
  BufferedImage src=ImageIO.read(new File(args[0]));
  int cols=Integer.parseInt(args[2]), rows=Integer.parseInt(args[3]), cell=Integer.parseInt(args[4]);
  int inset=4, icon=64, gap=8;
  BufferedImage out=new BufferedImage(cols*(icon+gap)+gap,rows*(icon+gap)+gap,BufferedImage.TYPE_INT_ARGB);
  Graphics2D g=out.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setColor(new Color(35,24,18)); g.fillRect(0,0,out.getWidth(),out.getHeight());
  for(int r=0;r<rows;r++) for(int c=0;c<cols;c++){
   int sx=c*cell+inset, sy=r*cell+inset, sw=cell-inset*2, sh=cell-inset*2;
   int dx=gap+c*(icon+gap), dy=gap+r*(icon+gap);
   g.drawImage(src,dx,dy,dx+icon,dy+icon,sx,sy,sx+sw,sy+sh,null);
  }
  g.dispose(); ImageIO.write(out,"png",new File(args[1]));
 }
}
