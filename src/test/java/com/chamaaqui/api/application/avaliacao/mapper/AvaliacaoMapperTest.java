package com.chamaaqui.api.application.avaliacao.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoRequestDTO;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

class AvaliacaoMapperTest {

    private final AvaliacaoMapper avaliacaoMapper = new AvaliacaoMapper();

    private SolicitacaoModel solicitacao;
    private PrestadorModel prestador;

    @BeforeEach
    void setUp() {
        UsuarioModel cliente = new UsuarioModel();
        cliente.setNome(" Maria da Silva ");
        solicitacao = new SolicitacaoModel();
        solicitacao.setId(UUID.randomUUID());
        solicitacao.setUsuario(cliente);
        prestador = new PrestadorModel();
    }

    @Test
    void deveCriarModelDoClienteDaSolicitacao() {
        AvaliacaoModel avaliacao = avaliacaoMapper.paraModel(
                new AvaliacaoRequestDTO(solicitacao.getId(), 5, "  Ótimo  "), solicitacao, prestador);

        assertThat(avaliacao.getSolicitacao()).isSameAs(solicitacao);
        assertThat(avaliacao.getUsuario()).isSameAs(solicitacao.getUsuario());
        assertThat(avaliacao.getPrestador()).isSameAs(prestador);
        assertThat(avaliacao.getNota()).isEqualTo((short) 5);
        assertThat(avaliacao.getComentario()).isEqualTo("Ótimo");
        assertThat(avaliacao.getRemovida()).isFalse();
    }

    @Test
    void deveGuardarComentarioVazioComoNulo() {
        AvaliacaoModel avaliacao = avaliacaoMapper.paraModel(
                new AvaliacaoRequestDTO(solicitacao.getId(), 3, "   "), solicitacao, prestador);

        assertThat(avaliacao.getComentario()).isNull();
    }

    @Test
    void deveExibirSoOPrimeiroNomeDoAutorEOServicoAvaliado() {
        ServicoModel servico = new ServicoModel();
        servico.setTitulo("Instalação de chuveiro");
        solicitacao.setServico(servico);
        AvaliacaoModel avaliacao = avaliacaoMapper.paraModel(
                new AvaliacaoRequestDTO(solicitacao.getId(), 4, "Bom"), solicitacao, prestador);

        AvaliacaoResponseDTO resposta = avaliacaoMapper.paraResponse(avaliacao);

        assertThat(resposta.autor()).isEqualTo("Maria");
        assertThat(resposta.nota()).isEqualTo((short) 4);
        assertThat(resposta.servicoTitulo()).isEqualTo("Instalação de chuveiro");
    }
}
