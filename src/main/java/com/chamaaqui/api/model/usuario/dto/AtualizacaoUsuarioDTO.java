package com.chamaaqui.api.model.usuario.dto;

import java.util.UUID;

public record AtualizacaoUsuarioDTO(
        UUID usuarioId,
        AtualizacaoUsuarioRequestDTO dados
) {
}
