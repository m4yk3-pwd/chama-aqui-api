package com.chamaaqui.api.application.auth;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.LoginRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.service.auth.AutenticacaoService;
import com.chamaaqui.api.service.auth.TokenService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LoginUseCase implements IUseCase<LoginRequestDTO, TokenResponseDTO> {

    private final AutenticacaoService autenticacaoService;
    private final TokenService tokenService;

    @Override
    public TokenResponseDTO execute(LoginRequestDTO dados) {
        UsuarioAutenticado usuario = autenticacaoService.autenticar(dados.email(), dados.senha());
        return tokenService.gerarTokens(usuario);
    }
}
