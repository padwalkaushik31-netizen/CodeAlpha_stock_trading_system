package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="stocks")
public class Stock {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=20) private String symbol;
    @Column(nullable=false, length=160) private String companyName;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal currentPrice;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal previousClose;
    @Column(length=80) private String sector;
    @Column(length=30) private String marketStatus="SIMULATED";
    public Stock(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getSymbol(){return symbol;} public void setSymbol(String v){symbol=v;}
    public String getCompanyName(){return companyName;} public void setCompanyName(String v){companyName=v;}
    public BigDecimal getCurrentPrice(){return currentPrice;} public void setCurrentPrice(BigDecimal v){currentPrice=v;}
    public BigDecimal getPreviousClose(){return previousClose;} public void setPreviousClose(BigDecimal v){previousClose=v;}
    public String getSector(){return sector;} public void setSector(String v){sector=v;}
    public String getMarketStatus(){return marketStatus;} public void setMarketStatus(String v){marketStatus=v;}
}
