package Object;

import main.GamePanel;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class OBJ_money extends SuperObject {
    GamePanel gp;
    public OBJ_money(GamePanel gp) {
        this.gp = gp;
        setName("money");
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Object/money_1.png"));
            setImage(scaleToTile(image,gp.tileSize));
        }
        catch(IOException e){
            e.printStackTrace();
        }
        setCollision(true);
    }
}
