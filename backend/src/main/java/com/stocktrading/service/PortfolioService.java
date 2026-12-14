package com.stocktrading.service;
import com.stocktrading.entity.User;
import java.util.Map;

public interface PortfolioService {
 Map<String,Object> getPortfolio(User user);
 Map<String,Object> getDashboard(User user);
}
