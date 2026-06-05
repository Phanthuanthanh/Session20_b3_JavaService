package com.example.b3.repository;

import com.example.b3.entity.AppUser;
import com.example.b3.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findAllByUser(AppUser user);
}