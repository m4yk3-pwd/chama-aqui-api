package com.chamaaqui.api.model.usuario.dto;

import java.util.UUID;

public record AlteracaoSenhaDTO(
        UUID usuarioId,
        AlteracaoSenhaRequestDTO dados
) {
}
