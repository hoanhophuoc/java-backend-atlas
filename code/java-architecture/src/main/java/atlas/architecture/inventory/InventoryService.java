package atlas.architecture.inventory;

public interface InventoryService {

    void receive(String isbn, int quantity);

    int stockFor(String isbn);
}
