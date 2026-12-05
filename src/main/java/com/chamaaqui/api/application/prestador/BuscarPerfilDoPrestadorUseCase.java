package com.chamaaqui.api.application.prestador;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.service.prestador.PrestadorService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BuscarPerfilDoPrestadorUseCase implements IUseCase<UUID, PerfilPrestadorResponseDTO> {

    private final PrestadorService prestadorService;
    private final PrestadorMapper prestadorMapper;

    @Override
    @Transactional(readOnly = true)
    public PerfilPrestadorResponseDTO execute(UUID usuarioId) {
        return prestadorMapper.paraPerfilDoProprioPrestador(prestadorService.buscarDoUsuario(usuarioId));
    }
}
