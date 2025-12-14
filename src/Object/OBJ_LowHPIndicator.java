package Object;

import main.GamePanel;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class OBJ_LowHPIndicator extends SuperObject {
    GamePanel gp;
    public OBJ_LowHPIndicator(GamePanel gp) {
    this.gp = gp;
    setName("pekora");
    try {
        BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Object/Low_HP.png"));
        setImage(scaleToTile(image,gp.tileSize));
    }
    catch(IOException e){
        e.printStackTrace();
    }
    }

}
