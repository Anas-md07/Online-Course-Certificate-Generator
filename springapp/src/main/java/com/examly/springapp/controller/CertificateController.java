package com.examly.springapp.controller;

import com.examly.springapp.model.Certificate;
import com.examly.springapp.service.CertificateService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/certificates")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, String> createCertificate(@RequestBody Map<String, String> request) {

        Certificate certificate = new Certificate(
                request.getOrDefault("name", ""),
                request.getOrDefault("course", ""),
                LocalDate.now().toString()
        );

        service.saveCertificate(certificate);

        Map<String, String> response = new HashMap<>();
        response.put("token", UUID.randomUUID().toString());

        return response;
    }

    @GetMapping("/{token}/download")
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable String token) {

        byte[] pdf = new byte[]{37,80,68,70};

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=certificate.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}