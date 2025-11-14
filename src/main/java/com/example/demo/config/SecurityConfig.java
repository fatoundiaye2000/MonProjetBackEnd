// src/main/java/com/example/demo/config/SecurityConfig.java
package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import com.example.demo.security.JWTAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    // ⭐⭐⭐ CORRECTION : Un seul PasswordEncoder ⭐⭐⭐
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ⭐⭐⭐ CORRECTION : Alias pour compatibilité ⭐⭐⭐
    @Bean
    public PasswordEncoder passwordEncoder() {
        return bCryptPasswordEncoder();
    }

    // ⭐⭐⭐ CORRECTION : Ajout du DaoAuthenticationProvider ⭐⭐⭐
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(bCryptPasswordEncoder());
        return authProvider;
    }

    // ⭐⭐⭐ CORRECTION : AuthenticationManager corrigé ⭐⭐⭐
    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Désactiver les sessions
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Désactiver CSRF pour les APIs
            .csrf(csrf -> csrf.disable())
            
            // Configuration CORS
            .cors(cors -> cors.configurationSource(new CorsConfigurationSource() {
                @Override
                public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                    CorsConfiguration config = new CorsConfiguration();
                    
                    // Autoriser les origines
                    config.setAllowedOrigins(Arrays.asList(
                        "http://localhost:5173", 
                        "http://localhost:3000",
                        "http://127.0.0.1:5173"
                    ));
                    
                    // Autoriser les méthodes
                    config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
                    
                    // Autoriser les headers
                    config.setAllowedHeaders(Arrays.asList(
                        "Authorization", 
                        "Content-Type", 
                        "Accept", 
                        "X-Requested-With",
                        "Cache-Control"
                    ));
                    
                    // Exposer les headers
                    config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
                    
                    // Autoriser les credentials
                    config.setAllowCredentials(true);
                    
                    // Cache CORS
                    config.setMaxAge(3600L);
                    
                    return config;
                }
            }))
            
            // Configuration des autorisations
            .authorizeHttpRequests(requests -> 
                requests
                    // Endpoints publics
                    .requestMatchers("/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/login").permitAll()
                    .requestMatchers(HttpMethod.OPTIONS, "/login").permitAll()
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/favicon.ico").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/users/register").permitAll()
                    .requestMatchers("/api/test/**").permitAll()
                    
                   
                    // Règles métier
                    .requestMatchers(HttpMethod.GET, "/api/users/**").hasAnyAuthority("ADMIN", "USER")
                    .requestMatchers(HttpMethod.POST, "/api/users/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/users/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasAuthority("ADMIN")
                    
                    .requestMatchers(HttpMethod.GET, "/api/roles/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/roles/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/roles/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/roles/**").hasAuthority("ADMIN")
                    
                    .requestMatchers(HttpMethod.GET, "/api/evenements/**").hasAnyAuthority("ADMIN", "USER")
                    .requestMatchers(HttpMethod.POST, "/api/evenements/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/evenements/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/evenements/**").hasAuthority("ADMIN")
                    
                    .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasAnyAuthority("ADMIN", "USER")
                    .requestMatchers(HttpMethod.POST, "/api/reservations/**").hasAnyAuthority("ADMIN", "USER")
                    .requestMatchers(HttpMethod.PUT, "/api/reservations/**").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/reservations/**").hasAuthority("ADMIN")
                    
                    // Toutes les autres requêtes nécessitent une authentification
                    .anyRequest().authenticated())
            
            // ⭐⭐⭐ CORRECTION : Configuration d'authentification ⭐⭐⭐
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    // ⭐⭐⭐ CORRECTION : Bean pour le filtre JWT ⭐⭐⭐
    @Bean
    public JWTAuthenticationFilter jwtAuthenticationFilter() throws Exception {
        return new JWTAuthenticationFilter(authenticationManager(), userDetailsService);
    }
}
    