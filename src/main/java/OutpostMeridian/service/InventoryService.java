package OutpostMeridian.service;

import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Category;
import OutpostMeridian.model.items.Equipment;
import OutpostMeridian.model.items.Item;
import OutpostMeridian.repository.InventoryRepository;
import OutpostMeridian.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private ItemRepository itemRepository;
    private InventoryRepository inventoryRepository;

    public InventoryService(ItemRepository itemRepository,
                            InventoryRepository inventoryRepository) {
        this.itemRepository = itemRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public List<Item> getAvailableItems() {
        return itemRepository.getAllItems();
    }

    public boolean addItem(Inventory inventory, int itemId, int amount) {
        Item item = itemRepository.getItemById(itemId);

        if (item == null || amount <= 0 || item.getMaxStack() <= 0) {
            return false;
        }

        double newWeight = getCurrentWeight(inventory) + item.getWeight() * amount;
        if (newWeight > inventory.getMAX_WEIGHT()) {
            return false;
        }

        // Tæl plads i eksisterende stacks og tomme slots.
        int freeSpace = 0;

        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isUnlocked()) continue;

            if (slot.isEmpty()) {
                freeSpace += item.getMaxStack();
            } else if (item.isStackble()
                    && slot.getItem().getId() == itemId) {
                freeSpace += item.getMaxStack() - slot.getQuantity();
            }
        }

        // Vi tilføjer ikke noget, hvis der ikke er plads til hele antallet.
        if (amount > freeSpace) return false;

        // Fyld eksisterende stacks først.
        if (item.isStackble()) {
            for (InventorySlot slot : inventory.getSlots()) {
                if (slot.isUnlocked() && !slot.isEmpty() && slot.getItem().getId() == itemId && slot.getQuantity() < item.getMaxStack()) {

                    int plads = item.getMaxStack() - slot.getQuantity();
                    int antalAtTilfoeje = Math.min(amount, plads);
                    slot.setQuantity(slot.getQuantity() + antalAtTilfoeje);
                    amount -= antalAtTilfoeje;

                    if (amount == 0) return true;
                }
            }
        }

        // Læg resten i tomme slots.
        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked() && slot.isEmpty()) {
                int antalAtPlacere = Math.min(amount, item.getMaxStack());
                slot.setItem(item);
                slot.setQuantity(antalAtPlacere);
                amount -= antalAtPlacere;

                if (amount == 0) return true;
            }
        }

        return true;
    }

    public boolean removeItem(Inventory inventory, int slotIndex, int amount) {
        InventorySlot slot = findSlot(inventory, slotIndex);

        if (slot == null || !slot.isUnlocked() || slot.isEmpty() || amount <= 0) {
            return false;
        }

        if (amount >= slot.getQuantity()) {
            slot.clear();
        } else {
            slot.setQuantity(slot.getQuantity() - amount);
        }

        return true;
    }

    private InventorySlot findSlot(Inventory inventory, int slotIndex) {
        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.getSlotIndex() == slotIndex) return slot;
        }
        return null;
    }

    public double getCurrentWeight(Inventory inventory) {
        double totalWeight = 0;

        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isEmpty()) {
                totalWeight += slot.getItem().getWeight() * slot.getQuantity();
            }
        }
        return totalWeight;
    }

    public int getUnlockedSlotsCount(Inventory inventory) {
        int count = 0;
        for (InventorySlot slot : inventory.getSlots()) {
            if (slot.isUnlocked()) count++;
        }
        return count;
    }

    public boolean upgradeInventory(Inventory inventory, int extraSlots) {
        final int SLOT_PRICE = 100;

        if (extraSlots <= 0) return false;

        int lockedSlots = inventory.getMAX_SLOTS() - getUnlockedSlotsCount(inventory);
        if (extraSlots > lockedSlots) return false;

        int price = extraSlots * SLOT_PRICE;
        if (!inventory.spendCredits(price)) return false;

        int unlocked = 0;
        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isUnlocked()) {
                slot.setUnlocked(true);
                unlocked++;

                if (unlocked == extraSlots) return true;
            }
        }
        return false;
    }

    public List<InventorySlot> searchByName(Inventory inventory, String query) {
        List<InventorySlot> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return results;

        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isEmpty()
                    && slot.getItem().getName().toLowerCase()
                    .contains(query.trim().toLowerCase())) {
                results.add(slot);
            }
        }
        return results;
    }

    public List<InventorySlot> searchByCategory(Inventory inventory, Category category) {
        List<InventorySlot> results = new ArrayList<>();
        for (InventorySlot slot : inventory.getSlots()) {
            if (!slot.isEmpty() && slot.getItem().getCategory() == category) {
                results.add(slot);
            }
        }
        return results;
    }

    public void sortByName(Inventory inventory) {
        // Sorterer udfyldte slots først og tomme slots til sidst.
        inventory.getSlots().sort((a, b) -> {
            if (a.isEmpty() && b.isEmpty()) return 0;
            if (a.isEmpty()) return 1;
            if (b.isEmpty()) return -1;
            return a.getItem().getName().compareToIgnoreCase(b.getItem().getName());
        });
    }

    public void sortByWeight(Inventory inventory) {
        inventory.getSlots().sort((a, b) -> {
            if (a.isEmpty() && b.isEmpty()) return 0;
            if (a.isEmpty()) return 1;
            if (b.isEmpty()) return -1;
            return Double.compare(a.getItem().getWeight(), b.getItem().getWeight());
        });
    }

    public void sortByCategory(Inventory inventory) {
        inventory.getSlots().sort((a, b) -> {
            if (a.isEmpty() && b.isEmpty()) return 0;
            if (a.isEmpty()) return 1;
            if (b.isEmpty()) return -1;
            return a.getItem().getCategory().compareTo(b.getItem().getCategory());
        });
    }

    public boolean equipHandItem(Inventory inventory, int slotIndex) {
        InventorySlot slot = findSlot(inventory, slotIndex);

        if (slot == null || !slot.isUnlocked() || slot.isEmpty()) return false;
        if (!(slot.getItem() instanceof Equipment)) return false;

        Equipment equipment = (Equipment) slot.getItem();

        switch (equipment.getHandType()) {
            case MAIN_HAND:
                inventory.setMainHand(equipment);
                break;
            case OFF_HAND:
                inventory.setOffHand(equipment);
                break;
            case TWO_HANDED:
                inventory.setMainHand(equipment);
                inventory.setOffHand(equipment);
                break;
            case NONE:
                return false;
        }
        return true;
    }

    public void unequipHands(Inventory inventory) {
        inventory.setMainHand(null);
        inventory.setOffHand(null);
    }

    public void saveInventory(Inventory inventory) {
        inventoryRepository.saveInventory(inventory);
    }

    public void loadInventory(Inventory inventory) {
        inventoryRepository.loadInventory(inventory);
    }
}
