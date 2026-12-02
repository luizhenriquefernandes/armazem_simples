package com.armazen.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ClienteRecordDTO(
        @NotBlank(message = "O nome do cliente é obrigatório")
        String nome
) {
}
