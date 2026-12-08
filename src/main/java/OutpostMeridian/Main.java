package OutpostMeridian;

import OutpostMeridian.cli.GameCli;
import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.facade.GameFacade;
import OutpostMeridian.model.Inventory;
import OutpostMeridian.repository.InventoryRepository;
import OutpostMeridian.repository.ItemRepository;
import OutpostMeridian.service.InventoryService;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection db = new DatabaseConnection();

        ItemRepository itemRepository = new ItemRepository(db);
        InventoryRepository inventoryRepository =
                new InventoryRepository(db, itemRepository);

        InventoryService inventoryService =
                new InventoryService(itemRepository, inventoryRepository);

        Inventory inventory = new Inventory();
        GameFacade facade = new GameFacade(inventory, inventoryService);

        // Hent items fra databasen, før menuen starter.
        itemRepository.loadItems();

        GameCli cli = new GameCli(facade);
        cli.start();
    }
}
