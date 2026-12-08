package OutpostMeridian.facade;

import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Item;
import OutpostMeridian.service.InventoryService;

import java.util.List;

public class GameFacade {
    private Inventory inventory;
    private InventoryService inventoryService;

    public GameFacade(Inventory inventory, InventoryService inventoryService) {
        this.inventory = inventory;
        this.inventoryService = inventoryService;
    }

    public List<InventorySlot> getInventorySlots() { return inventory.getSlots(); }

    public List<Item> getAllDatabaseItems() { return inventoryService.getAvailableItems(); }

    public boolean addItem(int itemId, int amount) {
        return inventoryService.addItem(inventory, itemId, amount);
    }

    public boolean removeItem(int slotIndex, int amount) {
        return inventoryService.removeItem(inventory, slotIndex, amount);
    }

    public List<InventorySlot> searchItems(String keyword) {
        return inventoryService.searchByName(inventory, keyword);
    }

    public void sortInventory(String criteria) {
        if (criteria.equalsIgnoreCase("name")) {
            inventoryService.sortByName(inventory);
        } else if (criteria.equalsIgnoreCase("weight")) {
            inventoryService.sortByWeight(inventory);
        } else if (criteria.equalsIgnoreCase("category")) {
            inventoryService.sortByCategory(inventory);
        }
    }

    public boolean upgradeSlots(int amount) {
        return inventoryService.upgradeInventory(inventory, amount);
    }

    public boolean equipItem(int slotIndex) {
        return inventoryService.equipHandItem(inventory, slotIndex);
    }

    public void unequipHands() {
        inventoryService.unequipHands(inventory);
    }

    public void saveProgress() {
        inventoryService.saveInventory(inventory);
    }

    public void loadProgress() {
        inventoryService.loadInventory(inventory);
    }

    public String getInventoryStatus() {
        return "Credits: " + inventory.getCredits() + " | Vægt: " + inventoryService.getCurrentWeight(inventory) + "/" + inventory.getMAX_WEIGHT() + " kg" + " | Åbne slots: " + inventoryService.getUnlockedSlotsCount(inventory) + "/" + inventory.getMAX_SLOTS();
    }
}
