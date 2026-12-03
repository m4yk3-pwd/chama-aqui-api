package com.chamaaqui.api.application.tipocontato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.application.tipocontato.mapper.TipoContatoMapper;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;
import com.chamaaqui.api.service.tipocontato.TipoContatoService;

class ListarTiposContatoUseCaseTest {

    @Test
    void deveConverterTiposAtivosParaDTO() {
        TipoContatoService tipoContatoService = mock(TipoContatoService.class);
        TipoContatoModel whatsapp = new TipoContatoModel();
        whatsapp.setCodigo("WHATSAPP");
        whatsapp.setNome("WhatsApp");
        when(tipoContatoService.listarAtivos()).thenReturn(List.of(whatsapp));

        List<TipoContatoResponseDTO> tipos = new ListarTiposContatoUseCase(tipoContatoService, new TipoContatoMapper()).execute(null);

        assertThat(tipos).containsExactly(new TipoContatoResponseDTO("WHATSAPP", "WhatsApp", null));
    }
}
