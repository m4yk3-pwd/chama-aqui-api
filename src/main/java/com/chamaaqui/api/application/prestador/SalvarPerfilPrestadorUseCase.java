package com.chamaaqui.api.application.prestador;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorRequestDTO;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeRequestDTO;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorRequestDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.SalvarPerfilPrestadorDTO;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.servico.dto.ServicoRequestDTO;
import com.chamaaqui.api.service.categoria.CategoriaService;
import com.chamaaqui.api.service.contatoprestador.ContatoPrestadorService;
import com.chamaaqui.api.service.disponibilidade.DisponibilidadeService;
import com.chamaaqui.api.service.localizacao.LocalizacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.servico.ServicoService;
import com.chamaaqui.api.service.tipocontato.TipoContatoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SalvarPerfilPrestadorUseCase implements IUseCase<SalvarPerfilPrestadorDTO, PerfilPrestadorResponseDTO> {

    private final PrestadorService prestadorService;
    private final LocalizacaoService localizacaoService;
    private final CategoriaService categoriaService;
    private final TipoContatoService tipoContatoService;
    private final ContatoPrestadorService contatoPrestadorService;
    private final ServicoService servicoService;
    private final DisponibilidadeService disponibilidadeService;
    private final PrestadorMapper prestadorMapper;
    private final ContatoPrestadorMapper contatoPrestadorMapper;
    private final ServicoMapper servicoMapper;
    private final DisponibilidadeMapper disponibilidadeMapper;

    @Override
    @Transactional
    public PerfilPrestadorResponseDTO execute(SalvarPerfilPrestadorDTO entrada) {
        PerfilPrestadorRequestDTO dados = entrada.dados();
        prestadorService.validarCoordenadas(dados.latitude(), dados.longitude());

        PrestadorModel prestador = prestadorService.buscarOuCriarDoUsuario(entrada.usuarioId());
        CidadeModel cidade = localizacaoService.buscarCidadePorId(dados.cidadeId());
        Set<CidadeModel> regioesAtuacao = localizacaoService.buscarCidadesPorIds(dados.regiaoCidadeIds());
        Set<CategoriaModel> categorias = categoriaService.buscarAtivasPorIds(dados.categoriaIds());
        List<ContatoPrestadorModel> contatos = montarContatos(prestador, dados.contatos());
        List<ServicoModel> servicos = montarServicos(prestador, dados.servicos(), categorias);
        List<DisponibilidadeModel> disponibilidades = montarDisponibilidades(prestador, dados.disponibilidades());

        prestadorMapper.atualizarModel(prestador, dados, cidade);
        prestadorService.substituirCategoriasERegioes(prestador, categorias, regioesAtuacao);
        prestadorService.substituirContatosEServicos(prestador, contatos, servicos);
        prestadorService.substituirDisponibilidades(prestador, disponibilidades);

        return prestadorMapper.paraPerfilDoProprioPrestador(prestadorService.salvar(prestador));
    }

    private List<ContatoPrestadorModel> montarContatos(PrestadorModel prestador, List<ContatoPrestadorRequestDTO> dados) {
        List<ContatoPrestadorModel> contatos = dados.stream()
                .map(contato -> contatoPrestadorMapper.paraModel(
                        contato, prestador, tipoContatoService.buscarAtivoPorCodigo(contato.tipo())))
                .toList();
        contatoPrestadorService.validarENormalizar(contatos);
        return contatos;
    }

    private List<ServicoModel> montarServicos(PrestadorModel prestador, List<ServicoRequestDTO> dados,
                                              Set<CategoriaModel> categoriasDoPerfil) {
        if (dados == null) {
            return List.of();
        }
        return dados.stream()
                .map(servico -> servicoMapper.paraModel(servico, prestador, servicoService.buscarCategoriaDoPerfil(
                        servico.categoriaId(), servico.titulo(), categoriasDoPerfil)))
                .toList();
    }

    private List<DisponibilidadeModel> montarDisponibilidades(PrestadorModel prestador,
                                                              List<DisponibilidadeRequestDTO> dados) {
        if (dados == null) {
            return List.of();
        }
        List<DisponibilidadeModel> disponibilidades = dados.stream()
                .map(disponibilidade -> disponibilidadeMapper.paraModel(disponibilidade, prestador))
                .toList();
        disponibilidadeService.validar(disponibilidades);
        return disponibilidades;
    }
}
