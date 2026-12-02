package com.chamaaqui.api.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.auth0.jwt.exceptions.TokenExpiredException;
import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.config.security.JwtProperties;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

class TokenServiceTest {

    private static final String SECRET = "segredo-de-teste-com-pelo-menos-32-caracteres";
    private static final String ISSUER = "chamaaqui-api";

    private TokenService tokenService;
    private UsuarioAutenticado usuario;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(new JwtProperties(SECRET, ISSUER, 15, 7));
        usuario = new UsuarioAutenticado(UUID.randomUUID(), "cliente@email.com", "hash", StatusContaEnum.ATIVA,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"), new SimpleGrantedAuthority("SOLICITACAO_CRIAR")));
    }

    @Test
    void deveGerarParDeTokensComTipoBearerEExpiracaoDoAccessToken() {
        TokenResponseDTO tokens = tokenService.gerarTokens(usuario);

        assertThat(tokens.accessToken()).isNotBlank();
        assertThat(tokens.refreshToken()).isNotBlank().isNotEqualTo(tokens.accessToken());
        assertThat(tokens.tipo()).isEqualTo("Bearer");
        assertThat(tokens.expiraEmSegundos()).isEqualTo(15 * 60);
    }

    @Test
    void deveValidarAccessTokenEMontarUsuarioComAuthorities() {
        String accessToken = tokenService.gerarAccessToken(usuario);

        UsuarioAutenticado resultado = tokenService.validarAccessToken(accessToken);

        assertThat(resultado.getId()).isEqualTo(usuario.getId());
        assertThat(resultado.getEmail()).isEqualTo("cliente@email.com");
        assertThat(resultado.getPassword()).isNull();
        assertThat(resultado.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_CLIENTE", "SOLICITACAO_CRIAR");
    }

    @Test
    void deveValidarRefreshTokenERetornarIdDoUsuario() {
        String refreshToken = tokenService.gerarRefreshToken(usuario);

        assertThat(tokenService.validarRefreshToken(refreshToken)).isEqualTo(usuario.getId());
    }

    @Test
    void deveRejeitarRefreshTokenUsadoComoAccessToken() {
        String refreshToken = tokenService.gerarRefreshToken(usuario);

        assertThatThrownBy(() -> tokenService.validarAccessToken(refreshToken))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
    }

    @Test
    void deveRejeitarAccessTokenUsadoComoRefreshToken() {
        String accessToken = tokenService.gerarAccessToken(usuario);

        assertThatThrownBy(() -> tokenService.validarRefreshToken(accessToken))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
    }

    @Test
    void deveRejeitarTokenAssinadoComOutroSegredo() {
        TokenService outroTokenService = new TokenService(
                new JwtProperties("outro-segredo-com-pelo-menos-32-caracteres!!", ISSUER, 15, 7));
        String tokenDeOutraChave = outroTokenService.gerarAccessToken(usuario);

        assertThatThrownBy(() -> tokenService.validarAccessToken(tokenDeOutraChave))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
    }

    @Test
    void deveRejeitarTokenMalformado() {
        assertThatThrownBy(() -> tokenService.validarAccessToken("nao-e-um-jwt"))
                .isInstanceOf(InvalidJwtAuthenticationException.class);
    }

    @Test
    void deveLancarTokenExpiradoQuandoAccessTokenEstiverVencido() {
        TokenService tokenServiceExpirado = new TokenService(new JwtProperties(SECRET, ISSUER, -1, 7));
        String accessTokenVencido = tokenServiceExpirado.gerarAccessToken(usuario);

        assertThatThrownBy(() -> tokenService.validarAccessToken(accessTokenVencido))
                .isInstanceOf(TokenExpiredException.class);
    }
}
