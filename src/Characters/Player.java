package Characters;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.UtilityTools;
import main.keyhandle;

public class Player extends Entity {

    // State flags
    private boolean Attacking = true;
    private boolean active = true;
    private boolean dash = false;
    private boolean hit = false;
    private boolean HIT = false;
    private boolean knockbackcancel = false;

    // Combat / direction
    private String hitdirection = "left";
    private int flip = 1;

    // Cached positions / sizes
    private int CurrentWorldX, CurrentWorldY;
    private int SolidAreaWidth, SolidAreaHeight;

    // Timers / indices
    private int dashCounter = 101;
    private int monsterIndex;
    private int cd = 35;
    private int lastflip;
    private int groundLevel, lastX, lastY;
    private int zHoldTime;

    // Resources
    private int moneyCount = 0;

    // References
    private final GamePanel gp;
    private final keyhandle keyH;

    // Screen position (used by camera)
    public final int screenX;
    public final int screenY;

    // Current sprites
    private BufferedImage image = null;
    private BufferedImage atk = null;

    // Animations
    private final BufferedImage[] jl = new BufferedImage[12]; // jump left
    private final BufferedImage[] jr = new BufferedImage[12]; // jump right
    private final BufferedImage[] pl = new BufferedImage[8];  // run left
    private final BufferedImage[] pr = new BufferedImage[8];  // run right
    private final BufferedImage[] il = new BufferedImage[6];  // idle left
    private final BufferedImage[] ir = new BufferedImage[6];  // idle right
    private final BufferedImage[] al = new BufferedImage[6];  // attack left
    private final BufferedImage[] ar = new BufferedImage[6];  // attack right
    private final BufferedImage[] a1 = new BufferedImage[4];// slash effect

    public void setKnockbackcancel(boolean knockbackcancel) {
        this.knockbackcancel = knockbackcancel;
    }

    public boolean isKnockbackcancel() {
        return knockbackcancel;
    }

    public int getMoneyCount() {
        return moneyCount;
    }

    public void setMoneyCount(int moneyCount) {
        this.moneyCount = moneyCount;
    }
    public int getLastX() { return lastX; }
    public int getLastY() { return lastY; }
    public int getLastFlip() { return lastflip; }
    public void teleportTo(int x, int y) {
        setWorldX(x);
        setWorldY(y);
    }
    public void handlePitDamage() {
        // apply damage
        damage(1);
        setWorldX(lastX - 20 * lastflip);
        setWorldY(lastY - 10);
    }
    public boolean isHit() {
        return HIT;
    }
    public void setHit(boolean hit) {
        this.HIT = hit;
    }
    public boolean isDashing() {
        return dash;
    }
    public void setHitDirection(String dir) {
        this.hitdirection = dir;
    }

    public Player(GamePanel gp, keyhandle keyH) {
        super(gp);
        this.gp = gp;
        this.keyH = keyH;

        screenY = gp.screenHeight - (3 * gp.tileSize);
        screenX = gp.screenWidth / 2 - gp.tileSize;

        // Hitboxes (use Entity setters)
        setAttackArea(new Rectangle(28, 50, 0, 0));
        setSolidArea(new Rectangle(28, 50, gp.tileSize - 20, gp.tileSize - 5));
        setSolidAreaDefaultX(getSolidArea().x);
        setSolidAreaDefaultY(getSolidArea().y);

        setDefaultValues();
        getPlayerImage();
    }

    // =========================
    // INIT
    // =========================
    private void setDefaultValues() {
        setWorldX(150);
        setWorldY(2150);
        setSpd(10);
        setJmp(0);
        setJumpvl(0);
        setJmpfrc(15);
        setGrounded(false);
        groundLevel = gp.screenHeight; // bottom of the screen
        setAction("l");
        setAir(false);
        setKeyPressed("up");

        setMaxLife(4);
        setLife(getMaxLife());
    }

    private void getPlayerImage() {
        try {
            for (int i = 0; i < 12; i++) {
                jl[i] = ImageIO.read(getClass().getResource("/Player/jumping/L/tile" + String.format("%03d", i) + ".png"));
                jr[i] = ImageIO.read(getClass().getResource("/Player/jumping/R/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 8; i++) {
                pl[i] = ImageIO.read(getClass().getResource("/Player/Running/L/tile" + String.format("%03d", i) + ".png"));
                pr[i] = ImageIO.read(getClass().getResource("/Player/Running/R/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 6; i++) {
                il[i] = ImageIO.read(getClass().getResource("/Player/Idle/L/tile" + String.format("%03d", i) + ".png"));
                ir[i] = ImageIO.read(getClass().getResource("/Player/Idle/R/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 6; i++) {
                al[i] = ImageIO.read(getClass().getResource("/Player/Attacking/L/tile" + String.format("%03d", i) + ".png"));
                ar[i] = ImageIO.read(getClass().getResource("/Player/Attacking/R/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 1; i < 5; i++) {
                a1[i - 1] = ImageIO.read(getClass().getResource("/Attacks/BasicAttacks/R/Slash_color4_frame" + i + ".png"));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public BufferedImage setup(String imagePath) {
        UtilityTools ut = new UtilityTools();
        BufferedImage scaledImage = null;
        try {
            scaledImage = ut.scaleImage(
                    ImageIO.read(getClass().getResource(imagePath)),
                    gp.tileSize,
                    gp.tileSize
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return scaledImage;
    }

    // =========================
    // COMBAT / HITBOX
    // =========================
    private void hitbox() {
        Rectangle attackArea = getAttackArea();
        Rectangle solidArea = getSolidArea();

        if (active) {
            CurrentWorldX = getWorldX();
            CurrentWorldY = getWorldY();
            SolidAreaWidth = solidArea.width;
            SolidAreaHeight = solidArea.height;
            active = false;
        }

        if (Attacking) {
            switch (flip) {
                case 1:
                    attackArea.width = 100;
                    attackArea.height = 36;
                    attackArea.x = solidArea.x;
                    break;
                case -1:
                    attackArea.width = 100;
                    attackArea.height = 36;
                    attackArea.x = 2 * solidArea.x - 100;
                    break;
            }
            monsterIndex = gp.cChecker.checkEntityHit(this, gp.monsters);
            System.out.println("monster: " + monsterIndex);
            if (monsterIndex != 999) {
                Entity monster = gp.monsters.get(gp.currentMap).get(monsterIndex);
                monster.damage(1);
                hit = true;
                System.out.println("life " + monster.getLife());
                if (monster.isDead()) {
                    monster.setAction("death");
                }
            }
        } else {
            setWorldX(CurrentWorldX);
            setWorldY(CurrentWorldY);
            attackArea.width = 0;
            attackArea.height = 0;
            attackArea.x = solidArea.x;
            active = true;
            hit = false;
        }
    }

    private void knockback() {
        if (!knockbackcancel) {
            setSpd(0);
            if ("right".equals(hitdirection) && !collisionON) {
                setWorldX(getWorldX() - 8);
                if (flip == 1) {
                    setKeyPressed("left");
                }
            } else if ("left".equals(hitdirection) && !collisionON) {
                setWorldX(getWorldX() + 8);
                if (flip == 1) {
                    setKeyPressed("right");
                }
            } else if (collisionON) {
                if ("right".equals(hitdirection)) {
                    setWorldX(getWorldX() + 5);
                } else if ("left".equals(hitdirection)) {
                    setWorldX(getWorldX() - 5);
                }
                flip = -1;
            }
            gp.cChecker.checkObject(this, true);
            if (getLife() <= 0) {
                gp.gameState = gp.deadState;
            }
        } else {
            setSpd(10);
            if ("right".equals(hitdirection)) {
                setWorldX(getWorldX() + 1);
            }
            if ("left".equals(hitdirection)) {
                setWorldX(getWorldX() - 1);
            }
        }
    }

    // =========================
    // UPDATE LOOP
    // =========================
    @Override
    public void update() {

        // Check objects first (can affect knockback etc)
        gp.cChecker.checkObject(this, true);

        // Knockback cooldown
        if (cd < 35) {
            cd++;
            knockbackcancel = false;
            knockback();
            System.out.println("cooldown" + cd);
        } else if (HIT) {
            HIT = false;
            cd = 0;
            knockbackcancel = true;
        }

        // If idle, unlock animation
        if ("il".equals(getAction()) || "ir".equals(getAction())) {
            setAnimationLocked(false);
        }

        // Apply knockback to hit monsters
        if (hit && monsterIndex != 999) {
            Entity monster = gp.monsters.get(gp.currentMap).get(monsterIndex);
            if (flip == -1) {
                monster.setWorldX(monster.getWorldX() - 10);
            } else {
                monster.setWorldX(monster.getWorldX() + 10);
            }
        }

        // Tile & object collision
        collisionON = false;
        gp.cChecker.checkTile(this);
        int objIndex = gp.cChecker.checkObject(this, true);
        System.out.println(objIndex);
        pickUpObject(objIndex);

        // Events
        gp.eHandler.checkEvent();

        // ===== GRAVITY / JUMP PHYSICS =====
        if (!isGrounded()) {
            setWorldY(getWorldY() + getJmp());
            setJmp(getJmp() + 1);
            setAir(getJmp() > 0);
        } else {
            setJmp(0);
            setGrounded(true);
            lastX = getWorldX();
            lastY = getWorldY();
            if ("left".equals(getKeyPressed())) {
                lastflip = -1;
            } else if ("right".equals(getKeyPressed())) {
                lastflip = 1;
            }
        }

        // ===== INPUT: DASH =====
        if (keyH.xPressed && !isAnimationLocked() && dashCounter > 50) {
            dash = true;
            dashCounter = 0;
        }

        // ===== INPUT: JUMP =====
        if (keyH.upPressed && isGrounded() && !isAnimationLocked()) {
            setGrounded(false);
            setJmp(-getJmpfrc());
            setKeyPressed("up");
            if ("l".equals(getAction()) || "il".equals(getAction())) {
                setAction("jl");
            } else {
                setAction("jr");
            }
        }

        // ===== INPUT: MOVE RIGHT =====
        if (keyH.rightPressed && zHoldTime == 0 && !isAnimationLocked()) {
            setKeyPressed("right");
            if (!collisionON) {
                setWorldX(getWorldX() + getSpd());
            }
            if (isGrounded()) {
                setAction("r");
            } else {
                setAction("jr");
            }
        }

        // ===== INPUT: MOVE LEFT =====
        if (keyH.leftPressed && zHoldTime == 0 && !isAnimationLocked()) {
            setKeyPressed("left");
            if (!collisionON) {
                setWorldX(getWorldX() - getSpd());
            }
            if (isGrounded()) {
                setAction("l");
            } else {
                setAction("jl");
            }
        }

        // ===== IDLE STATE =====
        if (!keyH.downPressed && !keyH.leftPressed && !keyH.rightPressed && !keyH.upPressed
                && zHoldTime == 0 && !isAnimationLocked()) {
            if ("l".equals(getAction()) || "al".equals(getAction())) {
                setAction("il");
            }
            if ("r".equals(getAction()) || "ar".equals(getAction())) {
                setAction("ir");
            }
        }

        // ===== FAST FALL =====
        if (keyH.downPressed && !isAnimationLocked() && !isGrounded() && getJmp() < 50) {
            setJmp(getJmp() + 1);
        }

        // ===== ATTACK (Z) =====
        if (keyH.zPressed && zHoldTime == 0 && isGrounded()) {
            if ("l".equals(getAction()) || "il".equals(getAction())) {
                setAction("al");
                flip = -1;
            } else if ("r".equals(getAction()) || "ir".equals(getAction())) {
                setAction("ar");
                flip = 1;
            }
            zHoldTime++;
            setSpd(4);
            setAnimationLocked(true);
            setI(3);
        } else if (!keyH.zPressed && !isAnimationLocked()) {
            zHoldTime = 0;
            setSpd(4);
        }

        // ===== DASH MOVEMENT =====
        if (dash) {
            String action = getAction();

            if (("l".equals(action) || "jl".equals(action) || "il".equals(action) || "al".equals(action))
                    && dashCounter < 11 && !collisionON) {
                setWorldX(getWorldX() - 11);
                dashCounter++;
                System.out.println("Dash ON");
            } else if (collisionON) {
                setWorldX(getWorldX() - 11);
            }

            if (("r".equals(action) || "jr".equals(action) || "il".equals(action) || "al".equals(action))
                    && dashCounter < 11 && !collisionON) {
                setWorldX(getWorldX() + 11);
                dashCounter++;
            } else if (collisionON) {
                setWorldX(getWorldX() + 11);
            }

            dashCounter++;
        }

        if (dashCounter > 15) {
            dash = false;
            dashCounter++;
        }

        // ===== ANIMATION UPDATE =====
        if (getSpriteCounter() >= 5) {
            int frameIndex = getI();
            String action = getAction();

            switch (action) {
                case "jl":
                    if (!isAir() && !isGrounded()) {
                        if (frameIndex == 8) {
                            image = jl[frameIndex];
                        }
                        if (frameIndex < 8) {
                            image = jl[8];
                            frameIndex = 8;
                        }
                    } else if (frameIndex < 7) {
                        image = jl[frameIndex];
                        frameIndex++;
                    }
                    if (isGrounded() && (!"l".equals(action) || "r".equals(action))) {
                        if (frameIndex < 11) {
                            image = jl[frameIndex];
                            frameIndex++;
                        } else {
                            setAction("il");
                        }
                    }
                    break;

                case "jr":
                    if (!isAir() && !isGrounded()) {
                        if (frameIndex == 8) {
                            image = jr[frameIndex];
                        }
                        if (frameIndex < 8) {
                            image = jr[8];
                            frameIndex = 8;
                        }
                    } else if (frameIndex < 7) {
                        image = jr[frameIndex];
                        frameIndex++;
                    }
                    if (isGrounded()) {
                        if (frameIndex < 11) {
                            image = jr[frameIndex];
                            frameIndex++;
                        } else {
                            setAction("ir");
                        }
                    }
                    break;

                case "r":
                    if (frameIndex >= 8) frameIndex = 0;
                    image = pr[frameIndex];
                    frameIndex++;
                    break;

                case "l":
                    if (frameIndex >= 8) frameIndex = 0;
                    image = pl[frameIndex];
                    frameIndex++;
                    break;

                case "il":
                    frameIndex = (frameIndex + 1) % 6;
                    image = il[frameIndex];
                    break;

                case "ir":
                    frameIndex = (frameIndex + 1) % 6;
                    image = ir[frameIndex];
                    break;

                case "ar":
                    if (frameIndex >= 5 || !isAnimationLocked()) {
                        frameIndex = 2;
                        setAnimationLocked(false);
                        flip = 0;
                        setAction("r");
                        Attacking = false;
                        hitbox();
                    }
                    hitbox();
                    Attacking = true;
                    atk = a1[frameIndex - 2];
                    image = ar[frameIndex];
                    frameIndex++;
                    break;

                case "al":
                    if (frameIndex >= 5 || !isAnimationLocked()) {
                        frameIndex = 2;
                        setAnimationLocked(false);
                        flip = 0;
                        setAction("l");
                        Attacking = false;
                        hitbox();
                    }
                    hitbox();
                    Attacking = true;
                    atk = a1[frameIndex - 2];
                    image = al[frameIndex];
                    frameIndex++;
                    break;
            }

            setI(frameIndex);
            setSpritecounter(0);
        }

        // ===== DEBUG LOG =====
        System.out.println(
                "Y: " + getWorldY()
                        + " | Jump: " + getJmp()
                        + " | Grounded: " + isGrounded()
                        + " | Action: " + getAction()
                        + " | zHoldTime: " + zHoldTime
                        + " | CurrentWorldX: " + CurrentWorldX
                        + " | CurrentWorldY: " + CurrentWorldY
        );

        System.out.println(
                "Frame index: " + getI()
                        + " | Action: " + getAction()
                        + " | CollisionON: " + collisionON
                        + " | GroundLevel: " + groundLevel
                        + " | worldY: " + getWorldY()
                        + " | AnimationLocked: " + isAnimationLocked()
                        + " | DashCounter: " + dashCounter
                        + " | SpriteCounter: " + getSpriteCounter()
        );

        setSpritecounter(getSpriteCounter() + 1);
    }

    // =========================
    // PICKUP / ITEMS
    // =========================
    private void pickUpObject(int index) {
        if (index != 999) {
            System.out.println("obj" + index + " will be picked up");
            String objName = gp.obj[gp.currentMap][index].getName();
            switch (objName) {
                case "money":
                    moneyCount++;
                    gp.ui.showMessage(objName + " has been picked up");
                    gp.obj[gp.currentMap][index] = null; // remove item
                    break;
                case "door":
                    if (moneyCount >= 2) {
                        moneyCount -= 2;
                        gp.ui.showMessage(objName + " has been opened");
                        gp.obj[gp.currentMap][index] = null;
                    } else {
                        gp.ui.showMessage("Get 2 coins b4 open this lmao");
                    }
                    break;
                case "pekora":
                    gp.playSE(0);
                    gp.ui.gameFinished = true;
                    gp.obj[gp.currentMap][index] = null;
                    break;
            }
        }
    }

    // =========================
    // RENDER
    // =========================
    @Override
    public void draw(Graphics2D g2) {
        g2.drawImage(atk, screenX + 45, screenY + 40, gp.tileSize * flip * 2, gp.tileSize, null);
        g2.drawImage(image, screenX, screenY, gp.tileSize * 2, gp.tileSize * 2, null);
        g2.setColor(Color.RED);

        // Debug hitboxes if needed:
        // g2.drawRect(screenX + getAttackArea().x, screenY + getAttackArea().y, getAttackArea().width, getAttackArea().height);
        // g2.drawRect(screenX + getSolidArea().x, screenY + getSolidArea().y, getSolidArea().width, getSolidArea().height);
    }
}
