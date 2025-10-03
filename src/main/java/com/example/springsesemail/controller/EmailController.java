package com.example.springsesemail.controller;

import com.example.springsesemail.dto.EmailRequest;
import com.example.springsesemail.dto.EmailResponse;
import com.example.springsesemail.entity.EmailEntity;
import com.example.springsesemail.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;

    @Value("${mail.source:}")
    private String fromAddress;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<EmailResponse> sendEmail(@Valid @RequestBody EmailRequest request) {
        if (fromAddress == null || fromAddress.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new EmailResponse(null, "Server misconfigured: mail.source not set"));
        }

        try {
            EmailEntity saved = emailService.sendAndSave(request, fromAddress);
            EmailResponse response = new EmailResponse(saved.getMessageId(), saved.getStatus());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(500)
                    .body(new EmailResponse(null, "FAILED: " + e.getMessage()));
        }
    }
}
