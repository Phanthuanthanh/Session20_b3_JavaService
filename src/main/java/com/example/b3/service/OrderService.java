package com.example.b3.service;

import com.example.b3.dto.OrderSummaryDTO;
import com.example.b3.entity.AppUser;
import com.example.b3.entity.PurchaseOrder;
import com.example.b3.repository.AppUserRepository;
import com.example.b3.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser currentUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Khong tim thay User"));

        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAllByUser(currentUser);

        double totalSpent = allOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = allOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}