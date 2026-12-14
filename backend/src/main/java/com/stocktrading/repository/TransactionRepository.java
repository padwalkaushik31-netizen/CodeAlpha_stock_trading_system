package com.stocktrading.repository;
import com.stocktrading.entity.Transaction;
import com.stocktrading.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransactionRepository extends JpaRepository<Transaction,Long>{
 List<Transaction> findByPortfolioOrderByCreatedAtDesc(Portfolio portfolio);
}
