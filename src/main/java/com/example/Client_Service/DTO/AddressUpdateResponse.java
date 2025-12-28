package com.example.Client_Service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressUpdateResponse {

    private String street;
    private String country;
    private String city;
    private String postalCode;
}
