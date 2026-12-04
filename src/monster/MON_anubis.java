package monster;

import java.util.Random;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;

import data.Progress;
import entity.Entity;
import main.GamePanel;
import object.OBJ_Arrows;
import object.OBJ_Coin_Bronze;
import object.OBJ_Coin_Silver;
import object.OBJ_Heart;
import object.OBJ_IronDoor;
import object.OBJ_ManaCrystal;
import object.OBJ_Potion_Blue;
import object.OBJ_Potion_Red;

public class MON_anubis extends Entity {

    GamePanel gp;
    private Random random = new Random();
    private boolean rageMode;
    public static final String MONSTER_NAME = "Anubis"; 

    public MON_anubis(GamePanel gp) {
        super(gp);
        this.gp = gp;

        type = type_monster;
        name = MONSTER_NAME;
        action = true;
        meleeOnly = true;
        knockBackPower = 5;
        sleep = true; // Start asleep, wakes when player is near

        defaultSpeed = 1;
        speed = defaultSpeed;

        maxLife = 250;
        life = maxLife;
        strength = 5;
        attack = strength;
        defense = 4;
        exp = 50;

        int spriteSize = gp.TileSize * 5;

        // Keep Anubis movement/collision on its feet, not its full sprite.
        solidArea.x = gp.TileSize;
        solidArea.y = spriteSize - gp.TileSize;
        solidArea.width = gp.TileSize * 3;
        solidArea.height = gp.TileSize;

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        // Attack area for hit detection
        attackArea.width = gp.TileSize * 3;
        attackArea.height = gp.TileSize * 2;
        
        // Motion durations
        motion1_duration = 30;
        motion2_duration = 65;

        getImage();
        getAttackImage();
        setDialogue();
        
        // Set spawn point
        setSpawnPoint(worldX, worldY);
    }

    @Override
    public int getCenterX() {
        return worldX + solidArea.x + solidArea.width / 2;
    }

    @Override
    public int getCenterY() {
        return worldY + solidArea.y + solidArea.height / 2;
    }

    @Override
    public void update() {
        if (!rageMode && life > 0 && (long) life * 100 <= (long) maxLife * 35) {
            rageMode = true;
            defaultSpeed = 2;
            speed = defaultSpeed;
            attack = strength + 2;
            gp.ui.showMessage("Anubis enters rage mode!");
        }
        super.update();
    }

    public void getImage() {
        int i = 5;
        up1 = setup("/monster/anubis_up_1", gp.TileSize * i, gp.TileSize * i);
        up2 = setup("/monster/anubis_up_2", gp.TileSize * i, gp.TileSize * i);
        down1 = setup("/monster/anubis_down_1", gp.TileSize * i, gp.TileSize * i);
        down2 = setup("/monster/anubis_down_2", gp.TileSize * i, gp.TileSize * i);
        left1 = setup("/monster/anubis_left_1", gp.TileSize * i, gp.TileSize * i);
        left2 = setup("/monster/anubis_left_2", gp.TileSize * i, gp.TileSize * i);
        right1 = setup("/monster/anubis_right_1", gp.TileSize * i, gp.TileSize * i);
        right2 = setup("/monster/anubis_right_2", gp.TileSize * i, gp.TileSize * i);
    }
    
    public void getAttackImage() {
        int i = 5;
        // Up/Down attacks: width normal (32*i), height double (64*i)
        attackUp1 = setup("/monster/skeletonlord_attack_up_1", gp.TileSize * i, gp.TileSize * i * 2);
        attackUp2 = setup("/monster/skeletonlord_attack_up_2", gp.TileSize * i, gp.TileSize * i * 2);
        attackDown1 = setup("/monster/skeletonlord_attack_down_1", gp.TileSize * i, gp.TileSize * i * 2);
        attackDown2 = setup("/monster/skeletonlord_attack_down_2", gp.TileSize * i, gp.TileSize * i * 2);
        
        // Left/Right attacks: width double (64*i), height normal (32*i)
        attackLeft1 = setup("/monster/skeletonlord_attack_left_1", gp.TileSize * i * 2, gp.TileSize * i);
        attackLeft2 = setup("/monster/skeletonlord_attack_left_2", gp.TileSize * i * 2, gp.TileSize * i);
        attackRight1 = setup("/monster/skeletonlord_attack_right_1", gp.TileSize * i * 2, gp.TileSize * i);
        attackRight2 = setup("/monster/skeletonlord_attack_right_2", gp.TileSize * i * 2, gp.TileSize * i);
    }

    // =============================
    // Move Toward Player Method
    // =============================
    public void moveTowardPlayer(int interval) {
        actionLockCounter++;

        if (actionLockCounter > interval) {
            if (getXDistance(gp.player) > getYDistance(gp.player)) {
                if (gp.player.getCenterX() < getCenterX()) {
                    Direction = "left";
                } else {
                    Direction = "right";
                }
            } 
            else if (getXDistance(gp.player) < getYDistance(gp.player)) {
                if (gp.player.getCenterY() < getCenterY()) {
                    Direction = "up";
                } else {
                    Direction = "down";
                }
            } 
            actionLockCounter = 0; 
        }
    }

    // public void setDialogue() {
    //     // dialogues = new String[10][10];
    //     dialogues[5][0] = "Anong gentle gentle?";
    //     dialogues[5][1] = "Ilalabas ko ang aking dragon.";
    //     dialogues[5][2] = "Dragon na maliit na may tatong sisiw.";
    //     dialogues[5][3] = "Gusto mo bang makita ang aking 100 prosyento lakas?";
    // } 
    public void setDialogue() {

        dialogues[5][0] = "You dare disturb my slumber, mortal?";
        dialogues[5][1] = "I am Anubis, Guardian of the Dead, \nKeeper of the Scales of Judgment.";
        dialogues[5][2] = "For thousands of years, \nI have protected the sacred tomb from intruders like you.";
        dialogues[5][3] = "If you seek the treasures of the pharaohs, \nyou must first prove yourself worthy!";
        dialogues[5][4] = "Face me in battle, \nand let the scales decide your fate!";
    }
    public void setAction() {
        if (gp.player == null) return;

        updatePathfinding(gp.player, 5, 15);

        if (attacking == false) {
            checkAttackOrNot(rageMode ? 24 : 40, gp.TileSize * 4, gp.TileSize * 2);
        }
    }

    public void damageReaction() {
        actionLockCounter = 0;
        onPath = true;
        
        invincible = true;
        invincibleCounter = 0;

        if (gp.player != null) {
            int dx = gp.player.getCenterX() - getCenterX();
            int dy = gp.player.getCenterY() - getCenterY();
            
            if (Math.abs(dx) > Math.abs(dy)) {
                Direction = (dx > 0) ? "right" : "left";
            } else {
                Direction = (dy > 0) ? "down" : "up";
            }
        }
    }

    
    public void checkDrop() {

        gp.bossBattleOn = false; // End boss battle when Anubis is defeated
        Progress.anubisBossDeafeated = true;

        // restore the prevois music
        gp.stopMusic();
        gp.playMusic(0);

        // remove the iron door
        for (int i = 0; i < gp.obj[1].length; i++) {
            if (gp.obj[gp.currentMap][i] != null && gp.obj[gp.currentMap][i].name.equals(OBJ_IronDoor.objName)) {
                gp.playSE(3);
                gp.obj[gp.currentMap][i] = null;
            }
        }

        int roll = random.nextInt(100) + 1;

        if (roll <= 20) {
            // Nothing
        } else if (roll <= 43) {
            dropItem(new OBJ_Coin_Bronze(gp));
        } else if (roll <= 53) {
            dropItem(new OBJ_Coin_Silver(gp));
        } else if (roll <= 71) {
            dropItem(new OBJ_Arrows(gp));
        } else if (roll <= 83) {
            dropItem(new OBJ_Heart(gp));
        } else if (roll <= 92) {
            dropItem(new OBJ_ManaCrystal(gp));
        } else if (roll <= 98) {
            dropItem(new OBJ_Potion_Blue(gp));
        } else {
            dropItem(new OBJ_Potion_Red(gp));
        }
    }
}