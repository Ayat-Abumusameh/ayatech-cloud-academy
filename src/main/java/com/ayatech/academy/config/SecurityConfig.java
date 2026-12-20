package com.ayatech.academy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


// Security settings for login, logout, password hashing, and page permissions
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Hash user passwords using BCrypt before saving to the database
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Set access rules for each URL based on user role (ADMIN, INSTRUCTOR, STUDENT)
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public pages and files anyone can open
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/manifest.json", "/sw.js", "/services/api").permitAll()
                        // Admin-only pages and stats API
                        .requestMatchers("/users/**", "/logs/**", "/api/stats").hasRole("ADMIN")
                        // Pages allowed for both Admin and Instructor
                        .requestMatchers("/services/new", "/services/edit/**", "/services/delete/**", "/invoices/generate", "/appointments/bulk", "/appointments/edit/**", "/appointments/update/**", "/appointments/delete/**").hasAnyRole("ADMIN", "INSTRUCTOR")
                        // Any other page requires login
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
