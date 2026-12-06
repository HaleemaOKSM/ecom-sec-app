package halima.idouaksim.orderservice.restClients;

import halima.idouaksim.orderservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import halima.idouaksim.orderservice.security.FeignInterceptor;
import java.util.List;

@FeignClient(name = "inventory-service", url = "http://localhost:8087", configuration = FeignInterceptor.class)
public interface InventoryRestClient {
    @GetMapping("/api/products")
    List<Product> getAllProducts();

    @GetMapping("/api/products/{id}")
    Product findProductById(@PathVariable String id);
}
