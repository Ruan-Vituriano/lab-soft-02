package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.exception.RecursoNaoEncontradoException;
import com.ifpb.atividade.exception.RegraNegocioException;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.service.TarefaService;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Suíte de Unidade - RF-02: Assinalar a Tarefa como Prioridade")
class Rf02PriorizarTarefaUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve assinalar uma tarefa pendente como prioritária")
    void deveAssinalarTarefaComoPrioritaria() {
        Tarefa tarefa = Tarefa.nova("Preparar apresentação", "Slides T02", "Estudos", null, false);
        tarefa.setId(10L);

        when(tarefaRepository.findById(10L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse response = tarefaService.definirPrioridade(10L, true);

        assertTrue(response.prioritaria());
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    @DisplayName("Deve remover prioridade de uma tarefa anteriormente prioritária")
    void deveRemoverPrioridadeDeTarefa() {
        Tarefa tarefa = Tarefa.nova("Resolver incidente", "Urgente", "Trabalho", null, true);
        tarefa.setId(11L);

        when(tarefaRepository.findById(11L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse response = tarefaService.definirPrioridade(11L, false);

        assertFalse(response.prioritaria());
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    @DisplayName("Deve alternar o estado de prioridade da tarefa pendente")
    void deveAlternarPrioridade() {
        Tarefa tarefa = Tarefa.nova("Backup semanal", "", "Infra", null, false);
        tarefa.setId(12L);

        when(tarefaRepository.findById(12L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse aposPrimeiroClique = tarefaService.alternarPrioridade(12L);
        assertTrue(aposPrimeiroClique.prioritaria());

        TarefaResponse aposSegundoClique = tarefaService.alternarPrioridade(12L);
        assertFalse(aposSegundoClique.prioritaria());
    }

    @Test
    @DisplayName("Deve impedir alteração de prioridade de uma tarefa cancelada")
    void deveImpedirPriorizarTarefaCancelada() {
        Tarefa cancelada = Tarefa.nova("Reunião adiada", "", "Trabalho", null, false);
        cancelada.setId(13L);
        cancelada.cancelar();

        when(tarefaRepository.findById(13L)).thenReturn(Optional.of(cancelada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.definirPrioridade(13L, true));
        assertThrows(RegraNegocioException.class, () -> tarefaService.alternarPrioridade(13L));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve impedir alteração de prioridade de uma tarefa já finalizada")
    void deveImpedirPriorizarTarefaFinalizada() {
        Tarefa finalizada = Tarefa.nova("Entregar relatório", "", "Estudos", null, false);
        finalizada.setId(14L);
        finalizada.finalizar();

        when(tarefaRepository.findById(14L)).thenReturn(Optional.of(finalizada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.definirPrioridade(14L, true));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção de não encontrado ao priorizar ID inexistente")
    void deveLancarExcecaoQuandoTarefaNaoExiste() {
        when(tarefaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> tarefaService.alternarPrioridade(999L));
    }
}
