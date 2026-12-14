package com.stocktrading.repository;
import com.stocktrading.entity.PortfolioSnapshot;
import com.stocktrading.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SnapshotRepository extends JpaRepository<PortfolioSnapshot,Long>{
 List<PortfolioSnapshot> findByPortfolioOrderBySnapshotDateAsc(Portfolio portfolio);
}
