package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.exception.RecursoNaoEncontradoException;
import com.ifpb.atividade.exception.RegraNegocioException;
import com.ifpb.atividade.model.StatusTarefa;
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
@DisplayName("Suíte de Unidade - RF-03: Cancelar uma Tarefa Existente")
class Rf03CancelarTarefaUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve cancelar uma tarefa pendente com sucesso")
    void deveCancelarTarefaPendente() {
        Tarefa pendente = Tarefa.nova("Agendar laboratório", "Bloco B", "Estudos", null, false);
        pendente.setId(20L);

        when(tarefaRepository.findById(20L)).thenReturn(Optional.of(pendente));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse response = tarefaService.cancelarTarefa(20L);

        assertEquals(StatusTarefa.CANCELADA, response.status());
        verify(tarefaRepository).save(pendente);
    }

    @Test
    @DisplayName("Deve impedir o cancelamento de uma tarefa já finalizada")
    void deveImpedirCancelamentoDeTarefaFinalizada() {
        Tarefa finalizada = Tarefa.nova("Configurar Maven", "", "Projeto", null, true);
        finalizada.setId(21L);
        finalizada.finalizar();

        when(tarefaRepository.findById(21L)).thenReturn(Optional.of(finalizada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.cancelarTarefa(21L));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve impedir o cancelamento repetido de uma tarefa já cancelada")
    void deveImpedirCancelamentoDuplicado() {
        Tarefa cancelada = Tarefa.nova("Viagem técnica", "", "Geral", null, false);
        cancelada.setId(22L);
        cancelada.cancelar();

        when(tarefaRepository.findById(22L)).thenReturn(Optional.of(cancelada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.cancelarTarefa(22L));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar cancelar uma tarefa inexistente")
    void deveLancarExcecaoParaTarefaInexistente() {
        when(tarefaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> tarefaService.cancelarTarefa(404L));
    }

    @Test
    @DisplayName("Deve rejeitar cancelamento quando ID for nulo ou inválido")
    void deveRejeitarIdInvalido() {
        assertThrows(RegraNegocioException.class, () -> tarefaService.cancelarTarefa(null));
        assertThrows(RegraNegocioException.class, () -> tarefaService.cancelarTarefa(0L));
        assertThrows(RegraNegocioException.class, () -> tarefaService.cancelarTarefa(-5L));
    }
}
