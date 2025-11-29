package com.example.devicemanagement.repositories;

import com.example.devicemanagement.entities.ValidUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ValidUserRepository extends JpaRepository<ValidUser, UUID> {
}