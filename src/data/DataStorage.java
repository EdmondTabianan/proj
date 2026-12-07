package data;

import java.io.Serializable;
import java.util.ArrayList;

public class DataStorage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Player stats
    public int level;
    public int maxHP;
    public int currentHP;
    public int maxMana;
    public int currentMana;
    public int strength;
    public int dexterity;
    public int exp;
    public int nextLevelExp;
    public int coin;
    public int arrows;
    public int hasKey;
    public int killCount;
    public int snakeKillCount;
    public int questProgress;
    public boolean dingTrialStarted;
    
    // Player position and map
    public int worldX;
    public int worldY;
    public int currentMap;
    public long saveTime;
    
    // Character choice
    public int characterUsed = -1; // -1 = not set, 0 = Xylo, 1 = Alexandria
    
    // PICKUP ITEMS STATUS
    public boolean[][][] itemPickedUp;

    // WORLD OBJECTS - preserves dropped and NPC-given items
    public ArrayList<Integer> objectMaps;
    public ArrayList<Integer> objectSlots;
    public ArrayList<String> objectNames;
    public ArrayList<Integer> objectWorldX;
    public ArrayList<Integer> objectWorldY;
    public ArrayList<Integer> objectAmounts;
    public ArrayList<Boolean> objectIsPickup;

    // WORLD MONSTERS - preserves defeated/respawn state
    public ArrayList<Integer> monsterMaps;
    public ArrayList<Integer> monsterSlots;
    public ArrayList<String> monsterNames;
    public ArrayList<Integer> monsterWorldX;
    public ArrayList<Integer> monsterWorldY;
    public ArrayList<Integer> monsterLife;

    // QUEST/TRIGGER STATE
    public boolean questSlimesSpawned;
    public boolean tabletSpawned;
    public boolean tabletCollected;
    public boolean axeSpawned;
    
    // INVENTORY ITEMS - FIX: Use consistent naming
    public ArrayList<String> itemNames = new ArrayList<>();   
    public ArrayList<Integer> itemAmounts = new ArrayList<>();
    public int currentWeaponSlot = -1;
    public int currentShieldSlot = -1;
    public int currentRangeSlot = -1;
}