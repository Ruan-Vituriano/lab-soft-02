package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.service.TarefaService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
@DisplayName("Suíte de Unidade - RF-05: Listar as Tarefas Existentes")
class Rf05ListarTarefasUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver tarefas cadastradas")
    void deveRetornarListaVaziaQuandoSemTarefas() {
        when(tarefaRepository.findAll(any(Sort.class))).thenReturn(List.of());

        List<TarefaResponse> resultado = tarefaService.listarTarefas();

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("Deve listar todas as tarefas existentes em qualquer status")
    void deveListarTodasAsTarefasExistentes() {
        Tarefa t1 = Tarefa.nova("Tarefa Pendente", "Desc 1", "Estudos", null, false);
        t1.setId(1L);

        Tarefa t2 = Tarefa.nova("Tarefa Finalizada", "Desc 2", "Trabalho", null, false);
        t2.setId(2L);
        t2.finalizar();

        Tarefa t3 = Tarefa.nova("Tarefa Cancelada", "Desc 3", "Pessoal", null, false);
        t3.setId(3L);
        t3.cancelar();

        when(tarefaRepository.findAll(any(Sort.class))).thenReturn(List.of(t1, t2, t3));

        List<TarefaResponse> resultado = tarefaService.listarTarefas();

        assertEquals(3, resultado.size());
    }

    @Test
    @DisplayName("Deve posicionar tarefas prioritárias antes das tarefas normais na listagem")
    void deveOrdenarPrioritariasPrimeiro() {
        Tarefa comum = Tarefa.nova("Tarefa Comum", "", "Geral", null, false);
        comum.setId(1L);

        Tarefa prioritaria = Tarefa.nova("Tarefa Urgente", "", "Trabalho", null, true);
        prioritaria.setId(2L);

        when(tarefaRepository.findAll(any(Sort.class))).thenReturn(List.of(comum, prioritaria));

        List<TarefaResponse> resultado = tarefaService.listarTarefas();

        assertEquals(2, resultado.size());
        assertEquals("Tarefa Urgente", resultado.get(0).titulo());
        assertTrue(resultado.get(0).prioritaria());
        assertEquals("Tarefa Comum", resultado.get(1).titulo());
    }

    @Test
    @DisplayName("Deve mapear todos os campos da entidade para o DTO de resposta na listagem")
    void deveMapearCamposCorretamente() {
        LocalDate prazo = LocalDate.of(2026, 12, 20);
        Tarefa tarefa = Tarefa.nova("Estudar Selenium", "WebDriver Headless", "Estudos", prazo, true);
        tarefa.setId(42L);

        when(tarefaRepository.findAll(any(Sort.class))).thenReturn(List.of(tarefa));

        List<TarefaResponse> resultado = tarefaService.listarTarefas();

        assertEquals(1, resultado.size());
        TarefaResponse item = resultado.get(0);
        assertEquals(42L, item.id());
        assertEquals("Estudar Selenium", item.titulo());
        assertEquals("WebDriver Headless", item.descricao());
        assertEquals("Estudos", item.categoria());
        assertEquals(prazo, item.prazo());
        assertEquals(StatusTarefa.PENDENTE, item.status());
    }
}
