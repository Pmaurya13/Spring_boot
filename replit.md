# Bajaj Finserv Health - Qualifier 1 (JAVA)

## Overview
This is a Spring Boot application for the Bajaj Finserv Health Qualifier 1 assignment. It automatically:
1. Sends a POST request on startup to generate a webhook
2. Solves the SQL problem (Question 2 - for even registration numbers)
3. Submits the solution to the webhook URL using JWT authentication

## Registration Details
- **Name**: Sanjay
- **Registration Number**: 22BCE7322
- **Email**: sanjay.22bce7322@vitapstudent.ac.in
- **Question Assigned**: Question 2 (last two digits 22 is even)

## SQL Problem (Question 2)
For every department, calculate the average age of individuals with salaries exceeding 70,000, and produce a concatenated string containing at most 10 of their names.

### SQL Solution
```sql
SELECT d.DEPARTMENT_NAME, 
       ROUND(AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())), 2) AS AVERAGE_AGE, 
       SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST 
FROM DEPARTMENT d 
JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT 
JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID 
WHERE p.AMOUNT > 70000 
GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME 
ORDER BY d.DEPARTMENT_ID DESC
```

**Note**: The `SUBSTRING_INDEX(..., ', ', 10)` ensures at most 10 employee names are included as per the requirement.

## Project Structure
```
├── pom.xml                          # Maven configuration
├── src/main/java/com/bajaj/webhook/
│   ├── WebhookApplication.java      # Main Spring Boot application
│   ├── config/
│   │   └── RestTemplateConfig.java  # RestTemplate bean configuration
│   ├── dto/
│   │   ├── WebhookRequest.java      # Request DTO for webhook generation
│   │   ├── WebhookResponse.java     # Response DTO from webhook API
│   │   └── SqlQueryRequest.java     # Request DTO for submitting solution
│   └── service/
│       └── WebhookService.java      # Main service with startup logic
├── src/main/resources/
│   └── application.properties       # Application configuration
└── target/
    └── webhook-solution.jar         # Executable JAR file
```

## How It Works
1. **On Startup**: The `WebhookService` implements `CommandLineRunner` to execute on application startup
2. **Generate Webhook**: Sends POST to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
3. **Receive Token**: Gets `webhook` URL and `accessToken` from response
4. **Submit Solution**: Sends SQL query to the webhook URL with JWT in Authorization header

## Build & Run

### Build JAR
```bash
mvn clean package -DskipTests
```

### Run Application
```bash
java -jar target/webhook-solution.jar
```

## Dependencies
- Spring Boot 3.2.0
- Spring Web (RestTemplate)
- Jackson (JSON processing)
- Java 17+

## API Endpoints Used
1. **Generate Webhook**: `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
2. **Submit Solution**: `POST https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`

## Submission Files
- JAR file: `target/webhook-solution.jar`
- Source code: All files in `src/` directory
