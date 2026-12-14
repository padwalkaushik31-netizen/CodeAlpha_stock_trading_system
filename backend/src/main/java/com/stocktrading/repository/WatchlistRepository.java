package com.stocktrading.repository;
import com.stocktrading.entity.Watchlist;
import com.stocktrading.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface WatchlistRepository extends JpaRepository<Watchlist,Long>{
 Optional<Watchlist> findByUser(User user);
}
