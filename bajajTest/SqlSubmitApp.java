import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class SqlSubmitApp implements CommandLineRunner {
    private final String finalSqlQuery = "SELECT e1.EMP_ID,e1.FIRST_NAME,e1.LAST_NAME," +
    "(SELECT DEPARTMENT_NAME FROM DEPARTMENT d WHERE d.DEPARTMENT_ID = e1.DEPARTMENT) AS DEPARTMENT_NAME," +
    "(SELECT COUNT(e2.EMP_ID)FROM EMPLOYEE e2
                    WHERE
                        e2.DEPARTMENT = e1.DEPARTMENT
                        AND e2.DOB > e1.DOB
                )" + "AS YOUNGER_EMPLOYEES_COUNT" + 
                "FROM EMPLOYEE e1" +
            "ORDER BY e1.EMP_ID DESC;";

    public static void main(String[] args) {
        SpringApplication.run(SqlSubmitApp.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate webhook URL and token
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Shreya Verma");
        requestBody.put("regNo", "1RF22IS076"); // Use your regNo
        requestBody.put("email", "shreyaverma9032@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(generateWebhookUrl, requestEntity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            HttpHeaders authHeaders = new HttpHeaders();
            authHeaders.setContentType(MediaType.APPLICATION_JSON);
            authHeaders.setBearerAuth(accessToken);

            Map<String, String> sqlRequestBody = new HashMap<>();
            sqlRequestBody.put("finalQuery", finalSqlQuery);

            HttpEntity<Map<String, String>> sqlRequestEntity = new HttpEntity<>(sqlRequestBody, authHeaders);

            ResponseEntity<String> sqlResponse = restTemplate.postForEntity(webhookUrl, sqlRequestEntity, String.class);

            if (sqlResponse.getStatusCode().is2xxSuccessful()) {
                System.out.println("SQL query submitted successfully.");
            } else {
                System.out.println("Error submitting SQL query: " + sqlResponse.getStatusCode());
            }
        } else {
            System.out.println("Error generating webhook URL: " + response.getStatusCode());
        }
    }
}
