package com.example.springsesemail.service;

import com.example.springsesemail.dto.EmailRequest;
import com.example.springsesemail.entity.EmailEntity;
import com.example.springsesemail.repository.EmailRepository;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

import java.time.OffsetDateTime;

@Service
public class EmailService {

    private final SesClient sesClient;
    private final EmailRepository emailRepository;

    public EmailService(SesClient sesClient, EmailRepository emailRepository) {
        this.sesClient = sesClient;
        this.emailRepository = emailRepository;
    }

    public EmailEntity sendAndSave(EmailRequest req, String fromAddress) {
        EmailEntity entity = new EmailEntity();
        entity.setRecipient(req.getTo());
        entity.setSubject(req.getSubject());
        entity.setBody(req.getBody());
        entity.setStatus("QUEUED");
        entity.setCreatedAt(OffsetDateTime.now());

        EmailEntity saved = emailRepository.save(entity);

        try {
            Destination destination = Destination.builder()
                    .toAddresses(req.getTo())
                    .build();

            Content subjectContent = Content.builder()
                    .data(req.getSubject())
                    .build();

            Body body = req.isHtml()
                    ? Body.builder().html(Content.builder().data(req.getBody()).build()).build()
                    : Body.builder().text(Content.builder().data(req.getBody()).build()).build();

            Message message = Message.builder()
                    .subject(subjectContent)
                    .body(body)
                    .build();

            SendEmailRequest sendReq = SendEmailRequest.builder()
                    .destination(destination)
                    .message(message)
                    .source(fromAddress)
                    .build();

            SendEmailResponse response = sesClient.sendEmail(sendReq);

            saved.setStatus("SENT");
            saved.setMessageId(response.messageId());
            saved.setSentAt(OffsetDateTime.now());
            return emailRepository.save(saved);

        } catch (SesException e) {
            saved.setStatus("FAILED");
            emailRepository.save(saved);
            throw new RuntimeException("Failed to send email via SES: " + e.awsErrorDetails().errorMessage(), e);
        }
    }
}
