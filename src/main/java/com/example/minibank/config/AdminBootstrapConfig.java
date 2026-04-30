package com.example.minibank.config;

import com.example.minibank.domain.entity.Role;
import com.example.minibank.domain.entity.UserEntity;
import com.example.minibank.domain.enums.RoleName;
import com.example.minibank.repository.RoleRepository;
import com.example.minibank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class AdminBootstrapConfig {
    @Bean
    @DependsOnDatabaseInitialization
    CommandLineRunner adminUserBootstrap(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.admin.username:${APP_ADMIN_USERNAME}}") String adminUsername,
        @Value("${app.admin.email:${APP_ADMIN_EMAIL}}") String adminEmail,
        @Value("${app.admin.password:${APP_ADMIN_PASSWORD}}") String adminPassword
    ) {
        return args -> {
            if (userRepository.existsByUsername(adminUsername)) {
                return;
            }
            Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseGet(() -> {
                Role role = new Role();
                role.setName(RoleName.ADMIN);
                return roleRepository.save(role);
            });
            UserEntity admin = new UserEntity();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        };
    }
}
