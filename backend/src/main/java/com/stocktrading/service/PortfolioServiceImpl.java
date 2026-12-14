package com.stocktrading.service;

import com.stocktrading.entity.*;
import com.stocktrading.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class PortfolioServiceImpl implements PortfolioService {
    private final PortfolioRepository portfolios;
    private final StockRepository stocks;
    private final SnapshotRepository snapshots;
    private final TransactionRepository transactions;

    public PortfolioServiceImpl(PortfolioRepository portfolios, StockRepository stocks, SnapshotRepository snapshots, TransactionRepository transactions){
        this.portfolios=portfolios; this.stocks=stocks; this.snapshots=snapshots; this.transactions=transactions;
    }

    @Override @Transactional(readOnly=true)
    public Map<String,Object> getPortfolio(User user){
        Portfolio p=portfolios.findByUser(user).orElseThrow();
        List<Map<String,Object>> holdings=new ArrayList<>();
        BigDecimal invested=BigDecimal.ZERO,current=BigDecimal.ZERO;
        for(PortfolioHolding h:p.getHoldings()){
            BigDecimal investment=h.getAveragePurchasePrice().multiply(BigDecimal.valueOf(h.getQuantity()));
            BigDecimal value=h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity()));
            BigDecimal pnl=value.subtract(investment);
            invested=invested.add(investment); current=current.add(value);
            BigDecimal percent=investment.signum()==0?BigDecimal.ZERO:pnl.divide(investment,4,RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("symbol",h.getStock().getSymbol()); row.put("companyName",h.getStock().getCompanyName());
            row.put("quantity",h.getQuantity()); row.put("averagePurchasePrice",h.getAveragePurchasePrice());
            row.put("currentPrice",h.getStock().getCurrentPrice()); row.put("investment",investment);
            row.put("currentValue",value); row.put("profitLoss",pnl); row.put("profitLossPercent",percent);
            holdings.add(row);
        }
        BigDecimal unrealized=current.subtract(invested);
        Map<String,Object> response=new LinkedHashMap<>();
        response.put("availableCash",user.getVirtualBalance()); response.put("totalInvestment",invested);
        response.put("currentValue",current); response.put("unrealizedProfitLoss",unrealized);
        response.put("realizedProfitLoss",p.getRealizedProfitLoss()); response.put("holdings",holdings);
        response.put("snapshots",snapshots.findByPortfolioOrderBySnapshotDateAsc(p).stream().map(s->Map.of(
            "date",s.getSnapshotDate().toString(),"totalInvestment",s.getTotalInvestment(),"currentValue",s.getCurrentValue())).toList());
        return response;
    }

    @Override @Transactional(readOnly=true)
    public Map<String,Object> getDashboard(User user){
        Map<String,Object> dashboard=new LinkedHashMap<>(getPortfolio(user));
        dashboard.put("portfolioValue",user.getVirtualBalance().add((BigDecimal)((Map<String,Object>)dashboard).get("currentValue")));
        List<Stock> gainers=stocks.findAll().stream().sorted(Comparator.comparing(s->s.getCurrentPrice().subtract(s.getPreviousClose()),Comparator.reverseOrder())).limit(5).toList();
        List<Map<String,Object>> gainersDto=gainers.stream().map(s->{
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("symbol",s.getSymbol());m.put("companyName",s.getCompanyName());
            m.put("currentPrice",s.getCurrentPrice());m.put("previousClose",s.getPreviousClose());m.put("sector",s.getSector());
            return m;
        }).toList();
        dashboard.put("topGainers",gainersDto);
        List<Stock> losers=new ArrayList<>(gainers); Collections.reverse(losers);
        List<Map<String,Object>> losersDto=losers.stream().limit(5).map(s->{
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("symbol",s.getSymbol());m.put("companyName",s.getCompanyName());
            m.put("currentPrice",s.getCurrentPrice());m.put("previousClose",s.getPreviousClose());m.put("sector",s.getSector());
            return m;
        }).toList();
        dashboard.put("topLosers",losersDto);
        List<Map<String,Object>> recent=transactions.findByPortfolioOrderByCreatedAtDesc(portfolios.findByUser(user).orElseThrow()).stream().limit(5).map(tx->{
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",tx.getId());m.put("symbol",tx.getStock().getSymbol());m.put("type",tx.getType());
            m.put("quantity",tx.getQuantity());m.put("price",tx.getPrice());m.put("totalAmount",tx.getTotalAmount());
            m.put("status",tx.getStatus());m.put("createdAt",tx.getCreatedAt().toString());
            return m;
        }).toList();
        dashboard.put("recentTransactions",recent);
        return dashboard;
    }
}
