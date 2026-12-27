package com.example.AIOpen.Krikbuzz.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class ChatRequest {
    @NotBlank
    @Size(max = 500) private String text;
}
