package bible.architecture.inventory.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_stock")
class StockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false)
    private int quantity;

    protected StockEntity() {
    }

    StockEntity(String isbn, int quantity) {
        this.isbn = isbn;
        this.quantity = quantity;
    }

    void add(int amount) {
        quantity += amount;
    }

    void reserve(int amount) {
        if (amount > quantity) {
            throw new IllegalStateException("Insufficient stock for ISBN " + isbn);
        }
        quantity -= amount;
    }

    int getQuantity() {
        return quantity;
    }
}
