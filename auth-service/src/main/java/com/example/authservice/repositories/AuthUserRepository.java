package com.example.authservice.repositories;

import com.example.authservice.entities.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, UUID> {

    Optional<AuthUser> findByUsername(String username);

    Optional<AuthUser> findByUserId(UUID userId);

    boolean existsByUsername(String username);

    boolean existsByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}