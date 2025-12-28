package com.example.Client_Service.Services;

import com.example.Client_Service.DTO.ValidateDocRequest;
import com.example.Client_Service.Models.Client;
import com.example.Client_Service.Models.ClientDocuments;
import com.example.Client_Service.Models.DocumentStatus;
import com.example.Client_Service.Repositories.ClientDocumentsRepository;
import com.example.Client_Service.Repositories.ClientRepository;
import com.example.Client_Service.Security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.sql.Array;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ClientDocumentsService {

    private final ClientRepository clientRepository;
    private final ClientDocumentsRepository clientDocumentsRepository;

    public ClientDocumentsService(ClientRepository clientRepository,
                                  ClientDocumentsRepository clientDocumentsRepository
                                  ) {

        this.clientRepository = clientRepository;
        this.clientDocumentsRepository = clientDocumentsRepository;

    }

    public ResponseEntity<?> uploadClientDoc(Authentication auth, Long reqUserId, MultipartFile file){

        if(auth == null || !auth.isAuthenticated()){
            return ResponseEntity.status(403).build();
        }

        Long userId;
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        if(user.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("HELPDESK")
                || a.getAuthority().equals("ADMIN")
        )) {
           userId = reqUserId;
        } else{
            userId = user.getUserId();
        }

        Client client = clientRepository.findByUserId(userId)
                .orElseThrow(()->new RuntimeException("Client Not Foud"));


        String path = "documents/clients/register/";

        File folder = new File(path);

        if(!folder.exists()){
            folder.mkdirs();
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        String fullFilePath = path + fileName;

        try{
            file.transferTo(new File(fullFilePath));
        } catch(IOException e){
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }

        ClientDocuments clientDoc = new ClientDocuments();

        clientDoc.setUploadedAt(LocalDateTime.now());
        clientDoc.setDocumentStatus(DocumentStatus.PENDING);
        clientDoc.setFileURL(fullFilePath);
        clientDoc.setClient(client);

        if (client.getClientDocuments() == null) {
            client.setClientDocuments(new ArrayList<>());
        }

        client.getClientDocuments().add(clientDoc);

        HashMap<String, String> response = new HashMap<>();

        response.put("message", "File Uploaded Successfully. An admin will revise it soon");
        response.put("fileUrl", fullFilePath);
        response.put("documentStatus", "Pending");

        clientRepository.save(client);

        return  ResponseEntity.ok(response);







    }

    public ResponseEntity<?> validateDocument(Authentication auth,
                                              Long reqUserId,
                                              Long docId,
                                              ValidateDocRequest validateDocReq){

        if(auth == null || !auth.isAuthenticated()){
            return ResponseEntity.status(403).build();
        }

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        if(user.getAuthorities().stream().anyMatch(a->
                a.getAuthority().equals("HELPDESK")
                || a.getAuthority().equals("ADMIN")
        )){
            Client client = clientRepository.findByUserId(reqUserId)
                    .orElseThrow(() -> new RuntimeException("User Not Found"));

            ClientDocuments doc = clientDocumentsRepository.findById(docId)
                    .orElseThrow(()->new RuntimeException("Doc Not Found"));

            if(!doc.getClient().getId().equals(client.getId())){
                return ResponseEntity.status(403).body(
                        Map.of("error", "Document does not belong to this client")
                );
            }

            if(validateDocReq.getDs() == DocumentStatus.DECLINED){
                doc.setDocumentStatus(validateDocReq.getDs());
                doc.setDeclineReason(validateDocReq.getDeclineReason());

            } else{
                doc.setDocumentStatus(validateDocReq.getDs());
            }
            doc.setVerifiedAt(LocalDateTime.now());
            doc.setVerifiedBy(user.getUserId());
            clientDocumentsRepository.save(doc);

            return ResponseEntity.ok(Map.of(
                    "message", "Document status updated",
                    "documentId", String.valueOf(docId),
                    "newStatus", validateDocReq.getDs(),
                    "declineReason", validateDocReq.getDeclineReason()
            ));


        } else{
            HashMap<String, String> response = new HashMap<>();
            response.put("error", "NOT Authorized to use this resource");
            return ResponseEntity.status(401).body(response);
        }
    }
}
