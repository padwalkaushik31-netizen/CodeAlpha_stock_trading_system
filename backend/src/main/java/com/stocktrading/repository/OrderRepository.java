package com.stocktrading.repository;

import com.stocktrading.entity.Order;
import com.stocktrading.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface OrderRepository extends JpaRepository<Order,Long> {
    Optional<Order> findByExternalId(String externalId);
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
