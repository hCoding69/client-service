package com.example.Client_Service.Repositories;

import com.example.Client_Service.Models.ClientStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientStatusHistoryRepository extends JpaRepository<ClientStatusHistory, Long> {
}

