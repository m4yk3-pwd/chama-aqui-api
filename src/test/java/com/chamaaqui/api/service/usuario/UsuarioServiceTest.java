package com.chamaaqui.api.service.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilModel;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;
import com.chamaaqui.api.repository.usuarioperfil.UsuarioPerfilRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioPerfilRepository usuarioPerfilRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(usuarioRepository, usuarioPerfilRepository, passwordEncoder);
    }

    @Test
    void deveRejeitarEmailJaCadastradoIgnorandoMaiusculasEEspacos() {
        when(usuarioRepository.existsByEmailIgnoreCase("cliente@email.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.validarEmailDisponivel(" Cliente@Email.com "))
                .isInstanceOf(RecursoJaExistenteException.class);
    }

    @Test
    void deveAceitarEmailDisponivel() {
        when(usuarioRepository.existsByEmailIgnoreCase("novo@email.com")).thenReturn(false);

        usuarioService.validarEmailDisponivel("novo@email.com");

        verify(usuarioRepository).existsByEmailIgnoreCase("novo@email.com");
    }

    @Test
    void deveCriarUsuarioComSenhaEmHashEVincularPerfil() {
        PerfilModel perfil = new PerfilModel();
        perfil.setId(UUID.randomUUID());
        perfil.setCodigo("CLIENTE");
        UUID idGerado = UUID.randomUUID();
        when(usuarioRepository.save(any(UsuarioModel.class))).thenAnswer(invocacao -> {
            UsuarioModel salvo = invocacao.getArgument(0);
            salvo.setId(idGerado);
            return salvo;
        });

        UsuarioModel novoUsuario = new UsuarioModel();
        novoUsuario.setNome("Maria");
        novoUsuario.setEmail(" Maria@Email.com ");
        UsuarioModel usuario = usuarioService.criar(novoUsuario, "senhaSegura123", perfil);

        assertThat(usuario.getId()).isEqualTo(idGerado);
        assertThat(usuario.getEmail()).isEqualTo("maria@email.com");
        assertThat(usuario.getSenhaHash()).isNotEqualTo("senhaSegura123").startsWith("$2");
        assertThat(passwordEncoder.matches("senhaSegura123", usuario.getSenhaHash())).isTrue();

        ArgumentCaptor<UsuarioPerfilModel> captor = ArgumentCaptor.forClass(UsuarioPerfilModel.class);
        verify(usuarioPerfilRepository).save(captor.capture());
        assertThat(captor.getValue().getUsuario()).isSameAs(usuario);
        assertThat(captor.getValue().getPerfil()).isSameAs(perfil);
        assertThat(captor.getValue().getId().getUsuarioId()).isEqualTo(idGerado);
        assertThat(captor.getValue().getId().getPerfilId()).isEqualTo(perfil.getId());
    }

    @Test
    void deveInformarSeEmailExisteNormalizandoOValor() {
        when(usuarioRepository.existsByEmailIgnoreCase("admin@chamaaqui.com")).thenReturn(true);

        assertThat(usuarioService.existePorEmail(" Admin@ChamaAqui.com ")).isTrue();
    }

    @Test
    void deveBuscarPorIdOuLancarNaoEncontrado() {
        UsuarioModel usuario = usuarioExistente();
        UUID inexistente = UUID.randomUUID();
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThat(usuarioService.buscarPorId(usuario.getId())).isSameAs(usuario);
        assertThatThrownBy(() -> usuarioService.buscarPorId(inexistente))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveSalvarDadosNormalizandoEmail() {
        UsuarioModel usuario = usuarioExistente();
        usuario.setEmail(" Nova@Email.com ");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.salvarDados(usuario);

        assertThat(usuario.getEmail()).isEqualTo("nova@email.com");
    }

    @Test
    void deveAceitarEmailDaPropriaContaERejeitarEmailDeOutra() {
        UUID usuarioId = UUID.randomUUID();
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdNot("maria@email.com", usuarioId)).thenReturn(false);
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdNot("outra@email.com", usuarioId)).thenReturn(true);

        usuarioService.validarEmailDisponivel(" Maria@Email.com ", usuarioId);
        assertThatThrownBy(() -> usuarioService.validarEmailDisponivel("outra@email.com", usuarioId))
                .isInstanceOf(RecursoJaExistenteException.class);
    }

    @Test
    void deveAlterarSenhaQuandoSenhaAtualConferir() {
        UsuarioModel usuario = usuarioExistente();

        usuarioService.alterarSenha(usuario, "senhaSegura123", "novaSenha456");

        assertThat(passwordEncoder.matches("novaSenha456", usuario.getSenhaHash())).isTrue();
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveRejeitarTrocaDeSenhaComSenhaAtualIncorreta() {
        UsuarioModel usuario = usuarioExistente();

        assertThatThrownBy(() -> usuarioService.alterarSenha(usuario, "senhaErrada", "novaSenha456"))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A senha atual está incorreta.");
        assertThat(passwordEncoder.matches("senhaSegura123", usuario.getSenhaHash())).isTrue();
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveExcluirContaApagandoDadosPessoaisELiberandoEmail() {
        UsuarioModel usuario = usuarioExistente();
        usuario.setTelefone("31999999999");
        usuario.setFotoUrl("https://imagens.chamaaqui.com.br/usuarios/foto.jpg");

        usuarioService.excluir(usuario);

        assertThat(usuario.getStatus()).isEqualTo(StatusContaEnum.EXCLUIDA);
        assertThat(usuario.getExcluidoEm()).isNotNull();
        assertThat(usuario.getNome()).isEqualTo("Usuário excluído");
        assertThat(usuario.getEmail()).isEqualTo(usuario.getId() + "@excluido.chamaaqui.invalid");
        assertThat(usuario.getTelefone()).isNull();
        assertThat(usuario.getFotoUrl()).isNull();
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveSuspenderEReativarContaDeOutroUsuario() {
        UsuarioModel usuario = usuarioExistente();
        UUID administradorId = UUID.randomUUID();

        usuarioService.alterarStatus(usuario, StatusContaEnum.SUSPENSA, administradorId);
        assertThat(usuario.getStatus()).isEqualTo(StatusContaEnum.SUSPENSA);

        usuarioService.alterarStatus(usuario, StatusContaEnum.ATIVA, administradorId);
        assertThat(usuario.getStatus()).isEqualTo(StatusContaEnum.ATIVA);
    }

    @Test
    void naoDeveAlterarStatusDaPropriaContaNemDeContaExcluida() {
        UsuarioModel usuario = usuarioExistente();
        UsuarioModel excluido = usuarioExistente();
        excluido.setStatus(StatusContaEnum.EXCLUIDA);

        assertThatThrownBy(() -> usuarioService.alterarStatus(usuario, StatusContaEnum.SUSPENSA, usuario.getId()))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Você não pode alterar a situação da sua própria conta.");
        assertThatThrownBy(() -> usuarioService.alterarStatus(excluido, StatusContaEnum.ATIVA, UUID.randomUUID()))
                .isInstanceOf(ValidacaoException.class);
        assertThat(excluido.getStatus()).isEqualTo(StatusContaEnum.EXCLUIDA);
        verify(usuarioRepository, never()).save(any());
    }

    private UsuarioModel usuarioExistente() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Maria");
        usuario.setEmail("maria@email.com");
        usuario.setSenhaHash(passwordEncoder.encode("senhaSegura123"));
        return usuario;
    }
}
