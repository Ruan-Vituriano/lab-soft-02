package com.ifpb.atividade.controller;

import com.ifpb.atividade.dto.FiltroTarefa;
import com.ifpb.atividade.dto.PrioridadeRequest;
import com.ifpb.atividade.dto.TarefaRequest;
import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.service.TarefaService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    // RF-01: Cadastro de nova tarefa
    @PostMapping
    public ResponseEntity<TarefaResponse> cadastrar(@Valid @RequestBody TarefaRequest request) {
        TarefaResponse criada = tarefaService.cadastrarTarefa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    // RF-05: Listar as tarefas existentes
    @GetMapping
    public ResponseEntity<List<TarefaResponse>> listarTodas() {
        return ResponseEntity.ok(tarefaService.listarTarefas());
    }

    // RF-06: Listar tarefas finalizadas
    @GetMapping("/finalizadas")
    public ResponseEntity<List<TarefaResponse>> listarFinalizadas() {
        return ResponseEntity.ok(tarefaService.listarTarefasFinalizadas());
    }

    // RF-07: Pesquisar por atributos das tarefas
    @GetMapping("/pesquisar")
    public ResponseEntity<List<TarefaResponse>> pesquisar(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) StatusTarefa status,
            @RequestParam(required = false) Boolean prioritaria,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prazoAte
    ) {
        FiltroTarefa filtro = new FiltroTarefa(termo, categoria, status, prioritaria, prazoAte);
        return ResponseEntity.ok(tarefaService.pesquisarTarefas(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.buscarPorId(id));
    }

    // RF-02: Assinalar a tarefa como prioridade (definir explicitamente ou alternar)
    @PatchMapping("/{id}/prioridade")
    public ResponseEntity<TarefaResponse> atualizarPrioridade(
            @PathVariable Long id,
            @RequestBody(required = false) PrioridadeRequest request
    ) {
        TarefaResponse atualizada = (request != null && request.prioritaria() != null)
                ? tarefaService.definirPrioridade(id, request.prioritaria())
                : tarefaService.alternarPrioridade(id);
        return ResponseEntity.ok(atualizada);
    }

    // RF-03: Cancelar uma tarefa existente
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<TarefaResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.cancelarTarefa(id));
    }

    // RF-04: Finalizar uma tarefa
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<TarefaResponse> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.finalizarTarefa(id));
    }
}
