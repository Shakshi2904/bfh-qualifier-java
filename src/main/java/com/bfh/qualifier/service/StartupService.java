package com.bfh.qualifier.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.bfh.qualifier.model.GenerateWebhookRequest;
import com.bfh.qualifier.model.GenerateWebhookResponse;
import com.bfh.qualifier.model.FinalQueryRequest;

@Service
public class StartupService {

    @Autowired
    private WebhookService webhookService;

    private final String name = "Shakshi Mittal";
    private final String regNo = "22BIT0446";
    private final String email = "shakshi.mittal2022@vitstudent.ac.in";

    public void executeFlow() {
        System.out.println("[bfh] Starting startup flow...");

        GenerateWebhookRequest req = new GenerateWebhookRequest(name, regNo, email);
        GenerateWebhookResponse resp = null;
        try {
            resp = webhookService.generateWebhook(req);
        } catch (Exception e) {
            System.err.println("[bfh] Failed to call generateWebhook: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        if (resp == null) {
            System.err.println("[bfh] generateWebhook returned null response");
            return;
        }

        String webhook = resp.getWebhook();
        String accessToken = resp.getAccessToken();

        System.out.println("[bfh] Received webhook: " + webhook);
        System.out.println("[bfh] Received accessToken: " + (accessToken == null ? "<null>" : "<REDACTED for logs>" ) );
        int lastTwo = 0;
        try {
            String digits = regNo.replaceAll("\\D+", "");
            if (digits.length() >= 2) {
                lastTwo = Integer.parseInt(digits.substring(digits.length()-2));
            } else {
                lastTwo = Integer.parseInt(digits);
            }
        } catch (Exception ex) {
            System.err.println("[bfh] Failed to parse regNo digits: " + ex.getMessage());
        }

        String finalQuery = null;
        if (lastTwo % 2 == 1) {
            System.out.println("[bfh] RegNo ends with odd → use Question 1 (you should open the Q1 link to craft the final SQL)");
            finalQuery = solveQuestion1();
        } else {
            System.out.println("[bfh] RegNo ends with even → use Question 2 (you should open the Q2 link to craft the final SQL)");
            finalQuery = solveQuestion2();
        }

        System.out.println("[bfh] Final SQL to submit:\n" + finalQuery);
        try {
            FinalQueryRequest fq = new FinalQueryRequest(finalQuery);
            ResponseEntity<String> submitResp = webhookService.submitFinalQuery(accessToken, fq);
            System.out.println("[bfh] submitFinalQuery response status: " + submitResp.getStatusCodeValue());
            System.out.println("[bfh] submitFinalQuery body: " + submitResp.getBody());
        } catch (Exception e) {
            System.err.println("[bfh] Failed to submit final query: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("[bfh] Startup flow completed.");
    }
    private String solveQuestion1() {
        return "/* NOT FOR ME AS MINE IS QUESTION 2 */";
    }

    private String solveQuestion2() {
    return "SELECT d.department_name, "
         + "AVG(TIMESTAMPDIFF(YEAR, e.dob, CURDATE())) AS average_age, "
         + "GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) ORDER BY e.emp_id LIMIT 10 SEPARATOR ', ') AS employee_list "
         + "FROM department d "
         + "JOIN employee e ON d.department_id = e.department "
         + "JOIN payments p ON e.emp_id = p.emp_id "
         + "WHERE p.amount > 70000 "
         + "GROUP BY d.department_id, d.department_name "
         + "ORDER BY d.department_id DESC;";
}

}
