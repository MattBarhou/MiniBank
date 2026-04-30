package com.example.minibank.repository;

import com.example.minibank.domain.entity.Role;
import com.example.minibank.domain.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
