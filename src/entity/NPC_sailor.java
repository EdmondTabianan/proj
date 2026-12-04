package entity;

import java.util.Random;

import main.GamePanel;
import object.OBJ_tablet;

public class NPC_sailor extends Entity {

    private boolean keySpawned = false;
    
    // questState: 0=not started, 1=waiting for key, 2=has key, 3=returned from sailing
    // questStatus: 0=no marker, 1=show quest marker (!) when ready to sail

    public NPC_sailor(GamePanel gp) {
        super(gp);

        Direction = "down";
        speed = 1;
        type = type_npc;
        name = "Sailor";

        // Initialize inherited quest variables
        this.questState = 0;      // Not started
        this.questStatus = 0;      // No marker initially
        this.questProgress = 0;    // Reserved for future use

        getImage();
        
        // Initialize dialogues array
        dialogues = new String[10][10];

        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 38; 
    }
    
    public void getImage() {
        up1 = setup("/npc/npc_3_back", gp.TileSize, gp.TileSize);
        up2 = setup("/npc/npc_3_back", gp.TileSize, gp.TileSize);
        down1 = setup("/npc/npc_3_front", gp.TileSize, gp.TileSize);
        down2 = setup("/npc/npc_3_front", gp.TileSize, gp.TileSize);
        left1 = setup("/npc/npc_3_left", gp.TileSize, gp.TileSize);
        left2 = setup("/npc/npc_3_left", gp.TileSize, gp.TileSize);
        right1 = setup("/npc/npc_3_right", gp.TileSize, gp.TileSize);
        right2 = setup("/npc/npc_3_right", gp.TileSize, gp.TileSize);


    }
    
    public void setAction(){
        if (onPath == true) {
            int goalCol = 7;
            int goalRow = 10;
            searchPath(goalCol, goalRow);
        } 
        else {
            actionLockCounter++;

            if (collisionOn == true) {
                Random random = new Random();
                int i = random.nextInt(4);

                switch (i) {
                    case 0: Direction = "up"; break;
                    case 1: Direction = "down"; break;
                    case 2: Direction = "left"; break;
                    case 3: Direction = "right"; break;
                }
                collisionOn = false;
                actionLockCounter = 0;
                return;
            }

            if(actionLockCounter == 120) {
                Random random = new Random();
                int i = random.nextInt(100) + 1;
                
                if (i <= 25) {
                    Direction = "up";
                } else if (i <= 50) {
                    Direction = "down";
                } else if (i <= 75) {
                    Direction = "left";
                } else {
                    Direction = "right";
                }
                actionLockCounter = 0;
            }
        }
    }
    
    /**
     * Get dialogue based on current game state
     * Called from transport() method
     */
    public String[] getShipDialogue() {
        updateQuestState();
        
        // Case 1: GREETINGS - First time meeting (questProgress 0)
        if (gp.questProgress == 0) {
            return new String[] {
                "Ahoy, traveler! Welcome to the First Island.",
                "The desert paths have grown dangerous, and the eastern passage is sealed.",
                "Vhong, the village elder, knows how to set things right.",
                "Speak with him before you think about sailing farther.",
                "I'll be here when you've earned the Snake Key."
            };
        }
        // Case 2: HAS SNAKE KEY (hasKey == 1) - Can sail to pyramid area
        else if (gp.player != null && gp.player.hasKey == 1 && gp.questProgress != 4) {
            this.questState = 2; // Mark as ready to sail
            this.questStatus = 1; // Show marker
            
            if (gp.currentMap == 0) {
                return new String[] {
                    "You found the Snake Key. That proves you are ready for the crossing.",
                    "I can take you to the northern shore, where the old ruins stand.",
                    "Ding's trial lies ahead. The Pyramid Key is needed before you can reach the pyramid.",
                    "Are you ready to sail?"
                };
            } else {
                return new String[] {
                    "Welcome back to the northern shore, traveler.",
                    "Have you completed Ding's trial and found the Pyramid Key?",
                    "When you are ready, I can take you back to the First Island."
                };
            }
        }
        // Case 3: HAS PYRAMID KEY (hasKey == 2) - FINAL QUEST - Can enter pyramid
        else if (gp.player != null && gp.player.hasKey == 2 && gp.questProgress < 5) {
            this.questState = 2;
            this.questStatus = 1;
            
            if (gp.currentMap == 0) {
                return new String[] {
                    "You have the Pyramid Key. The crossing to the pyramid is yours.",
                    "An ancient guardian waits within, and the lost tomb lies beyond.",
                    "Are you ready to set sail?"
                };
            } else if (gp.currentMap == 2) {
                return new String[] {
                    "Welcome back to the pyramid, champion.",
                    "The guardian waits deeper within. Keep the key close.",
                    "I can take you back to the First Island when you are ready."
                };
            } else {
                return new String[] {
                    "The northern ruins are behind you; the pyramid lies beyond the sea.",
                    "Keep the Pyramid Key safe, and prepare for the guardian."
                };
            }
        }
        // Case 4: AFTER BOSS DEFEAT - Game complete (questProgress >= 5)
        else if (gp.questProgress >= 5) {
            return new String[] {
                "You did it. The ancient guardian has fallen.",
                "The lost tomb and its secrets are yours.",
                "Your courage will be remembered for generations, hero."
            };
        }
        // Case 5: TALK TO VHONG - On slime quest (questProgress 1, no key)
        else if (gp.player != null && gp.player.hasKey == 0 && gp.questProgress == 1) {
            return new String[] {
                "I see you are still helping Vhong.",
                "He is the elder in the desert village; the slimes are your first task.",
                "Once the eastern passage is safe, Beverly can guide you toward the Snake Key."
            };
        }
        // Case 6: TALK TO BEVERLY - After slime quest, before snake quest (questProgress 2)
        else if (gp.questProgress == 2) {
            return new String[] {
                "Vhong's village is safer now. Good work.",
                "Speak with Beverly on the island; she can advise you before you enter the eastern passage.",
                "She knows the snakes and can guide you to the Snake Key.",
                "After that, seek Ding in the northern ruins."
            };
        }
        // Case 7: SNAKE QUEST ACTIVE - On snake quest (questProgress 3)
        else if (gp.questProgress == 3) {
            return new String[] {
                "The eastern passage is a dangerous place.",
                "Defeat the three snakes and find the Snake Key.",
                "Then sail to the northern shore and face Ding's trial.",
                "The Pyramid Key is the only way onward to the pyramid."
            };
        }
        // Case 8: READY FOR PYRAMID KEY - Has snake key, needs pyramid key (questProgress 4, hasKey=1)
        else if (gp.questProgress == 4 && gp.player != null && gp.player.hasKey == 1) {
            return new String[] {
                "The Snake Key brought you this far, but the pyramid needs another key.",
                "Ding's trial is complete; the Pyramid Key is hidden in the northern ruins.",
                "Find it, then return to me. The guardian waits beyond the crossing."
            };
        }
        // Case 9: DEFAULT
        else {
            return new String[] {
                "Not yet, traveler. Finish the task before you set sail.",
                "Find the Snake Key, then complete Ding's trial for the Pyramid Key.",
                "I will be here when you are ready."
            };
        }
    }
    
    /**
     * Get regular interaction dialogue (when talking to sailor directly)
     */
    @Override
    public void prepareDialoguePages() {
        // Regular NPC interaction dialogue (when talking to sailor directly)
        if (gp.questProgress >= 5) {
            dialoguePages = new String[] {
                "The guardian has fallen, and the lost tomb is yours.",
                "You are a true legend, traveler."
            };
        }
        else if (gp.questProgress == 0) {
            dialoguePages = new String[] {
                "Ahoy, traveler! Welcome to the First Island.",
                "I'm the sailor who can carry you to distant shores.",
                "First, speak with Vhong in the village and help him with the slimes."
            };
        }
        else if (gp.questProgress == 4 && gp.player != null && gp.player.hasKey == 1) {
            dialoguePages = new String[] {
                "Ding has completed your trial and hidden the Pyramid Key in the northern ruins.",
                "Find it, then return to me when you are ready for the crossing."
            };
        }
        else if (gp.player != null && gp.player.hasKey == 1) {
            dialoguePages = new String[] {
                "You have the Snake Key. The northern shore is within reach.",
                "There, Ding will test you before revealing the Pyramid Key.",
                "Return when you are ready to sail."
            };
        }
        else if (gp.player != null && gp.player.hasKey == 2) {
            dialoguePages = new String[] {
                "You have the Pyramid Key. The crossing to the ancient pyramid is open.",
                "An old guardian waits within. Be certain you are prepared."
            };
        }
        else if (gp.questProgress == 1) {
            dialoguePages = new String[] {
                "How goes the slime hunt?",
                "Vhong will open the eastern passage once the village is safe."
            };
        }
        else if (gp.questProgress == 2) {
            dialoguePages = new String[] {
                "The passage is open now.",
                "Beverly can advise you about the snakes and the Snake Key."
            };
        }
        else if (gp.questProgress == 3) {
            dialoguePages = new String[] {
                "The snakes and their key are your next concern.",
                "When you have the Snake Key, seek Ding on the northern shore."
            };
        }
        else if (gp.questProgress == 4) {
            dialoguePages = new String[] {
                "Ding has hidden the Pyramid Key in the northern ruins.",
                "Find it before you ask me to sail to the pyramid."
            };
        }
        else {
            dialoguePages = new String[] {
                "The sea is patient, traveler.",
                "Complete your current task, and I will help you reach the next shore."
            };
        }
        
        // Safety check
        if (dialoguePages == null) {
            dialoguePages = new String[] {"..."};
        }
    }
    
    /**
     * Update quest state based on game progress
     */
    private void updateQuestState() {
        // If player has pyramid key, mark as ready for final quest
        if (gp.player != null && gp.player.hasKey == 2) {
            this.questState = 2;
            this.questStatus = 1;
        }
        // If player has snake key but not pyramid key
        else if (gp.player != null && gp.player.hasKey == 1) {
            this.questState = 1;
            this.questStatus = 1;
        }
        
        // If player hasn't started, set to waiting
        if (this.questState == 0 && gp.questProgress > 0) {
            this.questState = 1;
        }
        
        // If player has defeated boss (progress 5)
        if (gp.questProgress >= 5) {
            this.questStatus = 0; // Remove marker - quest complete
        }
    }
    
    /**
     * Called when player actually sails
     */
    public void onSail() {
        if (this.questState == 2) {
            this.questState = 3; // Mark as sailed
        }
    }
    
    /**
     * Get current quest state
     */
    public int getQuestState() {
        return this.questState;
    }
    
    /**
     * Check if player can sail to pyramid (has pyramid key)
     */
    public boolean canSailToPyramid() {
        return (gp.player != null && gp.player.hasKey == 2);
    }
    
    /**
     * Check if player can sail to intermediate area (has snake key)
     */
    public boolean canSailToArea() {
        return (gp.player != null && gp.player.hasKey == 1);
    }
    
    @Override
    public void speak() {
        facePlayer();
        gp.ui.npcIndex = getIndex();
        gp.ui.dialogueEntity = this;
        prepareDialoguePages();
        
        if (dialoguePages != null && dialoguePages.length > 0) {
            gp.ui.setDialogue(dialoguePages);
        }
        
        gp.gameState = gp.dialogueState;
    }
    
    @Override
    public void afterDialogue() {
        // Update quest marker based on keys
        if (gp.player != null && gp.player.hasKey == 2) {
            this.questStatus = 1; // Show marker for pyramid sailing
        } else if (gp.player != null && gp.player.hasKey == 1) {
            this.questStatus = 1; // Show marker for area sailing
        } else {
            this.questStatus = 0;
        }
    }
    
    /**
     * Helper method to find this NPC's index
     */
    private int getIndex() {
        if (gp.npc == null || gp.npc[gp.currentMap] == null) return 0;
        
        for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
            if (gp.npc[gp.currentMap][i] == this) {
                return i;
            }
        }
        return 0;
    }
    
    public void spawnTablet() {
        int currentMap = gp.currentMap;
    
        for (int i = 0; i < gp.obj[currentMap].length; i++) {
            if (gp.obj[currentMap][i] == null) {
                gp.obj[currentMap][i] = new OBJ_tablet(gp);
                gp.obj[currentMap][i].worldX = gp.TileSize * 11;
                gp.obj[currentMap][i].worldY = gp.TileSize * 24;
                break;
            }
        }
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