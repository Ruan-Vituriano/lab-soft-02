package com.ifpb.atividade.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@DisplayName("Testes de Integração - Controller, Service, Repository e Banco H2")
class TarefaIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private TarefaRepository tarefaRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararAmbiente() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        this.tarefaRepository.deleteAll();
    }

    @Test
    @DisplayName("IT-01: Deve cadastrar tarefa via API REST e persistir registro no banco H2")
    void it01_deveCadastrarEPersistirTarefaNoBancoH2() throws Exception {
        String json = """
                {
                    "titulo": "Implementar camada de persistência",
                    "descricao": "Integrar Spring Data JPA com H2",
                    "categoria": "Projeto",
                    "prazo": "2026-12-10",
                    "prioritaria": true
                }
                """;

        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.titulo", is("Implementar camada de persistência")))
                .andExpect(jsonPath("$.categoria", is("Projeto")))
                .andExpect(jsonPath("$.prioritaria", is(true)))
                .andExpect(jsonPath("$.status", is("PENDENTE")));

        assertEquals(1, tarefaRepository.count());
        Tarefa salva = tarefaRepository.findAll().get(0);
        assertEquals("Implementar camada de persistência", salva.getTitulo());
        assertTrue(salva.isPrioritaria());
    }

    @Test
    @DisplayName("IT-02: Deve rejeitar payload inválido via Bean Validation com HTTP 400 sem gravar no banco")
    void it02_deveRejeitarCadastroInvalidoSemPersistir() throws Exception {
        String jsonInvalido = """
                {
                    "titulo": "   ",
                    "descricao": "Sem título válido"
                }
                """;

        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.erro", notNullValue()));

        assertEquals(0, tarefaRepository.count());
    }

    @Test
    @DisplayName("IT-03: Deve assinalar prioridade via endpoint PATCH e refletir alteração no banco de dados")
    void it03_devePriorizarTarefaExistenteEPersistir() throws Exception {
        Tarefa salvo = tarefaRepository.save(
                Tarefa.nova("Revisar cobertura de testes", "Relatório", "Estudos", null, false));

        mockMvc.perform(patch("/api/tarefas/{id}/prioridade", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prioritaria\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prioritaria", is(true)));

        Tarefa atualizado = tarefaRepository.findById(salvo.getId()).orElseThrow();
        assertTrue(atualizado.isPrioritaria());
    }

    @Test
    @DisplayName("IT-04: Deve finalizar tarefa no banco e retorná-la exclusivamente no endpoint de finalizadas")
    void it04_deveFinalizarTarefaEConsultarNoEndpointDeFinalizadas() throws Exception {
        Tarefa t1 = tarefaRepository.save(Tarefa.nova("Tarefa Concluída", "Item 1", "Trabalho", null, false));
        tarefaRepository.save(Tarefa.nova("Tarefa Aberta", "Item 2", "Trabalho", null, true));

        mockMvc.perform(patch("/api/tarefas/{id}/finalizar", t1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("FINALIZADA")))
                .andExpect(jsonPath("$.finalizadaEm", notNullValue()));

        mockMvc.perform(get("/api/tarefas/finalizadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo", is("Tarefa Concluída")));

        Tarefa doBanco = tarefaRepository.findById(t1.getId()).orElseThrow();
        assertEquals(StatusTarefa.FINALIZADA, doBanco.getStatus());
        assertNotNull(doBanco.getFinalizadaEm());
    }

    @Test
    @DisplayName("IT-05: Deve cancelar tarefa e impedir tentativa posterior de finalização com HTTP 400")
    void it05_deveCancelarTarefaEBloquearFinalizacaoPosterior() throws Exception {
        Tarefa t = tarefaRepository.save(Tarefa.nova("Reunião opcional", "Cancelável", "Geral", null, false));

        mockMvc.perform(patch("/api/tarefas/{id}/cancelar", t.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELADA")));

        mockMvc.perform(patch("/api/tarefas/{id}/finalizar", t.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", is("Não é possível finalizar uma tarefa cancelada")));

        Tarefa doBanco = tarefaRepository.findById(t.getId()).orElseThrow();
        assertEquals(StatusTarefa.CANCELADA, doBanco.getStatus());
    }

    @Test
    @DisplayName("IT-06: Deve listar todas as tarefas ordenando prioritárias no topo da resposta")
    void it06_deveListarTodasOrdenandoPrioritariasNoTopo() throws Exception {
        tarefaRepository.save(Tarefa.nova("Tarefa Normal", "", "Pessoal", null, false));
        tarefaRepository.save(Tarefa.nova("Tarefa Alta Prioridade", "", "Trabalho", null, true));

        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titulo", is("Tarefa Alta Prioridade")))
                .andExpect(jsonPath("$[0].prioritaria", is(true)))
                .andExpect(jsonPath("$[1].titulo", is("Tarefa Normal")));
    }

    @Test
    @DisplayName("IT-07: Deve executar consulta dinâmica SQL/JPA combinando múltiplos atributos de pesquisa")
    void it07_devePesquisarTarefasNoBancoCombinandoAtributos() throws Exception {
        tarefaRepository.save(Tarefa.nova("Estudar Testes de Integração", "MockMvc e H2", "Estudos",
                LocalDate.of(2026, 12, 5), true));
        tarefaRepository.save(Tarefa.nova("Estudar Testes de Sistema", "Selenium WebDriver", "Estudos",
                LocalDate.of(2026, 12, 18), true));
        tarefaRepository.save(Tarefa.nova("Configurar Servidor", "Deploy", "Infra",
                LocalDate.of(2026, 12, 4), true));

        mockMvc.perform(get("/api/tarefas/pesquisar")
                        .param("termo", "estudar")
                        .param("categoria", "Estudos")
                        .param("status", "PENDENTE")
                        .param("prioritaria", "true")
                        .param("prazoAte", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo", is("Estudar Testes de Integração")));
    }
}
