package com.example.Client_Service.Controllers;


import com.example.Client_Service.DTO.AddressRequest;
import com.example.Client_Service.DTO.ClientRequest;
import com.example.Client_Service.DTO.ClientUpdateRequest;
import com.example.Client_Service.Models.Client;
import com.example.Client_Service.Models.ClientStatus;
import com.example.Client_Service.Services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/getClient")
    public ResponseEntity<?> getClient(@RequestParam(required = false) Long reqUserId,
                                       Authentication authentication){
        return clientService.getClient(reqUserId, authentication);
    }

    @PatchMapping("/updateClient")
    public ResponseEntity<?> updateClient(Authentication authentication,
                                          @RequestParam(required = false) Long reqUserId,
                                          @Valid @RequestBody ClientUpdateRequest cur) {
        return clientService.updateClient(authentication, reqUserId, cur);

    }


    @PatchMapping("/editClientStatus")
    public ResponseEntity<?> editClientStatus(@RequestBody ClientStatus clientStatus,
                                              @RequestParam(required = true) Long reqUserId,
                                              Authentication auth){
        return clientService.editClientStatus(clientStatus, reqUserId, auth);
    }










}
