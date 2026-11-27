package halima.idouaksim.inventoryservice.repository;

import halima.idouaksim.inventoryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {}
