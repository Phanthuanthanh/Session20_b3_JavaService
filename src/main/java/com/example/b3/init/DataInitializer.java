package com.example.b3.init;

import com.example.b3.entity.*;
import com.example.b3.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public void run(String... args) {
        if (appUserRepository.count() == 0) {
            AppUser user = appUserRepository.save(AppUser.builder()
                    .username("inventory_user").password("123456").email("user@inventory.com").build());

            Product p1 = productRepository.save(Product.builder().name("Laptop Dell").price(1500.0).build());
            Product p2 = productRepository.save(Product.builder().name("Chuot Logitech").price(50.0).build());
            Product p3 = productRepository.save(Product.builder().name("Ban Phim Co").price(100.0).build());

            PurchaseOrder completedOrder = purchaseOrderRepository.save(PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now()).status("COMPLETED").user(user).build());
            orderItemRepository.save(OrderItem.builder().order(completedOrder).product(p1).quantity(1).unitPrice(1500.0).build());
            orderItemRepository.save(OrderItem.builder().order(completedOrder).product(p2).quantity(2).unitPrice(50.0).build());

            PurchaseOrder pendingOrder = purchaseOrderRepository.save(PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now()).status("PENDING").user(user).build());
            orderItemRepository.save(OrderItem.builder().order(pendingOrder).product(p3).quantity(1).unitPrice(100.0).build());
        }
    }
}