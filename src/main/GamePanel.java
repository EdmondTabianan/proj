package main;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import javax.swing.JPanel;

import ai.PathFinder;
import data.Progress;
import data.SaveLoad;
import entity.Entity;
import entity.NPC_blueboy;
import entity.Player;
import monster.MON_anubis;
import object.OBJ_IronDoor;
import tile.TileManager;
import tile_interactive.InteractiveTile;
import main.CutsceneManager;

public class GamePanel extends JPanel implements Runnable {
    final int OriginalTileSize = 16; // 16x16 tile
    final int Scale = 3;

    public final int TileSize = OriginalTileSize * Scale; // 48x48 tile
    public final int MaxScreenCol = 18;
    public final int MaxScreenRow = 12;
    public final int ScreenWidth = TileSize * MaxScreenCol; // 864 pixels
    public final int ScreenHeight = TileSize * MaxScreenRow; // 576 pixels

    // World settings
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;
    public final int maxMap = 10;
    public int currentMap = 0;
    public int mapNum;
    
    //FPS
    int FPS = 60;

    public TileManager tileM = new TileManager(this);
    public KeyHandler keyH = new KeyHandler(this);
    public Sound music = new Sound();
    public Sound se = new Sound();
    public CollisionChecker cChecker = new CollisionChecker(this); 
    public AssetSetter aSetter = new AssetSetter(this);
    public UI ui = new UI(this);
    public eventHandler eHandler = new eventHandler(this);
    public Config config = new Config(this);
    public PathFinder pFinder = new PathFinder(this);
    public SaveLoad saveLoad = new SaveLoad(this);
    public CutsceneManager csManager = new CutsceneManager(this);
    public LoadingManager loadingManager;
    public GameRenderer gameRenderer = new GameRenderer(this);
    Thread gameThread;

    // npc Direction
    public String npcDirection = "";

    // Entity and Object
    public Player player;
    public NPC_blueboy npc_blueboy;
    public Entity obj[][] = new Entity[maxMap][20];
    public Entity npc[][] = new Entity[maxMap][10];
    public Entity monster[][] = new Entity[maxMap][100];
    public InteractiveTile iTile[][] = new InteractiveTile[maxMap][50];
    public Entity projectile[][] = new Entity[maxMap][20];
    ArrayList<Entity> entityList = new ArrayList<>();
    public boolean questSlimesSpawned = false;
    public boolean tabletSpawned = false;
    public boolean tabletCollected = false;
    public boolean axeSpawned = false;
    public EndingManager endingManager;

    // GAME STATE
    public int gameState;
    public final static int titleState = 0;
    public final static int playState = 1;
    public final static int pauseState = 2;
    public final static int dialogueState = 3;
    public final int characterState = 4;
    public final int optionsState = 5;
    public final int loadingState = 6;
    public final int gameOverState = 7;
    public final int transitionState = 8;
    public final int tradeState = 9;
    public final int questState = 10;
    public final int cutsceneState = 11;
    public final int sleepState = 12;
    public final int endingState = 13;

    // others 
    public boolean bossBattleOn = false;

    public int questProgress = 0; // Track quest progress
    public boolean dingTrialStarted = false;

    public int monsterRespawnCounter = 0;
    private boolean loadingStarted = false;
    private boolean loadingComplete = false;

    public GamePanel() {
        this.setPreferredSize(new Dimension(ScreenWidth, ScreenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        loadingManager = new LoadingManager(this);
        endingManager = new EndingManager(this);
        gameState = loadingState;
    }


    public void setupGame() {
        
        if (aSetter != null) {
            aSetter.clearMapAssets(currentMap);
            aSetter.setObject(currentMap);
            aSetter.setNPC(currentMap);
            aSetter.setMonster(currentMap);
            aSetter.setInteractiveTile(currentMap);
        }
        
    }
    public void resetGame(boolean restart) {
        if (restart == true) {
            // Full game reset (when quitting to title)
            player.setDefaultValues();
            player.resetLifeAndMana();
            removeTempEntity(); // Remove temporary entities like boss doors
            bossBattleOn = false;
            Progress.anubisBossDeafeated = false;
            questProgress = 0; // Reset quest progress
            dingTrialStarted = false;
            questSlimesSpawned = false;
            tabletSpawned = false;
            tabletCollected = false;
            axeSpawned = false;
            
            // Reset all assets
            aSetter.resetAllPickedUpItems();
            aSetter.clearMapAssets(currentMap);
            aSetter.setObject(currentMap);
            aSetter.setNPC(currentMap);
            aSetter.setMonster(currentMap);
            aSetter.setInteractiveTile(currentMap);
            
            // Reset ending state if needed
            if (gameState == endingState) {
                gameState = titleState;
            }
            
        } else {
            // Just retry from game over - keep items and progress
            player.respawnAtMapEntrance(currentMap); // Respawn at safe location
            player.resetLifeAndMana(); // Just restore health/mana
            eHandler.lockCurrentTile();
            if (currentMap == 5) {
                resetAnubisEncounter();
            }
        }
    }

    private void resetAnubisEncounter() {
        int bossSlot = -1;
        for (int i = 0; i < monster[5].length; i++) {
            if (monster[5][i] instanceof MON_anubis) {
                bossSlot = i;
                break;
            }
        }
        if (bossSlot == -1) {
            for (int i = 0; i < monster[5].length; i++) {
                if (monster[5][i] == null) {
                    bossSlot = i;
                    break;
                }
            }
        }
        if (bossSlot == -1) {
            throw new IllegalStateException("No available monster slot to reset Anubis.");
        }

        MON_anubis anubis = new MON_anubis(this);
        anubis.worldX = TileSize * 23;
        anubis.worldY = TileSize * 20;
        monster[5][bossSlot] = anubis;

        for (int i = 0; i < obj[5].length; i++) {
            Entity object = obj[5][i];
            if (object != null && object.temp && OBJ_IronDoor.objName.equals(object.name)) {
                obj[5][i] = null;
            }
        }

        Progress.anubisBossDeafeated = false;
        bossBattleOn = false;
        csManager.sceneNum = csManager.NA;
        csManager.scenePhase = 0;
        player.drawing = true;
        ui.npc = null;
    }

    public void startGameThread() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void run() {
        long frameDurationNanos = 1000000000L / FPS;

        // Start loading ONLY ONCE
        if (!loadingStarted) {
            loadingStarted = true;
            gameState = loadingState; // Keep in loading state
            
            // Start loading in a separate thread
            Thread loadingStarter = new Thread(() -> {
                try {
                    Thread.sleep(100); // Give everything time to initialize
                    loadingManager.startLoading();
                    loadingComplete = true; // Mark loading as complete
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
            loadingStarter.start();
        }

        while (gameThread != null) {
            long frameStart = System.nanoTime();
            update();
            repaint();

            long remainingNanos = frameDurationNanos - (System.nanoTime() - frameStart);
            if (remainingNanos > 0) {
                try {
                    long sleepMillis = remainingNanos / 1000000L;
                    int sleepNanos = (int)(remainingNanos % 1000000L);
                    Thread.sleep(sleepMillis, sleepNanos);
                } catch (InterruptedException e) {
                    gameThread = null;
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void update() {
        // Don't update game logic while loading
        if (loadingManager != null && loadingManager.isLoading()) {
            return;
        }
    
        if (gameState == loadingState && loadingComplete && loadingManager != null && !loadingManager.isLoading()) {
            gameState = titleState; // Now show title screen
            return;
        }
    
        if (gameState == playState) {
            // Player - only update if player exists
            if (player != null) {
                player.update();
            }
            
            // NPC
            if (npc[currentMap] != null) {
                for(int i = 0; i < npc[1].length; i++) {
                    if(npc[currentMap][i] != null) {
                        npc[currentMap][i].update();
                    }
                }
            }
            
            // Monsters
            if (monster[currentMap] != null) {
                for (int i = 0; i < monster[1].length; i++) {
                    if(monster[currentMap][i] != null) {
                        if(monster[currentMap][i].alive == true && monster[currentMap][i].dying == false) {
                            monster[currentMap][i].update();
                        } 
                        if(monster[currentMap][i].alive == false) {
                            monster[currentMap][i].checkDrop();
                            monster[currentMap][i] = null;
                        }
                    }
                }
            }
            
            // Projectiles
            if (projectile[currentMap] != null) {
                for (int i = 0; i < projectile[1].length; i++) {
                    if(projectile[currentMap][i] != null) {
                        if(projectile[currentMap][i].alive == true) {
                            projectile[currentMap][i].update();
                        } 
                        if(projectile[currentMap][i].alive == false) {
                            projectile[currentMap][i] = null;
                        }
                    }
                }
            }
            
            // Interactive Tiles
            if (iTile[currentMap] != null) {
                for (int i = 0; i < iTile[1].length; i++) {
                    if(iTile[currentMap][i] != null) {
                        iTile[currentMap][i].update();
                    }
                }
            }
        }
        
        else if (gameState == transitionState) {
            return;
        }
       
        if (gameState == pauseState) {}
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (g instanceof Graphics2D) {
            gameRenderer.draw((Graphics2D) g);
        }
    }

    public void playMusic(int i) {
        if (loadingManager != null && !loadingManager.isLoading()) {
            music.stop();
            music.setFile(i);
            music.loop();
        }
    }

    public void stopMusic() {
        music.stop();
    }

    public void playSE(int i) {
        if (loadingManager != null && !loadingManager.isLoading()) {
            se.setFile(i);
            se.play();
        }
    }
    public void removeTempEntity() {
        for(int i = 0; i < obj[1].length; i++) {
            if (obj[mapNum][i] != null && obj[mapNum][i].temp == true) {
                obj[mapNum][i] = null;
            }
        }
    }
}