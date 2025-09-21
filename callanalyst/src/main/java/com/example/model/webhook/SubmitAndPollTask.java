package com.example.model.webhook;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.FileBody;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;

import com.fasterxml.jackson.databind.ObjectMapper;

public class SubmitAndPollTask {

    private static final String SUBMIT_URL = "http://103.141.141.15:8089/api/asr/vad/channel/v1/submit_task";
    private static final String TOKEN = "iaKglGRsR8wlzx5hEcJJ3U2GlgaaMIqA";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String submitTask(File audioFile) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(SUBMIT_URL);

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addPart("audio-file", new FileBody(audioFile));
            builder.addTextBody("token", TOKEN);

            post.setEntity(builder.build());

            try (CloseableHttpResponse response = client.execute(post);
                 InputStream inputStream = response.getEntity().getContent();
                 Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8.name())) {

                String submitResponse = scanner.useDelimiter("\\A").next();
                System.out.println("📤 Submit response: " + submitResponse);

                @SuppressWarnings("unchecked")
                Map<String, Object> submitResult = mapper.readValue(submitResponse, Map.class);
                return (String) submitResult.get("task_id");
            }
        }
    }
}
