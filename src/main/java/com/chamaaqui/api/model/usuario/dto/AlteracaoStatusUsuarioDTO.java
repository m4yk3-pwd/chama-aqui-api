package com.chamaaqui.api.model.usuario.dto;

import java.util.UUID;

import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

public record AlteracaoStatusUsuarioDTO(
        UUID administradorId,
        UUID usuarioId,
        StatusContaEnum novoStatus
) {
}
