package com.chamaaqui.api.application.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import com.chamaaqui.api.application.moderacao.mapper.ModeracaoMapper;
import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaDTO;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaRequestDTO;
import com.chamaaqui.api.model.usuario.dto.AlteracaoStatusUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.BuscaUsuariosDTO;
import com.chamaaqui.api.model.usuario.dto.EnvioFotoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.moderacao.ModeracaoService;
import com.chamaaqui.api.service.usuario.UsuarioService;

class UsuarioUseCasesTest {

    private static final String FOTO_ANTIGA = "https://imagens.chamaaqui.com.br/usuarios/antiga.jpg";
    private static final String FOTO_NOVA = "https://imagens.chamaaqui.com.br/usuarios/nova.jpg";

    private final UsuarioMapper usuarioMapper = new UsuarioMapper();

    private UsuarioService usuarioService;
    private ArmazenamentoImagemService armazenamentoImagemService;
    private UsuarioModel usuario;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        armazenamentoImagemService = mock(ArmazenamentoImagemService.class);

        usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Maria");
        usuario.setEmail("maria@email.com");
        usuario.setFotoUrl(FOTO_ANTIGA);
        when(usuarioService.buscarPorId(usuario.getId())).thenReturn(usuario);
    }

    @Test
    void buscarDeveRetornarUsuarioOuLancarNaoEncontrado() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        UUID inexistente = UUID.randomUUID();
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findById(inexistente)).thenReturn(Optional.empty());
        BuscarUsuarioUseCase buscarUsuarioUseCase = new BuscarUsuarioUseCase(usuarioRepository, usuarioMapper);

        assertThat(buscarUsuarioUseCase.execute(usuario.getId()).email()).isEqualTo("maria@email.com");
        assertThatThrownBy(() -> buscarUsuarioUseCase.execute(inexistente))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void buscarUsuariosDeveConverterPaginaParaDTO() {
        Pageable pageable = PageRequest.of(0, 20);
        FiltroBuscaUsuarioDTO filtro = new FiltroBuscaUsuarioDTO("maria", null);
        when(usuarioService.buscar(filtro, pageable)).thenReturn(new PageImpl<>(List.of(usuario), pageable, 1));

        Page<UsuarioResponseDTO> pagina = new BuscarUsuariosUseCase(usuarioService, usuarioMapper)
                .execute(new BuscaUsuariosDTO(filtro, pageable));

        assertThat(pagina.getContent()).extracting(UsuarioResponseDTO::email).containsExactly("maria@email.com");
    }

    @Test
    void atualizarDeveValidarEmailAntesDeAplicarDadosESalvar() {
        AtualizacaoUsuarioRequestDTO dados = new AtualizacaoUsuarioRequestDTO(" Maria Souza ", "souza@email.com", " ");
        when(usuarioService.salvarDados(usuario)).thenReturn(usuario);

        UsuarioResponseDTO resposta = new AtualizarUsuarioUseCase(usuarioService, usuarioMapper)
                .execute(new AtualizacaoUsuarioDTO(usuario.getId(), dados));

        assertThat(resposta.nome()).isEqualTo("Maria Souza");
        assertThat(resposta.telefone()).isNull();
        InOrder ordem = inOrder(usuarioService);
        ordem.verify(usuarioService).validarEmailDisponivel("souza@email.com", usuario.getId());
        ordem.verify(usuarioService).salvarDados(usuario);
    }

    @Test
    void atualizarNaoDeveAlterarUsuarioQuandoEmailEstiverEmUso() {
        AtualizacaoUsuarioRequestDTO dados = new AtualizacaoUsuarioRequestDTO("Maria Souza", "outra@email.com", null);
        doThrow(new RecursoJaExistenteException("Já existe uma conta cadastrada com este e-mail."))
                .when(usuarioService).validarEmailDisponivel("outra@email.com", usuario.getId());

        assertThatThrownBy(() -> new AtualizarUsuarioUseCase(usuarioService, usuarioMapper)
                .execute(new AtualizacaoUsuarioDTO(usuario.getId(), dados)))
                .isInstanceOf(RecursoJaExistenteException.class);

        assertThat(usuario.getEmail()).isEqualTo("maria@email.com");
        verify(usuarioService, never()).salvarDados(any());
    }

    @Test
    void alterarSenhaDeveRepassarSenhas() {
        new AlterarSenhaUseCase(usuarioService).execute(
                new AlteracaoSenhaDTO(usuario.getId(), new AlteracaoSenhaRequestDTO("senhaAtual1", "novaSenha456")));

        verify(usuarioService).alterarSenha(usuario, "senhaAtual1", "novaSenha456");
    }

    @Test
    void excluirDeveAnonimizarContaEApagarFoto() {
        new ExcluirContaUseCase(usuarioService, armazenamentoImagemService).execute(usuario.getId());

        InOrder ordem = inOrder(usuarioService, armazenamentoImagemService);
        ordem.verify(usuarioService).excluir(usuario);
        ordem.verify(armazenamentoImagemService).remover(FOTO_ANTIGA);
    }

    @Test
    void atualizarFotoDeveEnviarNovaGravarEApagarAnterior() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", new byte[]{1});
        when(armazenamentoImagemService.enviar(arquivo, ArmazenamentoImagemService.PASTA_USUARIOS)).thenReturn(FOTO_NOVA);
        when(usuarioService.alterarFoto(usuario, FOTO_NOVA)).thenAnswer(invocacao -> {
            usuario.setFotoUrl(FOTO_NOVA);
            return usuario;
        });

        UsuarioResponseDTO resposta = new AtualizarFotoUsuarioUseCase(usuarioService, armazenamentoImagemService, usuarioMapper)
                .execute(new EnvioFotoUsuarioDTO(usuario.getId(), arquivo));

        assertThat(resposta.fotoUrl()).isEqualTo(FOTO_NOVA);
        InOrder ordem = inOrder(armazenamentoImagemService, usuarioService);
        ordem.verify(armazenamentoImagemService).enviar(arquivo, ArmazenamentoImagemService.PASTA_USUARIOS);
        ordem.verify(usuarioService).alterarFoto(usuario, FOTO_NOVA);
        ordem.verify(armazenamentoImagemService).remover(FOTO_ANTIGA);
    }

    @Test
    void atualizarFotoNaoDeveAlterarUsuarioQuandoEnvioFalhar() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", new byte[]{1});
        when(armazenamentoImagemService.enviar(any(), any()))
                .thenThrow(new ValidacaoException("Formato de imagem não suportado."));

        assertThatThrownBy(() -> new AtualizarFotoUsuarioUseCase(usuarioService, armazenamentoImagemService, usuarioMapper)
                .execute(new EnvioFotoUsuarioDTO(usuario.getId(), arquivo)))
                .isInstanceOf(ValidacaoException.class);

        verify(usuarioService, never()).alterarFoto(any(), any());
        verify(armazenamentoImagemService, never()).remover(any());
    }

    @Test
    void removerFotoDeveLimparCampoEApagarArquivo() {
        new RemoverFotoUsuarioUseCase(usuarioService, armazenamentoImagemService).execute(usuario.getId());

        InOrder ordem = inOrder(usuarioService, armazenamentoImagemService);
        ordem.verify(usuarioService).alterarFoto(usuario, null);
        ordem.verify(armazenamentoImagemService).remover(FOTO_ANTIGA);
    }

    @Test
    void alterarStatusDeveRepassarAdministradorENovoStatus() {
        UUID administradorId = UUID.randomUUID();

        ModeracaoService moderacaoService = mock(ModeracaoService.class);
        UsuarioModel administrador = new UsuarioModel();
        administrador.setId(administradorId);
        when(usuarioService.buscarReferencia(administradorId)).thenReturn(administrador);

        new AlterarStatusUsuarioUseCase(usuarioService, moderacaoService, new ModeracaoMapper()).execute(
                new AlteracaoStatusUsuarioDTO(administradorId, usuario.getId(), StatusContaEnum.SUSPENSA));

        verify(usuarioService).alterarStatus(usuario, StatusContaEnum.SUSPENSA, administradorId);
        ArgumentCaptor<ModeracaoModel> captor = ArgumentCaptor.forClass(ModeracaoModel.class);
        verify(moderacaoService).registrar(captor.capture());
        assertThat(captor.getValue().getUsuario()).isSameAs(administrador);
        assertThat(captor.getValue().getAlvo()).isEqualTo(AlvoModeracaoEnum.USUARIO);
        assertThat(captor.getValue().getAlvoId()).isEqualTo(usuario.getId());
        assertThat(captor.getValue().getAcao()).isEqualTo(AcaoModeracaoEnum.SUSPENDER);
    }

    @Test
    void alterarStatusDevePropagarRegraViolada() {
        UUID administradorId = UUID.randomUUID();
        doThrow(new ValidacaoException("Contas excluídas não podem ser suspensas nem reativadas."))
                .when(usuarioService).alterarStatus(usuario, StatusContaEnum.ATIVA, administradorId);

        ModeracaoService moderacaoService = mock(ModeracaoService.class);

        assertThatThrownBy(() -> new AlterarStatusUsuarioUseCase(usuarioService, moderacaoService, new ModeracaoMapper())
                .execute(new AlteracaoStatusUsuarioDTO(administradorId, usuario.getId(), StatusContaEnum.ATIVA)))
                .isInstanceOf(ValidacaoException.class);
        verify(moderacaoService, never()).registrar(any());
    }
}
