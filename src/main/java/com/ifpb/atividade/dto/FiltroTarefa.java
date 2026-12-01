package com.ifpb.atividade.dto;

import com.ifpb.atividade.model.StatusTarefa;
import java.time.LocalDate;

public record FiltroTarefa(
        String termo,
        String categoria,
        StatusTarefa status,
        Boolean prioritaria,
        LocalDate prazoAte
) {
    public static FiltroTarefa vazio() {
        return new FiltroTarefa(null, null, null, null, null);
    }
}
