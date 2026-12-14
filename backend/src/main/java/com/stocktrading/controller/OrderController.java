package com.stocktrading.controller;

import com.stocktrading.dto.OrderDtos.CreateOrderRequest;
import com.stocktrading.entity.*;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orders;
    private final UserRepository users;
    public OrderController(OrderService orders,UserRepository users){this.orders=orders;this.users=users;}
    private User current(Authentication auth){return users.findByUsername(auth.getName()).orElseThrow();}

    @PostMapping
    public ResponseEntity<?> place(Authentication auth,@Valid @RequestBody CreateOrderRequest request,
                                    @RequestHeader(value="Idempotency-Key",required=false) String idempotencyKey){
        Order order=orders.placeOrder(current(auth),request,idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse(order));
    }
    @GetMapping
    public List<Map<String,Object>> list(Authentication auth){
        return orders.listOrders(current(auth)).stream().map(this::orderResponse).toList();
    }
    @GetMapping("/{orderId}")
    public Map<String,Object> get(Authentication auth,@PathVariable Long orderId){
        return orderResponse(orders.getOrder(current(auth),orderId));
    }
    @DeleteMapping("/{orderId}")
    public Map<String,Object> cancel(Authentication auth,@PathVariable Long orderId){
        return orderResponse(orders.cancelOrder(current(auth),orderId));
    }
    private Map<String,Object> orderResponse(Order o){
        Map<String,Object> r=new LinkedHashMap<>();
        r.put("id",o.getExternalId());r.put("orderId",o.getId());r.put("symbol",o.getStock().getSymbol());
        r.put("side",o.getSide());r.put("type",o.getType());r.put("status",o.getStatus());
        r.put("quantity",o.getQuantity());r.put("filledQuantity",o.getFilledQuantity());
        r.put("limitPrice",o.getLimitPrice());r.put("triggerPrice",o.getTriggerPrice());
        r.put("averageExecutionPrice",o.getAverageExecutionPrice());r.put("createdAt",o.getCreatedAt());
        r.put("rejectionReason",o.getRejectionReason());
        return r;
    }
}
