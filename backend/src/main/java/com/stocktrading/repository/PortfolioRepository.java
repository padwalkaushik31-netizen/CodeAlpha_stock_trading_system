package com.stocktrading.repository;
import com.stocktrading.entity.Portfolio;
import com.stocktrading.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PortfolioRepository extends JpaRepository<Portfolio,Long>{
 Optional<Portfolio> findByUser(User user);
}
