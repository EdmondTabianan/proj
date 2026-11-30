package entity;

import main.GamePanel;

public class NPC_Torch extends Entity {

    GamePanel gp;
    private int animationState = 0; // 0=mid, 1=right, 2=mid, 3=left, 4=mid

    public NPC_Torch(GamePanel gp) {
        super(gp);
        this.gp = gp;
        
        name = "Torch";
        type = type_torch;
        action = true;
        speed = 0;
        
        solidArea.x = 8;
        solidArea.y = 8;
        solidArea.width = 32;
        solidArea.height = 32;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        collision = true;
        
        getImage();
    }

    public void getImage() {
        down1 = setup("/objects/torch_1", gp.TileSize, gp.TileSize);
        down2 = setup("/objects/torch_2", gp.TileSize, gp.TileSize);
        down3 = setup("/objects/torch_3", gp.TileSize, gp.TileSize);

        up1 = down1;
        up2 = down2;
        up3 = down3;
        left1 = down1;
        left2 = down2;
        left3 = down3;
        right1 = down1;
        right2 = down2;
        right3 = down3;
        
        // Set initial image
        image = down1;
    }
    
    @Override
    public void setAction() {
        actionLockCounter++;
        
        if (actionLockCounter > 8) { // Change every 8 frames for faster flicker
            // Animation sequence: mid -> right -> mid -> left -> mid
            switch(animationState) {
                case 0: // mid -> right
                    animationState = 1;
                    break;
                case 1: // right -> mid
                    animationState = 2;
                    break;
                case 2: // mid -> left
                    animationState = 3;
                    break;
                case 3: // left -> mid
                    animationState = 0;
                    break;
            }
            
            // Update image based on current direction and animation state
            if (Direction.equals("down")) {
                if (animationState == 0) image = down1; // mid
                else if (animationState == 1) image = down2; // right
                else if (animationState == 2) image = down1; // mid
                else if (animationState == 3) image = down3; // left
            } else if (Direction.equals("up")) {
                if (animationState == 0) image = up1;
                else if (animationState == 1) image = up2;
                else if (animationState == 2) image = up1;
                else if (animationState == 3) image = up3;
            } else if (Direction.equals("left")) {
                if (animationState == 0) image = left1;
                else if (animationState == 1) image = left2;
                else if (animationState == 2) image = left1;
                else if (animationState == 3) image = left3;
            } else if (Direction.equals("right")) {
                if (animationState == 0) image = right1;
                else if (animationState == 1) image = right2;
                else if (animationState == 2) image = right1;
                else if (animationState == 3) image = right3;
            }
            
            actionLockCounter = 0;
        }
    }
    
    @Override
    public void speak() {
        gp.ui.currentDialogue = "The torch flickers warmly.";
        gp.gameState = gp.dialogueState;
    }
}