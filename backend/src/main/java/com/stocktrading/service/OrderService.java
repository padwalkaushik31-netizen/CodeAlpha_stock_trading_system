package com.stocktrading.service;

import com.stocktrading.dto.OrderDtos.CreateOrderRequest;
import com.stocktrading.entity.Order;
import com.stocktrading.entity.User;
import java.util.List;

public interface OrderService {
    Order placeOrder(User user, CreateOrderRequest request, String idempotencyKey);
    List<Order> listOrders(User user);
    Order getOrder(User user, Long orderId);
    Order cancelOrder(User user, Long orderId);
}
