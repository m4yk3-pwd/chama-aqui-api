package com.chamaaqui.api.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.acao.AcaoModel;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuarioacao.UsuarioAcaoModel;
import com.chamaaqui.api.model.usuarioacao.enums.EfeitoPermissaoEnum;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilModel;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;
import com.chamaaqui.api.repository.usuarioacao.UsuarioAcaoRepository;
import com.chamaaqui.api.repository.usuarioperfil.UsuarioPerfilRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioPerfilRepository usuarioPerfilRepository;

    @Mock
    private UsuarioAcaoRepository usuarioAcaoRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    private UsuarioModel usuario;

    @BeforeEach
    void setUp() {
        usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        usuario.setEmail("cliente@email.com");
        usuario.setSenhaHash("hash-bcrypt");
    }

    @Test
    void deveCarregarUsuarioPorEmailComPerfisEAcoes() {
        when(usuarioRepository.findByEmailIgnoreCase("cliente@email.com")).thenReturn(Optional.of(usuario));
        when(usuarioPerfilRepository.buscarComPerfilEAcoesPorUsuario(usuario.getId()))
                .thenReturn(List.of(usuarioPerfil("CLIENTE", "SOLICITACAO_CRIAR", "AVALIACAO_CRIAR")));
        when(usuarioAcaoRepository.buscarComAcaoPorUsuario(usuario.getId())).thenReturn(List.of());

        UsuarioAutenticado resultado = usuarioDetailsService.loadUserByUsername(" cliente@email.com ");

        assertThat(resultado.getId()).isEqualTo(usuario.getId());
        assertThat(resultado.getPassword()).isEqualTo("hash-bcrypt");
        assertThat(authorities(resultado))
                .containsExactlyInAnyOrder("ROLE_CLIENTE", "SOLICITACAO_CRIAR", "AVALIACAO_CRIAR");
    }

    @Test
    void deveAplicarPermissoesENegacoesDoUsuarioIgnorandoExpiradas() {
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        when(usuarioPerfilRepository.buscarComPerfilEAcoesPorUsuario(usuario.getId()))
                .thenReturn(List.of(usuarioPerfil("CLIENTE", "SOLICITACAO_CRIAR", "AVALIACAO_CRIAR")));
        when(usuarioAcaoRepository.buscarComAcaoPorUsuario(usuario.getId())).thenReturn(List.of(
                usuarioAcao("CATEGORIA_EDITAR", EfeitoPermissaoEnum.PERMITIR, null),
                usuarioAcao("AVALIACAO_CRIAR", EfeitoPermissaoEnum.NEGAR, LocalDateTime.now().plusDays(1)),
                usuarioAcao("SOLICITACAO_CRIAR", EfeitoPermissaoEnum.NEGAR, LocalDateTime.now().minusDays(1)),
                usuarioAcao("USUARIO_SUSPENDER", EfeitoPermissaoEnum.PERMITIR, LocalDateTime.now().minusDays(1))));

        UsuarioAutenticado resultado = usuarioDetailsService.carregarPorId(usuario.getId());

        assertThat(authorities(resultado))
                .containsExactlyInAnyOrder("ROLE_CLIENTE", "SOLICITACAO_CRIAR", "CATEGORIA_EDITAR");
    }

    @Test
    void deveLancarExcecaoQuandoEmailNaoExistir() {
        when(usuarioRepository.findByEmailIgnoreCase("inexistente@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioDetailsService.loadUserByUsername("inexistente@email.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void deveLancarTokenInvalidoQuandoIdDoTokenNaoExistir() {
        UUID id = UUID.randomUUID();
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioDetailsService.carregarPorId(id))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
    }

    private UsuarioPerfilModel usuarioPerfil(String codigoPerfil, String... codigosAcoes) {
        PerfilModel perfil = new PerfilModel();
        perfil.setCodigo(codigoPerfil);
        for (String codigo : codigosAcoes) {
            perfil.getAcoes().add(acao(codigo));
        }
        UsuarioPerfilModel usuarioPerfil = new UsuarioPerfilModel();
        usuarioPerfil.setUsuario(usuario);
        usuarioPerfil.setPerfil(perfil);
        return usuarioPerfil;
    }

    private UsuarioAcaoModel usuarioAcao(String codigoAcao, EfeitoPermissaoEnum efeito, LocalDateTime expiraEm) {
        UsuarioAcaoModel usuarioAcao = new UsuarioAcaoModel();
        usuarioAcao.setUsuario(usuario);
        usuarioAcao.setAcao(acao(codigoAcao));
        usuarioAcao.setEfeito(efeito);
        usuarioAcao.setExpiraEm(expiraEm);
        return usuarioAcao;
    }

    private AcaoModel acao(String codigo) {
        AcaoModel acao = new AcaoModel();
        acao.setId(UUID.randomUUID());
        acao.setCodigo(codigo);
        return acao;
    }

    private Set<String> authorities(UsuarioAutenticado usuarioAutenticado) {
        return usuarioAutenticado.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }
}
