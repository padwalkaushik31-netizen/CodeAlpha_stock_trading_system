package com.stocktrading.service;

import com.stocktrading.entity.*;
import com.stocktrading.exception.BadRequestException;
import com.stocktrading.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TradingServiceImpl implements TradingService {
    private final PortfolioRepository portfolios;
    private final HoldingRepository holdings;
    private final TransactionRepository transactions;
    private final UserRepository users;

    public TradingServiceImpl(PortfolioRepository portfolios, HoldingRepository holdings, TransactionRepository transactions, UserRepository users){
        this.portfolios=portfolios; this.holdings=holdings; this.transactions=transactions; this.users=users;
    }

    @Override @Transactional
    public Transaction buy(User user, Stock stock, int quantity) {
        if(quantity<=0) throw new BadRequestException("Quantity must be positive");
        Portfolio portfolio=portfolios.findByUser(user).orElseThrow();
        BigDecimal total=stock.getCurrentPrice().multiply(BigDecimal.valueOf(quantity)).setScale(4,RoundingMode.HALF_UP);
        if(user.getVirtualBalance().compareTo(total)<0) throw new BadRequestException("Insufficient virtual balance");

        PortfolioHolding holding=portfolio.getHoldings().stream().filter(h->h.getStock().getId().equals(stock.getId())).findFirst().orElse(null);
        if(holding==null){
            holding=new PortfolioHolding();
            holding.setPortfolio(portfolio); holding.setStock(stock);
            holding.setQuantity(quantity); holding.setAveragePurchasePrice(stock.getCurrentPrice());
            portfolio.getHoldings().add(holding); holdings.save(holding);
        } else {
            BigDecimal oldInvestment=holding.getAveragePurchasePrice().multiply(BigDecimal.valueOf(holding.getQuantity()));
            BigDecimal newInvestment=stock.getCurrentPrice().multiply(BigDecimal.valueOf(quantity));
            int newQuantity=holding.getQuantity()+quantity;
            holding.setAveragePurchasePrice(oldInvestment.add(newInvestment).divide(BigDecimal.valueOf(newQuantity),4,RoundingMode.HALF_UP));
            holding.setQuantity(newQuantity); holdings.save(holding);
        }
        user.setVirtualBalance(user.getVirtualBalance().subtract(total));
        users.save(user);
        Transaction tx=new Transaction();
        tx.setPortfolio(portfolio); tx.setStock(stock); tx.setType("BUY"); tx.setQuantity(quantity);
        tx.setPrice(stock.getCurrentPrice()); tx.setTotalAmount(total); tx.setStatus("COMPLETED");
        return transactions.save(tx);
    }

    @Override @Transactional
    public Transaction sell(User user, Stock stock, int quantity) {
        if(quantity<=0) throw new BadRequestException("Quantity must be positive");
        Portfolio portfolio=portfolios.findByUser(user).orElseThrow();
        PortfolioHolding holding=portfolio.getHoldings().stream().filter(h->h.getStock().getId().equals(stock.getId())).findFirst()
            .orElseThrow(() -> new BadRequestException("No shares owned"));
        if(quantity>holding.getQuantity()) throw new BadRequestException("Insufficient shares");

        BigDecimal sellAmount=stock.getCurrentPrice().multiply(BigDecimal.valueOf(quantity)).setScale(4,RoundingMode.HALF_UP);
        BigDecimal cost=holding.getAveragePurchasePrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal realized=sellAmount.subtract(cost).setScale(4,RoundingMode.HALF_UP);

        int remaining=holding.getQuantity()-quantity;
        if(remaining==0){ portfolio.getHoldings().remove(holding); holdings.delete(holding); }
        else { holding.setQuantity(remaining); holdings.save(holding); }
        user.setVirtualBalance(user.getVirtualBalance().add(sellAmount));
        users.save(user);
        portfolio.setRealizedProfitLoss(portfolio.getRealizedProfitLoss().add(realized));

        Transaction tx=new Transaction();
        tx.setPortfolio(portfolio); tx.setStock(stock); tx.setType("SELL"); tx.setQuantity(quantity);
        tx.setPrice(stock.getCurrentPrice()); tx.setTotalAmount(sellAmount);
        tx.setRealizedProfitLoss(realized); tx.setStatus("COMPLETED");
        return transactions.save(tx);
    }
}
