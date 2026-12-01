package com.ifpb.atividade.service;

import com.ifpb.atividade.dto.FiltroTarefa;
import com.ifpb.atividade.dto.TarefaRequest;
import com.ifpb.atividade.dto.TarefaResponse;
import com.ifpb.atividade.exception.RecursoNaoEncontradoException;
import com.ifpb.atividade.exception.RegraNegocioException;
import com.ifpb.atividade.model.StatusTarefa;
import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import com.ifpb.atividade.repository.TarefaSpecification;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TarefaService {

    private static final Sort ORDENACAO_PADRAO = Sort.by(
            Sort.Order.desc("prioritaria"),
            Sort.Order.desc("criadaEm"),
            Sort.Order.desc("id")
    );

    private static final Comparator<Tarefa> COMPARADOR_PADRAO = Comparator
            .comparing(Tarefa::isPrioritaria).reversed()
            .thenComparing(Tarefa::getCriadaEm, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Tarefa::getId, Comparator.nullsLast(Comparator.reverseOrder()));

    private final TarefaRepository tarefaRepository;

    public TarefaService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional
    public TarefaResponse cadastrarTarefa(TarefaRequest request) {
        if (request == null) {
            throw new RegraNegocioException("Os dados da tarefa são obrigatórios");
        }
        Tarefa nova = Tarefa.nova(
                request.titulo(),
                request.descricao(),
                request.categoria(),
                request.prazo(),
                request.prioritaria()
        );
        Tarefa salva = tarefaRepository.save(nova);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse definirPrioridade(Long id, boolean prioritaria) {
        Tarefa tarefa = buscarEntidadePorId(id);
        tarefa.definirPrioridade(prioritaria);
        Tarefa salva = tarefaRepository.save(tarefa);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse alternarPrioridade(Long id) {
        Tarefa tarefa = buscarEntidadePorId(id);
        tarefa.alternarPrioridade();
        Tarefa salva = tarefaRepository.save(tarefa);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse cancelarTarefa(Long id) {
        Tarefa tarefa = buscarEntidadePorId(id);
        tarefa.cancelar();
        Tarefa salva = tarefaRepository.save(tarefa);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse finalizarTarefa(Long id) {
        Tarefa tarefa = buscarEntidadePorId(id);
        tarefa.finalizar();
        Tarefa salva = tarefaRepository.save(tarefa);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listarTarefas() {
        return tarefaRepository.findAll(ORDENACAO_PADRAO)
                .stream()
                .sorted(COMPARADOR_PADRAO)
                .map(TarefaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listarTarefasFinalizadas() {
        return tarefaRepository.findByStatusOrderByFinalizadaEmDescIdDesc(StatusTarefa.FINALIZADA)
                .stream()
                .filter(t -> t.getStatus() == StatusTarefa.FINALIZADA)
                .map(TarefaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> pesquisarTarefas(FiltroTarefa filtro) {
        FiltroTarefa filtroEfetivo = filtro == null ? FiltroTarefa.vazio() : filtro;
        return tarefaRepository.findAll(TarefaSpecification.comFiltro(filtroEfetivo), ORDENACAO_PADRAO)
                .stream()
                .filter(t -> t.correspondeAoFiltro(filtroEfetivo))
                .sorted(COMPARADOR_PADRAO)
                .map(TarefaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscarPorId(Long id) {
        return TarefaResponse.fromEntity(buscarEntidadePorId(id));
    }

    private Tarefa buscarEntidadePorId(Long id) {
        if (id == null || id <= 0) {
            throw new RegraNegocioException("O identificador da tarefa é inválido");
        }
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada com ID: " + id));
    }
}
