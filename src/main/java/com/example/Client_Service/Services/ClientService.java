package com.example.Client_Service.Services;


import com.example.Client_Service.DTO.*;
import com.example.Client_Service.Models.Address;
import com.example.Client_Service.Models.Client;
import com.example.Client_Service.Models.ClientStatus;
import com.example.Client_Service.Models.ClientStatusHistory;
import com.example.Client_Service.Repositories.ClientRepository;
import com.example.Client_Service.Security.CustomUserDetails;
import org.hibernate.annotations.NotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository){
        this.clientRepository = clientRepository;
    }

    public ResponseEntity<?> createClient(ClientRequest cr, Authentication auth){
        System.out.println("=== ClientService.createClient ===");
        Long userId;
        if (auth == null || !auth.isAuthenticated()) {
            System.out.println("Authentication is null or not authenticated");
            return ResponseEntity.status(403).build();
        }

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        System.out.println("Authorities: " + user.getAuthorities());

        if(user.getAuthorities().stream().anyMatch(a->
                a.getAuthority().equals("HELPDESK") ||
                a.getAuthority().equals("ADMIN")
        )) {
            if (cr.getUserId() == null) {
                return ResponseEntity.badRequest().body(null);
            }
            userId = cr.getUserId();
        } else {
            userId = user.getUserId();
        }
        System.out.println("Authenticated userId: " + user.getUserId());
        if(clientRepository.existsByUserId(userId)){
            HashMap<String, String> response = new HashMap<>();
            response.put("error", "The user with id = " + userId + " is already related to a client");
            return ResponseEntity.badRequest().body(response);
        }
        Client client = new Client();
        client.setFirstName(cr.getFirstname());
        client.setLastName(cr.getLastName());
        client.setEmail(cr.getEmail());
        client.setBirthDate(cr.getBirthDate());
        client.setPhone(cr.getPhone());
        client.setClientStatus(ClientStatus.INACTIVE);
        client.setUserId(userId);
        client.setCreatedAt(LocalDateTime.now());
        client.setUpdatedAt(LocalDateTime.now());

        Address address = new Address();
        address.setCity(cr.getAddressRequest().getCity());
        address.setCountry(cr.getAddressRequest().getCountry());
        address.setPostalCode(cr.getAddressRequest().getPostalCode());
        address.setStreet(cr.getAddressRequest().getStreet());
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        client.setAddress(address);

        clientRepository.save(client);

        return ResponseEntity.ok(client);
    }

    public ResponseEntity<?> getClient(Long reqUserId, Authentication auth){
        Long userId;
        if (auth == null || !auth.isAuthenticated()) {
            System.out.println("Authentication is null or not authenticated");
            return ResponseEntity.status(403).build();
        }

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        System.out.println("Authorities: " + user.getAuthorities());

        if(user.getAuthorities().stream().anyMatch(a->
                a.getAuthority().equals("HELPDESK") ||
                        a.getAuthority().equals("ADMIN")
        )) {
            if (reqUserId == null) {
                HashMap<String, String> response = new HashMap<>();
                response.put("error", "UserId must be provided for HELPDESK/Admin");
                return ResponseEntity.badRequest().body(response);            }
                userId = reqUserId;
        } else {
            userId = user.getUserId();
        }
        if(clientRepository.existsByUserId(userId)){
            Client client = clientRepository.findByUserId(userId)
                    .orElseThrow(()->new RuntimeException("Client Not Found with this userId"));

            return ResponseEntity.ok(client);
        } else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Client Not Found With this UserId = " + userId);
        }

    }

    public ResponseEntity<?> updateClient(Authentication auth, Long reqUserId, ClientUpdateRequest cur){
        if(auth == null || !auth.isAuthenticated()){
            return ResponseEntity.status(403).build();
        }
        Long userId;
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        if(user.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("HELPDESK")
                || a.getAuthority().equals("ADMIN"))) {

            userId = reqUserId;


        } else{
            userId = user.getUserId();
        }

        Client clientToUpdate = clientRepository.findByUserId(userId)
                .orElseThrow(()-> new RuntimeException("Client Not Found"));
        if (cur.getFirstname() != null) clientToUpdate.setFirstName(cur.getFirstname());
        if (cur.getLastName() != null) clientToUpdate.setLastName(cur.getLastName());
        if (cur.getEmail() != null) clientToUpdate.setEmail(cur.getEmail());
        if (cur.getPhone() != null) clientToUpdate.setPhone(cur.getPhone());
        if (cur.getBirthDate() != null) clientToUpdate.setBirthDate(cur.getBirthDate());

        if (cur.getAddressUpdateRequest() != null) {
            AddressUpdateRequest ar = cur.getAddressUpdateRequest();
            Address address = clientToUpdate.getAddress();

            if (ar.getStreet() != null) address.setStreet(ar.getStreet());
            if (ar.getCountry() != null) address.setCountry(ar.getCountry());
            if (ar.getCity() != null) address.setCity(ar.getCity());
            if (ar.getPostalCode() != null) address.setPostalCode(ar.getPostalCode());
        }
        clientToUpdate.setUpdatedAt(LocalDateTime.now());

        Client client = clientRepository.save(clientToUpdate);

        AddressUpdateResponse addressUpdateResponse = null;

        if (client.getAddress() != null) {
            addressUpdateResponse = new AddressUpdateResponse(
                    client.getAddress().getStreet(),
                    client.getAddress().getCountry(),
                    client.getAddress().getCity(),
                    client.getAddress().getPostalCode()
            );
        }

        ClientUpdateResponse response = new ClientUpdateResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getPhone(),
                client.getBirthDate(),

                client.getEmail(),
                addressUpdateResponse
        );
        return ResponseEntity.ok(response);




    }

    public ResponseEntity<?> editClientStatus(ClientStatus status, Long reqUserId, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            System.out.println("Authentication is null or not authenticated");
            return ResponseEntity.status(403).build();
        }

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        System.out.println("Authorities: " + user.getAuthorities());

        Long userId;
        if (user.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("HELPDESK") ||
                        a.getAuthority().equals("ADMIN")
        )) {
            if (reqUserId == null) {
                HashMap<String, String> response = new HashMap<>();
                response.put("error", "UserId must be provided for HELPDESK/Admin");
                return ResponseEntity.badRequest().body(response);
            }
            userId = reqUserId;
        } else {
            HashMap<String, String> response = new HashMap<>();
            response.put("error", "Not authorized");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<Client> clientOptional = clientRepository.findByUserId(userId);
        if (clientOptional.isEmpty()) {
            HashMap<String, String> response = new HashMap<>();
            response.put("error", "Client not found for userId=" + userId);
            return ResponseEntity.status(404).body(response);
        }

        Client client = clientOptional.get();
        client.setUpdatedAt(LocalDateTime.now());
        ClientStatusHistory csh = new ClientStatusHistory(
                client.getClientStatus(),
                status,
                LocalDateTime.now(),
                userId,
                client
        );
        client.setClientStatus(status);
        client.getClientStatusHistories().add(csh);
        clientRepository.save(client);

        return ResponseEntity.ok(client);
    }
}
