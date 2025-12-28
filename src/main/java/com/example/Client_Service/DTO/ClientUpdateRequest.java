package com.example.Client_Service.DTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientUpdateRequest {
    private String firstname;

    private String lastName;

    private String phone;

    @Past
    private LocalDate birthDate;

    @Email
    private String email;

    private AddressUpdateRequest addressUpdateRequest;
}
