package com.example.Client_Service.Models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDocuments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileURL;
    private LocalDateTime uploadedAt;
    @Enumerated(EnumType.STRING)
    private DocumentStatus documentStatus;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;
    private String declineReason;


    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
}
