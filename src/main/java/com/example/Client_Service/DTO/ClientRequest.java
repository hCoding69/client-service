package com.example.Client_Service.DTO;


import com.example.Client_Service.Models.Address;
import com.example.Client_Service.Models.ClientStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequest {

    @NotBlank(message = "First name is required")
    private String firstname;

    @NotBlank(message = "First name is required")
    private String lastName;

    @NotBlank(message = "Phone is required")
    private String phone;

    @NotNull(message = "Birth Date is required")
    @Past
    private LocalDate birthDate;

    @NotBlank(message = "Email is required")
    @Email
    private String email;

    private Long userId;

    @NotNull(message = "Address is Required")
    private AddressRequest addressRequest;




}
