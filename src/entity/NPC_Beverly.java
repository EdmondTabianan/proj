package entity;

import main.GamePanel;
import object.OBJ_Key;
import monster.MON_Snake; // Make sure you have a Snake monster class

public class NPC_Beverly extends Entity {

    private static final int PATH_GOAL_COL = 7;
    private static final int PATH_GOAL_ROW = 10;

    // REMOVED: private int questState = 0; - Now inherited from Entity!
    private boolean snakesSpawned = false;
    private boolean keySpawned = false;
    
    // Using inherited variables:
    // this.questState - 0=inactive, 1=quest active, 2=quest complete, 3=post-quest
    // this.questStatus - 0=no marker, 1=show quest marker (!)

    public NPC_Beverly(GamePanel gp) {
        super(gp);

        Direction = "down";
        defaultSpeed = 1;
        speed = defaultSpeed;
        type = type_npc;
        name = "Beverly";
        action = true;
        onPath = true;
        
        // Initialize inherited quest variables
        this.questState = 0;
        this.questStatus = 0;

        getImage();
        
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32; 
    }
    
    public void getImage() {
        up1 = setup("/npc/npc_2_back", gp.TileSize, gp.TileSize);
        up2 = setup("/npc/npc_2_back", gp.TileSize, gp.TileSize);
        down1 = setup("/npc/npc_2_front", gp.TileSize, gp.TileSize);
        down2 = setup("/npc/npc_2_front", gp.TileSize, gp.TileSize);
        left1 = setup("/npc/npc_2_left", gp.TileSize, gp.TileSize);
        left2 = setup("/npc/npc_2_left", gp.TileSize, gp.TileSize);
        right1 = setup("/npc/npc_2_right", gp.TileSize, gp.TileSize);
        right2 = setup("/npc/npc_2_right", gp.TileSize, gp.TileSize);
    }
    
    public void setAction() {
        if (!onPath) {
            speed = 0;
            return;
        }

        int currentCol = (worldX + solidArea.x) / gp.TileSize;
        int currentRow = (worldY + solidArea.y) / gp.TileSize;
        if (currentCol == PATH_GOAL_COL && currentRow == PATH_GOAL_ROW) {
            onPath = false;
            speed = 0;
            return;
        }

        speed = defaultSpeed;
        searchPath(PATH_GOAL_COL, PATH_GOAL_ROW);
        if (!pathFound) {
            speed = 0;
        }
    }
    
    @Override
    public void prepareDialoguePages() {
        // Beverly should only be available after slime quest (progress >= 2)
        
        // Check if snake quest is ready to complete (killCount >= 3)
        if (gp.questProgress == 3 && gp.player != null && gp.player.snakeKillCount >= 3 &&
                gp.player.hasKey == 0 && !keySpawned) {
            // Snake quest complete - reward dialogue
            dialoguePages = new String[] {
                "Outstanding! You've defeated all the snakes!",
                "You're truly a hero!",
                "I've hidden a special SNAKE KEY somewhere in the area.",
                "Find it - it will allow you to sail to new lands.",
                "But the real challenge lies beyond...",
                "Seek the pyramid key for the lost tomb!",
                "May it serve you well on your journey!"
            };
            this.questState = 3;      // Complete state
            this.questStatus = 0;      // Remove marker - quest done
            return;
        }
        
        // Regular dialogue based on GLOBAL questProgress
        switch (gp.questProgress) {
            case 0:
            case 1:
                // Not available yet - waiting for player to finish slime quest
                dialoguePages = new String[] {
                    "I'm not ready to talk yet.",
                    "Go help Vhong with his slime problem first.",
                    "Come back after you've proven yourself!"
                };
                this.questState = 0;
                this.questStatus = 0;
                break;
                
            case 2:
                // First meeting - give snake quest (after slimes done)
                dialoguePages = new String[] {
                    "Ah, Vhong sent you! I'm Beverly.",
                    "Now that you've handled those slimes,",
                    "I have a more dangerous task for you.",
                    "Three venomous snakes are terrorizing this area.",
                    "Defeat them and I'll reward you with the SNAKE KEY!",
                    "This key will allow you to sail across the sea.",
                    "But there's more... the pyramid's lost tomb awaits!"
                };
                // Reset quest counters before the snake hunt and Ding's trial.
                if (gp.player != null) {
                    gp.player.killCount = 0;
                    gp.player.snakeKillCount = 0;
                }
                this.questState = 1;      // Quest active
                this.questStatus = 1;      // Show marker
                break;
                
            case 3:
                // Snake quest in progress
                if (gp.player != null && gp.player.hasKey >= 1) {
                    dialoguePages = new String[] {
                        "You found the Snake Key! Well done.",
                        "Ding's twelve-monster trial is still ahead.",
                        "Return to him when you're ready."
                    };
                } else if (gp.player != null) {
                    if (gp.player.snakeKillCount == 0) {
                        dialoguePages = new String[] {
                            "You haven't killed any snakes yet!",
                            "They're in the passage to the east.",
                            "Be careful - they're much stronger than slimes!",
                            "Defeat all three for the SNAKE KEY.",
                            "Then seek the pyramid key for the lost tomb!"
                        };
                    } else if (gp.player.snakeKillCount < 3) {
                        int remaining = 3 - gp.player.snakeKillCount;
                        dialoguePages = new String[] {
                            "You've defeated " + gp.player.snakeKillCount + " out of 3 snakes.",
                            "You still need to defeat " + remaining + " more.",
                            "Keep hunting! The KEY will be yours!",
                            "Remember - this is just the beginning.",
                            "The pyramid's lost tomb awaits the worthy!"
                        };
                    } else {
                        dialoguePages = new String[] {
                            "The Snake Key is waiting where I hid it.",
                            "Pick it up, then continue your challenge with Ding."
                        };
                    }
                } else {
                    dialoguePages = new String[] {
                        "Defeat the three snakes in the eastern passage!",
                        "The KEY is your reward."
                    };
                }
                this.questState = 1;      // Still active
                this.questStatus = 1;      // Keep marker
                break;
                
            case 4:
                // Snake quest complete - key should be found
                if (gp.player != null && gp.player.hasKey >= 1) {
                    dialoguePages = new String[] {
                        "You found the KEY! That's excellent!",
                        "Ding's trial is complete, and the Pyramid Key is waiting.",
                        "Find it in the northern ruins, then sail to the pyramid.",
                        "Good luck, hero!"
                    };
                } else {
                    dialoguePages = new String[] {
                        "The KEY is hidden somewhere in this area.",
                        "Find it - it will allow you to sail.",
                        "Then seek the pyramid key for the lost tomb!"
                    };
                }
                this.questState = 2;      // Complete
                this.questStatus = 0;      // No marker
                break;
                
            case 5:
                // Final state - game complete (found lost tomb)
                dialoguePages = new String[] {
                    "You found the lost tomb! I knew you could do it!",
                    "From slime hunter to tomb explorer...",
                    "You've become a true legend!",
                    "The ancient treasure is yours!",
                    "Farewell, hero!"
                };
                this.questState = 3;      // Post-quest
                this.questStatus = 0;      // No marker
                break;
                
            default:
                dialoguePages = new String[] {
                    "Keep exploring, adventurer!",
                    "The pyramid's lost tomb awaits!",
                    "Farewell!"
                };
                this.questState = 3;
                this.questStatus = 0;
                break;
        }
        
        // Safety check
        if (dialoguePages == null) {
            dialoguePages = new String[] {"..."};
        }
    }
    
    @Override
    public void speak() {
        facePlayer();
        
        // Only spawn snakes on first meeting at progress 2
        boolean firstSnakeMeeting = (gp.questProgress == 2 && !snakesSpawned);
        
        if (firstSnakeMeeting) {
            spawnSnakes();
            snakesSpawned = true;
            gp.ui.showMessage("Beverly: Defeat 3 snakes in the passage!");
        }
        
        findMyIndex();
        prepareDialoguePages();
        
        if (dialoguePages != null && dialoguePages.length > 0) {
            gp.ui.setDialogue(dialoguePages);
        } else {
            gp.ui.setDialogue(new String[]{"..."});
        }
        
        gp.gameState = gp.dialogueState;
    }
    
    @Override
    public void afterDialogue() {
        // Update GLOBAL quest progress AFTER dialogue finishes
        
        // Case 1: Beverly starts the snake hunt (progress 2 → 3)
        if (gp.questProgress == 2 && snakesSpawned) {
            gp.questProgress = 3;
            
            // Show hint about pyramid
            gp.ui.showMessage("Hint: The pyramid's lost tomb awaits after the snakes!");
            
            // RESET KILL COUNT HERE - Just to be sure it's clean
            if (gp.player != null) {
                gp.player.killCount = 0;
                gp.player.snakeKillCount = 0;
            }
        }
        
        // Give the Snake Key only after the reward dialogue finishes.
        if (gp.questProgress == 3 && gp.player != null && gp.player.snakeKillCount >= 3 &&
                gp.player.hasKey == 0 && !keySpawned) {
            keySpawned = spawnKey(0, 7, 10);
        }
        
        // Update quest marker status
        if (gp.questProgress == 2 || (gp.questProgress == 3 &&
                (gp.player == null || gp.player.hasKey == 0))) {
            this.questStatus = 1; // Show marker when quest is available/active
        } else {
            this.questStatus = 0; // Hide marker otherwise
        }
    }
    
    private void spawnSnakes() {
        int snakeMap = 6;
        
        // Spawn quest snakes in the passage map.
        int[][] snakeLocations = {
            {12, 15},
            {25, 15},
            {12, 7}
        };
        
        int snakesSpawnedCount = 0;
        for (int[] location : snakeLocations) {
            for (int i = 0; i < gp.monster[snakeMap].length; i++) {
                if (gp.monster[snakeMap][i] == null) {
                    MON_Snake snake = new MON_Snake(gp);
                    snake.worldX = gp.TileSize * location[0];
                    snake.worldY = gp.TileSize * location[1];
                    snake.setSpawnPoint(snake.worldX, snake.worldY);
                    gp.monster[snakeMap][i] = snake;
                    snakesSpawnedCount++;
                    break;
                }
            }
        }
        
        // Snakes are spawned directly into the passage map.
    }
    
    private boolean spawnKey(int map, int col, int row) {
        if (keySpawned) return true;
        
        int keyMap = map;
        
        // Spawn key at specified location
        for (int i = 0; i < gp.obj[keyMap].length; i++) {
            if (gp.obj[keyMap][i] == null) {
                gp.obj[keyMap][i] = new OBJ_Key(gp);
                gp.obj[keyMap][i].worldX = gp.TileSize * col;
                gp.obj[keyMap][i].worldY = gp.TileSize * row;
                keySpawned = true;
                gp.ui.showMessage("A Snake Key has appeared!");                return true;
            }
        }
        gp.ui.showMessage("There is no room for the Snake Key to appear.");
        return false;
    }    
    
    @Override
    public void facePlayer() {
        if (gp.player != null) {
            switch (gp.player.Direction) {
                case "up": Direction = "down"; break;
                case "down": Direction = "up"; break;
                case "left": Direction = "right"; break;
                case "right": Direction = "left"; break;
            }
        }
    }
}