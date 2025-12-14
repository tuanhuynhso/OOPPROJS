package main;

import Characters.Entity;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EventHandler {
    private final GamePanel gp;
    private final Rectangle eventRect;
    private int cd;
    private final int eventRectDefaultX;
    private final int eventRectDefaultY;
    private final List<Rectangle> eventRects;

    public EventHandler(GamePanel gp){
        this.gp = gp;

        eventRect = new Rectangle();
        eventRect.x = 8;                // trigger area offset
        eventRect.y = 8;
        eventRect.width  = gp.tileSize;
        eventRect.height = gp.tileSize;

        eventRectDefaultX = eventRect.x;
        eventRectDefaultY = eventRect.y;

        eventRects = new ArrayList<>();
    }

    public void checkEvent(){
        // Always rebuild debug rects fresh each check
        eventRects.clear();

        if (cd > 10) {
            if (gp.currentMap == 0) {
                if (gp.player.getWorldY() / gp.tileSize < 48) {
                    for (int i = 0; i < 50; i++) {
                        if (hit(i, 48)) {     // was 47
                            damagePit(gp.playState);
                        }
                        if (hit(i, 49)) {     // was 48
                            damagePit(gp.playState);
                        }
                    }
                }
                for (int i = 9; i < 13; i++) {
                    if (hit(i, 31)) {         // was 30
                        damagePit(gp.playState);
                    }
                    if (hit(i, 32)) {         // was 31
                        damagePit(gp.playState);
                    }
                }
                // teleport area (rows 7–10, cols 9–11)
                for (int i = 9; i < 12; i++) {
                    if (hit(i, 7) || hit(i, 8) || hit(i, 9) || hit(i, 10)) {
                        teleport(gp.playState);
                    }
                }
            } else {
                // Map 1: win zone at top-right
                for (int i = 48; i < 50; i++) {
                    if (hit(i, 1) || hit(i, 2)) {
                        gp.gameState = gp.winState;
                    }
                }
            }
        } else {
            cd++;
        }
    }


    /**
     * Check if player hits a logical event tile (eventCol, eventRow).
     * Uses player's solidArea in world coordinates vs the event rect in world coordinates.
     */
    public boolean hit(int eventCol, int eventRow) {
        boolean hit = false;

        // Get player's solid area and its default local offset
        Rectangle playerSolid = gp.player.getSolidArea();
        int playerDefaultX = gp.player.getSolidAreaDefaultX();
        int playerDefaultY = gp.player.getSolidAreaDefaultY();

        // Convert player's solid area to world coordinates
        playerSolid.x = gp.player.getWorldX() + playerDefaultX;
        playerSolid.y = gp.player.getWorldY() + playerDefaultY;

        // Place eventRect in world coordinates (centered in tile)
        eventRect.x = (eventCol * gp.tileSize) + (gp.tileSize - eventRect.width) / 2;
        eventRect.y = (eventRow * gp.tileSize) + (gp.tileSize - eventRect.height) / 2;

        if (playerSolid.intersects(eventRect)) {
            hit = true;
        }

        // Save rect for debug drawing
        eventRects.add(new Rectangle(eventRect));

        // Reset to local coordinates
        playerSolid.x = playerDefaultX;
        playerSolid.y = playerDefaultY;
        eventRect.x = eventRectDefaultX;
        eventRect.y = eventRectDefaultY;

        return hit;
    }

    public void damagePit(int gameState){
        gp.gameState = gameState;

        // Let the player handle how to react to pit damage
        gp.player.handlePitDamage();

        cd = 0;

        if (gp.player.getLife() <= 0) {
            gp.gameState = gp.deadState;
        }
    }

    public void teleport(int gameState){
        gp.gameState = gameState;
        gp.currentMap = 1;
        gp.player.teleportTo(100, 100);
    }

    public void drawEventsArea(Graphics2D g2d) {
        // Draw trigger areas (red)
        g2d.setColor(Color.RED);
        int playerWorldX = gp.player.getWorldX();
        int playerWorldY = gp.player.getWorldY();

        for (Rectangle rect : eventRects) {
            int screenX = rect.x - (playerWorldX - gp.player.screenX);
            int screenY = rect.y - (playerWorldY - gp.player.screenY);

            g2d.setColor(Color.RED);
            g2d.drawRect(screenX, screenY, rect.width, rect.height);
            g2d.setColor(new Color(255, 0, 0, 100));
            g2d.fillRect(screenX, screenY, rect.width, rect.height);
        }

        // Draw player's solid area (blue)
        Rectangle playerSolid = gp.player.getSolidArea();
        int playerDefaultX = gp.player.getSolidAreaDefaultX();
        int playerDefaultY = gp.player.getSolidAreaDefaultY();

        // world coordinates of solid area
        int worldSolidX = playerWorldX + playerDefaultX;
        int worldSolidY = playerWorldY + playerDefaultY;

        int solidScreenX = worldSolidX - playerWorldX + gp.player.screenX;
        int solidScreenY = worldSolidY - playerWorldY + gp.player.screenY;

        g2d.setColor(Color.BLUE);
        g2d.drawRect(solidScreenX, solidScreenY, playerSolid.width, playerSolid.height);
        g2d.setColor(new Color(0, 0, 255, 100));
        g2d.fillRect(solidScreenX, solidScreenY, playerSolid.width, playerSolid.height);
    }
}
