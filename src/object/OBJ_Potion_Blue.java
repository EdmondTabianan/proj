package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_Potion_Blue extends Entity {

    GamePanel gp;
    public OBJ_Potion_Blue(GamePanel gp) {
        super(gp);
        
        this.gp = gp;
        
        type = type_consumable;
        name = "Blue potion";
        down1 = setup("/objects/potion_blue", gp.TileSize, gp.TileSize);
        description = "[Blue Potion]\nRecovers 50% of your max mana.";
        stackable = true;
        price = 1;  // Default amount when created/spawned
    }
    
    public void use(Entity entity) {
        int recovery = (entity.maxMana + 1) / 2;
        int restored = Math.min(recovery, Math.max(0, entity.maxMana - entity.mana));
        entity.mana += restored;
        gp.gameState = gp.dialogueState;
        gp.ui.currentDialogue = "You Drink the " + name + "!\n"
            + "Your mana has been recovered by " + restored + ".";
        gp.playSE(2);
    }
}