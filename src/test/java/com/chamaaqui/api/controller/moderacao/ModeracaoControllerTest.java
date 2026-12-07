package com.chamaaqui.api.controller.moderacao;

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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.chamaaqui.api.application.moderacao.ListarModeracoesUseCase;
import com.chamaaqui.api.application.moderacao.ModerarAvaliacaoUseCase;
import com.chamaaqui.api.application.moderacao.ModerarPrestadorUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.moderacao.dto.ListagemModeracoesDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(ModeracaoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ModeracaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ModerarAvaliacaoUseCase moderarAvaliacaoUseCase;

    @MockitoBean
    private ModerarPrestadorUseCase moderarPrestadorUseCase;

    @MockitoBean
    private ListarModeracoesUseCase listarModeracoesUseCase;

    private final UUID administradorId = UUID.randomUUID();
    private final UUID alvoId = UUID.randomUUID();

    @Test
    void deveRemoverAvaliacaoComMotivo() throws Exception {
        mockMvc.perform(patch("/admin/avaliacoes/{id}/remover", alvoId).with(administradorLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Comentário ofensivo.\"}"))
                .andExpect(status().isNoContent());

        verify(moderarAvaliacaoUseCase).execute(
                new ModeracaoDTO(administradorId, alvoId, AcaoModeracaoEnum.REMOVER, "Comentário ofensivo."));
    }

    @Test
    void deveRestaurarAvaliacaoSemCorpo() throws Exception {
        mockMvc.perform(patch("/admin/avaliacoes/{id}/restaurar", alvoId).with(administradorLogado()))
                .andExpect(status().isNoContent());

        verify(moderarAvaliacaoUseCase).execute(
                new ModeracaoDTO(administradorId, alvoId, AcaoModeracaoEnum.RESTAURAR, null));
    }

    @Test
    void deveRemoverERestaurarPerfilDePrestador() throws Exception {
        mockMvc.perform(patch("/admin/prestadores/{id}/remover", alvoId).with(administradorLogado()))
                .andExpect(status().isNoContent());
        mockMvc.perform(patch("/admin/prestadores/{id}/restaurar", alvoId).with(administradorLogado()))
                .andExpect(status().isNoContent());

        verify(moderarPrestadorUseCase).execute(new ModeracaoDTO(administradorId, alvoId, AcaoModeracaoEnum.REMOVER, null));
        verify(moderarPrestadorUseCase).execute(new ModeracaoDTO(administradorId, alvoId, AcaoModeracaoEnum.RESTAURAR, null));
    }

    @Test
    void deveRetornar400QuandoMotivoForLongoDemais() throws Exception {
        mockMvc.perform(patch("/admin/avaliacoes/{id}/remover", alvoId).with(administradorLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"" + "a".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest());

        verify(moderarAvaliacaoUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar400QuandoAvaliacaoJaEstiverRemovida() throws Exception {
        when(moderarAvaliacaoUseCase.execute(any(ModeracaoDTO.class)))
                .thenThrow(new ValidacaoException("A avaliação já está removida."));

        mockMvc.perform(patch("/admin/avaliacoes/{id}/remover", alvoId).with(administradorLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A avaliação já está removida."));
    }

    @Test
    void deveRetornar404QuandoPerfilNaoExistir() throws Exception {
        when(moderarPrestadorUseCase.execute(any(ModeracaoDTO.class)))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        mockMvc.perform(patch("/admin/prestadores/{id}/remover", alvoId).with(administradorLogado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveListarHistoricoComFiltroEPaginacao() throws Exception {
        ModeracaoResponseDTO registro = new ModeracaoResponseDTO(UUID.randomUUID(), administradorId, "Administrador",
                AlvoModeracaoEnum.AVALIACAO, alvoId, AcaoModeracaoEnum.REMOVER, "Ofensivo", LocalDateTime.now());
        when(listarModeracoesUseCase.execute(any(ListagemModeracoesDTO.class)))
                .thenReturn(new PageImpl<>(List.of(registro), PageRequest.of(1, 5), 6));

        mockMvc.perform(get("/admin/moderacoes").with(administradorLogado())
                        .param("alvo", "AVALIACAO").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].acao").value("REMOVER"))
                .andExpect(jsonPath("$.page.totalElements").value(6));

        ArgumentCaptor<ListagemModeracoesDTO> captor = ArgumentCaptor.forClass(ListagemModeracoesDTO.class);
        verify(listarModeracoesUseCase).execute(captor.capture());
        assertThat(captor.getValue().alvo()).isEqualTo(AlvoModeracaoEnum.AVALIACAO);
        assertThat(captor.getValue().pageable().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageable().getPageSize()).isEqualTo(5);
    }

    @Test
    void deveRetornar400QuandoAlvoDoFiltroForInvalido() throws Exception {
        mockMvc.perform(get("/admin/moderacoes").with(administradorLogado()).param("alvo", "QUALQUER"))
                .andExpect(status().isBadRequest());

        verify(listarModeracoesUseCase, never()).execute(any());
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
