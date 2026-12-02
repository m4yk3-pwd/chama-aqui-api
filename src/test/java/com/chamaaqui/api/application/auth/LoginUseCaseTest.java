package com.chamaaqui.api.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.LoginRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.service.auth.AutenticacaoService;
import com.chamaaqui.api.service.auth.TokenService;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock
    private AutenticacaoService autenticacaoService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private LoginUseCase loginUseCase;

    @Test
    void deveAutenticarEGerarTokens() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(
                UUID.randomUUID(), "cliente@email.com", "hash", StatusContaEnum.ATIVA, List.of());
        TokenResponseDTO tokens = new TokenResponseDTO("access", "refresh", "Bearer", 900);
        when(autenticacaoService.autenticar("cliente@email.com", "senha123")).thenReturn(usuario);
        when(tokenService.gerarTokens(usuario)).thenReturn(tokens);

        TokenResponseDTO resultado = loginUseCase.execute(new LoginRequestDTO("cliente@email.com", "senha123"));

        assertThat(resultado).isSameAs(tokens);
    }

    @Test
    void naoDeveGerarTokensQuandoAutenticacaoFalhar() {
        when(autenticacaoService.autenticar("cliente@email.com", "errada"))
                .thenThrow(new BadCredentialsException("E-mail ou senha inválidos."));

        assertThatThrownBy(() -> loginUseCase.execute(new LoginRequestDTO("cliente@email.com", "errada")))
                .isInstanceOf(BadCredentialsException.class);
        verify(tokenService, never()).gerarTokens(any());
    }
}
