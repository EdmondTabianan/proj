package main;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Comparator;

import entity.Entity;

public class GameRenderer {

    private final GamePanel gp;

    public GameRenderer(GamePanel gp) {
        this.gp = gp;
    }

    public void draw(Graphics2D g2) {
        if (g2 == null) {
            return;
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        try {
            if (gp.loadingManager != null && gp.loadingManager.isLoading()) {
                gp.ui.drawLoadingScreen(g2);
            } else if (gp.gameState == gp.loadingState) {
                gp.ui.drawLoadingScreen(g2);
            } else if (gp.gameState == gp.titleState) {
                gp.ui.draw(g2);
            } else if (gp.gameState == gp.endingState) {
                gp.endingManager.draw(g2);
            } else if (isWorldRenderState()) {
                drawWorld(g2);
            } else {
                drawFallback(g2);
            }
        } catch (RuntimeException | Error e) {
            e.printStackTrace();
            drawFallback(g2);
        }
    }

    private boolean isWorldRenderState() {
        return gp.gameState == gp.playState
                || gp.gameState == gp.pauseState
                || gp.gameState == gp.dialogueState
                || gp.gameState == gp.characterState
                || gp.gameState == gp.optionsState
                || gp.gameState == gp.gameOverState
                || gp.gameState == gp.transitionState
                || gp.gameState == gp.tradeState
                || gp.gameState == gp.questState
                || gp.gameState == gp.cutsceneState
                || gp.gameState == gp.sleepState;
    }

    private void drawWorld(Graphics2D g2) {
        if (gp.player == null) {
            gp.ui.draw(g2);
            return;
        }

        gp.ui.updateDialogueAnimation();
        gp.tileM.draw(g2);

        drawInteractiveTiles(g2);

        ArrayList<Entity> entities = new ArrayList<>();
        addEntity(entities, gp.player);
        addArray(entities, gp.npc[gp.currentMap]);
        addArray(entities, gp.obj[gp.currentMap]);
        addArray(entities, gp.monster[gp.currentMap]);
        addArray(entities, gp.projectile[gp.currentMap]);

        entities.sort(Comparator.comparingInt(entity -> entity.worldY));
        for (Entity entity : entities) {
            try {
                entity.draw(g2);
            } catch (RuntimeException | Error e) {
                System.err.println("Unable to render entity: " + entity.name);
            }
        }

        gp.csManager.draw(g2);
        gp.ui.draw(g2);
    }

    private void drawInteractiveTiles(Graphics2D g2) {
        if (gp.iTile[gp.currentMap] == null) {
            return;
        }
        for (tile_interactive.InteractiveTile tile : gp.iTile[gp.currentMap]) {
            if (tile != null) {
                try {
                    tile.draw(g2);
                } catch (RuntimeException | Error e) {
                    System.err.println("Unable to render interactive tile.");
                }
            }
        }
    }

    private void addArray(ArrayList<Entity> entities, Entity[] array) {
        if (array == null) {
            return;
        }
        for (Entity entity : array) {
            addEntity(entities, entity);
        }
    }

    private void addEntity(ArrayList<Entity> entities, Entity entity) {
        if (entity != null) {
            entities.add(entity);
        }
    }

    private void drawFallback(Graphics2D g2) {
        g2.setColor(java.awt.Color.BLACK);
        g2.fillRect(0, 0, gp.ScreenWidth, gp.ScreenHeight);
        if (gp.ui != null) {
            gp.ui.drawLoadingScreen(g2);
        }
    }
}
