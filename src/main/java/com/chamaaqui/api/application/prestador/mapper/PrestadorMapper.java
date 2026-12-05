package com.chamaaqui.api.application.prestador.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorResponseDTO;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorRequestDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.servico.dto.ServicoResponseDTO;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PrestadorMapper {

    private final LocalizacaoMapper localizacaoMapper;
    private final CategoriaMapper categoriaMapper;
    private final ContatoPrestadorMapper contatoPrestadorMapper;
    private final ServicoMapper servicoMapper;
    private final FotoPrestadorMapper fotoPrestadorMapper;
    private final DisponibilidadeMapper disponibilidadeMapper;

    public PerfilPrestadorResponseDTO paraPerfilDoProprioPrestador(PrestadorModel prestador) {
        return paraPerfil(prestador, true);
    }

    public PerfilPrestadorResponseDTO paraPerfilPublico(PrestadorModel prestador) {
        return paraPerfil(prestador, false);
    }

    public PrestadorResumoDTO paraResumo(PrestadorEncontradoDTO encontrado) {
        BigDecimal distanciaKm = encontrado.distanciaKm() == null ? null
                : BigDecimal.valueOf(encontrado.distanciaKm()).setScale(1, RoundingMode.HALF_UP);
        return paraResumo(encontrado.prestador(), encontrado.menorPreco(), distanciaKm);
    }

    public PrestadorResumoDTO paraResumo(PrestadorModel prestador) {
        BigDecimal menorPreco = prestador.getServicos().stream()
                .filter(servico -> Boolean.TRUE.equals(servico.getAtivo()))
                .map(ServicoModel::getPrecoAPartirDe)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
        return paraResumo(prestador, menorPreco, null);
    }

    public void atualizarModel(PrestadorModel prestador, PerfilPrestadorRequestDTO dados, CidadeModel cidade) {
        prestador.setNomeProfissional(dados.nomeProfissional().trim());
        prestador.setDescricao(textoOpcional(dados.descricao()));
        prestador.setAnosExperiencia(dados.anosExperiencia());
        prestador.setCidade(cidade);
        prestador.setLatitude(dados.latitude());
        prestador.setLongitude(dados.longitude());
        prestador.setRaioAtendimentoKm(dados.raioAtendimentoKm());
    }

    private PrestadorResumoDTO paraResumo(PrestadorModel prestador, BigDecimal menorPreco, BigDecimal distanciaKm) {
        return new PrestadorResumoDTO(
                prestador.getId(),
                prestador.getNomeProfissional(),
                prestador.getUsuario().getFotoUrl(),
                localizacaoMapper.paraCidadeResponse(prestador.getCidade()),
                prestador.getNotaMedia(),
                prestador.getTotalAvaliacoes(),
                prestador.getCategorias().stream().map(CategoriaModel::getNome).sorted().toList(),
                menorPreco,
                distanciaKm);
    }

    private PerfilPrestadorResponseDTO paraPerfil(PrestadorModel prestador, boolean incluirCoordenadas) {
        return new PerfilPrestadorResponseDTO(
                prestador.getId(),
                prestador.getNomeProfissional(),
                prestador.getUsuario().getFotoUrl(),
                prestador.getDescricao(),
                prestador.getAnosExperiencia(),
                localizacaoMapper.paraCidadeResponse(prestador.getCidade()),
                incluirCoordenadas ? prestador.getLatitude() : null,
                incluirCoordenadas ? prestador.getLongitude() : null,
                prestador.getRaioAtendimentoKm(),
                prestador.getNotaMedia(),
                prestador.getTotalAvaliacoes(),
                prestador.getCategorias().stream()
                        .map(categoriaMapper::paraResponse)
                        .sorted(Comparator.comparing(CategoriaResponseDTO::nome))
                        .toList(),
                prestador.getRegioesAtuacao().stream()
                        .map(localizacaoMapper::paraCidadeResponse)
                        .sorted(Comparator.comparing(CidadeResponseDTO::nome))
                        .toList(),
                prestador.getContatos().stream()
                        .map(contatoPrestadorMapper::paraResponse)
                        .sorted(Comparator.comparing(ContatoPrestadorResponseDTO::principal).reversed())
                        .toList(),
                prestador.getServicos().stream()
                        .filter(servico -> Boolean.TRUE.equals(servico.getAtivo()))
                        .map(servicoMapper::paraResponse)
                        .sorted(Comparator.comparing(ServicoResponseDTO::titulo))
                        .toList(),
                prestador.getFotos().stream()
                        .map(fotoPrestadorMapper::paraResponse)
                        .toList(),
                prestador.getDisponibilidades().stream()
                        .map(disponibilidadeMapper::paraResponse)
                        .sorted(Comparator.comparing(DisponibilidadeResponseDTO::dia)
                                .thenComparing(DisponibilidadeResponseDTO::horaInicio))
                        .toList());
    }
}
