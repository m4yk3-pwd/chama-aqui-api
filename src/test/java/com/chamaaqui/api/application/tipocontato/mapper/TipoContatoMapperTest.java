package com.chamaaqui.api.application.tipocontato.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;

class TipoContatoMapperTest {

    @Test
    void deveConverterModelParaResponse() {
        TipoContatoModel tipo = new TipoContatoModel();
        tipo.setCodigo("WHATSAPP");
        tipo.setNome("WhatsApp");
        tipo.setIcone("whatsapp");

        assertThat(new TipoContatoMapper().paraResponse(tipo))
                .isEqualTo(new TipoContatoResponseDTO("WHATSAPP", "WhatsApp", "whatsapp"));
    }
}
