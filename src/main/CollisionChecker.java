package main;

import java.awt.Rectangle;

import entity.Entity;

public class CollisionChecker {

    private static final int NO_COLLISION = 999;

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity) {
        Rectangle probe = getMovementProbe(entity);
        if (probe.isEmpty()) {
            return;
        }

        int map = gp.currentMap;
        if (map < 0 || map >= gp.tileM.mapTileNum.length) {
            entity.collisionOn = true;
            return;
        }

        int[][] mapTiles = gp.tileM.mapTileNum[map];
        int worldWidth = mapTiles.length * gp.TileSize;
        int worldHeight = mapTiles[0].length * gp.TileSize;
        if (probe.x < 0 || probe.y < 0 ||
                probe.x + probe.width > worldWidth ||
                probe.y + probe.height > worldHeight) {
            entity.collisionOn = true;
            return;
        }

        int leftCol = probe.x / gp.TileSize;
        int rightCol = (probe.x + probe.width - 1) / gp.TileSize;
        int topRow = probe.y / gp.TileSize;
        int bottomRow = (probe.y + probe.height - 1) / gp.TileSize;

        for (int col = leftCol; col <= rightCol; col++) {
            for (int row = topRow; row <= bottomRow; row++) {
                int tileIndex = mapTiles[col][row];
                if (tileIndex < 0 || tileIndex >= gp.tileM.tile.length ||
                        gp.tileM.tile[tileIndex] == null ||
                        gp.tileM.tile[tileIndex].collision) {
                    entity.collisionOn = true;
                    return;
                }
            }
        }
    }

    public boolean canOccupyPosition(Entity entity, int worldX, int worldY) {
        int map = gp.currentMap;
        if (map < 0 || map >= gp.tileM.mapTileNum.length ||
                gp.tileM.mapTileNum[map] == null || gp.tileM.mapTileNum[map].length == 0) {
            return false;
        }

        Rectangle bounds = new Rectangle(
                worldX + entity.solidArea.x,
                worldY + entity.solidArea.y,
                entity.solidArea.width,
                entity.solidArea.height);
        int[][] mapTiles = gp.tileM.mapTileNum[map];
        int worldWidth = mapTiles.length * gp.TileSize;
        int worldHeight = mapTiles[0].length * gp.TileSize;
        if (bounds.x < 0 || bounds.y < 0 ||
                bounds.x + bounds.width > worldWidth ||
                bounds.y + bounds.height > worldHeight) {
            return false;
        }

        int leftCol = bounds.x / gp.TileSize;
        int rightCol = (bounds.x + bounds.width - 1) / gp.TileSize;
        int topRow = bounds.y / gp.TileSize;
        int bottomRow = (bounds.y + bounds.height - 1) / gp.TileSize;
        for (int col = leftCol; col <= rightCol; col++) {
            for (int row = topRow; row <= bottomRow; row++) {
                int tileIndex = mapTiles[col][row];
                if (tileIndex < 0 || tileIndex >= gp.tileM.tile.length ||
                        gp.tileM.tile[tileIndex] == null ||
                        gp.tileM.tile[tileIndex].collision) {
                    return false;
                }
            }
        }

        if (collidesWithObject(bounds, gp.obj[map]) ||
                collidesWithEntity(bounds, gp.npc[map], entity) ||
                collidesWithEntity(bounds, gp.monster[map], entity) ||
                collidesWithEntity(bounds, gp.iTile[map], entity)) {
            return false;
        }
        return true;
    }

    public int checkObject(Entity entity, boolean player) {
        int map = gp.currentMap;
        if (map < 0 || map >= gp.obj.length || gp.obj[map] == null) {
            return NO_COLLISION;
        }

        Rectangle probe = getMovementProbe(entity);
        if (probe.isEmpty()) {
            return NO_COLLISION;
        }

        int index = NO_COLLISION;
        for (int i = 0; i < gp.obj[map].length; i++) {
            Entity object = gp.obj[map][i];
            if (object == null || !probe.intersects(getBounds(object))) {
                continue;
            }

            if (object.collision) {
                entity.collisionOn = true;
            }
            if (player) {
                index = i;
                break;
            }
        }
        return index;
    }

    public int checkEntity(Entity entity, Entity[][] targets) {
        int map = gp.currentMap;
        if (targets == null || map < 0 || map >= targets.length || targets[map] == null) {
            return NO_COLLISION;
        }

        Rectangle probe = getMovementProbe(entity);
        if (probe.isEmpty()) {
            return NO_COLLISION;
        }

        for (int i = 0; i < targets[map].length; i++) {
            Entity target = targets[map][i];
            if (target != null && target != entity && probe.intersects(getBounds(target))) {
                entity.collisionOn = true;
                return i;
            }
        }
        return NO_COLLISION;
    }

    public int checkEntityOverlap(Entity entity, Entity[][] targets) {
        int map = gp.currentMap;
        if (targets == null || map < 0 || map >= targets.length || targets[map] == null) {
            return NO_COLLISION;
        }

        Rectangle bounds = getBounds(entity);
        for (int i = 0; i < targets[map].length; i++) {
            Entity target = targets[map][i];
            if (target != null && target != entity && bounds.intersects(getBounds(target))) {
                return i;
            }
        }
        return NO_COLLISION;
    }

    public boolean checkPlayer(Entity entity) {
        return gp.player != null &&
                getMovementProbe(entity).intersects(getBounds(gp.player));
    }

    public boolean checkPlayerOverlap(Entity entity) {
        return gp.player != null &&
                getBounds(entity).intersects(getBounds(gp.player));
    }

    private Rectangle getBounds(Entity entity) {
        return new Rectangle(
            entity.worldX + entity.solidArea.x,
            entity.worldY + entity.solidArea.y,
            entity.solidArea.width,
            entity.solidArea.height
        );
    }

    private boolean collidesWithObject(Rectangle bounds, Entity[] objects) {
        if (objects == null) {
            return false;
        }
        for (Entity object : objects) {
            if (object != null && object.collision && bounds.intersects(getBounds(object))) {
                return true;
            }
        }
        return false;
    }

    private boolean collidesWithEntity(Rectangle bounds, Entity[] entities, Entity movingEntity) {
        if (entities == null) {
            return false;
        }
        for (Entity target : entities) {
            if (target != null && target != movingEntity && target.alive && !target.dying &&
                    bounds.intersects(getBounds(target))) {
                return true;
            }
        }
        return false;
    }

    private Rectangle getMovementProbe(Entity entity) {
        Rectangle bounds = getBounds(entity);
        int distance = entity.speed;
        if (distance <= 0) {
            return new Rectangle();
        }

        switch (entity.Direction) {
            case "up":
                return new Rectangle(bounds.x, bounds.y - distance, bounds.width, distance);
            case "down":
                return new Rectangle(bounds.x, bounds.y + bounds.height, bounds.width, distance);
            case "left":
                return new Rectangle(bounds.x - distance, bounds.y, distance, bounds.height);
            case "right":
                return new Rectangle(bounds.x + bounds.width, bounds.y, distance, bounds.height);
            default:
                return new Rectangle();
        }
    }
}
