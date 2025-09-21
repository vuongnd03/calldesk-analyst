package com.example.model.webhook;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;

import com.fasterxml.jackson.databind.ObjectMapper;

public class PollingClient {

    private static final String GET_TASK_URL = "http://103.141.141.15:8089/api/asr/vad/channel/v1/get_task/";
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Poll kết quả đồng bộ (blocking) cho tới khi "done" hoặc timeout
     */
    public Map<String, Object> pollTaskResult(String taskId, int maxAttempts, long intervalMs) {
        String getUrl = GET_TASK_URL + taskId;
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            Map<String, Object> lastResult = null;
            int attempts = 0;
            boolean done = false;

            while (!done && attempts < maxAttempts) {
                attempts++;
                try {
                    Thread.sleep(intervalMs);

                    HttpGet get = new HttpGet(getUrl);
                    try (CloseableHttpResponse response = client.execute(get);
                         InputStream inputStream = response.getEntity().getContent();
                         Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8.name())) {

                        String responseBody = scanner.useDelimiter("\\A").next();
                        System.out.println("🔄 Polling attempt " + attempts + " - Response: " + responseBody);

                        @SuppressWarnings("unchecked")
                        Map<String, Object> result = mapper.readValue(responseBody, Map.class);
                        lastResult = result;

                        Object status = result.get("status");
                        if (status != null && "done".equals(status.toString())) {
                            System.out.println("✅ Task completed: " + responseBody);
                            done = true;
                        }
                    }
                } catch (Exception e) {
                    System.err.println("⚠️ Error during polling attempt " + attempts + ": " + e.getMessage());
                }
            }

            if (!done) {
                System.out.println("⏰ Polling timeout after " + maxAttempts + " attempts.");
            }
            return lastResult;

        } catch (Exception e) {
            throw new RuntimeException("Error in polling client: " + e.getMessage(), e);
        }
    }

    // Overload mặc định
    public Map<String, Object> pollTaskResult(String taskId) {
        return pollTaskResult(taskId, 20, 5000);
    }
}
