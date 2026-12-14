package com.stocktrading.entity;

import com.stocktrading.trading.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name="orders")
public class Order {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=36) private String externalId;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") private User user;
    @ManyToOne(optional=false) @JoinColumn(name="stock_id") private Stock stock;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderSide side;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderType type;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status;
    @Column(nullable=false) private Integer quantity;
    @Column(nullable=false) private Integer filledQuantity=0;
    @Column(precision=19,scale=4) private BigDecimal limitPrice;
    @Column(precision=19,scale=4) private BigDecimal triggerPrice;
    @Column(precision=19,scale=4) private BigDecimal averageExecutionPrice;
    @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();
    @Version private Long version;
    @Column(length=255) private String rejectionReason;
    @OneToMany(mappedBy="order",cascade=CascadeType.ALL) private List<TradeExecution> executions=new ArrayList<>();

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getExternalId(){return externalId;} public void setExternalId(String v){externalId=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public Stock getStock(){return stock;} public void setStock(Stock v){stock=v;}
    public OrderSide getSide(){return side;} public void setSide(OrderSide v){side=v;}
    public OrderType getType(){return type;} public void setType(OrderType v){type=v;}
    public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public Integer getFilledQuantity(){return filledQuantity;} public void setFilledQuantity(Integer v){filledQuantity=v;}
    public BigDecimal getLimitPrice(){return limitPrice;} public void setLimitPrice(BigDecimal v){limitPrice=v;}
    public BigDecimal getTriggerPrice(){return triggerPrice;} public void setTriggerPrice(BigDecimal v){triggerPrice=v;}
    public BigDecimal getAverageExecutionPrice(){return averageExecutionPrice;} public void setAverageExecutionPrice(BigDecimal v){averageExecutionPrice=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public String getRejectionReason(){return rejectionReason;} public void setRejectionReason(String v){rejectionReason=v;}
    public List<TradeExecution> getExecutions(){return executions;}
    @PreUpdate void updateTime(){updatedAt=Instant.now();}
}
