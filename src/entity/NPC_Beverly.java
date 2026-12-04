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
                "You made it back! All three snakes are defeated.",
                "That took courage and care. Well done.",
                "I hid the Snake Key nearby; find it before you leave this island.",
                "It will open the way to the northern shore.",
                "There, Ding will set you a trial before you can claim the Pyramid Key.",
                "Keep your supplies ready. The pyramid holds dangers of its own."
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
                    "Welcome, traveler. I'm Beverly, an adviser to those crossing the desert.",
                    "Before I send you into danger, help Vhong with the slimes troubling the village.",
                    "The passage beyond is no place for an unprepared hunter.",
                    "Come back after the village is safe, and I'll tell you what lies ahead."
                };
                this.questState = 0;
                this.questStatus = 0;
                break;
                
            case 2:
                // First meeting - give snake quest (after slimes done)
                dialoguePages = new String[] {
                    "Vhong sent you? Then welcome. I'm Beverly.",
                    "The eastern passage is dangerous; three venomous snakes guard the route.",
                    "Watch their movements, keep your distance, and carry healing supplies.",
                    "Defeat all three, and I'll tell you where to find the Snake Key.",
                    "That key will let you sail to the northern shore.",
                    "Ding's trial comes next. The Pyramid Key—and the lost tomb—lie beyond it."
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
                        "You found the Snake Key. Well done, hunter.",
                        "Ding is waiting in the northern ruins with a trial of his own.",
                        "Speak with him when you're ready, and remember what I told you about staying prepared."
                    };
                } else if (gp.player != null) {
                    if (gp.player.snakeKillCount == 0) {
                        dialoguePages = new String[] {
                            "You haven't found a snake yet.",
                            "They guard the eastern passage. Move carefully; they are more dangerous than the slimes.",
                            "Defeat all three, then return to me for the Snake Key's location.",
                            "After that, seek Ding in the northern ruins."
                        };
                    } else if (gp.player.snakeKillCount < 3) {
                        int remaining = 3 - gp.player.snakeKillCount;
                        dialoguePages = new String[] {
                            "You've defeated " + gp.player.snakeKillCount + " of the 3 snakes.",
                            remaining + " more still guard the passage.",
                            "Stay alert and use your supplies wisely. The Snake Key will be yours when the route is clear."
                        };
                    } else {
                        dialoguePages = new String[] {
                            "You have driven off all three snakes.",
                            "The Snake Key is hidden nearby. Find it, then sail to the northern shore.",
                            "Ding will test you there before the Pyramid Key can be claimed."
                        };
                    }
                } else {
                    dialoguePages = new String[] {
                        "Three snakes still guard the eastern passage.",
                        "Defeat them, return to me, and I'll direct you to the Snake Key."
                    };
                }
                this.questState = 1;      // Still active
                this.questStatus = 1;      // Keep marker
                break;
                
            case 4:
                // Snake quest complete - key should be found
                if (gp.player != null && gp.player.hasKey >= 1) {
                    dialoguePages = new String[] {
                        "You have the Snake Key. Excellent work.",
                        "Ding's trial is complete, and the Pyramid Key is hidden in the northern ruins.",
                        "Find it, then return to the sailor. The pyramid is your next destination."
                    };
                } else {
                    dialoguePages = new String[] {
                        "The Snake Key is hidden nearby. Find it before you sail.",
                        "Then travel to the northern ruins and complete Ding's trial."
                    };
                }
                this.questState = 2;      // Complete
                this.questStatus = 0;      // No marker
                break;
                
            case 5:
                // Final state - game complete (found lost tomb)
                dialoguePages = new String[] {
                    "You found the lost tomb. I knew you could do it!",
                    "From desert hunter to tomb explorer—you have become a legend.",
                    "May your next journey be just as courageous. Farewell!"
                };
                this.questState = 3;      // Post-quest
                this.questStatus = 0;      // No marker
                break;
                
            default:
                dialoguePages = new String[] {
                    "Keep exploring, adventurer.",
                    "The Pyramid Key and the lost tomb still await the worthy.",
                    "Travel safely."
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