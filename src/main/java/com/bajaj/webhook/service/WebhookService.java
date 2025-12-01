package com.bajaj.webhook.service;

import com.bajaj.webhook.dto.SqlQueryRequest;
import com.bajaj.webhook.dto.WebhookRequest;
import com.bajaj.webhook.dto.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    
    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    
    private static final String NAME = "Sanjay";
    private static final String REG_NO = "22BCE7322";
    private static final String EMAIL = "sanjay.22bce7322@vitapstudent.ac.in";
    
    private static final String FINAL_SQL_QUERY = 
        "SELECT d.DEPARTMENT_NAME, " +
        "ROUND(AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())), 2) AS AVERAGE_AGE, " +
        "SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST " +
        "FROM DEPARTMENT d " +
        "JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
        "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
        "WHERE p.AMOUNT > 70000 " +
        "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
        "ORDER BY d.DEPARTMENT_ID DESC";
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Override
    public void run(String... args) {
        try {
            logger.info("Starting webhook flow...");
            logger.info("Registration Number: {}", REG_NO);
            logger.info("Last two digits: 22 (Even) - Solving Question 2");
            
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse != null && webhookResponse.getAccessToken() != null) {
                logger.info("Webhook generated successfully!");
                logger.info("Webhook URL: {}", webhookResponse.getWebhook());
                
                logger.info("SQL Query to submit: {}", FINAL_SQL_QUERY);
                
                submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken());
            } else {
                logger.error("Failed to generate webhook - response was null or missing accessToken");
            }
            
        } catch (Exception e) {
            logger.error("Error during webhook flow: {}", e.getMessage(), e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest(NAME, REG_NO, EMAIL);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Sending POST request to generate webhook...");
            logger.info("Request body: name={}, regNo={}, email={}", NAME, REG_NO, EMAIL);
            
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                logger.info("Webhook generation response received successfully");
                return response.getBody();
            } else {
                logger.error("Webhook generation failed with status: {}", response.getStatusCode());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Error generating webhook: {}", e.getMessage(), e);
            return null;
        }
    }
    
    private void submitSolution(String webhookUrl, String accessToken) {
        try {
            SqlQueryRequest request = new SqlQueryRequest(FINAL_SQL_QUERY);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SqlQueryRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Submitting SQL solution to webhook...");
            
            ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            logger.info("Solution submission response status: {}", response.getStatusCode());
            logger.info("Solution submission response body: {}", response.getBody());
            
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Solution submitted successfully!");
            } else {
                logger.error("Solution submission failed with status: {}", response.getStatusCode());
            }
            
        } catch (Exception e) {
            logger.error("Error submitting solution: {}", e.getMessage(), e);
        }
    }
}
