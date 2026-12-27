package com.example.AIOpen.Krikbuzz.ai.service;

import java.util.Optional;

public interface LlmProvider {
    String name();
    Optional<String> complete(String system, String user);
}