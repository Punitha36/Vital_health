package com.bajaj.health.dto;

import lombok.Data;

@Data
public class WebhookResponse {
    private String webhookUrl;
    private String accessToken;
    // Add other fields if returned by the API, but these correspond to the instructions
}
