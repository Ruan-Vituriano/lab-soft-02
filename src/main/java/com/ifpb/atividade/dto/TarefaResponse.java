package com.ifpb.atividade.dto;

import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        String categoria,
        LocalDate prazo,
        boolean prioritaria,
        StatusTarefa status,
        LocalDateTime criadaEm,
        LocalDateTime finalizadaEm
) {
    public static TarefaResponse fromEntity(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getCategoria(),
                tarefa.getPrazo(),
                tarefa.isPrioritaria(),
                tarefa.getStatus(),
                tarefa.getCriadaEm(),
                tarefa.getFinalizadaEm()
        );
    }
}
