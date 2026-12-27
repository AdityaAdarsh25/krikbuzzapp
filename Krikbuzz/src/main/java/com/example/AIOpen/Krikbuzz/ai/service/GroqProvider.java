package com.example.AIOpen.Krikbuzz.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class GroqProvider extends OpenAiCompatibleProvider {
    public GroqProvider(@Value("${llm.groq.key:}") String key,
                        @Value("${llm.groq.model:}") String model) {
        super("groq", "https://api.groq.com/openai/v1", key, model);
    }
}