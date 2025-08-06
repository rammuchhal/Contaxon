package com.app.sch.services.impl;

import java.nio.charset.StandardCharsets;
// import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.codec.binary.Base64;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class GmailApiService {

    private static final String GMAIL_API_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages/send";

    public void sendEmail(String accessToken, String to, String subject, String body) {
        String rawMessage = createRawEmail(to, subject, body);

        Map<String, String> payload = new HashMap<>();
        payload.put("raw", rawMessage);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(payload, headers);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(GMAIL_API_URL, entity, String.class);
            System.out.println("Email sent! Response: " + response.getStatusCode());
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            throw new RuntimeException("Gmail API error: " + e.getMessage());
        }
    }

    private String createRawEmail(String to, String subject, String body) {
        String message = "To: " + to + "\r\n" +
                "Subject: " + subject + "\r\n" +
                "Content-Type: text/plain; charset=\"UTF-8\"\r\n\r\n" +
                body;

        return Base64.encodeBase64URLSafeString(message.getBytes(StandardCharsets.UTF_8));
    }
}
