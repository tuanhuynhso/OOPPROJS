package Characters;

import main.GamePanel;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Entity {

    protected GamePanel gp;


    private int worldX, worldY;
    private int i;                 // animation frame index
    private int moveDirection = 0;
    private int spd;
    private int jmp, jumpvl, jmpfrc, ground;
    private boolean grounded, air, animationLocked;


    protected BufferedImage[] l = new BufferedImage[8];
    protected BufferedImage[] r = new BufferedImage[8];
    protected BufferedImage[] il = new BufferedImage[6];
    protected BufferedImage[] ir = new BufferedImage[6];

    private String action;
    private String keyPressed = "";
    private int spritecounter = 0;

    // Collision
    private Rectangle solidArea;
    private Rectangle attackArea = new Rectangle(0, 0, 0, 0);
    private Rectangle HP_bar = new Rectangle(0, 0, 0, 0);
    private int solidAreaDefaultX, solidAreaDefaultY;

    // Identity / stats
    private String name;
    private int maxLife;
    private int life;

    public boolean collisionON; // you *could* also wrap this but OK for now

    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    public int getWorldX() { return worldX; }
    public int getWorldY() { return worldY; }
    public int getI() { return i; }
    public int getMoveDirection() { return moveDirection; }
    public int getSpd() { return spd; }
    public int getJmp() { return jmp; }
    public int getJumpvl() { return jumpvl; }
    public int getJmpfrc() { return jmpfrc; }
    public int getGround() { return ground; }

    public boolean isGrounded() { return grounded; }
    public boolean isAir() { return air; }
    public boolean isAnimationLocked() { return animationLocked; }

    public String getAction() { return action; }
    public String getKeyPressed() { return keyPressed; }

    public Rectangle getSolidArea() { return solidArea; }
    public Rectangle getAttackArea() { return attackArea; }
    public Rectangle getHPBar() { return HP_bar; }

    public int getSolidAreaDefaultX() { return solidAreaDefaultX; }
    public int getSolidAreaDefaultY() { return solidAreaDefaultY; }

    public String getName() { return name; }
    public int getMaxLife() { return maxLife; }
    public int getLife() { return life; }

    public int getSpriteCounter() { return spritecounter; }

    public void setWorldX(int worldX) { this.worldX = worldX; }
    public void setWorldY(int worldY) { this.worldY = worldY; }
    public void setI(int i) { this.i = i; }
    public void setMoveDirection(int moveDirection) { this.moveDirection = moveDirection; }
    public void setSpd(int spd) { this.spd = spd; }
    public void setJmp(int jmp) { this.jmp = jmp; }
    public void setJumpvl(int jumpvl) { this.jumpvl = jumpvl; }
    public void setJmpfrc(int jmpfrc) { this.jmpfrc = jmpfrc; }
    public void setGround(int ground) { this.ground = ground; }

    public void setGrounded(boolean grounded) { this.grounded = grounded; }
    public void setAir(boolean air) { this.air = air; }
    public void setAnimationLocked(boolean animationLocked) { this.animationLocked = animationLocked; }

    public void setAction(String action) { this.action = action; }
    public void setKeyPressed(String keyPressed) { this.keyPressed = keyPressed; }

    public void setSolidArea(Rectangle solidArea) { this.solidArea = solidArea; }
    public void setAttackArea(Rectangle attackArea) { this.attackArea = attackArea; }
    public void setHPBar(Rectangle HP_bar) { this.HP_bar = HP_bar; }

    public void setSolidAreaDefaultX(int solidAreaDefaultX) { this.solidAreaDefaultX = solidAreaDefaultX; }
    public void setSolidAreaDefaultY(int solidAreaDefaultY) { this.solidAreaDefaultY = solidAreaDefaultY; }

    public void setName(String name) { this.name = name; }
    public void setMaxLife(int maxLife) { this.maxLife = maxLife; }
    public void setLife(int life) {
        this.life = Math.max(0, Math.min(life, maxLife));
    }
    public void damage(int amount) {setLife(getLife() - amount);}
    public boolean isDead() {return getLife() <= 0;}

    public void setSpritecounter(int spritecounter) { this.spritecounter = spritecounter; }

    // Hooks to override
    public void setAction() {}
    public void update() {}

    public void draw(Graphics2D g2) {
        BufferedImage image = null;
        int screenX = worldX - gp.player.getWorldX() + gp.player.screenX;
        int screenY = worldY - gp.player.getWorldY() + gp.player.screenY;

        if (
                worldX + gp.tileSize > gp.player.getWorldX() - gp.player.screenX &&
                        worldX - gp.tileSize < gp.player.getWorldX() + gp.player.screenX &&
                        worldY + gp.tileSize > gp.player.getWorldY() - gp.player.screenY &&
                        worldY - gp.tileSize < gp.player.getWorldY() + gp.player.screenY
        ) {
            switch (action) {
                case "r":
                    if (i >= 8) i = 0;
                    image = r[i];
                    i++;
                    break;
                case "l":
                    if (i >= 8) i = 0;
                    image = l[i];
                    i++;
                    break;
                case "il":
                    i = (i + 1) % 6;
                    image = il[i];
                    break;
                case "ir":
                    i = (i + 1) % 6;
                    image = ir[i];
                    break;
            }
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }
    }
}
