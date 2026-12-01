package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.TarefaRequest;
import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.exception.RegraNegocioException;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.service.TarefaService;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Suíte de Unidade - RF-01: Cadastro de Nova Tarefa")
class Rf01CadastroTarefaUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    @DisplayName("Deve cadastrar nova tarefa válida com todos os atributos preenchidos")
    void deveCadastrarTarefaComTodosOsAtributos() {
        LocalDate prazo = LocalDate.of(2026, 12, 15);
        TarefaRequest request = new TarefaRequest(
                "Implementar testes de unidade",
                "Cobrir regras de negócio de todos os requisitos",
                "Estudos",
                prazo,
                true
        );

        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> {
            Tarefa t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        TarefaResponse response = tarefaService.cadastrarTarefa(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Implementar testes de unidade", response.titulo());
        assertEquals("Cobrir regras de negócio de todos os requisitos", response.descricao());
        assertEquals("Estudos", response.categoria());
        assertEquals(prazo, response.prazo());
        assertTrue(response.prioritaria());
        assertEquals(StatusTarefa.PENDENTE, response.status());
        assertNotNull(response.criadaEm());
        assertNull(response.finalizadaEm());
        verify(tarefaRepository).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("Deve atribuir categoria 'Geral' quando categoria não for informada e higienizar espaços")
    void deveUsarCategoriaPadraoGeralQuandoVazia() {
        TarefaRequest request = new TarefaRequest("  Revisar artigo  ", "  Resumo final  ", "   ", null, null);

        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> {
            Tarefa t = invocation.getArgument(0);
            t.setId(2L);
            return t;
        });

        TarefaResponse response = tarefaService.cadastrarTarefa(request);

        assertEquals("Revisar artigo", response.titulo());
        assertEquals("Resumo final", response.descricao());
        assertEquals("Geral", response.categoria());
        assertFalse(response.prioritaria());
        assertEquals(StatusTarefa.PENDENTE, response.status());
    }

    @Test
    @DisplayName("Deve rejeitar cadastro quando o título for nulo ou em branco")
    void deveRejeitarTituloEmBranco() {
        TarefaRequest requestVazio = new TarefaRequest("   ", "Descrição", "Trabalho", null, false);
        TarefaRequest requestNulo = new TarefaRequest(null, "Descrição", "Trabalho", null, false);

        assertThrows(RegraNegocioException.class, () -> tarefaService.cadastrarTarefa(requestVazio));
        assertThrows(RegraNegocioException.class, () -> tarefaService.cadastrarTarefa(requestNulo));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve rejeitar cadastro quando o título ultrapassar 120 caracteres")
    void deveRejeitarTituloAcimaDoLimite() {
        String tituloLongo = "A".repeat(121);
        TarefaRequest request = new TarefaRequest(tituloLongo, "Descrição", "Geral", null, false);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> tarefaService.cadastrarTarefa(request));
        assertTrue(ex.getMessage().contains("120"));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve rejeitar cadastro quando descrição ou categoria excederem limite de caracteres")
    void deveRejeitarDescricaoOuCategoriaAcimaDoLimite() {
        TarefaRequest descLonga = new TarefaRequest("Tarefa", "D".repeat(501), "Geral", null, false);
        TarefaRequest catLonga = new TarefaRequest("Tarefa", "Desc", "C".repeat(61), null, false);

        assertThrows(RegraNegocioException.class, () -> tarefaService.cadastrarTarefa(descLonga));
        assertThrows(RegraNegocioException.class, () -> tarefaService.cadastrarTarefa(catLonga));
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve rejeitar requisição nula no cadastro")
    void deveRejeitarRequisicaoNula() {
        assertThrows(RegraNegocioException.class, () -> tarefaService.cadastrarTarefa(null));
        verify(tarefaRepository, never()).save(any());
    }
}
