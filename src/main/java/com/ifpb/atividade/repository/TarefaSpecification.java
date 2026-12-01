package com.ifpb.atividade.repository;

import com.ifpb.atividade.dto.FiltroTarefa;
import com.ifpb.atividade.model.Tarefa;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class TarefaSpecification {

    private TarefaSpecification() {
    }

    public static Specification<Tarefa> comFiltro(FiltroTarefa filtro) {
        return (root, query, cb) -> {
            if (filtro == null) {
                return cb.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.termo() != null && !filtro.termo().isBlank()) {
                String padrao = "%" + filtro.termo().trim().toLowerCase(Locale.ROOT) + "%";
                Predicate porTitulo = cb.like(cb.lower(root.get("titulo")), padrao);
                Predicate porDescricao = cb.like(cb.lower(root.get("descricao")), padrao);
                Predicate porCategoria = cb.like(cb.lower(root.get("categoria")), padrao);
                predicates.add(cb.or(porTitulo, porDescricao, porCategoria));
            }

            if (filtro.categoria() != null && !filtro.categoria().isBlank()) {
                String cat = filtro.categoria().trim().toLowerCase(Locale.ROOT);
                predicates.add(cb.equal(cb.lower(root.get("categoria")), cat));
            }

            if (filtro.status() != null) {
                predicates.add(cb.equal(root.get("status"), filtro.status()));
            }

            if (filtro.prioritaria() != null) {
                predicates.add(cb.equal(root.get("prioritaria"), filtro.prioritaria()));
            }

            if (filtro.prazoAte() != null) {
                predicates.add(cb.isNotNull(root.get("prazo")));
                predicates.add(cb.lessThanOrEqualTo(root.get("prazo"), filtro.prazoAte()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
