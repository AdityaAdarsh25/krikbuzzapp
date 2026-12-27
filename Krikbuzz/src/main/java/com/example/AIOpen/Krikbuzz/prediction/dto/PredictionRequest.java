package com.example.AIOpen.Krikbuzz.prediction.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PredictionRequest {
    @NotNull @Min(1) @Max(2)
    private Integer innings;
    @NotNull @Min(0)
    private Integer over;
    @NotBlank
    private String bucket;
}