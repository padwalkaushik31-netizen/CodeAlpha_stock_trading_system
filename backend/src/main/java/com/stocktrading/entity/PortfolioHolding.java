package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="portfolio_holdings", uniqueConstraints=@UniqueConstraint(columnNames={"portfolio_id","stock_id"}))
public class PortfolioHolding {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="portfolio_id") private Portfolio portfolio;
    @ManyToOne(optional=false) @JoinColumn(name="stock_id") private Stock stock;
    @Column(nullable=false) private Integer quantity;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal averagePurchasePrice;
    public PortfolioHolding(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Portfolio getPortfolio(){return portfolio;} public void setPortfolio(Portfolio v){portfolio=v;}
    public Stock getStock(){return stock;} public void setStock(Stock v){stock=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    public BigDecimal getAveragePurchasePrice(){return averagePurchasePrice;} public void setAveragePurchasePrice(BigDecimal v){averagePurchasePrice=v;}
}
