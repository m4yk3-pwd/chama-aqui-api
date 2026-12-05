package com.chamaaqui.api.controller.categoria;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.chamaaqui.api.application.categoria.AlterarStatusCategoriaUseCase;
import com.chamaaqui.api.application.categoria.AtualizarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.BuscarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.CadastrarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.ListarCategoriasAtivasUseCase;
import com.chamaaqui.api.application.categoria.ListarTodasCategoriasUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.model.categoria.dto.AlteracaoStatusCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.AtualizacaoCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;

@WebMvcTest(CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CategoriaControllerTest.SegurancaDeMetodo.class)
class CategoriaControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class SegurancaDeMetodo {
    }

    private static final String JSON_CATEGORIA = """
            { "nome": "Jardinagem", "descricao": "Poda e paisagismo.", "icone": "planta" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListarCategoriasAtivasUseCase listarCategoriasAtivasUseCase;

    @MockitoBean
    private ListarTodasCategoriasUseCase listarTodasCategoriasUseCase;

    @MockitoBean
    private BuscarCategoriaUseCase buscarCategoriaUseCase;

    @MockitoBean
    private CadastrarCategoriaUseCase cadastrarCategoriaUseCase;

    @MockitoBean
    private AtualizarCategoriaUseCase atualizarCategoriaUseCase;

    @MockitoBean
    private AlterarStatusCategoriaUseCase alterarStatusCategoriaUseCase;

    private final UUID id = UUID.randomUUID();
    private final CategoriaResponseDTO resposta =
            new CategoriaResponseDTO(id, "Jardinagem", "jardinagem", "Poda e paisagismo.", "planta", true);

    @Test
    void deveListarCategoriasAtivasPaginadasOrdenadasPorNome() throws Exception {
        when(listarCategoriasAtivasUseCase.execute(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].slug").value("jardinagem"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(listarCategoriasAtivasUseCase).execute(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(20);
        assertThat(captor.getValue().getSort().getOrderFor("nome").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void deveLimitarTamanhoDaPagina() throws Exception {
        when(listarCategoriasAtivasUseCase.execute(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 100), 0));

        mockMvc.perform(get("/categorias").param("size", "5000"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(listarCategoriasAtivasUseCase).execute(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(100);
    }

    @Test
    void deveBuscarCategoriaPorId() throws Exception {
        when(buscarCategoriaUseCase.execute(id)).thenReturn(resposta);

        mockMvc.perform(get("/categorias/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Jardinagem"));
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExistir() throws Exception {
        when(buscarCategoriaUseCase.execute(id)).thenThrow(new EntidadeNaoEncontradaException("Categoria não encontrada."));

        mockMvc.perform(get("/categorias/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorDeveListarTodasAsCategorias() throws Exception {
        when(listarTodasCategoriasUseCase.execute(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resposta), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id.toString()));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorDeveCadastrarCategoria() throws Exception {
        when(cadastrarCategoriaUseCase.execute(any(CategoriaRequestDTO.class))).thenReturn(resposta);

        mockMvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON).content(JSON_CATEGORIA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("jardinagem"));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void deveRetornar400QuandoCategoriaForInvalida() throws Exception {
        mockMvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON).content("{ \"nome\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("nome"));

        verify(cadastrarCategoriaUseCase, never()).execute(any());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void deveRetornar409QuandoNomeJaExistir() throws Exception {
        when(cadastrarCategoriaUseCase.execute(any(CategoriaRequestDTO.class)))
                .thenThrow(new RecursoJaExistenteException("Já existe uma categoria com este nome."));

        mockMvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON).content(JSON_CATEGORIA))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorDeveEditarCategoria() throws Exception {
        when(atualizarCategoriaUseCase.execute(any(AtualizacaoCategoriaDTO.class))).thenReturn(resposta);

        mockMvc.perform(put("/categorias/{id}", id).contentType(MediaType.APPLICATION_JSON).content(JSON_CATEGORIA))
                .andExpect(status().isOk());

        ArgumentCaptor<AtualizacaoCategoriaDTO> captor = ArgumentCaptor.forClass(AtualizacaoCategoriaDTO.class);
        verify(atualizarCategoriaUseCase).execute(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
        assertThat(captor.getValue().dados().nome()).isEqualTo("Jardinagem");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorDeveDesativarEReativarCategoria() throws Exception {
        mockMvc.perform(patch("/categorias/{id}/desativar", id)).andExpect(status().isNoContent());
        mockMvc.perform(patch("/categorias/{id}/ativar", id)).andExpect(status().isNoContent());

        verify(alterarStatusCategoriaUseCase).execute(new AlteracaoStatusCategoriaDTO(id, false));
        verify(alterarStatusCategoriaUseCase).execute(new AlteracaoStatusCategoriaDTO(id, true));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNaoDeveGerenciarCategorias() throws Exception {
        mockMvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON).content(JSON_CATEGORIA))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/categorias/{id}/desativar", id))
                .andExpect(status().isForbidden());

        verify(cadastrarCategoriaUseCase, never()).execute(any());
        verify(listarTodasCategoriasUseCase, never()).execute(any());
        verify(alterarStatusCategoriaUseCase, never()).execute(any());
    }
}
