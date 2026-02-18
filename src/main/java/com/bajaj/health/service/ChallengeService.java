package com.bajaj.health.service;

import com.bajaj.health.dto.SubmissionRequest;
import com.bajaj.health.dto.WebhookResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ChallengeService implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    // Hardcoded details as per plan
    private final String NAME = "John Doe";
    private final String REG_NO = "REG12347"; // Odd number -> Question 1
    private final String EMAIL = "john@example.com";

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting Challenge Service...");

        // 1. Generate Webhook
        WebhookResponse webhookResponse = generateWebhook();
        if (webhookResponse == null) {
            log.error("Failed to generate webhook. Exiting.");
            return;
        }

        log.info("Received Webhook URL: {}", webhookResponse.getWebhookUrl());
        log.info("Received Access Token: {}", webhookResponse.getAccessToken());

        // 2. Solve Challenge
        String solutionQuery = solveChallenge(REG_NO);
        log.info("Generated Solution Query: {}", solutionQuery);

        // 3. Submit Solution
        submitSolution(webhookResponse, solutionQuery);
    }

    private WebhookResponse generateWebhook() {
        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", NAME);
            requestBody.put("regNo", REG_NO);
            requestBody.put("email", EMAIL);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

            log.info("Sending POST to: {}", GENERATE_WEBHOOK_URL);
            ResponseEntity<String> response = restTemplate.postForEntity(GENERATE_WEBHOOK_URL, request, String.class);
            log.info("Generate Webhook Response: {}", response.getBody());

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());

                // The API might return keys slightly differently, standardizing mapping here if
                // needed
                // Assuming standard camelCase based on DTO, but manual mapping is improved for
                // flexibility
                WebhookResponse result = new WebhookResponse();
                if (root.has("webhookUrl"))
                    result.setWebhookUrl(root.get("webhookUrl").asText());
                if (root.has("accessToken"))
                    result.setAccessToken(root.get("accessToken").asText());
                // Fallback for snake_case if API differs
                if (root.has("webhook_url") && result.getWebhookUrl() == null)
                    result.setWebhookUrl(root.get("webhook_url").asText());
                if (root.has("access_token") && result.getAccessToken() == null)
                    result.setAccessToken(root.get("access_token").asText());

                // Ensure Webhook URL is absolute
                if (result.getWebhookUrl() != null && !result.getWebhookUrl().startsWith("http")) {
                    String baseUrl = "https://bfhldevapigw.healthrx.co.in"; // Extracting base logic
                    // If original URL ended with /hiring/..., and new one starts with /hiring/...,
                    // we just concat
                    // Safer to just check if it starts with /
                    if (result.getWebhookUrl().startsWith("/")) {
                        result.setWebhookUrl(baseUrl + result.getWebhookUrl());
                    } else {
                        result.setWebhookUrl(baseUrl + "/" + result.getWebhookUrl());
                    }
                    log.info("Normalized Webhook URL to: {}", result.getWebhookUrl());
                }

                return result;
            } else {
                log.error("Error generating webhook: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Exception during webhook generation: ", e);
        }
        return null;
    }

    private String solveChallenge(String regNo) {
        // Extract last two digits
        String digits = regNo.replaceAll("[^0-9]", "");
        int lastTwoPixels = Integer.parseInt(digits.substring(digits.length() - 2));

        if (lastTwoPixels % 2 != 0) {
            log.info("RegNo {} ends in {} (ODD). Solving Question 1.", regNo, lastTwoPixels);
            return getOddSolution();
        } else {
            log.info("RegNo {} ends in {} (EVEN). Solving Question 2.", regNo, lastTwoPixels);
            return getEvenSolution();
        }
    }

    private String getOddSolution() {
        // TODO: REPLACE THIS WITH THE ACTUAL SQL QUERY FOR QUESTION 1
        return "SELECT * FROM placeholder_table WHERE condition = 'ODD_SOLUTION'";
    }

    private String getEvenSolution() {
        // TODO: REPLACE THIS WITH THE ACTUAL SQL QUERY FOR QUESTION 2
        return "SELECT * FROM placeholder_table WHERE condition = 'EVEN_SOLUTION'";
    }

    private void submitSolution(WebhookResponse webhookData, String query) {
        try {
            SubmissionRequest submission = new SubmissionRequest();
            submission.setFinalQuery(query);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", webhookData.getAccessToken());
            // Note: Provided instructions say "Authorization: <accessToken>", usually
            // implied as Bearer but instructions are specific.
            // If it fails, might need "Bearer " prefix. Sticking to instructions literally
            // first.

            HttpEntity<SubmissionRequest> request = new HttpEntity<>(submission, headers);

            log.info("Submitting solution to: {}", webhookData.getWebhookUrl());
            ResponseEntity<String> response = restTemplate.postForEntity(webhookData.getWebhookUrl(), request,
                    String.class);

            log.info("Submission Response Code: {}", response.getStatusCode());
            log.info("Submission Response Body: {}", response.getBody());

        } catch (Exception e) {
            log.error("Exception during submission: ", e);
        }
    }
}
