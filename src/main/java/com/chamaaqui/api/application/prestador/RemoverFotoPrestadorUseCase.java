package com.chamaaqui.api.application.prestador;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.dto.RemocaoFotoPrestadorDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.fotoprestador.FotoPrestadorService;
import com.chamaaqui.api.service.prestador.PrestadorService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RemoverFotoPrestadorUseCase implements IUseCase<RemocaoFotoPrestadorDTO, Void> {

    private final PrestadorService prestadorService;
    private final FotoPrestadorService fotoPrestadorService;
    private final ArmazenamentoImagemService armazenamentoImagemService;

    @Override
    @Transactional
    public Void execute(RemocaoFotoPrestadorDTO remocao) {
        PrestadorModel prestador = prestadorService.buscarDoUsuario(remocao.usuarioId());
        FotoPrestadorModel foto = fotoPrestadorService.buscarDoPrestador(prestador, remocao.fotoId());

        fotoPrestadorService.remover(prestador, foto);
        armazenamentoImagemService.remover(foto.getUrl());
        return null;
    }
}
