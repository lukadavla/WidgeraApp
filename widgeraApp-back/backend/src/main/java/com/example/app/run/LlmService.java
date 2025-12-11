package com.example.app.run;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class LlmService {
    private static final Logger log = LoggerFactory.getLogger(LlmService.class);

    private final WebClient webClient;
    private final String model;
    private final String apiKey;
    private final String projectId;
    private final ObjectMapper mapper;

    public LlmService(
            @Value("${app.llm.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${app.llm.model:gpt-4o-mini}") String model,
            @Value("${app.llm.api-key:}") String apiKey,
            @Value("${app.llm.project-id:}") String projectId,
            ObjectMapper mapper) {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        if (projectId != null && !projectId.isBlank()) {
            builder.defaultHeader("OpenAI-Project", projectId);
        }
        this.webClient = builder.build();
        this.model = model;
        this.apiKey = apiKey;
        this.projectId = projectId;
        this.mapper = mapper;
    }

    public Map<String, Object> generateStructuredOutput(String prompt, List<FieldDefinition> fields, String imageUrl) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("LLM_API_KEY is not configured; cannot call the LLM");
        }

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", 0);
            body.put("response_format", Map.of("type", "json_object"));

            // Build multi-modal user content when imageUrl provided
            Object userContent;
            if (imageUrl != null && !imageUrl.isBlank()) {
                userContent = List.of(
                        Map.of("type", "text", "text", buildPrompt(prompt, fields)),
                        Map.of("type", "image_url", "image_url", Map.of("url", imageUrl))
                );
            } else {
                userContent = buildPrompt(prompt, fields);
            }

            body.put("messages", List.of(
                    Map.of("role", "system",
                            "content", "You are a helpful assistant that returns ONLY a single JSON object with the requested fields. Do not include explanations."),
                    Map.of("role", "user",
                            "content", userContent)
            ));

            String authHeader = "Bearer " + apiKey;

            String content = webClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(30))
                    .map(resp -> {
                        Object choices = resp.get("choices");
                        if (choices instanceof List<?> list && !list.isEmpty()) {
                            Map<?, ?> first = (Map<?, ?>) list.get(0);
                            Map<?, ?> message = (Map<?, ?>) first.get("message");
                            Object c = message.get("content");
                            return c != null ? c.toString() : "{}";
                        }
                        return "{}";
                    })
                    .block();

            return mapper.readValue(content, new TypeReference<>() {});
        } catch (WebClientResponseException wcre) {
            log.error("LLM call failed: status={} body={}", wcre.getStatusCode(), wcre.getResponseBodyAsString());
            throw new RuntimeException("LLM call failed: " + wcre.getStatusCode() + " " + wcre.getResponseBodyAsString(), wcre);
        } catch (Exception ex) {
            log.error("LLM call failed", ex);
            throw new RuntimeException("LLM call failed: " + ex.getMessage(), ex);
        }
    }

    private String buildPrompt(String prompt, List<FieldDefinition> fields) {
        StringBuilder sb = new StringBuilder();
        sb.append("Prompt:\n").append(prompt).append("\n\n");
        sb.append("Return a JSON object with these fields:\n");
        for (FieldDefinition f : fields) {
            sb.append("- ").append(f.getName()).append(" (").append(f.getType()).append(")\n");
        }
        sb.append("Only return JSON. Do not include additional text.");
        return sb.toString();
    }
}

