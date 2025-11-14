// src/main/java/com/example/demo/security/JWTAuthenticationFilter.java
package com.example.demo.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;

// ⭐⭐⭐ CORRECTION : Classe pour recevoir les credentials de login ⭐⭐⭐
class LoginRequest {
    private String email;
    private String password;
    
    public LoginRequest() {}
    
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

public class JWTAuthenticationFilter extends OncePerRequestFilter {
    
    private AuthenticationManager authenticationManager;
    private UserDetailsService userDetailsService;
    
    public JWTAuthenticationFilter(AuthenticationManager authenticationManager, UserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain)
            throws ServletException, IOException {
        
        // ⭐⭐⭐ 1. SI C'EST UN LOGIN → GÉNÉRER LE TOKEN ⭐⭐⭐
        if (request.getServletPath().equals("/login") && request.getMethod().equals("POST")) {
            handleLogin(request, response);
            return;
        }
        
        // ⭐⭐⭐ 2. SINON → VÉRIFIER LE TOKEN ⭐⭐⭐
        handleTokenVerification(request, response, filterChain);
    }
    
    // ⭐⭐⭐ MÉTHODE POUR LE LOGIN - VERSION CORRIGÉE ⭐⭐⭐
    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            System.out.println("🚀 === TENTATIVE DE LOGIN ===");
            System.out.println("📝 Méthode: " + request.getMethod());
            System.out.println("🔗 URL: " + request.getRequestURL());
            
            // ⭐⭐⭐ CORRECTION : Utiliser LoginRequest au lieu de User ⭐⭐⭐
            LoginRequest loginRequest = new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);
            
            System.out.println("📧 Email reçu: " + loginRequest.getEmail());
            System.out.println("🔒 Password reçu: " + loginRequest.getPassword());
            
            // Vérifier les champs
            if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
                System.out.println("❌ Champs manquants");
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Email et mot de passe requis");
                return;
            }
            
            // Authentifier l'utilisateur
            System.out.println("🔐 Tentative d'authentification...");
            
            // ⭐⭐⭐ CORRECTION : Création du token d'authentification ⭐⭐⭐
            UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());
            
            Authentication authentication = authenticationManager.authenticate(authToken);
            
            System.out.println("✅ Authentification réussie pour: " + loginRequest.getEmail());
            generateJwtToken(response, authentication);
            
        } catch (AuthenticationException e) {
            System.out.println("❌ Erreur d'authentification: " + e.getMessage());
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Email ou mot de passe incorrect");
        } catch (Exception e) {
            System.out.println("💥 Erreur générale: " + e.getMessage());
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Erreur: " + e.getMessage());
        }
    }
    
    // ⭐⭐⭐ GÉNÉRER LE TOKEN JWT ⭐⭐⭐
    private void generateJwtToken(HttpServletResponse response, Authentication authentication) throws IOException {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // Récupérer les rôles
        List<String> roles = new ArrayList<>();
        userDetails.getAuthorities().forEach(auth -> {
            roles.add(auth.getAuthority());
        });
        
        System.out.println("🎭 Rôles de l'utilisateur: " + roles);
        
        // Créer le token JWT
        String jwt = JWT.create()
            .withSubject(userDetails.getUsername())
            .withArrayClaim("roles", roles.toArray(new String[0]))
            .withExpiresAt(new Date(System.currentTimeMillis() + 10 * 24 * 60 * 60 * 1000)) // 10 jours
            .sign(Algorithm.HMAC256("exampleb@yahoo.com"));
        
        System.out.println("🎫 Token JWT généré: " + jwt.substring(0, 50) + "...");
        
        // Préparer la réponse
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_OK);
        
        String jsonResponse = String.format(
            "{\"token\": \"%s\", \"username\": \"%s\", \"roles\": %s}",
            jwt, userDetails.getUsername(), new ObjectMapper().writeValueAsString(roles)
        );
        
        System.out.println("📤 Réponse envoyée avec succès pour: " + userDetails.getUsername());
        response.getWriter().write(jsonResponse);
    }
    
    // ⭐⭐⭐ VÉRIFICATION DU TOKEN ⭐⭐⭐
    private void handleTokenVerification(HttpServletRequest request, 
                                       HttpServletResponse response, 
                                       FilterChain filterChain) 
            throws IOException, ServletException {
        
        String authHeader = request.getHeader("Authorization");
        
        // Si pas de token, continuer (peut être une route publique)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            // Extraire et vérifier le token
            String jwt = authHeader.substring(7);
            System.out.println("🔍 Vérification du token: " + jwt.substring(0, 20) + "...");
            
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256("exampleb@yahoo.com")).build();
            DecodedJWT decodedJWT = verifier.verify(jwt);
            
            // Récupérer les infos du token
            String username = decodedJWT.getSubject();
            List<String> roles = decodedJWT.getClaim("roles").asList(String.class);
            
            System.out.println("👤 Utilisateur du token: " + username);
            System.out.println("🎭 Rôles du token: " + roles);
            
            // Charger l'utilisateur depuis la base de données
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Créer l'authentication
            Collection<GrantedAuthority> authorities = new ArrayList<>();
            if (roles != null) {
                for (String role : roles) {
                    authorities.add(new SimpleGrantedAuthority(role));
                }
            }
            
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("✅ Token validé - Utilisateur authentifié: " + username);
            
            filterChain.doFilter(request, response);
            
        } catch (Exception e) {
            System.out.println("❌ Erreur de vérification du token: " + e.getMessage());
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token invalide: " + e.getMessage());
        }
    }
    
    // ⭐⭐⭐ MÉTHODE UTILITAIRE POUR LES ERREURS ⭐⭐⭐
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        System.out.println("🚫 Envoi d'erreur: " + status + " - " + message);
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}