package com.example.minibank.service;

import com.example.minibank.domain.entity.UserEntity;
import com.example.minibank.domain.enums.RoleName;
import com.example.minibank.repository.RoleRepository;
import com.example.minibank.repository.UserRepository;
import com.example.minibank.security.JwtService;
import com.example.minibank.web.dto.AuthDtos;
import com.example.minibank.web.exception.BadRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists");
        }
        var role = roleRepository.findByName(RoleName.CUSTOMER).orElseThrow();
        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(Set.of(role));
        userRepository.save(user);

        UserDetails userDetails = User.withUsername(user.getUsername())
            .password(user.getPasswordHash())
            .roles("CUSTOMER")
            .build();
        return new AuthDtos.AuthResponse(jwtService.generateToken(userDetails));
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        var user = userRepository.findByUsername(request.username()).orElseThrow();
        UserDetails userDetails = User.withUsername(user.getUsername())
            .password(user.getPasswordHash())
            .authorities(user.getRoles().stream().map(r -> "ROLE_" + r.getName().name()).toArray(String[]::new))
            .build();
        return new AuthDtos.AuthResponse(jwtService.generateToken(userDetails));
    }
}
