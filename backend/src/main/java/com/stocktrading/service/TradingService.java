package com.stocktrading.service;
import com.stocktrading.entity.*;
import com.stocktrading.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;

public interface TradingService {
 Transaction buy(User user, Stock stock, int quantity);
 Transaction sell(User user, Stock stock, int quantity);
}
