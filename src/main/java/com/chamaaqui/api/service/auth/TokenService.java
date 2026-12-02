package com.chamaaqui.api.service.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.config.security.JwtProperties;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@Service
public class TokenService {

    private static final String TIPO_BEARER = "Bearer";
    private static final String CLAIM_TIPO = "tipo";
    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_AUTHORITIES = "authorities";
    private static final String MENSAGEM_TOKEN_INVALIDO = "Token de autenticação inválido.";

    private enum TipoToken {
        ACCESS,
        REFRESH
    }

    private final Algorithm algoritmo;
    private final JWTVerifier verificador;
    private final String issuer;
    private final Duration duracaoAccessToken;
    private final Duration duracaoRefreshToken;

    public TokenService(JwtProperties jwtProperties) {
        this.algoritmo = Algorithm.HMAC256(jwtProperties.secret());
        this.issuer = jwtProperties.issuer();
        this.verificador = JWT.require(algoritmo).withIssuer(issuer).build();
        this.duracaoAccessToken = Duration.ofMinutes(jwtProperties.accessExpiracaoMinutos());
        this.duracaoRefreshToken = Duration.ofDays(jwtProperties.refreshExpiracaoDias());
    }

    public TokenResponseDTO gerarTokens(UsuarioAutenticado usuario) {
        return new TokenResponseDTO(
                gerarAccessToken(usuario),
                gerarRefreshToken(usuario),
                TIPO_BEARER,
                duracaoAccessToken.toSeconds());
    }

    public String gerarAccessToken(UsuarioAutenticado usuario) {
        List<String> authorities = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(usuario.getId().toString())
                .withClaim(CLAIM_TIPO, TipoToken.ACCESS.name())
                .withClaim(CLAIM_EMAIL, usuario.getEmail())
                .withClaim(CLAIM_AUTHORITIES, authorities)
                .withIssuedAt(agora)
                .withExpiresAt(agora.plus(duracaoAccessToken))
                .sign(algoritmo);
    }

    public String gerarRefreshToken(UsuarioAutenticado usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(usuario.getId().toString())
                .withClaim(CLAIM_TIPO, TipoToken.REFRESH.name())
                .withIssuedAt(agora)
                .withExpiresAt(agora.plus(duracaoRefreshToken))
                .sign(algoritmo);
    }

    public UsuarioAutenticado validarAccessToken(String token) {
        DecodedJWT jwt = decodificar(token, TipoToken.ACCESS);

        List<String> authorities = jwt.getClaim(CLAIM_AUTHORITIES).asList(String.class);
        List<SimpleGrantedAuthority> grantedAuthorities = authorities == null
                ? List.of()
                : authorities.stream().map(SimpleGrantedAuthority::new).toList();

        return new UsuarioAutenticado(
                extrairIdUsuario(jwt),
                jwt.getClaim(CLAIM_EMAIL).asString(),
                null,
                StatusContaEnum.ATIVA,
                grantedAuthorities);
    }

    public UUID validarRefreshToken(String token) {
        return extrairIdUsuario(decodificar(token, TipoToken.REFRESH));
    }

    private DecodedJWT decodificar(String token, TipoToken tipoEsperado) {
        DecodedJWT jwt;
        try {
            jwt = verificador.verify(token);
        } catch (TokenExpiredException ex) {
            throw ex;
        } catch (JWTVerificationException ex) {
            throw new InvalidJwtAuthenticationException(MENSAGEM_TOKEN_INVALIDO);
        }

        if (!tipoEsperado.name().equals(jwt.getClaim(CLAIM_TIPO).asString())) {
            throw new InvalidJwtAuthenticationException(MENSAGEM_TOKEN_INVALIDO);
        }
        return jwt;
    }

    private UUID extrairIdUsuario(DecodedJWT jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new InvalidJwtAuthenticationException(MENSAGEM_TOKEN_INVALIDO);
        }
    }
}
