package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InventoryRepository {
    private DatabaseConnection dbConnection;
    private ItemRepository itemRepository;

    public InventoryRepository(DatabaseConnection dbConnection, ItemRepository itemRepository) {
        this.dbConnection = dbConnection;
        this.itemRepository = itemRepository;
    }

    // Gemmer credits og alle slots. Der bruges én fast inventory_id i dette eksempel.
    public void saveInventory(Inventory inventory) {
        String updateCredits = "UPDATE inventory_status SET credits = ? WHERE id = 1";
        String insertCredits = "INSERT INTO inventory_status (id, credits) VALUES (1, ?)";

        String deleteSlots = "DELETE FROM inventory_slots WHERE inventory_slots.inventory_id = 1";
        String insertSlot = "INSERT INTO inventory_slots " + "(inventory_id, slot_index, item_id, quantity, is_unlocked) " + "VALUES (1, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement update = conn.prepareStatement(updateCredits)) {
                    update.setInt(1, inventory.getCredits());
                    int rows = update.executeUpdate();
                    if (rows == 0) {
                        try (PreparedStatement insert = conn.prepareStatement(insertCredits)) {
                            insert.setInt(1, inventory.getCredits());
                            insert.executeUpdate();
                        }
                    }
                }
                try (PreparedStatement delete = conn.prepareStatement(deleteSlots)) {
                    delete.executeUpdate();
                }
                try (PreparedStatement insert = conn.prepareStatement(insertSlot)) {
                    for (InventorySlot slot : inventory.getSlots()) {
                        insert.setInt(1, slot.getSlotIndex());
                        if (slot.isEmpty()) {
                            insert.setNull(2, java.sql.Types.INTEGER);
                        } else {
                            insert.setInt(2, slot.getItem().getId());
                        }
                        insert.setInt(3, slot.getQuantity());
                        insert.setBoolean(4, slot.isUnlocked());
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
                conn.commit();
                System.out.println("Inventory er gemt.");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Fejl ved gemning af inventory.");
            e.printStackTrace();
        }
    }

    public void loadInventory(Inventory inventory) {
        String creditsSql = "SELECT credits, unlocked_slots FROM inventory_status WHERE id = 1";
        String slotsSql = "SELECT slot_index, item_id, quantity, is_unlocked " + "FROM inventory_slots WHERE inventory_id = 1";

        try (Connection conn = DatabaseConnection.getConnection()) {
            int unlockedSlots = 40;
            // Hent credits og antal unlocked slots
            try (PreparedStatement statement = conn.prepareStatement(creditsSql);
                 ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    inventory.setCredits(rs.getInt("credits"));
                    unlockedSlots = rs.getInt("unlocked_slots");
                }
            }
            // Start med at gøre alle slots tomme
            for (InventorySlot slot : inventory.getSlots()) {
                slot.clear();
                slot.setUnlocked(slot.getSlotIndex() <= unlockedSlots);
            }
            // Hent inventory slots fra databasen
            try (PreparedStatement statement = conn.prepareStatement(slotsSql);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int slotIndex = rs.getInt("slot_index");
                    int itemId = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");
                    boolean unlocked = rs.getBoolean("is_unlocked");

                    for (InventorySlot slot : inventory.getSlots()) {
                        if (slot.getSlotIndex() == slotIndex) {
                            slot.setUnlocked(unlocked);
                            Item item = itemRepository.getItemById(itemId);
                            if (item != null) {
                                slot.setItem(item);
                                slot.setQuantity(quantity);
                            }
                            break;
                        }
                    }
                }
            }
            System.out.println("Inventory er indlæst.");
        } catch (SQLException e) {
            System.out.println("Fejl ved indlæsning af inventory.");
            e.printStackTrace();
        }
    }
}
