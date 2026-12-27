package com.example.AIOpen.Krikbuzz.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class OpenRouterProvider extends OpenAiCompatibleProvider {
    public OpenRouterProvider(@Value("${llm.openrouter.key:}") String key,
                              @Value("${llm.openrouter.model:}") String model) {
        super("openrouter", "https://openrouter.ai/api/v1", key, model);
    }
}