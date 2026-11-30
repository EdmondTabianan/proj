package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_Potion_Red extends Entity{

    GamePanel gp;

    public OBJ_Potion_Red(GamePanel gp) {
        super(gp);
        
        this.gp = gp;
        
        type = type_consumable;
        name = "Red potion";
        down1 = setup("/objects/potion_red", gp.TileSize, gp.TileSize);
        description = "[Red Potion]\nRecovers 50% of your max HP.";
        price = 2;
        amount = 1;  // Default amount when created/spawned
        stackable = true;
    }
    public void use(Entity entity) {
        int recovery = (entity.maxLife + 1) / 2;
        int restored = Math.min(recovery, Math.max(0, entity.maxLife - entity.life));
        entity.life += restored;
        gp.gameState = gp.dialogueState;
        gp.ui.currentDialogue = "You Drink the " + name + "!\n"
            + "Your life has been recovered by " + restored + ".";
        gp.playSE(2);
    }
}
