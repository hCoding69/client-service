package com.example.Client_Service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientUpdateResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String phone;

    private LocalDate birthDate;

    private String email;

    private AddressUpdateResponse address;
}
