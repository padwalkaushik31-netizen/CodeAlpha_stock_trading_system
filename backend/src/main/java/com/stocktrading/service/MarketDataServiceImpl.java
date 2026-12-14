package com.stocktrading.service;
import com.stocktrading.entity.Stock;
import com.stocktrading.exception.ResourceNotFoundException;
import com.stocktrading.repository.StockRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MarketDataServiceImpl implements MarketDataService {
    private final StockRepository stocks;
    public MarketDataServiceImpl(StockRepository stocks){this.stocks=stocks;}
    @Override public List<Stock> listStocks(){return stocks.findAll();}
    @Override public List<Stock> search(String query){
        if(query==null||query.isBlank()) return stocks.findAll();
        return stocks.findBySymbolContainingIgnoreCaseOrCompanyNameContainingIgnoreCase(query,query);
    }
    @Override public Stock getStock(Long id){return stocks.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stock not found")); }
    @Override public Stock getStockBySymbol(String symbol){return stocks.findBySymbol(symbol.toUpperCase()).orElseThrow(() -> new ResourceNotFoundException("Stock not found")); }
}
