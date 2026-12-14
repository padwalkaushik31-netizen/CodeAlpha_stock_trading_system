package com.stocktrading.controller;

import com.stocktrading.dto.Dtos.*;
import com.stocktrading.entity.*;
import com.stocktrading.repository.*;
import com.stocktrading.service.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class AppController {
    private final UserRepository users;
    private final StockRepository stocks;
    private final MarketDataService market;
    private final TradingService trading;
    private final PortfolioService portfolios;
    private final TransactionRepository transactions;
    private final PortfolioRepository portfolioRepository;
    private final WatchlistRepository watchlists;
    private final WatchlistItemRepository watchlistItems;

    public AppController(UserRepository users,StockRepository stocks,MarketDataService market,TradingService trading,PortfolioService portfolios,TransactionRepository transactions,PortfolioRepository portfolioRepository,WatchlistRepository watchlists,WatchlistItemRepository watchlistItems){
        this.users=users;this.stocks=stocks;this.market=market;this.trading=trading;this.portfolios=portfolios;this.transactions=transactions;this.portfolioRepository=portfolioRepository;this.watchlists=watchlists;this.watchlistItems=watchlistItems;
    }
    private User current(Authentication auth){return users.findByUsername(auth.getName()).orElseThrow();}

    @GetMapping("/api/dashboard") public Map<String,Object> dashboard(Authentication auth){return portfolios.getDashboard(current(auth));}
    @GetMapping("/api/stocks") public List<Stock> stocks(){return market.listStocks();}
    @GetMapping("/api/stocks/{id}") public Stock stock(@PathVariable Long id){return market.getStock(id);}
    @GetMapping("/api/stocks/search") public List<Stock> search(@RequestParam(required=false,defaultValue="") String q){return market.search(q);}
    @PostMapping("/api/trading/buy")
    public ResponseEntity<?> buy(Authentication auth,@Valid @RequestBody TradeRequest r){
        Stock stock=market.getStockBySymbol(r.symbol()); Transaction tx=trading.buy(current(auth),stock,r.quantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Purchase completed","transactionId",tx.getId(),"symbol",stock.getSymbol(),"quantity",tx.getQuantity(),"totalAmount",tx.getTotalAmount()));
    }
    @PostMapping("/api/trading/sell")
    public ResponseEntity<?> sell(Authentication auth,@Valid @RequestBody TradeRequest r){
        Stock stock=market.getStockBySymbol(r.symbol()); Transaction tx=trading.sell(current(auth),stock,r.quantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Sale completed","transactionId",tx.getId(),"symbol",stock.getSymbol(),"quantity",tx.getQuantity(),"totalAmount",tx.getTotalAmount(),"realizedProfitLoss",tx.getRealizedProfitLoss()));
    }
    @GetMapping("/api/portfolio") public Map<String,Object> portfolio(Authentication auth){return portfolios.getPortfolio(current(auth));}
    @GetMapping("/api/portfolio/performance") public Map<String,Object> performance(Authentication auth){return portfolios.getPortfolio(current(auth));}
    @GetMapping("/api/transactions")
    public List<Map<String,Object>> transactionList(Authentication auth){
        User u=current(auth); Portfolio p=portfolioRepository.findByUser(u).orElseThrow();
        List<Map<String,Object>> result=new ArrayList<>();
        for(Transaction tx:transactions.findByPortfolioOrderByCreatedAtDesc(p)){
            result.add(Map.of("id",tx.getId(),"symbol",tx.getStock().getSymbol(),"companyName",tx.getStock().getCompanyName(),"type",tx.getType(),"quantity",tx.getQuantity(),"price",tx.getPrice(),"totalAmount",tx.getTotalAmount(),"status",tx.getStatus(),"createdAt",tx.getCreatedAt().toString()));
        }
        return result;
    }
    @GetMapping("/api/watchlist")
    public List<Stock> watchlist(Authentication auth){
        User u=current(auth); Watchlist w=watchlists.findByUser(u).orElseThrow();
        return w.getItems().stream().map(WatchlistItem::getStock).toList();
    }
    @PostMapping("/api/watchlist")
    public ResponseEntity<?> addWatchlist(Authentication auth,@RequestBody Map<String,Object> body){
        Long stockId=Long.valueOf(body.get("stockId").toString());
        Stock stock=market.getStock(stockId); Watchlist w=watchlists.findByUser(current(auth)).orElseThrow();
        boolean exists=w.getItems().stream().anyMatch(i->i.getStock().getId().equals(stockId));
        if(!exists){WatchlistItem item=new WatchlistItem();item.setWatchlist(w);item.setStock(stock);watchlistItems.save(item);}
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Added to watchlist","stockId",stockId));
    }
    @DeleteMapping("/api/watchlist/{stockId}")
    public Map<String,Object> removeWatchlist(Authentication auth,@PathVariable Long stockId){
        Watchlist w=watchlists.findByUser(current(auth)).orElseThrow();
        w.getItems().stream().filter(i->i.getStock().getId().equals(stockId)).findFirst().ifPresent(item->watchlistItems.delete(item));
        return Map.of("message","Removed from watchlist","stockId",stockId);
    }
    @GetMapping("/api/profile")
    public Map<String,Object> profile(Authentication auth){User u=current(auth);return Map.of("fullName",u.getFullName(),"email",u.getEmail(),"username",u.getUsername());}
    @PutMapping("/api/profile")
    public Map<String,Object> updateProfile(Authentication auth,@Valid @RequestBody ProfileUpdateRequest r){
        User u=current(auth);if(r.fullName()!=null&&!r.fullName().isBlank())u.setFullName(r.fullName());if(r.email()!=null&&!r.email().isBlank())u.setEmail(r.email());users.save(u);
        return Map.of("fullName",u.getFullName(),"email",u.getEmail(),"username",u.getUsername());
    }
}
