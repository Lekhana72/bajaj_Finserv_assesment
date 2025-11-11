package com.example.demo;

import com.example.demo.model.WebhookRequest;
import com.example.demo.model.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;

import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate Webhook and Access Token
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        WebhookRequest requestBody = new WebhookRequest(
                "John Doe",
                "REG12347",
                "john@example.com"
        );

        WebhookResponse response = restTemplate.postForObject(url, requestBody, WebhookResponse.class);

        if (response == null) {
            System.out.println("No response received");
            return;
        }

        System.out.println("Webhook URL received: " + response.getWebhook());
        System.out.println("Access Token received: " + response.getAccessToken());

        // Step 2: Final SQL Query
        String finalQuery = "SELECT p.AMOUNT AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                "d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                "ORDER BY p.AMOUNT DESC LIMIT 1;";

        // Step 3: Submit Final Answer
        submitFinalQuery(response.getWebhook(), response.getAccessToken(), finalQuery);
    }

    private void submitFinalQuery(String webhookUrl, String token, String query) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token); // Remove "Bearer " prefix if server expects raw token
        headers.set("Content-Type", "application/json");

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", query);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            String response = restTemplate.postForObject(webhookUrl, request, String.class);
            System.out.println("Submission Response: " + response);
        } catch (Exception e) {
            System.out.println("Error submitting query: " + e.getMessage());
        }
    }
}


