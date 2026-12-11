package com.orange.voting;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
            .requestMatchers("/", "/index.html", "/css/*", "/js/app.js", "/uploads/", "/api/public/*", "/login.html", "/login", "/error").permitAll()
            .requestMatchers("/admin.html", "/js/admin.js", "/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login").defaultSuccessUrl("/admin.html", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/").permitAll())
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }
}