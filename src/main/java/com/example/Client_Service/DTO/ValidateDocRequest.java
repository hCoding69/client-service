package com.example.Client_Service.DTO;

import com.example.Client_Service.Models.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateDocRequest {
    private DocumentStatus ds;
    private String declineReason;
}
