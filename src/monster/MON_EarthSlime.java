package monster;

import java.util.Random;

import entity.Entity;
import main.GamePanel;
import object.OBJ_Arrows;
import object.OBJ_Bato;
import object.OBJ_Coin_Bronze;
import object.OBJ_Coin_Silver;
import object.OBJ_Heart;
import object.OBJ_ManaCrystal;
import object.OBJ_Potion_Blue;
import object.OBJ_Potion_Red;

public class MON_EarthSlime extends Entity {

    GamePanel gp;

    public MON_EarthSlime(GamePanel gp) {
        super(gp);

        this.gp = gp;
        
        action = true;
        type = type_monster;
        name = "Earth Slime";
        defaultSpeed = 1;
        speed = defaultSpeed;
        maxLife = 8;

        
        life = maxLife;
        attack = 1;
        defense = 0;
        exp = 3;

        projectiles = new OBJ_Bato(gp);

        solidArea.x = 3;
        solidArea.y = 10;
        solidArea.width = 42;
        solidArea.height = 30;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
    }

    public void getImage() {
        up1 = setup("/monster/greenslime_down_1", gp.TileSize, gp.TileSize);
        up2 = setup("/monster/greenslime_down_2", gp.TileSize, gp.TileSize);
        down1 = setup("/monster/greenslime_down_1", gp.TileSize, gp.TileSize);
        down2 = setup("/monster/greenslime_down_2", gp.TileSize, gp.TileSize);
        left1 = setup("/monster/greenslime_down_1", gp.TileSize, gp.TileSize);
        left2 = setup("/monster/greenslime_down_2", gp.TileSize, gp.TileSize);
        right1 = setup("/monster/greenslime_down_1", gp.TileSize, gp.TileSize);
        right2 = setup("/monster/greenslime_down_2", gp.TileSize, gp.TileSize);
    }

    public void setAction() {
        updatePathfinding(gp.player, 5, 15);

        if (onPath) {
            checkShootOrNot(200, 30);
        } else {
            if (shotAvailableCounter < 90) {
                shotAvailableCounter++;
            }
        }
    }   
    
    public void damageReaction() {
        actionLockCounter = 0;
        onPath = true;
        
        switch (gp.player.Direction) {
            case "up":    Direction = "down";  break;
            case "down":  Direction = "up";    break;
            case "left":  Direction = "right"; break;
            case "right": Direction = "left";  break;
        }
    }
    public void checkDrop() {

        int roll = new Random().nextInt(100) + 1;

        if (roll <= 20) {
            // No drop
        }
        else if (roll <= 43) {
            dropItem(new OBJ_Coin_Bronze(gp));
        }
        else if (roll <= 53) {
            dropItem(new OBJ_Coin_Silver(gp));
        }
        else if (roll <= 71) {
            dropItem(new OBJ_Arrows(gp));
        }
        else if (roll <= 83) {
            dropItem(new OBJ_Heart(gp));
        }
        else if (roll <= 92) {
            dropItem(new OBJ_ManaCrystal(gp));
        }
        else if (roll <= 98) {
            dropItem(new OBJ_Potion_Blue(gp));
        }
        else {
            dropItem(new OBJ_Potion_Red(gp));
        }

    }
}