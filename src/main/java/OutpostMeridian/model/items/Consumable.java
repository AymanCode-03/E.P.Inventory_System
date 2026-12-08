package OutpostMeridian.model.items;

public class Consumable extends Item {
    public Consumable(int id, String name, Category category, String subCategory, double weight, int maxStack, int value, String primaryStat, String description) {
        super(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
    }

    @Override
    public String getDisplayDetails() {
        return name + " [" + category + " | Maks stack: " + maxStack + " | Vægt: " + weight + " kg | Effekt: " + primaryStat + "] " + description;
    }
}
