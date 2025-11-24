package com.example.Client_Service.Repositories;

import com.example.Client_Service.Models.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    public boolean existsByUserId(Long userId);
    public Optional<Client> findByUserId(Long userId);
}