package com.chamaaqui.api.service.solicitacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.repository.solicitacao.SolicitacaoRepository;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    private static final PageRequest MAIS_RECENTES = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @InjectMocks
    private SolicitacaoService solicitacaoService;

    private UsuarioModel cliente;
    private UsuarioModel usuarioPrestador;
    private PrestadorModel prestador;
    private SolicitacaoModel solicitacao;

    @BeforeEach
    void setUp() {
        cliente = usuario();
        usuarioPrestador = usuario();
        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(usuarioPrestador);

        solicitacao = new SolicitacaoModel();
        solicitacao.setId(UUID.randomUUID());
        solicitacao.setUsuario(cliente);
        solicitacao.setPrestador(prestador);
    }

    @Test
    void deveSalvarNovaSolicitacaoComStatusSolicitada() {
        SolicitacaoModel nova = new SolicitacaoModel();
        when(solicitacaoRepository.save(nova)).thenReturn(nova);

        assertThat(solicitacaoService.criar(nova).getStatus()).isEqualTo(StatusSolicitacaoEnum.SOLICITADA);
    }

    @Test
    void naoDevePermitirSolicitarAoProprioPerfil() {
        solicitacaoService.validarSolicitante(prestador, cliente.getId());

        assertThatThrownBy(() -> solicitacaoService.validarSolicitante(prestador, usuarioPrestador.getId()))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Não é possível solicitar um serviço ao próprio perfil.");
    }

    @Test
    void clienteEPrestadorDevemVerASolicitacao() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThat(solicitacaoService.buscarDoParticipante(solicitacao.getId(), cliente.getId())).isSameAs(solicitacao);
        assertThat(solicitacaoService.buscarDoParticipante(solicitacao.getId(), usuarioPrestador.getId())).isSameAs(solicitacao);
    }

    @Test
    void terceirosNaoDevemVerASolicitacao() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.buscarDoParticipante(solicitacao.getId(), UUID.randomUUID()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void buscarDoClienteDeveAceitarSoOClienteDaSolicitacao() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThat(solicitacaoService.buscarDoCliente(solicitacao.getId(), cliente.getId())).isSameAs(solicitacao);
        assertThatThrownBy(() -> solicitacaoService.buscarDoCliente(solicitacao.getId(), usuarioPrestador.getId()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void prestadorDeveConcluirSolicitacaoEmAberto() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        SolicitacaoModel concluida = solicitacaoService.concluir(solicitacao.getId(), usuarioPrestador.getId());

        assertThat(concluida.getStatus()).isEqualTo(StatusSolicitacaoEnum.CONCLUIDA);
        assertThat(concluida.getConcluidaEm()).isNotNull();
    }

    @Test
    void apenasOPrestadorDaSolicitacaoPodeConcluir() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.concluir(solicitacao.getId(), cliente.getId()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveConcluirSolicitacaoJaFinalizada() {
        solicitacao.setStatus(StatusSolicitacaoEnum.CANCELADA);
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.concluir(solicitacao.getId(), usuarioPrestador.getId()))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void clienteDeveCancelarSolicitacaoEmAbertoComMotivoOpcional() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        SolicitacaoModel cancelada = solicitacaoService.cancelar(solicitacao.getId(), cliente.getId(), "  ");

        assertThat(cancelada.getStatus()).isEqualTo(StatusSolicitacaoEnum.CANCELADA);
        assertThat(cancelada.getCanceladaEm()).isNotNull();
        assertThat(cancelada.getMotivoCancelamento()).isNull();
    }

    @Test
    void apenasOClienteDaSolicitacaoPodeCancelar() {
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelar(solicitacao.getId(), usuarioPrestador.getId(), null))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void naoDeveCancelarSolicitacaoConcluida() {
        solicitacao.setStatus(StatusSolicitacaoEnum.CONCLUIDA);
        when(solicitacaoRepository.findById(solicitacao.getId())).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelar(solicitacao.getId(), cliente.getId(), "Desisti"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveLancarNaoEncontradaQuandoSolicitacaoNaoExistir() {
        UUID id = UUID.randomUUID();
        when(solicitacaoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> solicitacaoService.buscarDoParticipante(id, cliente.getId()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveListarEnviadasDasMaisRecentesComOuSemFiltroDeStatus() {
        when(solicitacaoRepository.findByUsuarioId(cliente.getId(), MAIS_RECENTES)).thenReturn(new PageImpl<>(java.util.List.of()));
        when(solicitacaoRepository.findByUsuarioIdAndStatus(cliente.getId(), StatusSolicitacaoEnum.CONCLUIDA, MAIS_RECENTES))
                .thenReturn(new PageImpl<>(java.util.List.of()));

        solicitacaoService.listarEnviadas(cliente.getId(), null, PageRequest.of(0, 20, Sort.by("descricao")));
        solicitacaoService.listarEnviadas(cliente.getId(), StatusSolicitacaoEnum.CONCLUIDA, PageRequest.of(0, 20));

        verify(solicitacaoRepository).findByUsuarioId(cliente.getId(), MAIS_RECENTES);
        verify(solicitacaoRepository).findByUsuarioIdAndStatus(cliente.getId(), StatusSolicitacaoEnum.CONCLUIDA, MAIS_RECENTES);
    }

    @Test
    void deveListarRecebidasDasMaisRecentesComOuSemFiltroDeStatus() {
        when(solicitacaoRepository.findByPrestadorId(prestador.getId(), MAIS_RECENTES)).thenReturn(new PageImpl<>(java.util.List.of()));
        when(solicitacaoRepository.findByPrestadorIdAndStatus(prestador.getId(), StatusSolicitacaoEnum.SOLICITADA, MAIS_RECENTES))
                .thenReturn(new PageImpl<>(java.util.List.of()));

        solicitacaoService.listarRecebidas(prestador.getId(), null, PageRequest.of(0, 20));
        solicitacaoService.listarRecebidas(prestador.getId(), StatusSolicitacaoEnum.SOLICITADA, PageRequest.of(0, 20));

        verify(solicitacaoRepository).findByPrestadorId(prestador.getId(), MAIS_RECENTES);
        verify(solicitacaoRepository).findByPrestadorIdAndStatus(prestador.getId(), StatusSolicitacaoEnum.SOLICITADA, MAIS_RECENTES);
    }

    private UsuarioModel usuario() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        return usuario;
    }

    @Test
    void linkWhatsappDeveUsarOWhatsappPrincipalEMensagemComPedidoENomeDoCliente() {
        prestador.setNomeProfissional("João Eletricista");
        prestador.getContatos().addAll(List.of(contato("WHATSAPP", "31911112222", false),
                contato("EMAIL", "joao@email.com", true), contato("WHATSAPP", "31999998888", true)));
        ServicoModel servico = new ServicoModel();
        servico.setTitulo("Instalação de chuveiro");
        solicitacao.setServico(servico);
        solicitacao.setDescricao("Trocar a resistência & o registro");
        cliente.setNome("Maria Souza");

        String link = solicitacaoService.gerarLinkWhatsapp(solicitacao);

        assertThat(link).startsWith("https://wa.me/5531999998888?text=").doesNotContain("+").doesNotContain(" ");
        assertThat(URLDecoder.decode(link.substring(link.indexOf("=") + 1), StandardCharsets.UTF_8)).isEqualTo("""
                Olá, João Eletricista! Encontrei seu perfil no ChamaAqui e fiz uma solicitação de serviço.

                Serviço: Instalação de chuveiro
                Pedido: Trocar a resistência & o registro
                Nome: Maria Souza""");
    }

    @Test
    void linkWhatsappDeveOmitirServicoQuandoNaoInformado() {
        prestador.getContatos().add(contato("WHATSAPP", "31999998888", false));
        solicitacao.setDescricao("Orçamento");

        String link = solicitacaoService.gerarLinkWhatsapp(solicitacao);

        assertThat(URLDecoder.decode(link.substring(link.indexOf("=") + 1), StandardCharsets.UTF_8))
                .doesNotContain("Serviço:").contains("Pedido: Orçamento");
    }

    @Test
    void linkWhatsappDeveSerNuloQuandoPrestadorNaoTiverWhatsapp() {
        prestador.getContatos().add(contato("EMAIL", "joao@email.com", true));

        assertThat(solicitacaoService.gerarLinkWhatsapp(solicitacao)).isNull();
    }

    private ContatoPrestadorModel contato(String codigo, String valor, boolean principal) {
        TipoContatoModel tipo = new TipoContatoModel();
        tipo.setCodigo(codigo);
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setTipo(tipo);
        contato.setValor(valor);
        contato.setPrincipal(principal);
        return contato;
    }
}
