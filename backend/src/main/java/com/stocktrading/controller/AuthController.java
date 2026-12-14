package com.stocktrading.controller;

import com.stocktrading.dto.Dtos.*;
import com.stocktrading.entity.*;
import com.stocktrading.exception.DuplicateResourceException;
import com.stocktrading.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PortfolioRepository portfolios;
    private final WatchlistRepository watchlists;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    public AuthController(UserRepository users,PortfolioRepository portfolios,WatchlistRepository watchlists,PasswordEncoder encoder,AuthenticationManager authenticationManager){
        this.users=users;this.portfolios=portfolios;this.watchlists=watchlists;this.encoder=encoder;this.authenticationManager=authenticationManager;
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
        if(users.findByUsername(r.username()).isPresent()||users.findByEmail(r.email()).isPresent()) throw new DuplicateResourceException("Username or email already exists");
        User u=new User(); u.setFullName(r.fullName()); u.setEmail(r.email()); u.setUsername(r.username()); u.setPasswordHash(encoder.encode(r.password())); u.setVirtualBalance(new BigDecimal("100000.0000"));
        Portfolio p=new Portfolio();p.setUser(u);p.setRealizedProfitLoss(BigDecimal.ZERO);
        Watchlist w=new Watchlist();w.setUser(u);u.setPortfolio(p);u.setWatchlist(w);
        users.save(u); portfolios.save(p); watchlists.save(w);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Registration successful","username",u.getUsername()));
    }
    @PostMapping("/login")
    public Map<String,Object> login(@Valid @RequestBody LoginRequest r){
        Authentication a=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(r.username(),r.password()));
        User u=users.findByUsername(r.username()).orElseThrow();
        return Map.of("message","Login successful","username",u.getUsername(),"fullName",u.getFullName());
    }
}
