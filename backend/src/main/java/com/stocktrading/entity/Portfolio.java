package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="portfolios")
public class Portfolio {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) @JoinColumn(name="user_id", unique=true) private User user;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal realizedProfitLoss=BigDecimal.ZERO;
    @OneToMany(mappedBy="portfolio", cascade=CascadeType.ALL, orphanRemoval=true) private Set<PortfolioHolding> holdings=new HashSet<>();
    @OneToMany(mappedBy="portfolio", cascade=CascadeType.ALL) private List<Transaction> transactions=new ArrayList<>();
    public Portfolio(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public BigDecimal getRealizedProfitLoss(){return realizedProfitLoss;} public void setRealizedProfitLoss(BigDecimal v){realizedProfitLoss=v;}
    public Set<PortfolioHolding> getHoldings(){return holdings;} public void setHoldings(Set<PortfolioHolding> v){holdings=v;}
    public List<Transaction> getTransactions(){return transactions;} public void setTransactions(List<Transaction> v){transactions=v;}
}
