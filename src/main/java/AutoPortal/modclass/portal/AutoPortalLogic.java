package AutoPortal.modclass.portal;

import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.engine.registries.ItemRegistry;
import necesse.entity.mobs.PlayerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.PlayerInventoryManager;
import necesse.inventory.item.Item;
import necesse.inventory.item.placeableItem.consumableItem.PortalFlaskItem;
import necesse.level.maps.Level;

public class AutoPortalLogic {

    public static void tryAutoPortal(PlayerMob player) {
        Level level = player.getLevel();
        if (level == null) {
            return;
        }
        Item flaskItem = ItemRegistry.getItem("portalflask");
        if (flaskItem == null || !(flaskItem instanceof PortalFlaskItem)) {
            return;
        }
        PlayerInventoryManager inv = player.getInv();
        int amount = inv.getAmount(flaskItem, false, true, false, false, "autoportal");
        if (amount <= 0) {
            return;
        }
        PortalFlaskItem portalFlaskItem = (PortalFlaskItem) flaskItem;
        InventoryItem dummyItem = new InventoryItem(flaskItem, 1);
        int placeX = (int) player.x + 1;
        int placeY = (int) player.y;
        portalFlaskItem.onPlace(level, placeX, placeY, player, 0, dummyItem, (GNDItemMap) null);
    }
}