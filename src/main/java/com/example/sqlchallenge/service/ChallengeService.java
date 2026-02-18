package com.example.sqlchallenge.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.annotation.JsonProperty;

// --- DTOs ---
class ParticipationRequest {
    public String name;
    public String regNo;
    public String email;

    public ParticipationRequest(String name, String regNo, String email) {
        this.name = name;
        this.regNo = regNo;
        this.email = email;
    }
}

class WebhookResponse {
    private String webhook;
    private String accessToken;

    public String getWebhook() {
        return webhook;
    }

    public void setWebhook(String webhook) {
        this.webhook = webhook;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}

class SolutionRequest {
    @JsonProperty("finalQuery")
    private String finalQuery;

    public SolutionRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}

// --- Service ---
@Service
public class ChallengeService implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n--- Starting Bajaj Finserv Health Challenge ---");

        ParticipationRequest partRequest = new ParticipationRequest("John Doe", "REG12347", "john@example.com");

        try {
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(GENERATE_URL, partRequest,
                    WebhookResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String webhookUrl = response.getBody().getWebhook();
                String token = response.getBody().getAccessToken();

                // Solution for Question 1 (Odd RegNo)
                String sqlQuery = "SELECT user_id, SUM(amount) AS total_amount " +
                        "FROM transactions " +
                        "WHERE transaction_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
                        "GROUP BY user_id " +
                        "ORDER BY total_amount DESC " +
                        "LIMIT 3;";

                submitSolution(webhookUrl, token, sqlQuery);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void submitSolution(String url, String token, String query) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token); // Raw token worked!

        SolutionRequest payload = new SolutionRequest(query);
        HttpEntity<SolutionRequest> entity = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> result = restTemplate.postForEntity(url, entity, String.class);
            System.out.println("SUCCESS! Code: " + result.getStatusCode());
            System.out.println("Response: " + result.getBody());
        } catch (Exception e) {
            System.err.println("Submission Failed: " + e.getMessage());
        }
    }
}