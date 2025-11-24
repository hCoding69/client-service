package com.example.Client_Service.Controllers;


import com.example.Client_Service.DTO.AddressRequest;
import com.example.Client_Service.DTO.ClientRequest;
import com.example.Client_Service.Models.Client;
import com.example.Client_Service.Models.ClientStatus;
import com.example.Client_Service.Services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService){
        this.clientService = clientService;
    }


    @PostMapping("/createClient")
    public ResponseEntity<?> createSelfClient(@Valid @RequestBody ClientRequest cr,
                                                   Authentication authentication){
        return clientService.createClient(cr, authentication);
    }

}
