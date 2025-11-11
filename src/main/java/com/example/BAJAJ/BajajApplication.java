import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

@SpringBootApplication
public class BajajApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BajajApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Generate webhook
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        String body = "{\"name\":\"Mayank k\",\"regNo\":\"PES2UG22CS308\",\"email\":\"mayankgowda83@email.com\"}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        // Store webhookUrl and accessToken for next step
        submitSolution(webhookUrl, accessToken);
    }

    private void submitSolution(String webhookUrl, String accessToken) {
        // Step 2: Solve SQL and submit
        String finalQuery = "SELECT e1.EMPID, e1.FIRSTNAME, e1.LASTNAME, d.DEPARTMENTNAME, COUNT(e2.EMPID) AS YOUNGEREMPLOYEESCOUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENTID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB GROUP BY e1.EMPID, e1.FIRSTNAME, e1.LASTNAME, d.DEPARTMENTNAME ORDER BY e1.EMPID DESC;";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        String body = "{\"finalQuery\":\"" + finalQuery + "\"}";

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);

        System.out.println("Submission Response: " + response.getBody());
    }
}
