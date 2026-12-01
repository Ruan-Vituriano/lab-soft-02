package com.ifpb.atividade.model;

import com.ifpb.atividade.dto.FiltroTarefa;
import com.ifpb.atividade.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "tarefas")
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, length = 60)
    private String categoria;

    private LocalDate prazo;

    @Column(nullable = false)
    private boolean prioritaria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTarefa status;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    private LocalDateTime finalizadaEm;

    protected Tarefa() {
    }

    public static Tarefa nova(String titulo, String descricao, String categoria, LocalDate prazo, Boolean prioritaria) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("O título da tarefa é obrigatório");
        }
        String tituloLimpo = titulo.trim();
        if (tituloLimpo.length() > 120) {
            throw new RegraNegocioException("O título deve ter no máximo 120 caracteres");
        }

        String descricaoLimpa = descricao == null ? "" : descricao.trim();
        if (descricaoLimpa.length() > 500) {
            throw new RegraNegocioException("A descrição deve ter no máximo 500 caracteres");
        }

        String categoriaLimpa = (categoria == null || categoria.isBlank()) ? "Geral" : categoria.trim();
        if (categoriaLimpa.length() > 60) {
            throw new RegraNegocioException("A categoria deve ter no máximo 60 caracteres");
        }

        Tarefa tarefa = new Tarefa();
        tarefa.titulo = tituloLimpo;
        tarefa.descricao = descricaoLimpa;
        tarefa.categoria = categoriaLimpa;
        tarefa.prazo = prazo;
        tarefa.prioritaria = Boolean.TRUE.equals(prioritaria);
        tarefa.status = StatusTarefa.PENDENTE;
        tarefa.criadaEm = LocalDateTime.now();
        return tarefa;
    }

    public void definirPrioridade(boolean prioritaria) {
        validarAlteracaoPrioridade();
        this.prioritaria = prioritaria;
    }

    public void alternarPrioridade() {
        validarAlteracaoPrioridade();
        this.prioritaria = !this.prioritaria;
    }

    private void validarAlteracaoPrioridade() {
        if (this.status == StatusTarefa.CANCELADA) {
            throw new RegraNegocioException("Não é possível alterar a prioridade de uma tarefa cancelada");
        }
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new RegraNegocioException("Não é possível alterar a prioridade de uma tarefa já finalizada");
        }
    }

    public void cancelar() {
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new RegraNegocioException("Não é possível cancelar uma tarefa já finalizada");
        }
        if (this.status == StatusTarefa.CANCELADA) {
            throw new RegraNegocioException("A tarefa já se encontra cancelada");
        }
        this.status = StatusTarefa.CANCELADA;
    }

    public void finalizar() {
        if (this.status == StatusTarefa.CANCELADA) {
            throw new RegraNegocioException("Não é possível finalizar uma tarefa cancelada");
        }
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new RegraNegocioException("A tarefa já se encontra finalizada");
        }
        this.status = StatusTarefa.FINALIZADA;
        this.finalizadaEm = LocalDateTime.now();
    }

    public boolean correspondeAoFiltro(FiltroTarefa filtro) {
        if (filtro == null) {
            return true;
        }
        if (filtro.termo() != null && !filtro.termo().isBlank()) {
            String termoBusca = filtro.termo().trim().toLowerCase(Locale.ROOT);
            boolean bateTitulo = titulo != null && titulo.toLowerCase(Locale.ROOT).contains(termoBusca);
            boolean bateDescricao = descricao != null && descricao.toLowerCase(Locale.ROOT).contains(termoBusca);
            boolean bateCategoria = categoria != null && categoria.toLowerCase(Locale.ROOT).contains(termoBusca);
            if (!bateTitulo && !bateDescricao && !bateCategoria) {
                return false;
            }
        }
        if (filtro.categoria() != null && !filtro.categoria().isBlank()) {
            if (categoria == null || !categoria.equalsIgnoreCase(filtro.categoria().trim())) {
                return false;
            }
        }
        if (filtro.status() != null && this.status != filtro.status()) {
            return false;
        }
        if (filtro.prioritaria() != null && this.prioritaria != filtro.prioritaria()) {
            return false;
        }
        if (filtro.prazoAte() != null) {
            if (this.prazo == null || this.prazo.isAfter(filtro.prazoAte())) {
                return false;
            }
        }
        return true;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getFinalizadaEm() {
        return finalizadaEm;
    }
}
