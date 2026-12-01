package com.ifpb.atividade.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ifpb.atividade.dto.FiltroTarefa;
import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.service.TarefaService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
@DisplayName("Suíte de Unidade - RF-07: Pesquisar por Atributos das Tarefas")
class Rf07PesquisarTarefasUnitTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private List<Tarefa> massaDeTeste;

    @BeforeEach
    void configurarMassa() {
        Tarefa t1 = Tarefa.nova("Estudar JUnit 5", "Testes parametrizados e mocks", "Estudos",
                LocalDate.of(2026, 12, 5), true);
        t1.setId(1L);

        Tarefa t2 = Tarefa.nova("Refatorar API Spring", "Melhorar camada de serviço", "Trabalho",
                LocalDate.of(2026, 12, 10), false);
        t2.setId(2L);
        t2.finalizar();

        Tarefa t3 = Tarefa.nova("Comprar material de escritório", "Cadernos e canetas", "Pessoal",
                LocalDate.of(2026, 12, 20), false);
        t3.setId(3L);
        t3.cancelar();

        Tarefa t4 = Tarefa.nova("Configurar Selenium", "Testes de sistema no navegador", "Estudos",
                null, false);
        t4.setId(4L);

        massaDeTeste = List.of(t1, t2, t3, t4);
    }

    @Test
    @DisplayName("Deve pesquisar por termo textual no título ou descrição ignorando maiúsculas/minúsculas")
    @SuppressWarnings("unchecked")
    void devePesquisarPorTermoTextual() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa("selenium", null, null, null, null);
        List<TarefaResponse> porTitulo = tarefaService.pesquisarTarefas(filtro);

        assertEquals(1, porTitulo.size());
        assertEquals("Configurar Selenium", porTitulo.get(0).titulo());

        FiltroTarefa filtroDesc = new FiltroTarefa("CAMADA DE SERVIÇO", null, null, null, null);
        List<TarefaResponse> porDescricao = tarefaService.pesquisarTarefas(filtroDesc);

        assertEquals(1, porDescricao.size());
        assertEquals("Refatorar API Spring", porDescricao.get(0).titulo());
    }

    @Test
    @DisplayName("Deve pesquisar por categoria exata de forma case-insensitive")
    @SuppressWarnings("unchecked")
    void devePesquisarPorCategoria() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa(null, "  estudos ", null, null, null);
        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(filtro);

        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(t -> t.categoria().equalsIgnoreCase("Estudos")));
    }

    @Test
    @DisplayName("Deve pesquisar filtrando por status da tarefa")
    @SuppressWarnings("unchecked")
    void devePesquisarPorStatus() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa(null, null, StatusTarefa.CANCELADA, null, null);
        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(filtro);

        assertEquals(1, resultado.size());
        assertEquals("Comprar material de escritório", resultado.get(0).titulo());
    }

    @Test
    @DisplayName("Deve pesquisar filtrando pelo atributo de prioridade")
    @SuppressWarnings("unchecked")
    void devePesquisarPorPrioridade() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa(null, null, null, true, null);
        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(filtro);

        assertEquals(1, resultado.size());
        assertEquals("Estudar JUnit 5", resultado.get(0).titulo());
    }

    @Test
    @DisplayName("Deve pesquisar filtrando por prazo limite descartando tarefas sem prazo ou após a data")
    @SuppressWarnings("unchecked")
    void devePesquisarPorPrazoLimite() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa(null, null, null, null, LocalDate.of(2026, 12, 10));
        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(filtro);

        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve pesquisar combinando múltiplos atributos simultaneamente")
    @SuppressWarnings("unchecked")
    void devePesquisarCombinandoMultiplosAtributos() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        FiltroTarefa filtro = new FiltroTarefa("testes", "Estudos", StatusTarefa.PENDENTE, false, null);
        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(filtro);

        assertEquals(1, resultado.size());
        assertEquals("Configurar Selenium", resultado.get(0).titulo());
    }

    @Test
    @DisplayName("Deve retornar todas as tarefas ordenadas quando o filtro for nulo ou vazio")
    @SuppressWarnings("unchecked")
    void deveRetornarTodasQuandoFiltroNulo() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(massaDeTeste);

        List<TarefaResponse> resultado = tarefaService.pesquisarTarefas(null);

        assertEquals(4, resultado.size());
        assertTrue(resultado.get(0).prioritaria());
    }
}
