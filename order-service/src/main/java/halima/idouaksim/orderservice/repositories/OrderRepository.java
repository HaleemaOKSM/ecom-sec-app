package halima.idouaksim.orderservice.repositories;

import halima.idouaksim.orderservice.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {}
