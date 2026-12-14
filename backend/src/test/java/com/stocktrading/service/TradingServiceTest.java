package com.stocktrading.service;

import com.stocktrading.entity.*;
import com.stocktrading.exception.BadRequestException;
import com.stocktrading.repository.*;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TradingServiceTest {
    @Mock PortfolioRepository portfolios;
    @Mock HoldingRepository holdings;
    @Mock TransactionRepository transactions;
    @Mock UserRepository users;
    TradingServiceImpl service;

    @BeforeEach void setup(){
        MockitoAnnotations.openMocks(this);
        service=new TradingServiceImpl(portfolios,holdings,transactions,users);
    }

    @Test void successfulPurchaseUpdatesCashAndHolding(){
        User user=new User(); user.setVirtualBalance(new BigDecimal("100000"));
        Stock stock=new Stock(); stock.setId(1L); stock.setCurrentPrice(new BigDecimal("100"));
        Portfolio portfolio=new Portfolio(); portfolio.setUser(user); portfolio.setRealizedProfitLoss(BigDecimal.ZERO);
        when(portfolios.findByUser(user)).thenReturn(Optional.of(portfolio));
        when(holdings.save(any())).thenAnswer(i->i.getArgument(0));
        when(transactions.save(any())).thenAnswer(i->i.getArgument(0));

        Transaction result=service.buy(user,stock,10);

        assertEquals(new BigDecimal("99000.0000"),user.getVirtualBalance());
        assertEquals(1,portfolio.getHoldings().size());
    }

    @Test void insufficientBalanceIsRejected(){
        User user=new User(); user.setVirtualBalance(new BigDecimal("50"));
        Stock stock=new Stock(); stock.setId(1L); stock.setCurrentPrice(new BigDecimal("100"));
        Portfolio portfolio=new Portfolio(); portfolio.setUser(user);
        when(portfolios.findByUser(user)).thenReturn(Optional.of(portfolio));
        assertThrows(BadRequestException.class,()->service.buy(user,stock,1));
    }

    @Test void cannotSellMoreSharesThanOwned(){
        User user=new User(); user.setVirtualBalance(BigDecimal.ZERO);
        Stock stock=new Stock(); stock.setId(1L); stock.setCurrentPrice(new BigDecimal("100"));
        Portfolio portfolio=new Portfolio(); portfolio.setUser(user);
        PortfolioHolding holding=new PortfolioHolding();holding.setStock(stock);holding.setQuantity(2);holding.setAveragePurchasePrice(new BigDecimal("80"));holding.setPortfolio(portfolio);
        portfolio.getHoldings().add(holding);
        when(portfolios.findByUser(user)).thenReturn(Optional.of(portfolio));
        assertThrows(BadRequestException.class,()->service.sell(user,stock,3));
    }
}
