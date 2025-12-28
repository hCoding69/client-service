package com.example.Client_Service.Models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientStatusHistory {
    public ClientStatusHistory(ClientStatus oldStatus, ClientStatus newStatus, LocalDateTime changedAt, Long changedBy, Client client) {
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
        this.changedBy = changedBy;
        this.client = client;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Enumerated(EnumType.STRING)
    private ClientStatus oldStatus;

    @Enumerated(EnumType.STRING)
    private ClientStatus newStatus;

    private LocalDateTime changedAt;

    private Long changedBy;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

}
