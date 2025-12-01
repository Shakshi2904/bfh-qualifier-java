package com.bfh.qualifier.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bfh.qualifier.model.GenerateWebhookRequest;
import com.bfh.qualifier.model.GenerateWebhookResponse;
import com.bfh.qualifier.model.FinalQueryRequest;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public GenerateWebhookResponse generateWebhook(GenerateWebhookRequest request) {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<GenerateWebhookResponse> resp = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                GenerateWebhookResponse.class
        );

        return resp.getBody();
    }

    public ResponseEntity<String> submitFinalQuery(String jwtToken, FinalQueryRequest finalQueryRequest) {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(finalQueryRequest, headers);

        return restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
    }
}
