package com.app.sch.services.impl;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class EmailVerifierService {

    @Value("${abstract.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean isDeliverable(String email) {
        String url = UriComponentsBuilder
                .fromHttpUrl("https://emailvalidation.abstractapi.com/v1/")
                .queryParam("api_key", apiKey)
                .queryParam("email", email)
                .toUriString();

        try {
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = new JSONObject(response);
            String deliverability = json.getString("deliverability");
            return "DELIVERABLE".equalsIgnoreCase(deliverability);
        } catch (Exception e) {
            // fallback: assume deliverable if Abstract API fails
            return true;
        }
    }
}
