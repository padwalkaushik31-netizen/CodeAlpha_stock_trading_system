package com.stocktrading.service;

import com.stocktrading.dto.OrderDtos.CreateOrderRequest;
import com.stocktrading.entity.*;
import com.stocktrading.exception.*;
import com.stocktrading.repository.*;
import com.stocktrading.trading.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orders;
    private final TradeExecutionRepository executions;
    private final StockRepository stocks;
    private final TradingService trading;
    private final PortfolioRepository portfolios;
    private final HoldingRepository holdings;

    public OrderServiceImpl(OrderRepository orders,TradeExecutionRepository executions,StockRepository stocks,
                            TradingService trading,PortfolioRepository portfolios,HoldingRepository holdings){
        this.orders=orders;this.executions=executions;this.stocks=stocks;this.trading=trading;
        this.portfolios=portfolios;this.holdings=holdings;
    }

    @Override @Transactional
    public synchronized Order placeOrder(User user,CreateOrderRequest r,String idempotencyKey){
        if(r.quantity()==null||r.quantity()<1) throw new BadRequestException("Quantity must be positive");
        if(idempotencyKey!=null&&!idempotencyKey.isBlank()){
            Optional<Order> duplicate=orders.findByExternalId(idempotencyKey);
            if(duplicate.isPresent()){
                if(!duplicate.get().getUser().getId().equals(user.getId())) throw new BadRequestException("Idempotency key belongs to another user");
                return duplicate.get();
            }
        }
        Stock stock=stocks.findBySymbol(r.symbol().toUpperCase()).orElseThrow(() -> new ResourceNotFoundException("Stock not found"));
        validatePriceConditions(r,stock);
        validateRisk(user,r,stock);

        Order order=new Order();
        order.setExternalId(idempotencyKey==null||idempotencyKey.isBlank()?UUID.randomUUID().toString():idempotencyKey);
        order.setUser(user);order.setStock(stock);order.setSide(r.side());order.setType(r.type());
        order.setQuantity(r.quantity());order.setLimitPrice(r.limitPrice());order.setTriggerPrice(r.triggerPrice());

        if(r.type()==OrderType.MARKET){
            executeImmediately(order,user,stock,r.quantity());
        } else if(r.type()==OrderType.LIMIT && r.limitPrice()!=null){
            boolean buyCondition=r.side()==OrderSide.BUY&&r.limitPrice().compareTo(stock.getCurrentPrice())>=0;
            boolean sellCondition=r.side()==OrderSide.SELL&&r.limitPrice().compareTo(stock.getCurrentPrice())<=0;
            if(buyCondition||sellCondition) executeImmediately(order,user,stock,r.quantity());
            else {order.setStatus(OrderStatus.OPEN);}
        } else if(r.type()==OrderType.STOP_LOSS||r.type()==OrderType.STOP_LIMIT){
            if(r.triggerPrice()==null) throw new BadRequestException("Trigger price is required");
            boolean triggered=r.side()==OrderSide.BUY
                ? stock.getCurrentPrice().compareTo(r.triggerPrice())>=0
                : stock.getCurrentPrice().compareTo(r.triggerPrice())<=0;
            if(triggered&&r.type()==OrderType.STOP_LOSS) executeImmediately(order,user,stock,r.quantity());
            else if(triggered&&r.type()==OrderType.STOP_LIMIT&&r.limitPrice()!=null){
                boolean permitted=r.side()==OrderSide.BUY
                    ? r.limitPrice().compareTo(stock.getCurrentPrice())>=0
                    : r.limitPrice().compareTo(stock.getCurrentPrice())<=0;
                if(permitted) executeImmediately(order,user,stock,r.quantity()); else order.setStatus(OrderStatus.OPEN);
            } else order.setStatus(OrderStatus.OPEN);
        }
        return orders.save(order);
    }

    private void validatePriceConditions(CreateOrderRequest r,Stock stock){
        if(r.type()==OrderType.LIMIT||r.type()==OrderType.STOP_LIMIT){
            if(r.limitPrice()==null||r.limitPrice().signum()<0) throw new BadRequestException("Limit price must be non-negative");
        }
        if(r.type()==OrderType.STOP_LOSS||r.type()==OrderType.STOP_LIMIT){
            if(r.triggerPrice()==null||r.triggerPrice().signum()<0) throw new BadRequestException("Trigger price must be non-negative");
        }
    }

    private void validateRisk(User user,CreateOrderRequest r,Stock stock){
        if(r.side()==OrderSide.BUY){
            BigDecimal current=r.type()==OrderType.MARKET?stock.getCurrentPrice():
                r.limitPrice()!=null?r.limitPrice():stock.getCurrentPrice();
            BigDecimal value=current.multiply(BigDecimal.valueOf(r.quantity()));
            if(value.compareTo(user.getVirtualBalance())>0) throw new BadRequestException("Insufficient virtual balance");
            if(value.compareTo(BigDecimal.valueOf(500000))>0) throw new BadRequestException("Order exceeds simulated order value limit");
        } else {
            Portfolio portfolio=portfolios.findByUser(user).orElseThrow();
            int owned=portfolio.getHoldings().stream().filter(h->h.getStock().getId().equals(stock.getId())).mapToInt(PortfolioHolding::getQuantity).sum();
            if(r.quantity()>owned) throw new BadRequestException("Insufficient shares");
        }
    }

    private void executeImmediately(Order order,User user,Stock stock,int quantity){
        Transaction tx=order.getSide()==OrderSide.BUY
            ? trading.buy(user,stock,quantity)
            : trading.sell(user,stock,quantity);
        BigDecimal price=tx.getPrice();
        TradeExecution execution=new TradeExecution();
        execution.setOrder(order);execution.setQuantity(quantity);execution.setExecutionPrice(price);
        execution.setGrossAmount(price.multiply(BigDecimal.valueOf(quantity)).setScale(4,java.math.RoundingMode.HALF_UP));
        execution.setFee(BigDecimal.ZERO);
        order.getExecutions().add(execution);
        order.setFilledQuantity(quantity);order.setAverageExecutionPrice(price);order.setStatus(OrderStatus.FILLED);
    }

    @Override @Transactional(readOnly=true)
    public List<Order> listOrders(User user){return orders.findByUserOrderByCreatedAtDesc(user);}

    @Override @Transactional(readOnly=true)
    public Order getOrder(User user,Long orderId){
        Order order=orders.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if(!order.getUser().getId().equals(user.getId())) throw new ResourceNotFoundException("Order not found");
        return order;
    }

    @Override @Transactional
    public Order cancelOrder(User user,Long orderId){
        Order order=getOrder(user,orderId);
        if(order.getStatus()==OrderStatus.FILLED||order.getStatus()==OrderStatus.CANCELLED) throw new BadRequestException("Order cannot be cancelled");
        order.setStatus(OrderStatus.CANCELLED);return orders.save(order);
    }
}
