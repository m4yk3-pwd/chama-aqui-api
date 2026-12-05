package com.chamaaqui.api.model.usuario.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public record EnvioFotoUsuarioDTO(
        UUID usuarioId,
        MultipartFile arquivo
) {
}
