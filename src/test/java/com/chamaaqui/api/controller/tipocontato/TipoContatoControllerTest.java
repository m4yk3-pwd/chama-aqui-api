package com.chamaaqui.api.controller.tipocontato;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.chamaaqui.api.application.tipocontato.ListarTiposContatoUseCase;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;

@WebMvcTest(TipoContatoController.class)
@AutoConfigureMockMvc(addFilters = false)
class TipoContatoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListarTiposContatoUseCase listarTiposContatoUseCase;

    @Test
    void deveListarTiposDeContato() throws Exception {
        when(listarTiposContatoUseCase.execute(null))
                .thenReturn(List.of(new TipoContatoResponseDTO("WHATSAPP", "WhatsApp", null)));

        mockMvc.perform(get("/tipos-contato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("WHATSAPP"));
    }
}
