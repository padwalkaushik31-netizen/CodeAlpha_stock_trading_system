package com.stocktrading.config;

import com.stocktrading.entity.*;
import com.stocktrading.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner initialize(StockRepository stocks,UserRepository users,PortfolioRepository portfolios,WatchlistRepository watchlists,PasswordEncoder encoder){
        return args->{
            if(stocks.count()==0){
                add(stocks,"RELIANCE","Reliance Industries",new BigDecimal("2952.4000"),new BigDecimal("2928.1000"),"Conglomerate");
                add(stocks,"TCS","Tata Consultancy Services",new BigDecimal("4128.7500"),new BigDecimal("4086.2000"),"Technology");
                add(stocks,"INFY","Infosys",new BigDecimal("1924.6000"),new BigDecimal("1948.3000"),"Technology");
                add(stocks,"HDFCBANK","HDFC Bank",new BigDecimal("1685.2000"),new BigDecimal("1672.8000"),"Finance");
                add(stocks,"ICICIBANK","ICICI Bank",new BigDecimal("1126.4500"),new BigDecimal("1134.1000"),"Finance");
                add(stocks,"ITC","ITC",new BigDecimal("448.7500"),new BigDecimal("443.2000"),"Consumer");
                add(stocks,"WIPRO","Wipro",new BigDecimal("286.3000"),new BigDecimal("290.1500"),"Technology");
                add(stocks,"TATAMOTORS","Tata Motors",new BigDecimal("982.6500"),new BigDecimal("965.4000"),"Automotive");
                add(stocks,"SBIN","State Bank of India",new BigDecimal("818.5000"),new BigDecimal("824.3000"),"Finance");
                add(stocks,"BHARTIARTL","Bharti Airtel",new BigDecimal("1542.8000"),new BigDecimal("1528.6000"),"Telecom");
            }
            if(users.findByUsername("demo").isEmpty()){
                User u=new User(); u.setFullName("Demo User"); u.setEmail("demo@northstar.local"); u.setUsername("demo");
                u.setPasswordHash(encoder.encode("demo123")); u.setVirtualBalance(new BigDecimal("100000.0000"));
                Portfolio p=new Portfolio(); p.setUser(u); p.setRealizedProfitLoss(BigDecimal.ZERO);
                Watchlist w=new Watchlist(); w.setUser(u);
                u.setPortfolio(p); u.setWatchlist(w);
                users.save(u); portfolios.save(p); watchlists.save(w);
            }
        };
    }
    private void add(StockRepository r,String symbol,String name,java.math.BigDecimal current,java.math.BigDecimal previous,String sector){
        Stock s=new Stock(); s.setSymbol(symbol); s.setCompanyName(name); s.setCurrentPrice(current.setScale(4)); s.setPreviousClose(previous.setScale(4)); s.setSector(sector); s.setMarketStatus("SIMULATED"); r.save(s);
    }
}
