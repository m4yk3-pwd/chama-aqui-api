package com.chamaaqui.api.application.usuario;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExcluirContaUseCase implements IUseCase<UUID, Void> {

    private final UsuarioService usuarioService;
    private final ArmazenamentoImagemService armazenamentoImagemService;

    @Override
    @Transactional
    public Void execute(UUID usuarioId) {
        UsuarioModel usuario = usuarioService.buscarPorId(usuarioId);
        String fotoUrl = usuario.getFotoUrl();

        usuarioService.excluir(usuario);
        armazenamentoImagemService.remover(fotoUrl);
        return null;
    }
}
