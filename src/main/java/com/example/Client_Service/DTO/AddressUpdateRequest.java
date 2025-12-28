package com.example.Client_Service.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressUpdateRequest {
    private String street;

    private String country;

    private String city;

    private String postalCode;
}
