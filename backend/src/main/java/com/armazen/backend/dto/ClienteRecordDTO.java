package com.armazen.backend.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
public record ClienteRecordDTO(
        @Schema(description = "Nome completo do cliente", example = "Maria Silva")
        @NotBlank(message = "O nome do cliente é obrigatório")
        String nome
) {}
