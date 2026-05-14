package com.example.file_manager_service.controller;

import com.example.file_manager_service.service.FileStorageService;
import com.example.file_manager_service.soap.SoapClient;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileStorageService fileStorageService;
    private final SoapClient soapClient;

    public FileController(FileStorageService fileStorageService, SoapClient soapClient) {
        this.fileStorageService = fileStorageService;
        this.soapClient = soapClient;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("file") MultipartFile file
    ) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Token байхгүй байна.")
            );
        }

        String token = authorization.substring(7);

        boolean valid = soapClient.validateToken(token);

        if (!valid) {
            return ResponseEntity.status(403).body(
                    Map.of("message", "Token хүчингүй байна.")
            );
        }

        String fileUrl = fileStorageService.uploadFile(file);

        return ResponseEntity.ok(
                Map.of(
                        "message", "File uploaded successfully",
                        "fileUrl", fileUrl
                )
        );
    }
}