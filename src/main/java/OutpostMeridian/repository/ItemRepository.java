package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.items.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {
    private DatabaseConnection dbConnection;
    private List<Item> items;

    public ItemRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
        this.items = new ArrayList<>();
    }

    // Henter alle items fra items-tabellen.
    public void loadItems() {
        String sql = "SELECT * FROM items";

        items.clear();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                Category category = Category.valueOf(rs.getString("category").trim().toUpperCase());
                String subCategory = rs.getString("sub_category");
                double weight = rs.getDouble("weight_kg");
                int maxStack = rs.getInt("max_stack");
                int value = rs.getInt("value");
                String primaryStat = rs.getString("primary_stat");
                String description = rs.getString("description");
                String itemType = rs.getString("category");

                Item item;

                if ("EQUIPMENT".equalsIgnoreCase(itemType)) {
                    HandType handType = HandType.valueOf(rs.getString("hand_type").trim().toUpperCase()
                    );
                    item = new Equipment(id, name, category, subCategory, weight,
                            maxStack, value, primaryStat, description, handType);
                } else if ("CONSUMABLE".equalsIgnoreCase(itemType)) {
                    item = new Consumable(id, name, category, subCategory, weight,
                            maxStack, value, primaryStat, description);
                } else {
                    item = new GeneralItem(id, name, category, subCategory, weight,
                            maxStack, value, primaryStat, description);
                }
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("Kunne ikke hente items fra databasen.");
            e.printStackTrace();
        }
    }

    public List<Item> getAllItems() {
        return items;
    }

    public Item getItemById(int id) {
        for (Item item : items) {
            if (item.getId() == id) return item;
        }
        return null;
    }
}
