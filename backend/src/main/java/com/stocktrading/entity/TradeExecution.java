package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="trade_executions")
public class TradeExecution {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="order_id") private Order order;
    @Column(nullable=false) private Integer quantity;
    @Column(nullable=false,precision=19,scale=4) private BigDecimal executionPrice;
    @Column(nullable=false,precision=19,scale=4) private BigDecimal grossAmount;
    @Column(nullable=false,precision=19,scale=4) private BigDecimal fee=BigDecimal.ZERO;
    @Column(nullable=false,updatable=false) private Instant executedAt=Instant.now();
    public Long getId(){return id;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public BigDecimal getExecutionPrice(){return executionPrice;} public void setExecutionPrice(BigDecimal v){executionPrice=v;}
    public BigDecimal getGrossAmount(){return grossAmount;} public void setGrossAmount(BigDecimal v){grossAmount=v;}
    public BigDecimal getFee(){return fee;} public void setFee(BigDecimal v){fee=v;}
    public Instant getExecutedAt(){return executedAt;}
}
