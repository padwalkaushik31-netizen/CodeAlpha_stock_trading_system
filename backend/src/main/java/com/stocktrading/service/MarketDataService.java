package com.stocktrading.service;
import com.stocktrading.entity.Stock;
import java.util.List;

public interface MarketDataService {
 List<Stock> listStocks();
 List<Stock> search(String query);
 Stock getStock(Long id);
 Stock getStockBySymbol(String symbol);
}
