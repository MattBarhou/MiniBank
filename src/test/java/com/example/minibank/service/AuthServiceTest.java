package com.example.minibank.service;

import com.example.minibank.domain.entity.Role;
import com.example.minibank.domain.enums.RoleName;
import com.example.minibank.repository.RoleRepository;
import com.example.minibank.repository.UserRepository;
import com.example.minibank.security.JwtService;
import com.example.minibank.web.dto.AuthDtos;
import com.example.minibank.web.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @InjectMocks AuthService authService;

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);
        assertThrows(BadRequestException.class, () ->
            authService.register(new AuthDtos.RegisterRequest("alice", "alice@example.com", "StrongPass1"))
        );
    }

    @Test
    void registerUsesCustomerRole() {
        Role role = new Role();
        role.setName(RoleName.CUSTOMER);
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.CUSTOMER)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("StrongPass1")).thenReturn("hashed");
        when(jwtService.generateToken(ArgumentMatchers.any())).thenReturn("token");

        authService.register(new AuthDtos.RegisterRequest("alice", "alice@example.com", "StrongPass1"));
    }
}
