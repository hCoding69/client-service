package com.example.Client_Service.DTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClientUpdateData {

    private String firstname;

    private String lastName;

    private String phone;

    @Past
    private LocalDate birthDate;

    @Email
    private String email;

    private Long userId;

    private AddressRequest addressRequest;
}
