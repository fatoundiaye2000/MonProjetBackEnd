package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.demo.entities.Role;
import com.example.demo.entities.User;
import com.example.demo.repos.RoleRepository;
import com.example.demo.service.UserService;
import org.springframework.boot.CommandLineRunner;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootApplication
public class Demo4Application {

    @Autowired
    UserService userService;
    
    @Autowired
    RoleRepository roleRepository;

    public static void main(String[] args) {
        SpringApplication.run(Demo4Application.class, args);
    }
    
    @Bean
    CommandLineRunner init_users(BCryptPasswordEncoder bCryptPasswordEncoder) {
        return args -> {
            try {
                System.out.println("=== DÉBUT INITIALISATION ===");
                
                // CRÉER LES RÔLES
                if (roleRepository.findByRole("ADMIN") == null) {
                    userService.addRole(new Role(null, "ADMIN"));
                    System.out.println("✓ Rôle ADMIN créé");
                }
                
                if (roleRepository.findByRole("USER") == null) {
                    userService.addRole(new Role(null, "USER"));
                    System.out.println("✓ Rôle USER créé");
                }
                
                // CRÉER LES UTILISATEURS AVEC MOTS DE PASSE ENCODÉS
                if (userService.findUserByUsername("admin@example.com") == null) {
                    User admin = new User();
                    admin.setEmail("admin@example.com");
                    admin.setPassword(bCryptPasswordEncoder.encode("123"));
                    admin.setEnabled(true);
                    admin.setNom("Admin");
                    admin.setPrenom("System");
                    userService.saveUser(admin);
                    System.out.println("✓ Utilisateur admin créé avec mot de passe encodé");
                }
                
                if (userService.findUserByUsername("user@example.com") == null) {
                    User user = new User();
                    user.setEmail("user@example.com");
                    user.setPassword(bCryptPasswordEncoder.encode("123"));
                    user.setEnabled(true);
                    user.setNom("User");
                    user.setPrenom("Normal");
                    userService.saveUser(user);
                    System.out.println("✓ Utilisateur user créé avec mot de passe encodé");
                }
                
                // ASSIGNER LES RÔLES
                userService.addRoleToUser("admin@example.com", "ADMIN");
                userService.addRoleToUser("admin@example.com", "USER");
                userService.addRoleToUser("user@example.com", "USER");
                System.out.println("✓ Rôles assignés aux utilisateurs");
                
                System.out.println("=== INITIALISATION TERMINÉE AVEC SUCCÈS ===");
                
            } catch (Exception e) {
                System.out.println("❌ Erreur lors de l'initialisation: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
    
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}