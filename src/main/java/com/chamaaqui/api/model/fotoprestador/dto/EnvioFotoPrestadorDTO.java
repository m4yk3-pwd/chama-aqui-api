package com.chamaaqui.api.model.fotoprestador.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public record EnvioFotoPrestadorDTO(
        UUID usuarioId,
        MultipartFile arquivo,
        String textoAlternativo
) {
}
