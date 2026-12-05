package com.chamaaqui.api.model.usuario.dto;

import org.springframework.data.domain.Pageable;

public record BuscaUsuariosDTO(
        FiltroBuscaUsuarioDTO filtro,
        Pageable pageable
) {
}
