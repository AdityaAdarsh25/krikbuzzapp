package com.example.AIOpen.Krikbuzz.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public abstract class OpenAiCompatibleProvider implements LlmProvider {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final String name;
    private final String key;
    private final String model;
    private final RestClient http;

    protected OpenAiCompatibleProvider(String name, String baseUrl, String key, String model) {
        this.name = name;
        this.key = key;
        this.model = model;

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(8));

        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Optional<String> complete(String system, String user) {
        if (key == null || key.isBlank() || model == null || model.isBlank()) {
            return Optional.empty();
        }
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "max_tokens", 400,
                    "messages", List.of(
                            Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", user)));

            String raw = http.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + key)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            Map<?, ?> response = MAPPER.readValue(raw.trim(), Map.class);

            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> message = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
            String content = (String) message.get("content");

            return Optional.ofNullable(content)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty());
        } catch (Exception e) {
            log.warn("{} call failed: {} | cause: {}", name, e.toString(), e.getCause());
            return Optional.empty();
        }
    }
}