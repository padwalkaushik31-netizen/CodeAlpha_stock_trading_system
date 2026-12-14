package com.stocktrading.repository;
import com.stocktrading.entity.TradeExecution;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TradeExecutionRepository extends JpaRepository<TradeExecution,Long>{}
