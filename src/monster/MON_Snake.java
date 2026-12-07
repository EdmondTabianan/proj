package monster;

import java.awt.Rectangle;
import java.util.Random;

import entity.Entity;
import main.GamePanel;
import object.OBJ_Arrows;
import object.OBJ_Coin_Bronze;
import object.OBJ_Coin_Silver;
import object.OBJ_Heart;
import object.OBJ_ManaCrystal;
import object.OBJ_Potion_Blue;
import object.OBJ_Potion_Red;

public class MON_Snake extends Entity {

    GamePanel gp;
    private Random random = new Random();
    private boolean lungeInitialized;
    private boolean lungeHitPlayer;
    private int lungeStartX;
    private int lungeStartY;
    private int lungeDistanceMoved;
    private int lungePeakDistance;
    private int lungePhase;
    private String lungeDirection;

    // How long the snake holds the coiled wind-up pose before it strikes
    // (in game frames; 60 frames = 1 second at 60 FPS). Set to 0 to disable.
    private static final int LUNGE_WINDUP_FRAMES = 12;
    private int lungeWindupCounter;

    public MON_Snake(GamePanel gp) {
        super(gp);
        this.gp = gp;

        action = true;
        type = type_monster;
        meleeOnly = true;
        name = "Snake";
        defaultSpeed = 2;
        speed = defaultSpeed;
        
        maxLife = 10;
        life = maxLife;
        attack = 2;
        defense = 2;
        exp = 5;

        // Solid area for narrow paths
        solidArea.x = 8;
        solidArea.y = 12;
        solidArea.width = 32;
        solidArea.height = 24;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
        getAttackImage();
    }
    
    // Alternative constructor with explicit spawn position
    public MON_Snake(GamePanel gp, int worldX, int worldY) {
        this(gp);
        this.worldX = worldX;
        this.worldY = worldY;
    }

    public void getImage() {
        up1 = setup("/monster/snik_left_1", gp.TileSize, gp.TileSize);
        up2 = setup("/monster/snik_left_2", gp.TileSize, gp.TileSize);
        down1 = setup("/monster/snik_righ_1", gp.TileSize, gp.TileSize);
        down2 = setup("/monster/snik_righ_2", gp.TileSize, gp.TileSize);
        left1 = setup("/monster/snik_left_1", gp.TileSize, gp.TileSize);
        left2 = setup("/monster/snik_left_2", gp.TileSize, gp.TileSize);
        right1 = setup("/monster/snik_righ_1", gp.TileSize, gp.TileSize);
        right2 = setup("/monster/snik_righ_2", gp.TileSize, gp.TileSize);
    }

    // Lunge attack sprites.
    // Frame 1 = coiled wind-up, frame 2 = stretched strike.
    // Up uses the left-facing art and down uses the right-facing art,
    // the same way the walking sprites are set up above.
    public void getAttackImage() {
        attackUp1 = setup("/monster/snik_left_lunge_1", gp.TileSize, gp.TileSize);
        attackUp2 = setup("/monster/snik_left_lunge_2", gp.TileSize, gp.TileSize);
        attackDown1 = setup("/monster/snik_right_lunge_1", gp.TileSize, gp.TileSize);
        attackDown2 = setup("/monster/snik_right_lunge_2", gp.TileSize, gp.TileSize);
        attackLeft1 = setup("/monster/snik_left_lunge_1", gp.TileSize, gp.TileSize);
        attackLeft2 = setup("/monster/snik_left_lunge_2", gp.TileSize, gp.TileSize);
        attackRight1 = setup("/monster/snik_right_lunge_1", gp.TileSize, gp.TileSize);
        attackRight2 = setup("/monster/snik_right_lunge_2", gp.TileSize, gp.TileSize);
    }

    public void setAction() {
        if (gp.player == null) {
            return;
        }

        updatePathfinding(gp.player, 5, 15);

        if (onPath && !attacking) {
            checkAttackOrNot(25, gp.TileSize + 1, gp.TileSize + 1);
        }
    }   

    @Override
    public void attacking() {
        if (gp.player == null) {
            finishLunge();
            return;
        }

        if (!lungeInitialized) {
            lungeInitialized = true;
            lungeHitPlayer = false;
            lungeStartX = worldX;
            lungeStartY = worldY;
            lungeDistanceMoved = 0;
            lungePeakDistance = 0;
            lungePhase = 0;
            lungeWindupCounter = 0;
            lungeDirection = Direction;
        }

        // Wind-up: hold the coiled pose (frame 1) before striking
        if (lungeWindupCounter < LUNGE_WINDUP_FRAMES) {
            lungeWindupCounter++;
            spriteNum = 1;
            return;
        }

        updateLungeSprite();

        int step = Math.max(1, gp.TileSize / 4);
        int targetDistance = getLungeTargetDistance();
        if (lungeDistanceMoved == targetDistance) {
            advanceLungePhase();
            return;
        }

        int direction = Integer.compare(targetDistance, lungeDistanceMoved);
        int nextDistance = lungeDistanceMoved + direction
                * Math.min(step, Math.abs(targetDistance - lungeDistanceMoved));
        int nextX = lungeStartX;
        int nextY = lungeStartY;

        switch (lungeDirection) {
            case "up": nextY -= nextDistance; break;
            case "down": nextY += nextDistance; break;
            case "left": nextX -= nextDistance; break;
            case "right": nextX += nextDistance; break;
            default: finishLunge(); return;
        }

        boolean thrusting = lungePhase == 0 || lungePhase == 2;
        if (!gp.cChecker.canOccupyPosition(this, nextX, nextY)) {
            advanceLungePhase();
            return;
        }

        if (thrusting && overlapsPlayerAt(nextX, nextY)) {
            if (!lungeHitPlayer) {
                damageplayer(attack);
                lungeHitPlayer = true;
            }
            advanceLungePhase();
            return;
        }

        worldX = nextX;
        worldY = nextY;
        lungeDistanceMoved = nextDistance;
        if (thrusting) {
            lungePeakDistance = Math.max(lungePeakDistance, lungeDistanceMoved);
        }
    }

    // Strike frame (2) while thrusting forward, coil frame (1) while pulling back
    private void updateLungeSprite() {
        boolean thrusting = lungePhase == 0 || lungePhase == 2;
        spriteNum = thrusting ? 2 : 1;
    }

    private int getLungeTargetDistance() {
        switch (lungePhase) {
            case 0:
            case 2:
                return gp.TileSize;
            case 1:
            case 3:
                return Math.max(0, lungePeakDistance - gp.TileSize / 2);
            default:
                return 0;
        }
    }

    private boolean overlapsPlayerAt(int x, int y) {
        Rectangle snakeBounds = new Rectangle(
                x + solidArea.x, y + solidArea.y, solidArea.width, solidArea.height);
        Rectangle playerBounds = new Rectangle(
                gp.player.worldX + gp.player.solidArea.x,
                gp.player.worldY + gp.player.solidArea.y,
                gp.player.solidArea.width,
                gp.player.solidArea.height);
        return snakeBounds.intersects(playerBounds);
    }

    private void advanceLungePhase() {
        lungePhase++;
        if (lungePhase == 2) {
            lungeHitPlayer = false;
        }
        if (lungePhase >= 5) {
            finishLunge();
        }
    }

    private void finishLunge() {
        attacking = false;
        spriteCounter = 0;
        spriteNum = 1;
        lungeInitialized = false;
        lungeHitPlayer = false;
        lungeDistanceMoved = 0;
        lungePeakDistance = 0;
        lungePhase = 0;
        lungeWindupCounter = 0;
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
    
    // =============================
    // Drop table
    // =============================
    @Override
    public void checkDrop() {
        int roll = random.nextInt(100) + 1;
        if (roll <= 20) return;
        else if (roll <= 43) dropItem(new OBJ_Coin_Bronze(gp));
        else if (roll <= 53) dropItem(new OBJ_Coin_Silver(gp));
        else if (roll <= 71) dropItem(new OBJ_Arrows(gp));
        else if (roll <= 83) dropItem(new OBJ_Heart(gp));
        else if (roll <= 92) dropItem(new OBJ_ManaCrystal(gp));
        else if (roll <= 98) dropItem(new OBJ_Potion_Blue(gp));
        else dropItem(new OBJ_Potion_Red(gp));
    }
}