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
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String street;

    private String country;

    private String city;

    private String postalCode;

    private LocalDateTime updatedAt;

    private LocalDateTime createdAt;


    @OneToOne(mappedBy = "address")
    private Client client;

}
