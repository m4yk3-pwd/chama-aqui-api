package com.chamaaqui.api.application.solicitacao.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.model.usuario.UsuarioModel;

class SolicitacaoMapperTest {

    private final SolicitacaoMapper solicitacaoMapper = new SolicitacaoMapper();

    private UsuarioModel cliente;
    private PrestadorModel prestador;
    private ServicoModel servico;

    @BeforeEach
    void setUp() {
        cliente = new UsuarioModel();
        cliente.setNome("Maria");
        cliente.setEmail("maria@email.com");
        cliente.setTelefone("31999999999");

        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setNomeProfissional("João Eletricista");

        CategoriaModel casa = new CategoriaModel();
        casa.setNome("Casa e manutenção");
        servico = new ServicoModel();
        servico.setId(UUID.randomUUID());
        servico.setTitulo("Instalação de chuveiro");
        servico.setCategoria(casa);
    }

    @Test
    void deveCriarModelComCategoriaDoServico() {
        SolicitacaoModel solicitacao = solicitacaoMapper.paraModel(
                new SolicitacaoRequestDTO(prestador.getId(), servico.getId(), "  Trocar chuveiro  "), cliente, prestador, servico);

        assertThat(solicitacao.getUsuario()).isSameAs(cliente);
        assertThat(solicitacao.getPrestador()).isSameAs(prestador);
        assertThat(solicitacao.getServico()).isSameAs(servico);
        assertThat(solicitacao.getCategoria()).isSameAs(servico.getCategoria());
        assertThat(solicitacao.getDescricao()).isEqualTo("Trocar chuveiro");
        assertThat(solicitacao.getStatus()).isEqualTo(StatusSolicitacaoEnum.SOLICITADA);
    }

    @Test
    void deveCriarModelSemServico() {
        SolicitacaoModel solicitacao = solicitacaoMapper.paraModel(
                new SolicitacaoRequestDTO(prestador.getId(), null, "Orçamento"), cliente, prestador, null);

        assertThat(solicitacao.getServico()).isNull();
        assertThat(solicitacao.getCategoria()).isNull();
    }

    @Test
    void deveConverterModelParaResponseComContatoDoCliente() {
        SolicitacaoModel solicitacao = solicitacaoMapper.paraModel(
                new SolicitacaoRequestDTO(prestador.getId(), servico.getId(), "Trocar chuveiro"), cliente, prestador, servico);
        solicitacao.setId(UUID.randomUUID());

        SolicitacaoResponseDTO resposta = solicitacaoMapper.paraResponse(solicitacao, true);

        assertThat(resposta.id()).isEqualTo(solicitacao.getId());
        assertThat(resposta.prestadorNome()).isEqualTo("João Eletricista");
        assertThat(resposta.servicoTitulo()).isEqualTo("Instalação de chuveiro");
        assertThat(resposta.categoriaNome()).isEqualTo("Casa e manutenção");
        assertThat(resposta.clienteEmail()).isEqualTo("maria@email.com");
        assertThat(resposta.clienteTelefone()).isEqualTo("31999999999");
        assertThat(resposta.avaliada()).isTrue();
        assertThat(resposta.linkWhatsapp()).isNull();
    }
}
