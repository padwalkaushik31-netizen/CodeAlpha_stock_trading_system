package com.stocktrading.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name="watchlists")
public class Watchlist {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) @JoinColumn(name="user_id", unique=true) private User user;
    @OneToMany(mappedBy="watchlist", cascade=CascadeType.ALL, orphanRemoval=true) private Set<WatchlistItem> items=new HashSet<>();
    public Watchlist(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public User getUser(){return user;}
    public void setUser(User v){user=v;}
    public Set<WatchlistItem> getItems(){return items;} public void setItems(Set<WatchlistItem> v){items=v;}
}
