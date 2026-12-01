package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
@DisplayName("Suíte de Unidade - RF-04: Finalizar uma Tarefa")
class Rf04FinalizarTarefaUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve finalizar tarefa pendente e registrar data/hora de finalização")
    void deveFinalizarTarefaPendente() {
        Tarefa pendente = Tarefa.nova("Executar bateria de testes", "JUnit 5", "Projeto", null, true);
        pendente.setId(30L);

        when(tarefaRepository.findById(30L)).thenReturn(Optional.of(pendente));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse response = tarefaService.finalizarTarefa(30L);

        assertEquals(StatusTarefa.FINALIZADA, response.status());
        assertNotNull(response.finalizadaEm());
        verify(tarefaRepository).save(pendente);
    }

    @Test
    @DisplayName("Deve impedir a finalização de uma tarefa cancelada")
    void deveImpedirFinalizacaoDeTarefaCancelada() {
        Tarefa cancelada = Tarefa.nova("Tarefa descartada", "", "Geral", null, false);
        cancelada.setId(31L);
        cancelada.cancelar();

        when(tarefaRepository.findById(31L)).thenReturn(Optional.of(cancelada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.finalizarTarefa(31L));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve impedir a finalização duplicada de uma tarefa já finalizada")
    void deveImpedirFinalizacaoDuplicada() {
        Tarefa finalizada = Tarefa.nova("Publicar repositório", "", "Projeto", null, false);
        finalizada.setId(32L);
        finalizada.finalizar();

        when(tarefaRepository.findById(32L)).thenReturn(Optional.of(finalizada));

        assertThrows(RegraNegocioException.class, () -> tarefaService.finalizarTarefa(32L));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar finalizar tarefa inexistente")
    void deveLancarExcecaoQuandoTarefaNaoEncontrada() {
        when(tarefaRepository.findById(500L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> tarefaService.finalizarTarefa(500L));
    }

    @Test
    @DisplayName("Deve rejeitar finalização quando ID for inválido")
    void deveRejeitarIdInvalidoNaFinalizacao() {
        assertThrows(RegraNegocioException.class, () -> tarefaService.finalizarTarefa(null));
        assertThrows(RegraNegocioException.class, () -> tarefaService.finalizarTarefa(-1L));
    }
}
