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

import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.RefreshTokenRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.service.auth.AutenticacaoService;
import com.chamaaqui.api.service.auth.TokenService;

@ExtendWith(MockitoExtension.class)
class RefreshTokenUseCaseTest {

    @Mock
    private AutenticacaoService autenticacaoService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private RefreshTokenUseCase refreshTokenUseCase;

    @Test
    void deveRenovarEGerarNovoParDeTokens() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(
                UUID.randomUUID(), "cliente@email.com", "hash", StatusContaEnum.ATIVA, List.of());
        TokenResponseDTO tokens = new TokenResponseDTO("novo-access", "novo-refresh", "Bearer", 900);
        when(autenticacaoService.renovar("refresh-antigo")).thenReturn(usuario);
        when(tokenService.gerarTokens(usuario)).thenReturn(tokens);

        TokenResponseDTO resultado = refreshTokenUseCase.execute(new RefreshTokenRequestDTO("refresh-antigo"));

        assertThat(resultado).isSameAs(tokens);
    }

    @Test
    void naoDeveGerarTokensQuandoRefreshForInvalido() {
        when(autenticacaoService.renovar("invalido"))
                .thenThrow(new InvalidJwtAuthenticationException("Token de autenticação inválido."));

        assertThatThrownBy(() -> refreshTokenUseCase.execute(new RefreshTokenRequestDTO("invalido")))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
        verify(tokenService, never()).gerarTokens(any());
    }
}
