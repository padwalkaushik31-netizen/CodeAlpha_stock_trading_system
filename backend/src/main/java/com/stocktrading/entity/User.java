package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=120) private String fullName;
    @Column(nullable=false, unique=true, length=180) private String email;
    @Column(nullable=false, unique=true, length=80) private String username;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal virtualBalance;
    @Column(nullable=false, updatable=false) private Instant createdAt = Instant.now();
    @Column(nullable=false) private Instant updatedAt = Instant.now();
    @OneToOne(mappedBy="user", cascade=CascadeType.ALL, orphanRemoval=true) private Portfolio portfolio;
    @OneToOne(mappedBy="user", cascade=CascadeType.ALL, orphanRemoval=true) private Watchlist watchlist;
    public User() {}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public BigDecimal getVirtualBalance(){return virtualBalance;} public void setVirtualBalance(BigDecimal v){virtualBalance=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public Portfolio getPortfolio(){return portfolio;} public void setPortfolio(Portfolio v){portfolio=v;}
    public Watchlist getWatchlist(){return watchlist;} public void setWatchlist(Watchlist v){watchlist=v;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
}
