package Enemies;

import main.GamePanel;
import Characters.Entity;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class ENEMY_normalGangster extends Entity {

    private int startingX;                  // patrol center
    private static final int MOVE_RANGE = 250;

    private final GamePanel gp;
    private int flip = 1;
    private int groundLevel;

    private BufferedImage image = null;

    // Animations (own arrays, separate from Entity's if needed)
    private final BufferedImage[] l  = new BufferedImage[8];
    private final BufferedImage[] r  = new BufferedImage[8];
    private final BufferedImage[] il = new BufferedImage[15];
    private final BufferedImage[] ir = new BufferedImage[15];
    private final BufferedImage[] fl = new BufferedImage[7];
    private final BufferedImage[] fr = new BufferedImage[7];
    private final BufferedImage[] al = new BufferedImage[22];
    private final BufferedImage[] ar = new BufferedImage[22];

    // Attack state
    private boolean Attacking = false;
    private boolean faintAnimationCompleted = false;
    private int attackCooldown = 0;
    private static final int ATTACK_RANGE = 50;
    private int activeAttackFrames = 0;
    private static final int ATTACK_ACTIVE_DURATION = 1;
    private boolean hasDealtDamage = false;

    // Idle state
    private boolean isIdling = false;
    private int idleTimer = 60;
    private static final int IDLE_DURATION = 120;

    public ENEMY_normalGangster(GamePanel gp, int startX, int startY) {
        super(gp);
        this.gp = gp;

        // Use Entity setters
        setAttackArea(new Rectangle(28, 50, 0, 0));
        setSolidArea(new Rectangle(28, 50, gp.tileSize, gp.tileSize));
        setSolidAreaDefaultX(getSolidArea().x);
        setSolidAreaDefaultY(getSolidArea().y);

        setDefaultValues(startX, startY);
        getEnemyImage();
    }

    private void setDefaultValues(int startX, int startY) {
        setMoveDirection(1);
        setWorldX(startX);
        setWorldY(startY);
        startingX = startX;

        setSpd(2);
        setJmp(0);
        setJmpfrc(15);
        setGrounded(false);
        setAction("il");
        setAir(false);

        setMaxLife(4);
        setLife(getMaxLife());

        groundLevel = gp.screenHeight;
    }

    // ==========================
    // ATTACK HITBOX vs PLAYER
    // ==========================
    private void hitbox() {
        Rectangle atkArea = getAttackArea();
        Rectangle playerSolid = gp.player.getSolidArea();

        int atkDefaultX = atkArea.x;
        int atkDefaultY = atkArea.y;
        int playerDefaultX = gp.player.getSolidAreaDefaultX();
        int playerDefaultY = gp.player.getSolidAreaDefaultY();

        if (Attacking) {
            // Configure local attack area size
            atkArea.width = 100;
            atkArea.height = 36;

            // Position in world coordinates
            atkArea.x = getWorldX() + atkArea.x;
            atkArea.y = getWorldY() + atkArea.y;

            playerSolid.x = gp.player.getWorldX() + playerDefaultX;
            playerSolid.y = gp.player.getWorldY() + playerDefaultY;

            // Only damage in "active" frames and only once per attack
            if (atkArea.intersects(playerSolid) && !gp.player.isHit() && !hasDealtDamage) {
                gp.player.damage(1);     // use Entity.damage on player
                gp.player.setHit(true);  // mark as hit for knockback system
                hasDealtDamage = true;

                // vertical knockback
                gp.player.setJmp(-10);

                // knockback direction
                if (getWorldX() < gp.player.getWorldX()) {
                    gp.player.setHitDirection("left");
                    gp.player.setSpd(8);   // push right
                } else {
                    gp.player.setHitDirection("right");
                    gp.player.setSpd(-8);  // push left
                }
            }
        } else {
            atkArea.width = 0;
            atkArea.height = 0;
            atkArea.x = getSolidArea().x;
        }

        // Reset local coordinates
        atkArea.x = atkDefaultX;
        atkArea.y = atkDefaultY;
        playerSolid.x = playerDefaultX;
        playerSolid.y = playerDefaultY;
    }

    // ==========================
    // SPRITES
    // ==========================
    private void getEnemyImage() {
        try {
            for (int i = 0; i < 8; i++) {
                l[i] = ImageIO.read(getClass().getResource("/Enemies/Running/Left/tile"  + String.format("%03d", i) + ".png"));
                r[i] = ImageIO.read(getClass().getResource("/Enemies/Running/Right/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 15; i++) {
                il[i] = ImageIO.read(getClass().getResource("/Enemies/Idle/Left/tile"  + String.format("%03d", i) + ".png"));
                ir[i] = ImageIO.read(getClass().getResource("/Enemies/Idle/Right/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 22; i++) {
                al[i] = ImageIO.read(getClass().getResource("/Enemies/Attacking/Left/tile"  + String.format("%03d", i) + ".png"));
                ar[i] = ImageIO.read(getClass().getResource("/Enemies/Attacking/Right/tile" + String.format("%03d", i) + ".png"));
            }
            for (int i = 0; i < 7; i++) {
                fl[i] = ImageIO.read(getClass().getResource("/Enemies/Faint/Left/tile"  + String.format("%03d", i) + ".png"));
                fr[i] = ImageIO.read(getClass().getResource("/Enemies/Faint/Right/tile" + String.format("%03d", i) + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================
    // UPDATE
    // ==========================
    @Override
    public void update() {
        if (getLife() <= 0) {
            handleFaintingState();
            return;
        }
        handleNormalState();
    }

    private void handleFaintingState() {
        int frame = getI();

        if (!faintAnimationCompleted) {
            if (!"fr".equals(getAction()) && !"fl".equals(getAction())) {
                setI(0);
                setAction((flip == 1) ? "fr" : "fl");
            }

            if (getSpriteCounter() >= 12) {
                switch (getAction()) {
                    case "fr":
                    case "fl":
                        if (frame >= 7) {
                            frame = 6;
                            faintAnimationCompleted = true;
                        } else {
                            image = "fr".equals(getAction()) ? fr[frame] : fl[frame];
                            frame++;
                        }
                        break;
                }
                setI(frame);
                setSpritecounter(0);
            }

            setSpritecounter(getSpriteCounter() + 1);

            if (!isGrounded() && !faintAnimationCompleted) {
                setWorldY((int)(getWorldY() + Math.min(getJmp(), 5)));
                setJmp((int)(getJmp() + 0.5));
            }
        }
    }

    private void handleNormalState() {
        // cooldown
        if (attackCooldown > 0) attackCooldown--;

        // Check attack start
        int distanceToPlayer = Math.abs(getWorldX() - gp.player.getWorldX());
        boolean sameHeight =
                getWorldY() == gp.player.getWorldY()
                        || getWorldY() + getSolidArea().height ==
                        gp.player.getWorldY() + gp.player.getSolidArea().height;

        if (distanceToPlayer <= ATTACK_RANGE &&
                attackCooldown == 0 &&
                !Attacking &&
                sameHeight &&
                !gp.player.isDashing()) {

            Attacking = true;
            hasDealtDamage = false;
            attackCooldown = 30;

            if (getWorldX() < gp.player.getWorldX()) {
                setAction("ar");
                flip = 1;
            } else {
                setAction("al");
                flip = -1;
            }
        }

        // Idle state
        if (isIdling && !Attacking) {
            idleTimer--;
            if (idleTimer <= 0) {
                isIdling = false;
                setAction(getMoveDirection() > 0 ? "r" : "l");
            }
        }
        // Patrol movement
        else if (!Attacking) {
            int distanceFromStart = getWorldX() - startingX;

            if (getLife() > 0) {
                setWorldX(getWorldX() + getSpd() * getMoveDirection());
                setAction(getMoveDirection() > 0 ? "r" : "l");
            }

            if (distanceFromStart >= MOVE_RANGE && getMoveDirection() == 1) {
                setMoveDirection(-1);
                flip = -1;
                isIdling = true;
                idleTimer = IDLE_DURATION;
                setAction("il");
            } else if (distanceFromStart <= -MOVE_RANGE && getMoveDirection() == -1) {
                setMoveDirection(1);
                flip = 1;
                isIdling = true;
                idleTimer = IDLE_DURATION;
                setAction("ir");
            }
        }

        // Tile collision
        collisionON = false;
        gp.cChecker.checkTile(this);

        // Gravity
        if (!isGrounded()) {
            setWorldY(getWorldY() + getJmp());
            setJmp(getJmp() + 1);
            setAir(getJmp() > 0);
        } else {
            setJmp(0);
        }

        if (collisionON) {
            setGrounded(true);
        } else {
            setGrounded(false);
        }

        // Animations
        handleAnimations();
    }

    private void handleAnimations() {
        int frame = getI();

        if (("ar".equals(getAction()) || "al".equals(getAction())) && getSpriteCounter() >= 4) {
            switch (getAction()) {
                case "ar":
                case "al":
                    if (frame >= 22) {
                        frame = 0;
                        Attacking = false;
                        setAction("ar".equals(getAction()) ? "r" : "l");
                    } else {
                        image = "ar".equals(getAction()) ? ar[frame] : al[frame];
                        frame++;

                        if (frame >= 10 && frame <= 15) {
                            activeAttackFrames++;
                        }
                    }
                    hitbox();
                    break;
            }
            setI(frame);
            setSpritecounter(0);
        }
        else if (getSpriteCounter() >= 8) {
            switch (getAction()) {
                case "r":
                    if (frame >= 8) frame = 0;
                    image = r[frame++];
                    break;
                case "l":
                    if (frame >= 8) frame = 0;
                    image = l[frame++];
                    break;
                case "il":
                    frame = (frame + 1) % 15;
                    image = il[frame];
                    break;
                case "ir":
                    frame = (frame + 1) % 15;
                    image = ir[frame];
                    break;
                case "fr":
                    if (frame >= 7) {
                        frame = 6;
                        faintAnimationCompleted = true;
                    } else {
                        image = fr[frame++];
                    }
                    break;
                case "fl":
                    if (frame >= 7) {
                        frame = 6;
                        faintAnimationCompleted = true;
                    } else {
                        image = fl[frame++];
                    }
                    break;
            }
            setI(frame);
            setSpritecounter(0);
        }
        setSpritecounter(getSpriteCounter() + 1);
    }

    // ==========================
    // DRAW
    // ==========================
    @Override
    public void draw(Graphics2D g2) {
        int playerWorldX = gp.player.getWorldX();
        int playerWorldY = gp.player.getWorldY();

        int screenX = getWorldX() - playerWorldX + gp.player.screenX;
        int screenY = getWorldY() - playerWorldY + gp.player.screenY;

        if (isOnScreen(playerWorldX, playerWorldY)) {
            Composite originalComposite = null;
            if (faintAnimationCompleted) {
                originalComposite = g2.getComposite();
                AlphaComposite alphaComposite =
                        AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f);
                g2.setComposite(alphaComposite);
            }

            g2.drawImage(image, screenX, screenY + 30, gp.tileSize * 2, gp.tileSize * 2, null);

            if (getLife() > 0) {
                g2.setColor(Color.black);
                g2.drawRect(screenX + 20, screenY + 40, 50, 10);
                g2.setColor(Color.RED);
                int hpWidth = 50 * getLife() / getMaxLife();
                g2.fillRect(screenX + 20, screenY + 40, hpWidth, 7);
            }

            if (faintAnimationCompleted && originalComposite != null) {
                g2.setComposite(originalComposite);
            }
        }
    }

    private boolean isOnScreen(int playerWorldX, int playerWorldY) {
        int worldX = getWorldX();
        int worldY = getWorldY();

        return worldX + gp.tileSize > playerWorldX - gp.player.screenX &&
                worldX - gp.tileSize < playerWorldX + gp.player.screenX &&
                worldY + gp.tileSize > playerWorldY - gp.player.screenY &&
                worldY - gp.tileSize < playerWorldY + gp.player.screenY;
    }
}
