package com.ifpb.atividade.dto;

import jakarta.validation.constraints.NotNull;

public record PrioridadeRequest(
        @NotNull(message = "O indicador de prioridade deve ser informado")
        Boolean prioritaria
) {
}
