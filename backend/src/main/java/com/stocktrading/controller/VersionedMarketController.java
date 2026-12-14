package com.stocktrading.controller;

import com.stocktrading.entity.Stock;
import com.stocktrading.repository.StockRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/market")
public class VersionedMarketController {
    private final StockRepository stocks;
    public VersionedMarketController(StockRepository stocks){this.stocks=stocks;}

    @GetMapping("/stocks")
    public List<Stock> stocks(){return stocks.findAll();}

    @GetMapping("/stocks/{symbol}")
    public Stock stock(@PathVariable String symbol){
        return stocks.findBySymbol(symbol.toUpperCase()).orElseThrow();
    }

    @GetMapping("/overview")
    public Map<String,Object> overview(){
        List<Stock> all=stocks.findAll();
        return Map.of("marketStatus","SIMULATED","provider","SimulatedMarketDataProvider","indices",List.of(
            Map.of("symbol","NIFTY 50","value",24296.80,"changePercent",0.42),
            Map.of("symbol","SENSEX","value",79857.60,"changePercent",0.36),
            Map.of("symbol","BANK NIFTY","value",52384.10,"changePercent",-0.18)
        ),"stocks",all);
    }

    @GetMapping("/sectors")
    public Map<String,Object> sectors(){
        return Map.of("message","Aggregated simulated sector performance","status","SIMULATED");
    }
}
