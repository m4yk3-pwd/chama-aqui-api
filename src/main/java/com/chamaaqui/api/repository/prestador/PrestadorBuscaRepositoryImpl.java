package com.chamaaqui.api.repository.prestador;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

public class PrestadorBuscaRepositoryImpl implements PrestadorBuscaRepository {

    private static final String MENOR_PRECO = "(select min(sp.precoAPartirDe) from ServicoModel sp "
            + "where sp.prestador = p and sp.ativo = true)";

    private static final String DISTANCIA_KM = "6371.0 * acos(least(1.0, "
            + "cos(radians(:latitude)) * cos(radians(p.latitude)) * cos(radians(p.longitude) - radians(:longitude)) "
            + "+ sin(radians(:latitude)) * sin(radians(p.latitude))))";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<PrestadorEncontradoDTO> buscar(FiltroBuscaPrestadorDTO filtro, OrdenacaoBuscaPrestadorEnum ordenacao,
                                               Pageable pageable) {
        boolean comDistancia = filtro.latitude() != null && filtro.longitude() != null;
        Map<String, Object> parametros = new HashMap<>();
        String condicoes = montarCondicoes(filtro, comDistancia, parametros);

        String selecao = "select p, " + MENOR_PRECO + " as menorPreco"
                + (comDistancia ? ", " + DISTANCIA_KM + " as distanciaKm" : "")
                + " from PrestadorModel p join p.usuario u";

        TypedQuery<Object[]> consulta = entityManager.createQuery(
                selecao + condicoes + montarOrdenacao(ordenacao), Object[].class);
        TypedQuery<Long> contagem = entityManager.createQuery(
                "select count(p) from PrestadorModel p join p.usuario u" + condicoes, Long.class);
        parametros.forEach((nome, valor) -> {
            consulta.setParameter(nome, valor);
            contagem.setParameter(nome, valor);
        });
        if (comDistancia) {
            consulta.setParameter("latitude", filtro.latitude().doubleValue());
            consulta.setParameter("longitude", filtro.longitude().doubleValue());
        }

        List<PrestadorEncontradoDTO> encontrados = consulta
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList().stream()
                .map(linha -> new PrestadorEncontradoDTO(
                        (PrestadorModel) linha[0],
                        (BigDecimal) linha[1],
                        comDistancia ? (Double) linha[2] : null))
                .toList();

        return new PageImpl<>(encontrados, pageable, contagem.getSingleResult());
    }

    private String montarCondicoes(FiltroBuscaPrestadorDTO filtro, boolean comDistancia, Map<String, Object> parametros) {
        StringBuilder condicoes = new StringBuilder(" where p.perfilRemovido = false and u.status = :statusAtivo"
                + " and p.categorias is not empty and p.regioesAtuacao is not empty and p.contatos is not empty");
        parametros.put("statusAtivo", StatusContaEnum.ATIVA);

        String termo = normalizarTermo(filtro.termo());
        if (termo != null) {
            condicoes.append(" and (lower(p.nomeProfissional) like :termo"
                    + " or exists (select st from ServicoModel st where st.prestador = p and st.ativo = true"
                    + " and lower(st.titulo) like :termo)"
                    + " or exists (select ct from PrestadorModel pt join pt.categorias ct where pt = p"
                    + " and lower(ct.nome) like :termo))");
            parametros.put("termo", "%" + termo + "%");
        }
        if (filtro.categoriaId() != null) {
            condicoes.append(" and exists (select cc from PrestadorModel pc join pc.categorias cc where pc = p"
                    + " and cc.id = :categoriaId)");
            parametros.put("categoriaId", filtro.categoriaId());
        }
        if (filtro.cidadeId() != null) {
            condicoes.append(" and exists (select rc from PrestadorModel pr join pr.regioesAtuacao rc where pr = p"
                    + " and rc.id = :cidadeId)");
            parametros.put("cidadeId", filtro.cidadeId());
        }
        if (filtro.notaMinima() != null) {
            condicoes.append(" and p.notaMedia >= :notaMinima");
            parametros.put("notaMinima", filtro.notaMinima());
        }
        if (filtro.precoMaximo() != null) {
            condicoes.append(" and exists (select sm from ServicoModel sm where sm.prestador = p and sm.ativo = true"
                    + " and sm.precoAPartirDe <= :precoMaximo)");
            parametros.put("precoMaximo", filtro.precoMaximo());
        }
        if (filtro.dia() != null || filtro.horario() != null) {
            condicoes.append(" and exists (select d from DisponibilidadeModel d where d.prestador = p");
            if (filtro.dia() != null) {
                condicoes.append(" and d.dia = :dia");
                parametros.put("dia", filtro.dia());
            }
            if (filtro.horario() != null) {
                condicoes.append(" and d.horaInicio <= :horario and d.horaFim > :horario");
                parametros.put("horario", filtro.horario());
            }
            condicoes.append(")");
        }
        if (comDistancia && filtro.distanciaMaximaKm() != null) {
            condicoes.append(" and p.latitude is not null and p.longitude is not null and ")
                    .append(DISTANCIA_KM).append(" <= :distanciaMaximaKm");
            parametros.put("latitude", filtro.latitude().doubleValue());
            parametros.put("longitude", filtro.longitude().doubleValue());
            parametros.put("distanciaMaximaKm", filtro.distanciaMaximaKm().doubleValue());
        }
        return condicoes.toString();
    }

    private String montarOrdenacao(OrdenacaoBuscaPrestadorEnum ordenacao) {
        return switch (ordenacao) {
            case AVALIACAO -> " order by p.notaMedia desc, p.totalAvaliacoes desc, p.nomeProfissional asc";
            case PRECO -> " order by menorPreco asc nulls last, p.notaMedia desc, p.nomeProfissional asc";
            case DISTANCIA -> " order by distanciaKm asc nulls last, p.notaMedia desc, p.nomeProfissional asc";
            case NOME -> " order by p.nomeProfissional asc";
        };
    }

    private String normalizarTermo(String termo) {
        if (termo == null) {
            return null;
        }
        String normalizado = termo.trim().toLowerCase(Locale.ROOT).replaceAll("[%_\\\\]", "");
        return normalizado.isEmpty() ? null : normalizado;
    }
}
