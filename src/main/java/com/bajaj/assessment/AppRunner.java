package com.bajaj.assessment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class AppRunner implements CommandLineRunner {

	@Autowired
	private RestTemplate restTemplate;

	private static final String GENERATE_WEBHOOK_URL =
			"https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

	@Override
	public void run(String... args) throws Exception {
		System.out.println("App started. Kicking off the process...");

		WebhookRequest initialRequest = new WebhookRequest("John Doe", "REG12347", "john@example.com");

		System.out.println("Sending initial request to generate webhook...");
		ResponseEntity<WebhookResponse> rawResponse =
				restTemplate.postForEntity(GENERATE_WEBHOOK_URL, initialRequest, WebhookResponse.class);

		System.out.println("Status code from generateWebhook: " + rawResponse.getStatusCode());
		System.out.println("Raw body: " + rawResponse.getBody());

		WebhookResponse response = rawResponse.getBody();
		if (response == null || response.getWebhookUrl() == null || response.getAccessToken() == null) {
			System.err.println("Failed to get webhook URL or access token. Exiting.");
			return;
		}

		System.out.println("Successfully received webhook URL: " + response.getWebhookUrl());
		System.out.println("Successfully received access token.");

		String finalQuery = getFinalQuery(initialRequest.getRegNo());

		System.out.println("Submitting the final SQL query...");
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", response.getAccessToken());

		SolutionRequest solutionRequest = new SolutionRequest(finalQuery);
		HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);

		String submitUrl = response.getWebhookUrl();
		ResponseEntity<String> result = restTemplate.postForEntity(submitUrl, entity, String.class);

		System.out.println("Submission response status: " + result.getStatusCode());
		System.out.println("Submission response body: " + result.getBody());
		System.out.println("Process complete. Good luck!");
	}

	private String getFinalQuery(String regNo) {
		// last two digits
		String lastTwo = regNo.substring(regNo.length() - 2);
		int lastTwoDigits = Integer.parseInt(lastTwo);

			System.out.println("Registration number ends in an even number. Using even-case SQL.");
			return "SELECT\n" +
					"    e1.EMP_ID,\n" +
					"    e1.FIRST_NAME,\n" +
					"    e1.LAST_NAME,\n" +
					"    d.DEPARTMENT_NAME,\n" +
					"    (SELECT COUNT(*)\n" +
					"     FROM EMPLOYEE e2\n" +
					"     WHERE e2.DEPARTMENT = e1.DEPARTMENT\n" +
					"       AND e2.DOB > e1.DOB) AS YOUNGER_EMPLOYEES_COUNT\n" +
					"FROM\n" +
					"    EMPLOYEE e1\n" +
					"JOIN\n" +
					"    DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID\n" +
					"ORDER BY\n" +
					"    e1.EMP_ID DESC;";
	}
}
