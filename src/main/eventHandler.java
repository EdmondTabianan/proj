package main;

import data.Progress;
import entity.Entity;
import entity.NPC_sailor;

public class eventHandler {
    GamePanel gp;
    EventRect eventRect[][][];

    int previouseEventX, previouseEventY;
    boolean canTouchEvent = true;
    private boolean eventTileLocked = false;
    private int lockedMap = -1;
    private int lockedCol = -1;
    private int lockedRow = -1;
    int tempMap, tempRow;
    float tempColFloat;

    public eventHandler(GamePanel gp) {
        this.gp = gp;

        eventRect = new EventRect[gp.maxMap][gp.maxWorldCol][gp.maxWorldRow];

        int map = 0;
        int col = 0;
        int row = 0;
        while (map < gp.maxMap && col < gp.maxWorldCol && row < gp.maxWorldRow) {
            eventRect[map][col][row] = new EventRect();
            eventRect[map][col][row].x = 23;
            eventRect[map][col][row].y = 23;
            eventRect[map][col][row].width = 2;
            eventRect[map][col][row].height = 2;
            eventRect[map][col][row].eventRectDefaultX = eventRect[map][col][row].x;
            eventRect[map][col][row].eventRectDefaultY = eventRect[map][col][row].y;

            col++;
            if (col == gp.maxWorldCol) {
                col = 0;
                row++;

                if (row == gp.maxWorldRow) {
                    row = 0;
                    map++;
                }
            }
        }
    }

    public void checkEvent() {
        if (eventTileLocked) {
            if (gp.currentMap == lockedMap && isPlayerInsideTile(lockedCol, lockedRow)) {
                canTouchEvent = false;
                return;
            }

            eventTileLocked = false;
            canTouchEvent = true;
            previouseEventX = gp.player.worldX;
            previouseEventY = gp.player.worldY;
        }

        // Check if the player char is more than 1 tile from event
        int xDistance = Math.abs(gp.player.worldX - previouseEventX);
        int yDistance = Math.abs(gp.player.worldY - previouseEventY);
        int distance = Math.max(xDistance, yDistance);
        if (distance > gp.TileSize) {
            canTouchEvent = true;
        }

        if(canTouchEvent == true) {
            if(hit(0,25,35, "down") == true) {healingPool(gp.dialogueState);}
            else if(hit(0,21,33, "up") == true) {healingPool(gp.dialogueState);}
            else if(hit(0, 46, 42, "down") == true) {transport(1, 24 , 42, gp.dialogueState);}
            else if(hit(1, 24, 42, "down") == true) {transport(0, 46 , 42, gp.dialogueState);}
            
            else if(hitNear(1, 9, 29, "any") == true) {teleport(3, 24.0f, 35);}
            else if(hitNear(3, 24, 36, "any") == true) {teleport(1, 9, 29);}
            else if(hit(3, 20, 22, "up") == true) { speak(gp.npc[3][0]);}
            else if(hitNear(2, 4, 3, "any") == true) {teleport(4, 5, 3);}
            else if(hitNear(4, 4, 3, "any") == true) {teleport(2, 5.0f, 3);}
            else if(hit(4, 10, 10, "up") == true) {teleportToFinalStage(0, 25 , 35, gp.dialogueState);}            

            else if(hitNear(0, 28, 17, "any") == true) {entrance(2, 24 , 48, gp.dialogueState);}
            else if(hitNear(0, 29, 17, "any") == true) {entrance(2, 25 , 48, gp.dialogueState);}
            else if(hitNear(2, 24, 48, "any") == true) {teleport(0, 28, 17);}
            else if(hitNear(2, 25, 48, "any") == true) {teleport(0, 29, 17);}
            else if(hitNear(4, 43, 44, "any") == true) {teleport(5, 42, 44);}
            else if(hitNear(5, 43, 44, "any") == true) {teleport(4, 42, 44);}
            else if(hitNear(0, 10, 24, "any") == true) {teleport(6, 48, 18);}
            else if(hitNear(6, 48, 18, "any") == true) {teleport(0, 11, 24);}
            else if(hitNear(6, 48, 19, "any") == true) {teleport(0, 11, 24);}
            else if(hitNear(0, 5, 19, "any") == true) {teleport(6, 13, 1);}
            else if(hitNear(6, 13, 1, "any") == true) {teleport(0, 5, 17);}
            else if(hitNear(6, 14, 1, "any") == true) {teleport(0, 5, 17);}
            
            // Damage Pit
            else if(hit(1, 41, 39, "any") == true) {damagePit(gp.dialogueState);}
            else if(hit(1, 42, 33, "any") == true) {damagePit(gp.dialogueState);}
            else if(hit(1, 38, 27, "any") == true) {damagePit(gp.dialogueState);}
            else if(hit(5, 25, 39, "any" ) == true) {AnubisBoss();}
            else if(hit(5, 25, 6, "up")== true) {Ending();}
        }
    }

    public boolean hit (int map, int col, int row, String regDirection) {
        boolean hit = false;

        if (map == gp.currentMap) {
            gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
            gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;
            eventRect[map][col][row].x = col * gp.TileSize + eventRect[map][col][row].x;
            eventRect[map][col][row].y = row * gp.TileSize + eventRect[map][col][row].y;

            if (gp.player.solidArea.intersects(eventRect[map][col][row]) && eventRect[map][col][row].eventDone == false) {
                if (gp.player.Direction.contentEquals(regDirection) || regDirection.contentEquals("any")){
                    hit = true;
                    previouseEventX = gp.player.worldX;
                    previouseEventY = gp.player.worldY;
                }
            }

            gp.player.solidArea.x = gp.player.solidAreaDefaultX;
            gp.player.solidArea.y = gp.player.solidAreaDefaultY;
            eventRect[map][col][row].x = eventRect[map][col][row].eventRectDefaultX;
            eventRect[map][col][row].y = eventRect[map][col][row].eventRectDefaultY;
        }
        return hit;
    }

    public boolean hitNear(int map, int col, int row, String regDirection) {
        if (map != gp.currentMap) {
            return false;
        }

        boolean insideTile = isPlayerInsideTile(col, row);

        if (insideTile
                && eventRect[map][col][row].eventDone == false
                && (regDirection.contentEquals("any")
                || gp.player.Direction.contentEquals(regDirection))) {
            previouseEventX = gp.player.worldX;
            previouseEventY = gp.player.worldY;
            return true;
        }

        return false;
    }

    public void lockEventTile(int map, float col, int row) {
        lockedMap = map;
        lockedCol = (int) col;
        lockedRow = row;
        eventTileLocked = true;
        canTouchEvent = false;
        previouseEventX = gp.player.worldX;
        previouseEventY = gp.player.worldY;
    }

    public void lockCurrentTile() {
        int playerCenterX = gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2;
        int playerCenterY = gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2;
        lockEventTile(gp.currentMap, playerCenterX / gp.TileSize, playerCenterY / gp.TileSize);
    }

    private boolean isPlayerInsideTile(int col, int row) {
        int playerCenterX = gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2;
        int playerCenterY = gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2;

        int tileLeft = col * gp.TileSize;
        int tileTop = row * gp.TileSize;
        return playerCenterX >= tileLeft
                && playerCenterX < tileLeft + gp.TileSize
                && playerCenterY >= tileTop
                && playerCenterY < tileTop + gp.TileSize;
    }
    
    public void teleport(int map, float col, int row) {
     
            // Despawn current map assets
            gp.aSetter.despawnMonsters(gp.currentMap);
            gp.aSetter.despawnNPCs(gp.currentMap);
            gp.aSetter.despawnObjects(gp.currentMap);
            gp.aSetter.despawnInteractiveTiles(gp.currentMap);
            
            canTouchEvent = false;

            // Use LoadingManager for transition
            gp.loadingManager.startTransition(map, col, row);
            gp.playSE(13);
    }

    public void damagePit(int gameState) {
        gp.gameState = gameState;
        gp.player.attackCanceled = true;
        
        // Create proper dialogue array for multi-page support
        String[] dialoguePages = new String[] {
            "You fell into a pit!",
            "You lost some life."
        };
        
        // Use the UI's setDialogue method
        gp.ui.setDialogue(dialoguePages);
        
        gp.player.life -= 1;
        if (gp.player.life < 0) {
            gp.player.life = 0;
        }
        
        // Teleport player back based on their direction
        switch (gp.player.Direction) {
            case "up":
                gp.player.worldY += gp.TileSize;
                break;
            case "down":
                gp.player.worldY -= gp.TileSize;
                break;
            case "left":
                gp.player.worldX += gp.TileSize;
                break;
            case "right":
                gp.player.worldX -= gp.TileSize;
                break;
        }
        
        // Set invincibility briefly to prevent immediate re-triggering
        gp.player.invincible = true;
        gp.player.invincibleCounter = 0;
        
        // Play a sound effect
        gp.playSE(6); // Hurt sound
        
        // Update previous event position to prevent immediate re-trigger
        previouseEventX = gp.player.worldX;
        previouseEventY = gp.player.worldY;
    }
    
    public void healingPool(int gameState) {
        if(gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            
            // Create proper dialogue array
            String[] dialoguePages = new String[] {
                "You drink the healing water.",
                "Your life and mana have been fully recovered!"
            };
            
            // Use the UI's setDialogue method which properly sets dialoguePages
            gp.ui.setDialogue(dialoguePages);
            
            // Set game state to dialogue state
            gp.gameState = gp.dialogueState;
            
            // Heal the player immediately (current behavior)
            gp.player.life = gp.player.maxLife;
            gp.player.mana = gp.player.maxMana;
            
            // Play a healing sound effect
            gp.playSE(1); // Assuming index 1 is a healing sound
        }
    }
    
    public void entrance(int map, int col, int row, int gameState) {
        // First check if player presses enter
        if(gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            
            if(gp.player.hasKey >= 2) {
                
                // Create proper dialogue array for successful entry
                String[] dialoguePages = new String[] {
                    "The Snake Key and Pyramid Key fit the sealed entrance.",
                    "The ancient way opens. Prepare for the pyramid..."
                };
                gp.ui.setDialogue(dialoguePages);
                
                // Set game state to dialogue state
                gp.gameState = gp.dialogueState;
                
                // Play sounds
                gp.playSE(2);
                gp.playSE(13);
                
                // TELEPORT DIRECTLY - just like in transport()
                teleport(map, col, row);
                
            } 
            else if (gp.player.hasKey == 1) {
                // Create proper dialogue array for having 1 key
                String[] dialoguePages = new String[] {
                    "The pyramid entrance is sealed!",
                    "You need 2 ancient keys to enter.",
                    "You have only 1 key."
                };
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10);
            }
            else if (gp.player.hasKey == 0) {
                // Create proper dialogue array for having 0 keys
                String[] dialoguePages = new String[] {
                    "The pyramid entrance is sealed!",
                    "Find 2 ancient keys to enter."
                };
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10);
            }
            else if (gp.player.hasKey > 2) {
                // Create proper dialogue array for having too many keys
                String[] dialoguePages = new String[] {
                    "You have " + gp.player.hasKey + " keys!",
                    "The pyramid requires exactly 2 ancient keys."
                };
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10);
            }
        }
    }
    
    public void transport(int map, int col, int row, int gameState) {
        // Only transport if ENTER is pressed
        if(gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            
            // Make player and sailor face each other
            facePlayerToSailor();
            
            // Set the NPC index to the sailor
            findAndSetSailorIndex();
            gp.ui.dialogueEntity = null;
            
            String[] dialoguePages;
            
            // GREETINGS - First time meeting sailor (questProgress 0)
            if (gp.questProgress == 0) {
                dialoguePages = new String[] {
                    "Ahoy, traveler! Welcome to the First Island.",
                    "The desert paths are troubled, and the eastern passage is sealed.",
                    "Vhong, the village elder, knows how to set things right.",
                    "Speak with him before you think about sailing farther.",
                    "I'll be here when you've earned the Snake Key."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound
            }
            // HAS PYRAMID KEY - Player has the pyramid key (hasKey == 2) - FINAL QUEST
            else if (gp.player.hasKey == 2 && gp.questProgress < 5) {
                // Teleport to the destination map specified in the event
                gp.player.Direction = "down"; // Face down to show readiness to board
                
                // Use the boat event's destination; the pyramid is reached through its entrance.
                if (gp.currentMap == 0) {
                    dialoguePages = new String[] {
                        "You have the Pyramid Key. The crossing to the northern shore is yours.",
                        "The ancient pyramid awaits beyond the ruins.",
                        "The sailor secures the ropes as the ship leaves the First Island.",
                        "Keep the key close, traveler."
                    };
                } 
                else {
                    dialoguePages = new String[] {
                        "Welcome back from the northern shore, traveler.",
                        "The First Island is ready to welcome you home.",
                        "The sailor loosens the ropes, and the ship turns toward shore."
                    };
                }
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                teleport(map, col, row);
                gp.playSE(13); // Ship sailing sound
            }
            // HAS SNAKE KEY - Player has the snake key (hasKey == 1)
            else if (gp.player.hasKey == 1) {
                // Teleport to the destination map specified in the event
                gp.player.Direction = "down"; // Face down to show readiness to board
                
                // Determine which map we're going to based on current map
                if (gp.currentMap == 0) {
                    // On first map, going to second map (intermediate area)
                    dialoguePages = new String[] {
                        "You have the Snake Key. You have earned passage to the northern shore.",
                        "Ding's trial lies ahead; the Pyramid Key is still needed to reach the pyramid.",
                        "The sailor casts off, and the northern shore comes into view."
                    };
                } else {
                    if (gp.questProgress >= 4) {
                        dialoguePages = new String[] {
                            "Welcome back to the northern shore.",
                            "Ding's trial is complete, but the Pyramid Key is hidden in the ruins.",
                            "Find it, then return when you are ready for the pyramid."
                        };
                    } else {
                        dialoguePages = new String[] {
                            "Welcome to the northern shore, traveler.",
                            "When you are ready, I can take you back to the First Island."
                        };
                    }
                }
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                
                // Teleport to the destination map using the parameters from the event
                teleport(map, col, row);
                
                gp.playSE(13); // Ship sailing sound
            }
            // TALK TO VHONG - Player hasn't completed quest yet (questProgress 1, no key)
            else if (gp.player.hasKey == 0 && gp.questProgress == 1) {
                dialoguePages = new String[] {
                    "I see you are still helping Vhong.",
                    "He is the elder in the desert village; the slimes are your first task.",
                    "Once the eastern passage is safe, Beverly can guide you toward the Snake Key."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound
            }
            // TALK TO BEVERLY - Player has completed Vhong's quest but not Beverly's (questProgress 2)
            else if (gp.questProgress == 2) {
                dialoguePages = new String[] {
                    "Vhong's village is safer now. Good work.",
                    "Speak with Beverly on the island; she can advise you before you enter the eastern passage.",
                    "She knows the snakes and can guide you to the Snake Key.",
                    "After that, seek Ding in the northern ruins."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound
            }
            // SNAKE QUEST ACTIVE - Player is on snake quest (questProgress 3)
            else if (gp.questProgress == 3) {
                dialoguePages = new String[] {
                    "The eastern passage is a dangerous place.",
                    "Defeat the three snakes and find the Snake Key.",
                    "Then sail to the northern shore and face Ding's trial.",
                    "The Pyramid Key is the only way onward to the pyramid."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound
            }
            // READY FOR PYRAMID - Player has completed all but needs pyramid key (questProgress 4)
            else if (gp.questProgress == 4 && gp.player.hasKey == 1) {
                dialoguePages = new String[] {
                    "The Snake Key brought you this far, but the pyramid needs another key.",
                    "Ding's trial is complete; the Pyramid Key is hidden in the northern ruins.",
                    "Find it, then return to me. The guardian waits beyond the crossing."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound - can't sail to pyramid yet
            }
            // READY TO SAIL TO PYRAMID - Player has pyramid key (questProgress 4, hasKey == 2)
            else if (gp.questProgress == 4 && gp.player.hasKey == 2) {
                if (gp.currentMap == 0) {
                    dialoguePages = new String[] {
                        "You have the Pyramid Key. The crossing to the pyramid is open.",
                        "The lost tomb lies beyond the ancient guardian.",
                        "The sailor casts off. Hold tight as we leave for the pyramid."
                    };
                } else if (gp.currentMap == 2) {
                    dialoguePages = new String[] {
                        "Welcome back, tomb explorer.",
                        "The First Island is ready to welcome you home.",
                        "The sailor is ready to make the return crossing."
                    };
                } else {
                    dialoguePages = new String[] {
                        "The Pyramid Key is ready. The pyramid awaits.",
                        "The lost tomb is your destination; prepare for the guardian."
                    };
                }
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                
                // Teleport based on destination
                if (gp.currentMap == 0) {
                    teleport(map, col, row);
                } else {
                    teleport(0, col, row);
                }
                
                gp.playSE(13); // Ship sailing sound
            }
            // ALL QUESTS COMPLETE - Player has explored pyramid (questProgress 5)
            else if (gp.questProgress >= 5) {
                if (gp.currentMap == 0) {
                    dialoguePages = new String[] {
                        "You found the lost tomb. You are a legend!",
                        "The ancient treasure is yours, and your story will travel farther than this ship."
                    };
                } else {
                    dialoguePages = new String[] {
                        "The pyramid acknowledges you, tomb conqueror.",
                        "You have claimed the lost tomb's treasure.",
                        "The First Island is waiting, legend."
                    };
                }
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                
                // Allow teleportation even after completion
                if (gp.currentMap == 0) {
                    teleport(map, col, row);
                } else {
                    teleport(0, col, row);
                }
                
                gp.playSE(13); // Ship sailing sound
            }
            // Default fallback
            else {
                dialoguePages = new String[] {
                    "Not yet, traveler. Finish the task before you set sail.",
                    "Find the Snake Key, then complete Ding's trial for the Pyramid Key.",
                    "I will be here when you are ready."
                };
                
                gp.ui.setDialogue(dialoguePages);
                gp.gameState = gp.dialogueState;
                gp.playSE(10); // Denied sound
            }
            
            // Reset enterPressed to prevent multiple triggers
            gp.keyH.enterPressed = false;
        }
    }

private void facePlayerToSailor() {
    if (gp.player != null) {
        // Make player face the direction of the sailor
        // Based on ship location
        if (gp.currentMap == 0) {
            // On first map, sailor is likely left of player
            gp.player.Direction = "left";
            
            // Find the sailor and make him face right (toward the player)
            if (gp.npc != null && gp.npc[gp.currentMap] != null) {
                for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
                    if (gp.npc[gp.currentMap][i] instanceof NPC_sailor) {
                        gp.npc[gp.currentMap][i].Direction = "right";
                        break;
                    }
                    
                }
            }
        } else {
            // On second map, adjust as needed
            gp.player.Direction = "down";
            
            // Find the sailor and make him face left (toward the player)
            if (gp.npc != null && gp.npc[gp.currentMap] != null) {
                for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
                    if (gp.npc[gp.currentMap][i] instanceof NPC_sailor) {
                        gp.npc[gp.currentMap][i].Direction = "left";
                        break;
                    }
                }
            }
        }
    }
}

    /**
     * Helper method to find and set the sailor's index in UI
     */
    private void findAndSetSailorIndex() {
        if (gp.npc == null || gp.npc[gp.currentMap] == null) return;
        
        for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
            if (gp.npc[gp.currentMap][i] instanceof NPC_sailor) {
                gp.ui.npcIndex = i;
                break;
            }
        }
    }
    

    // ============ FIXED TELEPORT TO FINAL STAGE METHOD ============
    public void teleportToFinalStage(int map, int col, int row, int gameState) {
        if(gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            
            if(gp.player.hasKey > 2) {
                // Despawn current map assets
                gp.aSetter.despawnMonsters(gp.currentMap);
                gp.aSetter.despawnNPCs(gp.currentMap);
                gp.aSetter.despawnObjects(gp.currentMap);
                gp.aSetter.despawnInteractiveTiles(gp.currentMap);
                
                gp.playSE(2);
                
                if (gp.currentMap == 0) {
                    gp.ui.currentDialogue = "You used keys!\nTransporting to the final stage...";
                }
                if (gp.currentMap == 2) {
                    gp.ui.currentDialogue = "You used keys!\nReturning to the first map...";
                }
                
                // Use LoadingManager for transition
                gp.loadingManager.startTransition(map, col, row);
                gp.playSE(9);
            } else {
                gp.ui.currentDialogue = "The door is locked! Find all the keys.";
                gp.playSE(10);
                gp.gameState = gameState;
            }
        }
    }

    public void speak(Entity entity) {
        if(gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            entity.speak();
        }
    }
    public void AnubisBoss() {
        if (!gp.bossBattleOn && Progress.anubisBossDeafeated == false) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.anubis;
            gp.csManager.scenePhase = 0; // Important: Reset the phase!
        }
    }
    public void Ending() {
        if (gp.keyH.enterPressed == true) {
            gp.player.attackCanceled = true;
            gp.keyH.enterPressed = false;
            
            // Start the ending sequence
            gp.endingManager.startEnding();
            gp.gameState = gp.endingState;
        }
    }
}