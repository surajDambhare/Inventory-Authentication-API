package com.actions.inventory.config;

import com.actions.inventory.enums.Role;
import com.actions.inventory.model.User;
import com.actions.inventory.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.LocalDateTime;

@Configuration
public class AdminDataInitializer {

    @Bean
    CommandLineRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.existsByRole(Role.ROLE_ADMIN)) {
                System.out.println("Admin user already exists.");
                return;
            }

            User admin = new User();
            admin.setUsername("adminuser");
            admin.setEmail("admin_user@example.com");

            admin.setPasswordHash(
                    passwordEncoder.encode("Admin@123")
            );

            admin.setRole(Role.ROLE_ADMIN);

            admin.setCreatedAt(Instant.now());
            userRepository.save(admin);

            System.out.println(
                    "Default admin user created successfully."
            );
        };
    }
}