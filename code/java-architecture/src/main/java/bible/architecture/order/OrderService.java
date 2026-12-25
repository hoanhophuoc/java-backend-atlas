package bible.architecture.order;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    OrderView place(String isbn, int quantity);

    List<OrderView> findAll();

    Optional<OrderView> findById(long id);
}
