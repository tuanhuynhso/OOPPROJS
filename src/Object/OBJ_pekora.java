package Object;

import main.GamePanel;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class OBJ_pekora extends SuperObject {
    GamePanel gp;
    public OBJ_pekora(GamePanel gp) {
        this.gp = gp;
        setName("pekora");
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Object/pekora.png"));
            setImage(scaleToTile(image,gp.tileSize));

        }
        catch(IOException e){
            e.printStackTrace();
        }
        setCollision(false);
    }
}
