package com.chamaaqui.api.application.auth;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.RefreshTokenRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.service.auth.AutenticacaoService;
import com.chamaaqui.api.service.auth.TokenService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefreshTokenUseCase implements IUseCase<RefreshTokenRequestDTO, TokenResponseDTO> {

    private final AutenticacaoService autenticacaoService;
    private final TokenService tokenService;

    @Override
    public TokenResponseDTO execute(RefreshTokenRequestDTO dados) {
        UsuarioAutenticado usuario = autenticacaoService.renovar(dados.refreshToken());
        return tokenService.gerarTokens(usuario);
    }
}
