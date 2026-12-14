package com.stocktrading.entity;

import jakarta.persistence.*;

@Entity
@Table(name="watchlist_items", uniqueConstraints=@UniqueConstraint(columnNames={"watchlist_id","stock_id"}))
public class WatchlistItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="watchlist_id") private Watchlist watchlist;
    @ManyToOne(optional=false) @JoinColumn(name="stock_id") private Stock stock;
    public WatchlistItem(){}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Watchlist getWatchlist(){return watchlist;} public void setWatchlist(Watchlist v){watchlist=v;}
    public Stock getStock(){return stock;} public void setStock(Stock v){stock=v;}
}
