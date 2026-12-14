package com.stocktrading.repository;
import com.stocktrading.entity.PortfolioHolding;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HoldingRepository extends JpaRepository<PortfolioHolding,Long>{}
