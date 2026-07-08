import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import controller.ShopUi;
import model.character.Character;
import service.impl.BattleServiceImpl;

public class ShopUiPreview {
	public static void main(String args[]) throws Exception {
		Character character = new BattleServiceImpl().load_character("C012");
		ShopUi frame = new ShopUi(null, character);
		frame.addNotify();
		frame.validate();
		BufferedImage image = new BufferedImage(
				frame.getWidth(), frame.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		frame.paint(graphics);
		graphics.dispose();
		ImageIO.write(image, "png", new File("target/shop-ui-preview.png"));
		frame.dispose();
	}
}
