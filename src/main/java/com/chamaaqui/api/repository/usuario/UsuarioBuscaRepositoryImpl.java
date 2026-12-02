package com.chamaaqui.api.repository.usuario;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

public class UsuarioBuscaRepositoryImpl implements UsuarioBuscaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<UsuarioModel> buscar(FiltroBuscaUsuarioDTO filtro, Pageable pageable) {
        Map<String, Object> parametros = new HashMap<>();
        String condicoes = montarCondicoes(filtro, parametros);

        TypedQuery<UsuarioModel> consulta = entityManager.createQuery(
                "select u from UsuarioModel u" + condicoes + " order by u.nome asc, u.email asc", UsuarioModel.class);
        TypedQuery<Long> contagem = entityManager.createQuery(
                "select count(u) from UsuarioModel u" + condicoes, Long.class);
        parametros.forEach((nome, valor) -> {
            consulta.setParameter(nome, valor);
            contagem.setParameter(nome, valor);
        });

        return new PageImpl<>(
                consulta.setFirstResult((int) pageable.getOffset())
                        .setMaxResults(pageable.getPageSize())
                        .getResultList(),
                pageable,
                contagem.getSingleResult());
    }

    private String montarCondicoes(FiltroBuscaUsuarioDTO filtro, Map<String, Object> parametros) {
        List<String> condicoes = new ArrayList<>();

        String termo = normalizarTermo(filtro.termo());
        if (termo != null) {
            condicoes.add("(lower(u.nome) like :termo or lower(u.email) like :termo)");
            parametros.put("termo", "%" + termo + "%");
        }
        if (filtro.status() != null) {
            condicoes.add("u.status = :status");
            parametros.put("status", filtro.status());
        }
        return condicoes.isEmpty() ? "" : " where " + String.join(" and ", condicoes);
    }

    private String normalizarTermo(String termo) {
        if (termo == null) {
            return null;
        }
        String normalizado = termo.trim().toLowerCase(Locale.ROOT).replaceAll("[%_\\\\]", "");
        return normalizado.isEmpty() ? null : normalizado;
    }
}
