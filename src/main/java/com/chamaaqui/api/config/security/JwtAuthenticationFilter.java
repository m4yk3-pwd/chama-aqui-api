package com.chamaaqui.api.config.security;

import java.io.IOException;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.service.auth.TokenService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXO_BEARER = "Bearer ";

    private final TokenService tokenService;
    private final SecurityExceptionHandler securityExceptionHandler;
    private final Set<String> rotasPublicas;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return rotasPublicas.contains(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(PREFIXO_BEARER)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            UsuarioAutenticado usuario = tokenService.validarAccessToken(header.substring(PREFIXO_BEARER.length()));
            UsernamePasswordAuthenticationToken autenticacao =
                    UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities());
            autenticacao.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(autenticacao);
        } catch (InvalidJwtAuthenticationException | JWTVerificationException ex) {
            SecurityContextHolder.clearContext();
            securityExceptionHandler.tratar(request, response, ex);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
