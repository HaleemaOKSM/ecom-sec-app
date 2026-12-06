package halima.idouaksim.orderservice.repositories;

import halima.idouaksim.orderservice.entities.ProductItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductItemRepository extends JpaRepository<ProductItem, Long> {}
