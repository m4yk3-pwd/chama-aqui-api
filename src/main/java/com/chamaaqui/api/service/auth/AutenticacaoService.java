package com.chamaaqui.api.service.auth;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.security.UsuarioAutenticado;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioDetailsService usuarioDetailsService;
    private final TokenService tokenService;

    public UsuarioAutenticado autenticar(String email, String senha) {
        UsuarioAutenticado usuario;
        try {
            Authentication autenticacao = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email.trim(), senha));
            usuario = (UsuarioAutenticado) autenticacao.getPrincipal();
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        validarStatusConta(usuario);
        return usuario;
    }

    public UsuarioAutenticado renovar(String refreshToken) {
        UUID usuarioId = tokenService.validarRefreshToken(refreshToken);
        UsuarioAutenticado usuario = usuarioDetailsService.carregarPorId(usuarioId);

        validarStatusConta(usuario);
        return usuario;
    }

    private void validarStatusConta(UsuarioAutenticado usuario) {
        if (!usuario.isAccountNonLocked()) {
            throw new LockedException("Conta suspensa. Entre em contato com o suporte.");
        }
        if (!usuario.isEnabled()) {
            throw new DisabledException("Conta excluída.");
        }
    }
}
