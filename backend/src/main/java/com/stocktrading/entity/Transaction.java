package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="transactions")
public class Transaction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="portfolio_id") private Portfolio portfolio;
    @ManyToOne(optional=false) @JoinColumn(name="stock_id") private Stock stock;
    @Column(nullable=false, length=10) private String type;
    @Column(nullable=false) private Integer quantity;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal price;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal totalAmount;
    @Column(precision=19, scale=4) private BigDecimal realizedProfitLoss;
    @Column(nullable=false, length=20) private String status="COMPLETED";
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    public Transaction(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Portfolio getPortfolio(){return portfolio;} public void setPortfolio(Portfolio v){portfolio=v;}
    public Stock getStock(){return stock;} public void setStock(Stock v){stock=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
    public BigDecimal getRealizedProfitLoss(){return realizedProfitLoss;} public void setRealizedProfitLoss(BigDecimal v){realizedProfitLoss=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;}
}
