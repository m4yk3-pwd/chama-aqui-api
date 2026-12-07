package com.chamaaqui.api.controller.favorito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.chamaaqui.api.application.favorito.AdicionarFavoritoUseCase;
import com.chamaaqui.api.application.favorito.ListarFavoritosUseCase;
import com.chamaaqui.api.application.favorito.ListarIdsFavoritosUseCase;
import com.chamaaqui.api.application.favorito.RemoverFavoritoUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.favorito.dto.FavoritoDTO;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.favorito.dto.ListagemFavoritosDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(FavoritoController.class)
@AutoConfigureMockMvc(addFilters = false)
class FavoritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdicionarFavoritoUseCase adicionarFavoritoUseCase;

    @MockitoBean
    private RemoverFavoritoUseCase removerFavoritoUseCase;

    @MockitoBean
    private ListarFavoritosUseCase listarFavoritosUseCase;

    @MockitoBean
    private ListarIdsFavoritosUseCase listarIdsFavoritosUseCase;

    private final UUID clienteId = UUID.randomUUID();
    private final UUID prestadorId = UUID.randomUUID();

    @Test
    void deveListarFavoritosDoClienteLogado() throws Exception {
        PrestadorResumoDTO resumo = new PrestadorResumoDTO(prestadorId, "João Eletricista", null, null,
                new BigDecimal("4.5"), 2, List.of("Casa e manutenção"), new BigDecimal("80.00"), null);
        when(listarFavoritosUseCase.execute(any(ListagemFavoritosDTO.class))).thenReturn(new PageImpl<>(
                List.of(new FavoritoResponseDTO(resumo, LocalDateTime.of(2026, 12, 2, 10, 30))), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/favoritos").with(clienteLogado()).param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].prestador.id").value(prestadorId.toString()))
                .andExpect(jsonPath("$.content[0].prestador.nomeProfissional").value("João Eletricista"))
                .andExpect(jsonPath("$.content[0].favoritadoEm").value("2026-12-02T10:30:00"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<ListagemFavoritosDTO> captor = ArgumentCaptor.forClass(ListagemFavoritosDTO.class);
        verify(listarFavoritosUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(clienteId);
        assertThat(captor.getValue().pageable().getPageSize()).isEqualTo(5);
    }

    @Test
    void deveListarIdsDosFavoritosDoClienteLogado() throws Exception {
        when(listarIdsFavoritosUseCase.execute(clienteId)).thenReturn(List.of(prestadorId));

        mockMvc.perform(get("/favoritos/ids").with(clienteLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(prestadorId.toString()))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deveFavoritarPrestador() throws Exception {
        mockMvc.perform(put("/favoritos/{prestadorId}", prestadorId).with(clienteLogado()))
                .andExpect(status().isNoContent());

        verify(adicionarFavoritoUseCase).execute(new FavoritoDTO(clienteId, prestadorId));
    }

    @Test
    void deveRetornar404AoFavoritarPrestadorInvisivel() throws Exception {
        when(adicionarFavoritoUseCase.execute(new FavoritoDTO(clienteId, prestadorId)))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        mockMvc.perform(put("/favoritos/{prestadorId}", prestadorId).with(clienteLogado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRemoverPrestadorDosFavoritos() throws Exception {
        mockMvc.perform(delete("/favoritos/{prestadorId}", prestadorId).with(clienteLogado()))
                .andExpect(status().isNoContent());

        verify(removerFavoritoUseCase).execute(new FavoritoDTO(clienteId, prestadorId));
    }

    @Test
    void deveRetornar400QuandoIdDoPrestadorForInvalido() throws Exception {
        mockMvc.perform(put("/favoritos/{prestadorId}", "nao-e-uuid").with(clienteLogado()))
                .andExpect(status().isBadRequest());
    }

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    private RequestPostProcessor clienteLogado() {
        UsuarioAutenticado cliente = new UsuarioAutenticado(clienteId, "maria@email.com", null, StatusContaEnum.ATIVA,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE")));
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(cliente, null, cliente.getAuthorities()));
            return requisicao;
        };
    }
}
