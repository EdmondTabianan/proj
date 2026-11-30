package entity;

import main.GamePanel;
import object.OBJ_Key;

public class NPC_Ding extends Entity {

    // REMOVED: private int questState = 0; - Now inherited from Entity!
    private int requiredTotalKills = 12;
    private boolean keySpawned = false;
    private boolean questStartPending = false;
    
    // NOTE: Using inherited variables:
    // this.questState - 0=inactive, 1=quest active, 2=quest complete, 3=post-quest
    // this.questStatus - 0=no marker, 1=show quest marker (!)
    // this.questProgress - (unused, but available)

    public NPC_Ding(GamePanel gp) {
        super(gp);
        
        name = "Ding";
        type = type_npc;
        Direction = "down";
        speed = 1;
        
        // Initialize inherited quest variables
        if (gp.questProgress >= 5) {
            this.questState = 3;
            this.questStatus = 0;
        } else if (gp.questProgress >= 4) {
            this.questState = 2;
            this.questStatus = gp.player != null && gp.player.hasKey >= 2 ? 0 : 1;
        } else if (gp.dingTrialStarted) {
            this.questState = 1;
            this.questStatus = 1;
        } else {
            this.questState = 0;
            this.questStatus = 0;
        }
        this.questProgress = 0;    // Reserved for future use
        
        solidArea.x = 8;
        solidArea.y = 16;
        solidArea.width = 32;
        solidArea.height = 38; 
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
    }

    public void getImage() {
        down1 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
        down2 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
        up1 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);   // Add these for
        up2 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
        left1 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize); // better visuals
        left2 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
        right1 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
        right2 = setup("/npc/npc_4_front", gp.TileSize, gp.TileSize);
    }

    @Override
    public void prepareDialoguePages() {
        // Ding should only be available after snake quest (progress >= 3)
        
        // Check if quest is ready to complete
        if (this.questState != 0 && gp.questProgress == 3 && gp.player != null &&
                gp.player.killCount >= requiredTotalKills) {
            // Quest complete - reward dialogue
            dialoguePages = new String[] {
                "Incredible! You've defeated all " + requiredTotalKills + " monsters!",
                "You have proven yourself a true hero!",
                "I've hidden the PYRAMID KEY for you.",
                "It's northwest of these ruins.",
                "Go find it and unlock your destiny!",
                "The ancient door awaits!"
            };
            this.questState = 2;      // Complete state
            this.questStatus = 0;      // Remove marker - quest done
            return;
        }
        
        // Regular dialogue based on GLOBAL questProgress and current state
        if (gp.questProgress < 3) {
            // Not available yet
            dialoguePages = new String[] {
                "...",
                "The warrior meditates in silence.",
                "He doesn't seem ready to talk yet."
            };
            this.questState = 0;
            this.questStatus = 0;
        }
        else if (gp.questProgress == 3) {
            if (this.questState == 0) {
                // First meeting after previous quests
                dialoguePages = new String[] {
                    "Ah, you must be the one Vhong and Beverly mentioned.",
                    "I am Ding, the final challenge.",
                    "You've proven yourself against slimes and snakes.",
                    "Now I have a final test for you.",
                    "Defeat 12 monsters in total to prove your worth.",
                    "Only monsters defeated after this conversation will count."
                };
                questStartPending = true;
            }
            else if (this.questState == 1) {
                int totalKills = getPlayerKills();
                int remaining = requiredTotalKills - totalKills;
                
                if (totalKills < requiredTotalKills) {
                    dialoguePages = new String[] {
                        "You've killed " + totalKills + " out of " + requiredTotalKills + " monsters.",
                        "You still need to defeat " + remaining + " more.",
                        "Keep hunting! You're almost there!"
                    };
                } else {
                    // This case should be caught by the top check, but just in case
                    dialoguePages = new String[] {
                        "You've done it! The key awaits you northwest!",
                        "Go find it and claim your reward!"
                    };
                }
                this.questStatus = 1;      // Keep marker while active
            }
            else if (this.questState == 2) {
                dialoguePages = new String[] {
                    "You are a legend among hunters!",
                    "The ancient door awaits you.",
                    "Remember: the key is northwest of here!",
                    "Go forth and claim your reward!"
                };
                this.questStatus = 0;      // No marker
            }
        }
        else if (gp.questProgress == 4) {
            if (gp.player != null && gp.player.hasKey >= 2) {
                dialoguePages = new String[] {
                    "You found the Pyramid Key!",
                    "The sailor can take you to the ancient pyramid.",
                    "Your final challenge awaits!"
                };
                this.questState = 3;
                this.questStatus = 0;
            } else {
                dialoguePages = new String[] {
                    "The Pyramid Key is hidden northwest of here.",
                    "Find it, then return to the sailor.",
                    "The ancient pyramid awaits!"
                };
                this.questState = 2;
                this.questStatus = 1;
            }
        }
        else if (gp.questProgress >= 5) {
            // Final state - game complete
            dialoguePages = new String[] {
                "You have become a true legend!",
                "The ancient door is open because of you!",
                "Your name will be remembered for generations!",
                "Farewell, champion!"
            };
            this.questState = 3;      // Post-quest
            this.questStatus = 0;      // No marker
        }
        
        // Safety check
        if (dialoguePages == null) {
            dialoguePages = new String[] {"..."};
        }
    }
    
    private int getPlayerKills() {
        return (gp.player != null) ? gp.player.killCount : 0;
    }
    
    @Override
    public void speak() {
        facePlayer();
        findMyIndex();
        prepareDialoguePages();
        
        if (dialoguePages != null && dialoguePages.length > 0) {
            gp.ui.setDialogue(dialoguePages);
        }
        
        gp.gameState = gp.dialogueState;
    }
    
    @Override
    public void afterDialogue() {
        // Update GLOBAL quest progress AFTER dialogue finishes
        
        if (questStartPending && gp.questProgress == 3) {
            if (gp.player != null) {
                gp.player.killCount = 0;
                gp.player.snakeKillCount = 0;
            }
            questState = 1;
            questStatus = 1;
            gp.dingTrialStarted = true;
            questStartPending = false;
            gp.ui.showMessage("Ding's final trial has begun: defeat 12 monsters!");
        }
        
        // The pyramid key is gated behind Beverly's Snake Key so the keys are collected in order.
        if (gp.questProgress == 3 && this.questState == 2 && gp.player != null &&
                gp.player.killCount >= requiredTotalKills && gp.player.hasKey >= 1 && !keySpawned) {
            if (spawnKey(10, 8)) {
                gp.playSE(1); // Play reward sound
                gp.ui.showMessage("Ding has hidden a key northwest of here!");
                gp.questProgress = 4;
            }
        }
        
        // Advance only after the Pyramid Key is picked up.
        if (gp.questProgress == 4 && gp.player != null && gp.player.hasKey >= 2) {
            gp.questProgress = 5;
            gp.ui.showMessage("ALL QUESTS COMPLETE! You are a legend!");
        }
        
        // Update quest marker status
        if (gp.questProgress == 3 && (this.questState == 1 ||
                (this.questState == 2 && (gp.player == null || gp.player.hasKey < 1 || !keySpawned)))) {
            this.questStatus = 1; // Show marker when quest is active
        } else if (gp.questProgress == 4 && gp.player != null && gp.player.hasKey < 2) {
            this.questStatus = 1; // Show marker when waiting for key spawn
        } else {
            this.questStatus = 0; // Hide marker otherwise
        }
    }
    
    private boolean spawnKey(int col, int row) {
        if (keySpawned) return true;
        
        int currentMap = gp.currentMap;

        // For now, spawn on current map
        for (int i = 0; i < gp.obj[currentMap].length; i++) {
            if (gp.obj[currentMap][i] == null) {
                gp.obj[currentMap][i] = new OBJ_Key(gp);
                gp.obj[currentMap][i].worldX = gp.TileSize * col;
                gp.obj[currentMap][i].worldY = gp.TileSize * row;
                keySpawned = true;
                return true;
            }
        }
        gp.ui.showMessage("There is no room for Ding's key to appear.");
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