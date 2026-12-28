package atlas.architecture.order.internal;

import atlas.architecture.order.OrderView;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 13)
    private String isbn;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 20)
    private String status;

    protected OrderEntity() {
    }

    OrderEntity(String isbn, int quantity) {
        this.isbn = isbn;
        this.quantity = quantity;
        this.status = "PLACED";
    }

    Long getId() {
        return id;
    }

    OrderView toView() {
        return new OrderView(id, isbn, quantity, status);
    }
}
