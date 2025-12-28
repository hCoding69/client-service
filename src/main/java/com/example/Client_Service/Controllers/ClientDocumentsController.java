package com.example.Client_Service.Controllers;


import com.example.Client_Service.DTO.ValidateDocRequest;
import com.example.Client_Service.Models.DocumentStatus;
import com.example.Client_Service.Services.ClientDocumentsService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RestController
@RequestMapping("/api/client/docs")
public class ClientDocumentsController {

    private final ClientDocumentsService clientDocService;

    public ClientDocumentsController(ClientDocumentsService clientDocService){
        this.clientDocService = clientDocService;
    }

    @PostMapping(
            value = "/uploadClientRegisterDoc",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadClientRegisterDoc(Authentication auth,
                                                     @RequestParam(required = false) Long reqUserId,
                                                     @RequestPart("file") MultipartFile file
                                                     ){
        return clientDocService.uploadClientDoc(auth, reqUserId, file);

    }

    @PatchMapping("/validateDocStatus")
    public ResponseEntity<?> validateDocStatus(Authentication auth,
                                               @RequestParam(required = true) Long reqUserId,
                                               @RequestParam(required = true) Long docId,
                                               @RequestBody ValidateDocRequest dsRequest
                                               ){
        return clientDocService.validateDocument(auth, reqUserId, docId, dsRequest);
    }





}
