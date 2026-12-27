package com.example.AIOpen.Krikbuzz.ai.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LlmService {

    private static final Duration COOLDOWN = Duration.ofSeconds(20);

    private final List<LlmProvider> providers;
    private final Map<String, Instant> cooldownUntil = new ConcurrentHashMap<>();

    public LlmService(List<LlmProvider> providers) {
        this.providers = providers;
    }

    public Optional<String> complete(String system, String user) {
        for (LlmProvider p : providers) {
            Instant until = cooldownUntil.get(p.name());
            if (until != null && Instant.now().isBefore(until)) continue;

            Optional<String> out = p.complete(system, user);
            if (out.isPresent()) return out;

            cooldownUntil.put(p.name(), Instant.now().plus(COOLDOWN));
        }
        return Optional.empty();
    }
}