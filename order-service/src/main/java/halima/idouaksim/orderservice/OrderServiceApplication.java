package halima.idouaksim.orderservice;

import halima.idouaksim.orderservice.entities.Order;
import halima.idouaksim.orderservice.entities.OrderState;
import halima.idouaksim.orderservice.entities.ProductItem;
import halima.idouaksim.orderservice.repositories.OrderRepository;
import halima.idouaksim.orderservice.repositories.ProductItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner start(OrderRepository orderRepository, ProductItemRepository productItemRepository) {
		return args -> {
			List<String> productIds = List.of("P01", "P02", "P03");
			for (int i = 0; i < 4; i++) {
				Order order = orderRepository.save(Order.builder()
						.id(UUID.randomUUID().toString())
						.date(LocalDate.now())
						.state(OrderState.PENDING)
						.build());
				productIds.forEach(pId -> productItemRepository.save(ProductItem.builder()
						.productId(pId)
						.order(order)
						.quantity(new Random().nextInt(20) + 1)
						.price(Math.random() * 6000 + 1000)
						.build()));
			}
		};
	}
}
