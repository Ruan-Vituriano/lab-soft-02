package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.service.TarefaService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Suíte de Unidade - RF-06: Listar Tarefas Finalizadas")
class Rf06ListarTarefasFinalizadasUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve retornar exclusivamente tarefas com status FINALIZADA")
    void deveRetornarSomenteTarefasFinalizadas() {
        Tarefa f1 = Tarefa.nova("Modelar banco", "H2", "Projeto", null, false);
        f1.setId(1L);
        f1.finalizar();

        Tarefa f2 = Tarefa.nova("Criar API REST", "Spring WebMVC", "Projeto", null, true);
        f2.setId(2L);
        f2.finalizar();

        when(tarefaRepository.findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA))
                .thenReturn(List.of(f2, f1));

        List<TarefaResponse> resultado = tarefaService.listarTarefasFinalizadas();

        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(t -> t.status() == StatusTarefa.FINALIZADA));
        verify(tarefaRepository).findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA);
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhuma tarefa tiver sido finalizada")
    void deveRetornarVazioQuandoSemFinalizadas() {
        when(tarefaRepository.findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA))
                .thenReturn(List.of());

        List<TarefaResponse> resultado = tarefaService.listarTarefasFinalizadas();

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("Deve filtrar defensivamente qualquer tarefa que não esteja com status FINALIZADA")
    void deveFiltrarTarefasNaoFinalizadasDefensivamente() {
        Tarefa finalizada = Tarefa.nova("Concluída", "", "Geral", null, false);
        finalizada.setId(1L);
        finalizada.finalizar();

        Tarefa pendente = Tarefa.nova("Ainda aberta", "", "Geral", null, false);
        pendente.setId(2L);

        Tarefa cancelada = Tarefa.nova("Descartada", "", "Geral", null, false);
        cancelada.setId(3L);
        cancelada.cancelar();

        when(tarefaRepository.findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA))
                .thenReturn(List.of(finalizada, pendente, cancelada));

        List<TarefaResponse> resultado = tarefaService.listarTarefasFinalizadas();

        assertEquals(1, resultado.size());
        assertEquals("Concluída", resultado.get(0).titulo());
    }

    @Test
    @DisplayName("Deve preservar carimbo de data/hora finalizadaEm nas tarefas retornadas")
    void devePreservarDataDeFinalizacao() {
        Tarefa finalizada = Tarefa.nova("Escrever relatório T02", "Experiências da equipe", "Estudos", null, true);
        finalizada.setId(5L);
        finalizada.finalizar();

        when(tarefaRepository.findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA))
                .thenReturn(List.of(finalizada));

        List<TarefaResponse> resultado = tarefaService.listarTarefasFinalizadas();

        assertEquals(1, resultado.size());
        assertNotNull(resultado.get(0).finalizadaEm());
    }
}
