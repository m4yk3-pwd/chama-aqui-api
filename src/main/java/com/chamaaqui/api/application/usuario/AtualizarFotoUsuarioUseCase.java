package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.EnvioFotoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AtualizarFotoUsuarioUseCase implements IUseCase<EnvioFotoUsuarioDTO, UsuarioResponseDTO> {

    private final UsuarioService usuarioService;
    private final ArmazenamentoImagemService armazenamentoImagemService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional
    public UsuarioResponseDTO execute(EnvioFotoUsuarioDTO envio) {
        UsuarioModel usuario = usuarioService.buscarPorId(envio.usuarioId());
        String fotoAnterior = usuario.getFotoUrl();

        String novaFoto = armazenamentoImagemService.enviar(envio.arquivo(), ArmazenamentoImagemService.PASTA_USUARIOS);
        UsuarioModel atualizado = usuarioService.alterarFoto(usuario, novaFoto);
        armazenamentoImagemService.remover(fotoAnterior);

        return usuarioMapper.paraResponse(atualizado);
    }
}
