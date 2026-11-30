package data;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import main.GamePanel;
import entity.Entity;
import object.OBJ_Axe;
import object.OBJ_Boots;
import object.OBJ_Sword_Normal;
import object.OBJ_Shield_Wood;
import object.OBJ_Shield_Blue;
import object.OBJ_ice_wand;
import object.OBJ_bow_normal;
import object.OBJ_Key;
import object.OBJ_Potion_Blue;
import object.OBJ_Potion_Red;
import object.OBJ_boat;
import object.OBJ_tablet;
import object.OBJ_Coin_Bronze;
import object.OBJ_Heart;
import object.OBJ_ManaCrystal;
import object.OBJ_Arrows;
import object.OBJ_Doors;
import object.OBJ_ice;

public class SaveLoad {
    GamePanel gp;

    public SaveLoad(GamePanel gp) {
        this.gp = gp;
    }

    public Entity getObject(String itemName) {
        Entity obj = null;
        
        if (itemName == null) return null;
        
        // Convert to lowercase for case-insensitive matching
        String lowerName = itemName.toLowerCase();
        
        // Axe - handles "Woodcutter axe", "Axe", etc.
        if (lowerName.contains("woodcutter") || lowerName.contains("axe")) {
            obj = new OBJ_Axe(gp);
        }
        // Sword - handles "Normal Sword", "Sword", etc.
        else if (lowerName.contains("sword")) {
            obj = new OBJ_Sword_Normal(gp);
        }
        // Shield - handles "Wood Shield", "Shield", etc.
        else if (lowerName.contains("blue shield")) {
            obj = new OBJ_Shield_Blue(gp);
        }
        else if (lowerName.contains("shield")) {
            obj = new OBJ_Shield_Wood(gp);
        }
        // Wand - handles "Normal wand", "Wand", etc.
        else if (lowerName.contains("wand")) {
            obj = new OBJ_ice_wand(gp);
        }
        // Bow
        else if (lowerName.contains("bow")) {
            obj = new OBJ_bow_normal(gp);
        }
        // Key
        else if (lowerName.contains("key")) {
            obj = new OBJ_Key(gp);
        }
        // Potion - handles both blue and red with any case
        else if (lowerName.contains("potion")) {
            if (lowerName.contains("blue")) {
                obj = new OBJ_Potion_Blue(gp);
            } else if (lowerName.contains("red")) {
                obj = new OBJ_Potion_Red(gp);
            }
        }
        // Tablet - handles "Ancient Tablet", "Tablet", etc.
        else if (lowerName.contains("tablet") || lowerName.contains("ancient")) {
            obj = new OBJ_tablet(gp);
        }
        // Boat
        else if (lowerName.contains("boat")) {
            obj = new OBJ_boat(gp);
        }
        // Coin
        else if (lowerName.contains("coin")) {
            obj = new OBJ_Coin_Bronze(gp);
        }
        // Heart
        else if (lowerName.contains("heart")) {
            obj = new OBJ_Heart(gp);
        }
        // Mana Crystal
        else if (lowerName.contains("mana")) {
            obj = new OBJ_ManaCrystal(gp);
        }
        // Arrows
        else if (lowerName.contains("arrow")) {
            obj = new OBJ_Arrows(gp);
        }
        // Door
        else if (lowerName.contains("door")) {
            obj = new OBJ_Doors(gp);
        }
        // Ice
        else if (lowerName.contains("ice")) {
            obj = new OBJ_ice(gp);
        }
        else if (lowerName.contains("boots")) {
            obj = new OBJ_Boots(gp);
        }
        else {
        }
        
        return obj;
    }

    public void save(int slot) {
        try {
            String filename = "save_slot_" + (slot + 1) + ".dat";
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(new File(filename)));

            DataStorage ds = new DataStorage();

            // Player stats
            ds.level = gp.player.level;
            ds.maxHP = gp.player.maxLife;
            ds.currentHP = gp.player.life;
            ds.maxMana = gp.player.maxMana;
            ds.currentMana = gp.player.mana;
            ds.strength = gp.player.strength;
            ds.dexterity = gp.player.dexterity;
            ds.exp = gp.player.exp;
            ds.nextLevelExp = gp.player.nextLevelExp;
            ds.coin = gp.player.coin;
            ds.arrows = gp.player.arrow;
            ds.hasKey = gp.player.hasKey;
            ds.killCount = gp.player.killCount;
            ds.snakeKillCount = gp.player.snakeKillCount;
            ds.questProgress = gp.questProgress;
            ds.dingTrialStarted = gp.dingTrialStarted;
            
            // Player position and map
            ds.worldX = gp.player.worldX;
            ds.worldY = gp.player.worldY;
            ds.currentMap = gp.currentMap;
            
            // Save character choice
            ds.characterUsed = gp.player.characterused;
            
            // Save pickup items status
            if (gp.aSetter != null) {
                ds.itemPickedUp = gp.aSetter.getItemPickedUp();
            }
            
            // SAVE INVENTORY ITEMS
            ds.itemNames = new ArrayList<>();
            ds.itemAmounts = new ArrayList<>();
            
            // Reset slot indices
            ds.currentWeaponSlot = -1;
            ds.currentShieldSlot = -1;
            ds.currentRangeSlot = -1;
            
            for (int i = 0; i < gp.player.inventory.size(); i++) {
                Entity item = gp.player.inventory.get(i);
                ds.itemNames.add(item.name);
                ds.itemAmounts.add(item.amount);
                
                // Track equipped items by type
                if (item.type == gp.player.type_sword || item.type == gp.player.type_axe) {
                    ds.currentWeaponSlot = i;
                }
                else if (item.type == gp.player.type_shield) {
                    ds.currentShieldSlot = i;
                }
                else if (item.type == gp.player.type_wand || item.type == gp.player.type_bow) {
                    ds.currentRangeSlot = i;
                }
            }
            
            // Save timestamp
            ds.saveTime = System.currentTimeMillis();

            oos.writeObject(ds);
            oos.close();
            
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void load(int slot) {
        try {
            String filename = "save_slot_" + (slot + 1) + ".dat";
            File saveFile = new File(filename);
            
            if (!saveFile.exists()) {
                return;
            }
            
            
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(saveFile));
            DataStorage ds = (DataStorage) ois.readObject();
            ois.close();
    
            if (gp.player == null) {
                return;
            }
    
            // Load character choice
            if (ds.characterUsed != -1) {
                gp.player.characterused = ds.characterUsed;
            }
            if (gp.player.defaultSpeed <= 0) {
                gp.player.setDefaultValues();
            }
    
            // Load player stats
            gp.player.level = ds.level;
            gp.player.maxLife = ds.maxHP;
            gp.player.life = ds.currentHP;
            gp.player.maxMana = ds.maxMana;
            gp.player.mana = ds.currentMana;
            gp.player.strength = ds.strength;
            gp.player.dexterity = ds.dexterity;
            gp.player.exp = ds.exp;
            gp.player.nextLevelExp = ds.nextLevelExp;
            gp.player.coin = ds.coin;
            gp.player.arrow = ds.arrows;
            gp.player.hasKey = ds.hasKey;
            gp.player.killCount = ds.killCount;
            gp.player.snakeKillCount = ds.snakeKillCount;
            gp.questProgress = ds.questProgress;
            gp.dingTrialStarted = ds.dingTrialStarted;
            
            
            // Load player position and map
            gp.player.worldX = ds.worldX;
            gp.player.worldY = ds.worldY;
            gp.currentMap = ds.currentMap;

            gp.player.Direction = "down";
            gp.player.speed = gp.player.defaultSpeed;
            gp.player.collisionOn = false;
            gp.player.attacking = false;
            gp.player.guarding = false;
            gp.player.knockBack = false;
            gp.player.frozen = false;
            gp.player.invincible = false;
            gp.player.transparent = false;
            gp.player.spriteCounter = 0;
            gp.player.spriteNum = 1;
            gp.player.standCounter = 0;
            gp.player.freezeCounter = 0;
            gp.keyH.upPressed = false;
            gp.keyH.downPressed = false;
            gp.keyH.leftPressed = false;
            gp.keyH.rightPressed = false;
            gp.keyH.enterPressed = false;
            gp.keyH.shotKeyPressed = false;
            gp.keyH.arrowKeyPressed = false;
            gp.keyH.questkeyPressed = false;
            gp.keyH.spacePressed = false;
            
            
            // Load pickup items status
            if (gp.aSetter != null && ds.itemPickedUp != null) {
                gp.aSetter.setItemPickedUp(ds.itemPickedUp);
            }

            // LOAD INVENTORY ITEMS - Clear and recreate
            gp.player.inventory.clear();
            
            // Reset equipped items
            gp.player.currentweapon = null;
            gp.player.currentShield = null;
            gp.player.currentRange = null;
            
            if (ds.itemNames != null && ds.itemNames.size() > 0) {
                
                // Create and add all items
                int successCount = 0;
                for (int i = 0; i < ds.itemNames.size(); i++) {
                    String itemName = ds.itemNames.get(i);
                    int itemAmount = ds.itemAmounts != null && i < ds.itemAmounts.size()
                            ? ds.itemAmounts.get(i)
                            : 1;
                    
                    Entity item = getObject(itemName);
                    if (item != null) {
                        item.amount = itemAmount;
                        gp.player.inventory.add(item);
                        successCount++;
                    } else {
                    }
                }
                
                
                // Print all items in inventory with their types
                for (int i = 0; i < gp.player.inventory.size(); i++) {
                    Entity item = gp.player.inventory.get(i);
                }
                
                // Equip based on saved slot indices
                if (ds.currentWeaponSlot >= 0 && ds.currentWeaponSlot < gp.player.inventory.size()) {
                    gp.player.currentweapon = gp.player.inventory.get(ds.currentWeaponSlot);
                }
                
                if (ds.currentShieldSlot >= 0 && ds.currentShieldSlot < gp.player.inventory.size()) {
                    gp.player.currentShield = gp.player.inventory.get(ds.currentShieldSlot);
                }
                
                if (ds.currentRangeSlot >= 0 && ds.currentRangeSlot < gp.player.inventory.size()) {
                    gp.player.currentRange = gp.player.inventory.get(ds.currentRangeSlot);
                }
                
            } else {
            }
            
            // If inventory is empty, add default items
            if (gp.player.inventory.isEmpty()) {
                gp.player.setItems();
            }
            
            // Recalculate player stats
            gp.player.attack = gp.player.getAttack();
            gp.player.defense = gp.player.getDefense();
            
            // Refresh player images
            gp.player.getImage();
            gp.player.getAttackImage();
            gp.player.getGuardImage();
                        
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean ensurePlayerPositionIsFree() {
        if (gp.player == null || gp.currentMap < 0 || gp.currentMap >= gp.tileM.mapTileNum.length ||
                gp.tileM.mapTileNum[gp.currentMap] == null ||
                gp.tileM.mapTileNum[gp.currentMap].length == 0) {
            return false;
        }

        int savedWorldX = gp.player.worldX;
        int savedWorldY = gp.player.worldY;
        if (gp.cChecker.canOccupyPosition(gp.player, savedWorldX, savedWorldY)) {
            return true;
        }

        int[][] mapTiles = gp.tileM.mapTileNum[gp.currentMap];
        int startCol = (savedWorldX + gp.player.solidArea.x + gp.player.solidArea.width / 2) /
                gp.TileSize;
        int startRow = (savedWorldY + gp.player.solidArea.y + gp.player.solidArea.height / 2) /
                gp.TileSize;
        int nearestDistance = Integer.MAX_VALUE;
        int nearestWorldX = savedWorldX;
        int nearestWorldY = savedWorldY;

        for (int col = 0; col < mapTiles.length; col++) {
            for (int row = 0; row < mapTiles[col].length; row++) {
                int candidateWorldX = col * gp.TileSize +
                        (gp.TileSize - gp.player.solidArea.width) / 2 - gp.player.solidArea.x;
                int candidateWorldY = row * gp.TileSize +
                        (gp.TileSize - gp.player.solidArea.height) / 2 - gp.player.solidArea.y;
                int distance = Math.abs(col - startCol) + Math.abs(row - startRow);
                if (distance < nearestDistance &&
                        gp.cChecker.canOccupyPosition(gp.player, candidateWorldX, candidateWorldY)) {
                    nearestDistance = distance;
                    nearestWorldX = candidateWorldX;
                    nearestWorldY = candidateWorldY;
                }
            }
        }

        if (nearestDistance == Integer.MAX_VALUE) {
            return false;
        }

        gp.player.worldX = nearestWorldX;
        gp.player.worldY = nearestWorldY;
        gp.player.collisionOn = false;
        gp.ui.showMessage("The saved position was blocked. Moved you to nearby safe ground.");
        return true;
    }
    
    public boolean saveSlotExists(int slot) {
        String filename = "save_slot_" + (slot + 1) + ".dat";
        return new File(filename).exists();
    }
    
    public String getSaveSlotStatus(int slot) {
        String filename = "save_slot_" + (slot + 1) + ".dat";
        File saveFile = new File(filename);
        
        if (saveFile.exists()) {
            try {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(saveFile));
                DataStorage ds = (DataStorage) ois.readObject();
                ois.close();
                
                // Format the save info
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MM/dd HH:mm");
                String date = sdf.format(new java.util.Date(ds.saveTime));
                
                // Count picked up items
                int pickedUpCount = 0;
                if (ds.itemPickedUp != null) {
                    for (int map = 0; map < ds.itemPickedUp.length; map++) {
                        if (ds.itemPickedUp[map] != null) {
                            for (int i = 0; i < ds.itemPickedUp[map].length; i++) {
                                if (ds.itemPickedUp[map][i] != null && ds.itemPickedUp[map][i][0]) {
                                    pickedUpCount++;
                                }
                            }
                        }
                    }
                }
                
                // Count inventory items
                int inventoryCount = (ds.itemNames != null) ? ds.itemNames.size() : 0;
                
                return "Lv." + ds.level + " - " + date + 
                       " (P:" + pickedUpCount + " items, I:" + inventoryCount + " inv)";
                
            } catch (Exception e) {
                return "CORRUPTED";
            }
        } else {
            return "EMPTY";
        }
    }
}