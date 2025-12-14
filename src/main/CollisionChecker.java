package main;

import Characters.Entity;
import java.util.ArrayList;

public class CollisionChecker {
    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    // ============================
    // TILE COLLISION
    // ============================
    public void checkTile(Entity entity) {

        // Local aliases for readability
        int worldX = entity.getWorldX();
        int worldY = entity.getWorldY();
        int jmp    = entity.getJmp();
        int spd    = entity.getSpd();

        var solid  = entity.getSolidArea();

        int entityLeftWorldX   = worldX + solid.x;
        int entityRightWorldX  = worldX + solid.x + solid.width;
        int entityTopWorldY    = worldY + solid.y;
        int entityBottomWorldY = worldY + solid.y + solid.height;

        int entityLeftCol   = entityLeftWorldX  / gp.tileSize;
        int entityRightCol  = entityRightWorldX / gp.tileSize;
        int entityTopRow    = entityTopWorldY   / gp.tileSize;
        int entityBottomRow = entityBottomWorldY / gp.tileSize;

        boolean onGround = false;
        int tileNum1, tileNum2;

        // ===== FALLING DOWN CHECK =====
        // Weird check: original code used !"a".equals(keyPressed) – preserving it
        if (!"a".equals(entity.getKeyPressed())) {

            entityBottomRow = (entityBottomWorldY + jmp + 1) / gp.tileSize;

            if (isWithinBounds(entityLeftCol, entityBottomRow)
                    && isWithinBounds(entityRightCol, entityBottomRow)) {

                tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityBottomRow];
                tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityBottomRow];

                if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                    onGround = true;
                    jmp = 0;
                    worldY = entityBottomRow * gp.tileSize - solid.y - solid.height - 1;
                } else {
                    // secondary check (half jmp)
                    entityBottomRow = (entityBottomWorldY + (jmp / 2)) / gp.tileSize;
                    if (isWithinBounds(entityLeftCol, entityBottomRow)
                            && isWithinBounds(entityRightCol, entityBottomRow)) {

                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityBottomRow];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityBottomRow];

                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            onGround = true;
                            jmp = 0;
                            worldY = entityBottomRow * gp.tileSize - solid.y - solid.height - 1;
                        }
                    }
                }
            }
        }

        // Update grounded + Y/jump
        entity.setGrounded(onGround);
        entity.setWorldY(worldY);
        entity.setJmp(jmp);

        // ============================
        // SIDE & CEILING COLLISION
        // ============================

        // 1) MoveDirection-based collisions (for enemies etc.)
        int moveDir = entity.getMoveDirection();
        switch (moveDir) {
            case -1: // moving left
                // Head bump (ceiling) while moving left
                if (isWithinBounds(entityRightCol, (entityTopWorldY - jmp + 1) / gp.tileSize)) {
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][(entityTopWorldY - 5) / gp.tileSize];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][(entityTopWorldY - 5) / gp.tileSize];
                    if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                        entity.collisionON = true;
                        entity.setJmp(5);
                        entity.setGrounded(false);
                    }
                }
                // Left wall collision
                if (isWithinBounds((entityLeftWorldX - spd) / gp.tileSize, entityTopRow)) {
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][(entityLeftWorldX - 5) / gp.tileSize][entityTopRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][(entityLeftWorldX - 5) / gp.tileSize][entityTopRow];
                    if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                        entity.collisionON = true;
                        entity.setWorldX(entity.getWorldX() + 1);
                        entity.setMoveDirection(-moveDir);
                    }
                }
                break;

            case 1: // moving right
                // Head bump while moving right
                entityTopRow = (entityTopWorldY - jmp + 1) / gp.tileSize;
                if (isWithinBounds(entityLeftCol, entityTopRow) && isWithinBounds(entityRightCol, entityTopRow)) {
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][(entityTopWorldY - 5) / gp.tileSize];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][(entityTopWorldY - 5) / gp.tileSize];
                    if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                        entity.collisionON = true;
                        entity.setJmp(5);
                        entity.setGrounded(false);
                    }
                }
                // Right wall collision
                if (isWithinBounds((entityRightWorldX + spd + 1) / gp.tileSize, entityTopRow)) {
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][(entityRightWorldX + 5) / gp.tileSize][entityTopRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][(entityRightWorldX + 5) / gp.tileSize][entityTopRow];
                    if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                        entity.collisionON = true;
                        entity.setWorldX(entity.getWorldX() - 1);
                        entity.setMoveDirection(-moveDir);
                    }
                }
                break;
        }

        // 2) Player-like movement based on keyPressed
        if (moveDir == 0) {
            String key = entity.getKeyPressed();
            switch (key) {
                case "up": {
                    entityTopRow = (entityTopWorldY + jmp + 1) / gp.tileSize;
                    if (isWithinBounds(entityLeftCol, entityTopRow) && isWithinBounds(entityRightCol, entityTopRow)) {
                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityTopRow];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityTopRow];
                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            entity.collisionON = true;
                            entity.setJmp(10);
                            entity.setGrounded(false);
                        }
                    }
                    break;
                }

                case "left": {
                    // Ceiling when going left
                    if (isWithinBounds(entityRightCol, (entityTopWorldY - jmp + 1) / gp.tileSize)) {
                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][(entityTopWorldY - 5) / gp.tileSize];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][(entityTopWorldY - 5) / gp.tileSize];
                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            entity.collisionON = true;
                            entity.setJmp(5);
                            entity.setGrounded(false);
                        }
                    }
                    // Left wall
                    if (isWithinBounds((entityLeftWorldX - 5) / gp.tileSize, entityTopRow)) {
                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][(entityLeftWorldX - 5) / gp.tileSize][entityTopRow];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][(entityLeftWorldX - 5) / gp.tileSize][entityTopRow];
                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            entity.collisionON = true;
                            entity.setWorldX(entity.getWorldX() + 1);
                        }
                    }
                    break;
                }

                case "right": {
                    entityTopRow = (entityTopWorldY - jmp + 1) / gp.tileSize;
                    // Ceiling when going right
                    if (isWithinBounds(entityLeftCol, entityTopRow) && isWithinBounds(entityRightCol, entityTopRow)) {
                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][(entityTopWorldY - 5) / gp.tileSize];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][(entityTopWorldY - 5) / gp.tileSize];
                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            entity.collisionON = true;
                            entity.setJmp(5);
                            entity.setGrounded(false);
                        }
                    }
                    // Right wall
                    if (isWithinBounds((entityRightWorldX + spd + 1) / gp.tileSize, entityTopRow)) {
                        tileNum1 = gp.tileM.mapTileNum[gp.currentMap][(entityRightWorldX + 5) / gp.tileSize][entityTopRow];
                        tileNum2 = gp.tileM.mapTileNum[gp.currentMap][(entityRightWorldX + 5) / gp.tileSize][entityTopRow];
                        if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                            entity.collisionON = true;
                            entity.setWorldX(entity.getWorldX() - 1);
                        }
                    }
                    break;
                }
            }
        }
    }

    private boolean isWithinBounds(int col, int row) {
        // fixed: use actual world dimensions
        return col >= 0 && col < gp.maxWorldCol &&
                row >= 0 && row < gp.maxWorldRow;
    }

    // ============================
    // OBJECT COLLISION
    // ============================
    public int checkObject(Entity entity, boolean player) {
        int index = 999;

        var entitySolid = entity.getSolidArea();
        int entityDefaultX = entity.getSolidAreaDefaultX();
        int entityDefaultY = entity.getSolidAreaDefaultY();

        int worldX = entity.getWorldX();
        int worldY = entity.getWorldY();

        for (int i = 0; i < gp.obj[gp.currentMap].length; i++) {
            if (gp.obj[gp.currentMap][i] == null) continue;

            var obj = gp.obj[gp.currentMap][i];

            // Save object default solid area
            int objDefaultX = obj.getSolidAreaDefaultX();
            int objDefaultY = obj.getSolidAreaDefaultY();

            // 1) Position solid areas in world coordinates
            entitySolid.x = worldX + entitySolid.x;
            entitySolid.y = worldY + entitySolid.y;

            obj.getSolidArea().x = obj.getWorldX() + obj.getSolidArea().x - 28;
            obj.getSolidArea().y = obj.getWorldY() + obj.getSolidArea().y - 50;

            String key = entity.getKeyPressed();
            int spd     = entity.getSpd();
            int jmp     = entity.getJmp();

            // 2) Predictive collision by direction
            switch (key) {
                case "right":
                    entitySolid.x += spd + 5;
                    if (entitySolid.intersects(obj.getSolidArea())) {
                        if (obj.isCollision()) {
                            entity.collisionON = true;
                        }
                        if (player) index = i;
                    }
                    break;

                case "left":
                    entitySolid.x -= spd + 5;
                    if (entitySolid.intersects(obj.getSolidArea())) {
                        if (obj.isCollision()) {
                            entity.collisionON = true;
                        }
                        if (player) index = i;
                    }
                    break;

                case "up":
                    entitySolid.x -= spd;
                    entitySolid.y += jmp;
                    if (entitySolid.intersects(obj.getSolidArea())) {
                        if (obj.isCollision()) {
                            entity.collisionON = true;
                        }
                        if (player) index = i;
                    }
                    break;
            }

            // 3) Check landing on top of object
            entitySolid.y += jmp + 5;
            if (entitySolid.intersects(obj.getSolidArea()) && jmp > 0) {
                if (obj.isCollision() && !entity.isGrounded()) {
                    entity.collisionON = false;
                    entity.setJmp(0);
                    entity.setGrounded(true);

                    String action = entity.getAction();
                    if ("jl".equals(action)) {
                        entity.setAction("l");
                    } else if ("jr".equals(action)) {
                        entity.setAction("r");
                    }
                }
                if (player) index = i;
            }

            // 4) Reset solidAreas back to local coordinates
            entitySolid.x = entityDefaultX;
            entitySolid.y = entityDefaultY;

            obj.getSolidArea().x = objDefaultX;
            obj.getSolidArea().y = objDefaultY;
        }

        return index;
    }

    // ============================
    // ENTITY vs ENTITY COLLISION
    // ============================
    public int checkEntity(Entity entity, ArrayList<ArrayList<Entity>> targets) {
        int index = 999;

        if (targets == null || targets.isEmpty() ||
                targets.get(gp.currentMap) == null ||
                targets.get(gp.currentMap).isEmpty()) {
            return index;
        }

        var entitySolid = entity.getSolidArea();
        int entityDefaultX = entitySolid.x;
        int entityDefaultY = entitySolid.y;

        for (int i = 0; i < targets.get(gp.currentMap).size(); i++) {

            Entity target = targets.get(gp.currentMap).get(i);
            if (target == null) continue;

            var targetSolid = target.getSolidArea();
            int targetDefaultX = targetSolid.x;
            int targetDefaultY = targetSolid.y;

            // Convert to world coordinates
            entitySolid.x = entity.getWorldX() + entitySolid.x;
            entitySolid.y = entity.getWorldY() + entitySolid.y;

            targetSolid.x = target.getWorldX() + targetSolid.x;
            targetSolid.y = target.getWorldY() + targetSolid.y;

            String key = entity.getKeyPressed();
            int spd    = entity.getSpd();

            switch (key) {
                case "right":
                    entitySolid.x += spd;
                    if (entitySolid.intersects(targetSolid)) {
                        entity.collisionON = true;
                        index = i;
                    }
                    break;
                case "left":
                    entitySolid.x -= spd;
                    if (entitySolid.intersects(targetSolid)) {
                        entity.collisionON = true;
                        index = i;
                    }
                    break;
                case "up":
                    entitySolid.y -= spd;
                    if (entitySolid.intersects(targetSolid)) {
                        entity.collisionON = true;
                        index = i;
                    }
                    break;
                case "down":
                    entitySolid.y += spd;
                    if (entitySolid.intersects(targetSolid)) {
                        entity.collisionON = true;
                        index = i;
                    }
                    break;
            }

            // Reset local coordinates
            entitySolid.x = entityDefaultX;
            entitySolid.y = entityDefaultY;
            targetSolid.x = targetDefaultX;
            targetSolid.y = targetDefaultY;
        }
        return index;
    }

    // ============================
    // ATTACK HITBOX vs ENTITY
    // ============================
    public int checkEntityHit(Entity entity, ArrayList<ArrayList<Entity>> targets) {
        int index = 999;

        if (targets == null || targets.isEmpty() ||
                targets.get(gp.currentMap) == null ||
                targets.get(gp.currentMap).isEmpty()) {
            return index;
        }

        var attackArea = entity.getAttackArea();
        int attackDefaultX = attackArea.x;
        int attackDefaultY = attackArea.y;

        for (int i = 0; i < targets.get(gp.currentMap).size(); i++) {

            Entity target = targets.get(gp.currentMap).get(i);
            if (target == null) continue;

            var targetSolid = target.getSolidArea();
            int targetDefaultX = targetSolid.x;
            int targetDefaultY = targetSolid.y;

            // Place in world coordinates
            attackArea.x = entity.getWorldX() + attackArea.x;
            attackArea.y = entity.getWorldY() + attackArea.y;

            targetSolid.x = target.getWorldX() + targetSolid.x;
            targetSolid.y = target.getWorldY() + targetSolid.y;

            if (attackArea.intersects(targetSolid)) {
                entity.collisionON = true;
                index = i;
            }

            // Reset
            attackArea.x = attackDefaultX;
            attackArea.y = attackDefaultY;
            targetSolid.x = targetDefaultX;
            targetSolid.y = targetDefaultY;
        }
        return index;
    }
}
