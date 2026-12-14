package com.stocktrading.repository;
import com.stocktrading.entity.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WatchlistItemRepository extends JpaRepository<WatchlistItem,Long>{}
