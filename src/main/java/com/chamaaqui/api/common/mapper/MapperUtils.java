package com.chamaaqui.api.common.mapper;

public final class MapperUtils {

    private MapperUtils() {
    }

    public static String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
