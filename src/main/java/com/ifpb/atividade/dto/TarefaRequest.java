package com.ifpb.atividade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TarefaRequest(
        @NotBlank(message = "O título da tarefa é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @Size(max = 60, message = "A categoria deve ter no máximo 60 caracteres")
        String categoria,

        LocalDate prazo,

        Boolean prioritaria
) {
}
