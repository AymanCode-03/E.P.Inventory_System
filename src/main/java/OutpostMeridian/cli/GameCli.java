package OutpostMeridian.cli;

import OutpostMeridian.facade.GameFacade;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Item;

import java.util.List;
import java.util.Scanner;

public class GameCli {
    private GameFacade facade;
    private Scanner scanner;

    public GameCli(GameFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            printMainMenu();
            System.out.println("Vælg en mulighed: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    showItems();
                    break;
                case 2:
                    showInventory();
                    break;
                case 3:
                    addItemMenu();
                    break;
                case 4:
                    removeItemMenu();
                    break;
                case 5:
                    searchAndSortMenu();
                    break;
                case 6:
                    facade.saveProgress();
                    break;
                case 7:
                    facade.loadProgress();
                    break;
                case 8:
                    upgradeMenu();
                    break;
                case 9:
                    equipMenu();
                    break;
                case 0:
                    running = false;
                    System.out.println("Programmet afsluttes.");
                    break;
                default:
                    System.out.println("Ugyldigt valg.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n====== OUTPOST MERIDIAN ======");
        System.out.println("1. Vis alle items");
        System.out.println("2. Vis inventory");
        System.out.println("3. Tilføj item");
        System.out.println("4. Fjern item");
        System.out.println("5. Søg og sortér");
        System.out.println("6. Gem inventory");
        System.out.println("7. Indlæs inventory");
        System.out.println("8. Opgrader inventory");
        System.out.println("9. Udstyr item");
        System.out.println("0. Afslut");
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Skriv venligst et helt tal.");
            }
        }
    }

    private void showItems() {
        System.out.println("\n===== ITEMS =====");
        List<Item> items = facade.getAllDatabaseItems();

        if (items.isEmpty()) {
            System.out.println("Der er ingen items. Tjek forbindelsen til databasen.");
            return;
        }

        for (Item item : items) {
            System.out.println(item.getId() + ": " + item.getDisplayDetails());
        }
    }

    private void showInventory() {
        System.out.println("\n===== INVENTORY =====");
        System.out.println(facade.getInventoryStatus());

        for (InventorySlot slot : facade.getInventorySlots()) {
            if (!slot.isUnlocked()) {
                continue;
            }

            System.out.print("Slot " + slot.getSlotIndex() + ": ");

            if (slot.isEmpty()) {
                System.out.println("[Tom]");
            } else {
                System.out.println(slot.getItem().getDisplayDetails() + " | Antal: " + slot.getQuantity());
            }
        }
    }

    private void addItemMenu() {
        System.out.println("\n===== TILFØJ ITEM =====");
        showItems();

        System.out.println("Indtast item-id: ");
        int itemId = scanner.nextInt();
        scanner.nextInt();
        System.out.println("Indtast antal: ");
        int amount = scanner.nextInt();
        scanner.nextInt();

        if (facade.addItem(itemId, amount)) {
            System.out.println("Item tilføjet.");
        } else {
            System.out.println("Kunne ikke tilføje item. Tjek id, antal, vægt og plads.");
        }
    }

    private void removeItemMenu() {
        System.out.println("\n===== FJERN ITEM =====");

        System.out.println("Indtast slotnummer: ");
        int slotIndex = scanner.nextInt();
        scanner.nextInt();
        System.out.println("Indtast antal: ");
        int amount = scanner.nextInt();
        scanner.nextInt();

        if (facade.removeItem(slotIndex, amount)) {
            System.out.println("Item fjernet.");
        } else {
            System.out.println("Kunne ikke fjerne item. Tjek slotnummer og antal.");
        }
    }

    private void searchAndSortMenu() {
        System.out.println("\n===== SØG OG SORTÉR =====");
        System.out.println("1. Søg efter item");
        System.out.println("2. Sortér efter navn");
        System.out.println("3. Sortér efter vægt");
        System.out.println("4. Sortér efter kategori");

        System.out.println("Vælg: ");
        int choice = scanner.nextInt();
        scanner.nextInt();

        switch (choice) {
            case 1:
                System.out.print(" Indtast søgeord: ");
                String keyword = scanner.nextLine();
                List<InventorySlot> results = facade.searchItems(keyword);
                if (results.isEmpty()) {
                System.out.println("Ingen items fundet.");
                } else {
                    for (InventorySlot slot : results) {
                        System.out.println("Slot " + slot.getSlotIndex() + ": " + slot.getItem().getDisplayDetails() + " | Antal: " + slot.getQuantity());
                }
                break;
            }
            case 2:
                facade.sortInventory("name");
                System.out.println("Inventory sorteret efter navn.");
                break;
            case 3:
                facade.sortInventory("weight");
                System.out.println("Inventory sorteret efter vægt.");
                break;
            case 4:
                facade.sortInventory("category");
                System.out.println("Inventory sorteret efter kategori.");
                break;
            default:
                System.out.println("Ugyldigt valg.");
        }
    }

    private void equipMenu() {
        System.out.println("\n===== UDSTYR ITEM=====");
        showInventory();
        System.out.print("\nIndtast slotnummer: ");
        int slotIndex = scanner.nextInt();
        scanner.nextLine();
        if (facade.equipItem(slotIndex)) {
            System.out.println("Item udstyret.");
        } else {
            System.out.println("Dette item kan ikke udstyres.");
        }
    }

    private void upgradeMenu() {
        System.out.print("Hvor mange slots vil du låse op? (100 credits pr. slot): ");
        int amount = scanner.nextInt();
        scanner.nextLine();

        if (facade.upgradeSlots(amount)) {
            System.out.println("Inventory er opgraderet.");
        } else {
            System.out.println("Opgradering mislykkedes. Tjek credits og antal slots.");
        }
    }
}
