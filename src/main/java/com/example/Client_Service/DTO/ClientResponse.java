package com.example.Client_Service.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public class ClientResponse {
    private String firstname;

    private String lastName;

    private String phone;

    @Past
    private LocalDate birthDate;

    @Email
    private String email;

    private AddressUpdateRequest addressUpdateRequest;
}
