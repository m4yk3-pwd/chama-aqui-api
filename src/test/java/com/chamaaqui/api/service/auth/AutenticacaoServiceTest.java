package com.chamaaqui.api.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UsuarioDetailsService usuarioDetailsService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    @Test
    void deveAutenticarComEmailESenhaValidos() {
        UsuarioAutenticado usuario = usuarioComStatus(StatusContaEnum.ATIVA);
        when(authenticationManager.authenticate(any())).thenReturn(autenticado(usuario));

        UsuarioAutenticado resultado = autenticacaoService.autenticar(" cliente@email.com ", "senha123");

        assertThat(resultado).isSameAs(usuario);
        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertThat(captor.getValue().getPrincipal()).isEqualTo("cliente@email.com");
        assertThat(captor.getValue().getCredentials()).isEqualTo("senha123");
    }

    @Test
    void deveLancarMensagemGenericaQuandoCredenciaisForemInvalidas() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> autenticacaoService.autenticar("cliente@email.com", "errada"))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("E-mail ou senha inválidos.");
    }

    @Test
    void deveBloquearLoginDeContaSuspensa() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(autenticado(usuarioComStatus(StatusContaEnum.SUSPENSA)));

        assertThatThrownBy(() -> autenticacaoService.autenticar("cliente@email.com", "senha123"))
                .isInstanceOf(LockedException.class);
    }

    @Test
    void deveBloquearLoginDeContaExcluida() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(autenticado(usuarioComStatus(StatusContaEnum.EXCLUIDA)));

        assertThatThrownBy(() -> autenticacaoService.autenticar("cliente@email.com", "senha123"))
                .isInstanceOf(DisabledException.class);
    }

    @Test
    void deveRenovarRecarregandoUsuarioDoBanco() {
        UsuarioAutenticado usuario = usuarioComStatus(StatusContaEnum.ATIVA);
        when(tokenService.validarRefreshToken("refresh")).thenReturn(usuario.getId());
        when(usuarioDetailsService.carregarPorId(usuario.getId())).thenReturn(usuario);

        assertThat(autenticacaoService.renovar("refresh")).isSameAs(usuario);
    }

    @Test
    void deveNegarRenovacaoDeContaSuspensa() {
        UsuarioAutenticado usuario = usuarioComStatus(StatusContaEnum.SUSPENSA);
        when(tokenService.validarRefreshToken("refresh")).thenReturn(usuario.getId());
        when(usuarioDetailsService.carregarPorId(usuario.getId())).thenReturn(usuario);

        assertThatThrownBy(() -> autenticacaoService.renovar("refresh"))
                .isInstanceOf(LockedException.class);
    }

    private UsuarioAutenticado usuarioComStatus(StatusContaEnum status) {
        return new UsuarioAutenticado(UUID.randomUUID(), "cliente@email.com", "hash", status, List.of());
    }

    private Authentication autenticado(UsuarioAutenticado usuario) {
        return UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities());
    }
}
