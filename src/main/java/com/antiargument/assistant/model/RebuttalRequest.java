package com.antiargument.assistant.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RebuttalRequest {
    @NotBlank(message = "观点不能为空")
    private String opinion;
    private String context;
}
