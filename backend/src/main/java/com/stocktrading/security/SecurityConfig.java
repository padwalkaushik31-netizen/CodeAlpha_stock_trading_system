package com.stocktrading.security;

import com.stocktrading.repository.UserRepository;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(UserRepository users){
        return username -> users.findByUsername(username).map(u->User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles("USER").build())
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
    @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration config)throws Exception{return config.getAuthenticationManager();}
    @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        http.csrf(csrf->csrf.disable()).cors(Customizer.withDefaults())
            .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/api/stocks/**","/api/v1/market/**","/ws/**","/h2-console/**","/error").permitAll().requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());
        http.headers(h->h.frameOptions(f->f.disable()));
        return http.build();
    }
    @Bean CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration c=new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://127.0.0.1:4173","http://localhost:4173","http://127.0.0.1:4174","http://localhost:4174","http://127.0.0.1:5500","http://localhost:5500"));
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("*"));
        CorsConfigurationSource s=new UrlBasedCorsConfigurationSource(); ((UrlBasedCorsConfigurationSource)s).registerCorsConfiguration("/**",c); return s;
    }
}
