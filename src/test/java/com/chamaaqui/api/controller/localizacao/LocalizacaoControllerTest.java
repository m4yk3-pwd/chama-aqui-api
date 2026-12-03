package com.chamaaqui.api.controller.localizacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.chamaaqui.api.application.localizacao.ListarCidadesPorEstadoUseCase;
import com.chamaaqui.api.application.localizacao.ListarEstadosUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.FiltroCidadesDTO;

@WebMvcTest(LocalizacaoController.class)
@AutoConfigureMockMvc(addFilters = false)
class LocalizacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListarEstadosUseCase listarEstadosUseCase;

    @MockitoBean
    private ListarCidadesPorEstadoUseCase listarCidadesPorEstadoUseCase;

    @Test
    void deveListarEstados() throws Exception {
        when(listarEstadosUseCase.execute(null))
                .thenReturn(List.of(new EstadoResponseDTO(UUID.randomUUID(), (short) 31, "MG", "Minas Gerais")));

        mockMvc.perform(get("/estados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sigla").value("MG"))
                .andExpect(jsonPath("$[0].codigoIbge").value(31));
    }

    @Test
    void deveListarCidadesDoEstadoComFiltroEPaginacao() throws Exception {
        when(listarCidadesPorEstadoUseCase.execute(any(FiltroCidadesDTO.class)))
                .thenReturn(new PageImpl<>(
                        List.of(new CidadeResponseDTO(UUID.randomUUID(), 3146107, "Ouro Preto", "MG")),
                        PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/estados/{sigla}/cidades", "mg").param("nome", "ouro").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Ouro Preto"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<FiltroCidadesDTO> captor = ArgumentCaptor.forClass(FiltroCidadesDTO.class);
        verify(listarCidadesPorEstadoUseCase).execute(captor.capture());
        assertThat(captor.getValue().siglaEstado()).isEqualTo("mg");
        assertThat(captor.getValue().nome()).isEqualTo("ouro");
        assertThat(captor.getValue().pageable().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().pageable().getSort().getOrderFor("nome").getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void deveRetornar404QuandoEstadoNaoExistir() throws Exception {
        when(listarCidadesPorEstadoUseCase.execute(any(FiltroCidadesDTO.class)))
                .thenThrow(new EntidadeNaoEncontradaException("Estado com sigla XX não encontrado."));

        mockMvc.perform(get("/estados/{sigla}/cidades", "xx"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Estado com sigla XX não encontrado."));
    }
}
