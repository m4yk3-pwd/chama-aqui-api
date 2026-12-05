package com.chamaaqui.api.controller.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.chamaaqui.api.application.usuario.AlterarStatusUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuariosUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.AlteracaoStatusUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.BuscaUsuariosDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(GestaoUsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class GestaoUsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuscarUsuariosUseCase buscarUsuariosUseCase;

    @MockitoBean
    private BuscarUsuarioUseCase buscarUsuarioUseCase;

    @MockitoBean
    private AlterarStatusUsuarioUseCase alterarStatusUsuarioUseCase;

    private final UUID administradorId = UUID.randomUUID();
    private final UUID usuarioId = UUID.randomUUID();
    private final UsuarioResponseDTO usuario = new UsuarioResponseDTO(usuarioId, "Maria", "maria@email.com",
            null, null, StatusContaEnum.SUSPENSA, LocalDateTime.now());

    @Test
    void deveBuscarUsuariosConvertendoFiltrosEPaginacao() throws Exception {
        when(buscarUsuariosUseCase.execute(any(BuscaUsuariosDTO.class)))
                .thenReturn(new PageImpl<>(List.of(usuario), PageRequest.of(1, 5), 6));

        mockMvc.perform(get("/admin/usuarios").with(administradorLogado())
                        .param("termo", "maria").param("status", "SUSPENSA")
                        .param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("maria@email.com"))
                .andExpect(jsonPath("$.page.totalElements").value(6));

        ArgumentCaptor<BuscaUsuariosDTO> captor = ArgumentCaptor.forClass(BuscaUsuariosDTO.class);
        verify(buscarUsuariosUseCase).execute(captor.capture());
        assertThat(captor.getValue().filtro().termo()).isEqualTo("maria");
        assertThat(captor.getValue().filtro().status()).isEqualTo(StatusContaEnum.SUSPENSA);
        assertThat(captor.getValue().pageable().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageable().getPageSize()).isEqualTo(5);
    }

    @Test
    void deveRetornar400QuandoStatusDoFiltroForInvalido() throws Exception {
        mockMvc.perform(get("/admin/usuarios").with(administradorLogado()).param("status", "QUALQUER"))
                .andExpect(status().isBadRequest());

        verify(buscarUsuariosUseCase, never()).execute(any());
    }

    @Test
    void deveConsultarUsuarioPorId() throws Exception {
        when(buscarUsuarioUseCase.execute(usuarioId)).thenReturn(usuario);

        mockMvc.perform(get("/admin/usuarios/{id}", usuarioId).with(administradorLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENSA"));
    }

    @Test
    void deveRetornar404QuandoUsuarioNaoExistir() throws Exception {
        when(buscarUsuarioUseCase.execute(usuarioId)).thenThrow(new EntidadeNaoEncontradaException("Usuário não encontrado."));

        mockMvc.perform(get("/admin/usuarios/{id}", usuarioId).with(administradorLogado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveSuspenderConta() throws Exception {
        mockMvc.perform(patch("/admin/usuarios/{id}/suspender", usuarioId).with(administradorLogado()))
                .andExpect(status().isNoContent());

        verify(alterarStatusUsuarioUseCase)
                .execute(new AlteracaoStatusUsuarioDTO(administradorId, usuarioId, StatusContaEnum.SUSPENSA));
    }

    @Test
    void deveReativarConta() throws Exception {
        mockMvc.perform(patch("/admin/usuarios/{id}/reativar", usuarioId).with(administradorLogado()))
                .andExpect(status().isNoContent());

        verify(alterarStatusUsuarioUseCase)
                .execute(new AlteracaoStatusUsuarioDTO(administradorId, usuarioId, StatusContaEnum.ATIVA));
    }

    @Test
    void deveRetornar400QuandoRegraDeStatusFalhar() throws Exception {
        when(alterarStatusUsuarioUseCase.execute(any(AlteracaoStatusUsuarioDTO.class)))
                .thenThrow(new ValidacaoException("Você não pode alterar a situação da sua própria conta."));

        mockMvc.perform(patch("/admin/usuarios/{id}/suspender", administradorId).with(administradorLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Você não pode alterar a situação da sua própria conta."));
    }

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    private RequestPostProcessor administradorLogado() {
        UsuarioAutenticado administrador = new UsuarioAutenticado(administradorId, "admin@chamaaqui.com", null,
                StatusContaEnum.ATIVA, List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(administrador, null, administrador.getAuthorities()));
            return requisicao;
        };
    }
}
