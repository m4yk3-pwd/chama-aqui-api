package com.chamaaqui.api.controller.avaliacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.chamaaqui.api.application.avaliacao.AvaliarPrestadorUseCase;
import com.chamaaqui.api.application.avaliacao.ListarAvaliacoesPrestadorUseCase;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.avaliacao.dto.CriacaoAvaliacaoDTO;
import com.chamaaqui.api.model.avaliacao.dto.ListagemAvaliacoesDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(AvaliacaoController.class)
@AutoConfigureMockMvc(addFilters = false)
class AvaliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliarPrestadorUseCase avaliarPrestadorUseCase;

    @MockitoBean
    private ListarAvaliacoesPrestadorUseCase listarAvaliacoesPrestadorUseCase;

    private final UUID clienteId = UUID.randomUUID();
    private final UUID solicitacaoId = UUID.randomUUID();
    private final AvaliacaoResponseDTO resposta = new AvaliacaoResponseDTO(
            UUID.randomUUID(), (short) 5, "Ótimo", "Maria", "Instalação de chuveiro", LocalDateTime.now());

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void clienteDeveAvaliar() throws Exception {
        when(avaliarPrestadorUseCase.execute(any(CriacaoAvaliacaoDTO.class))).thenReturn(resposta);

        mockMvc.perform(post("/avaliacoes").with(clienteLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"solicitacaoId\": \"" + solicitacaoId + "\", \"nota\": 5, \"comentario\": \"Ótimo\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nota").value(5))
                .andExpect(jsonPath("$.autor").value("Maria"));

        ArgumentCaptor<CriacaoAvaliacaoDTO> captor = ArgumentCaptor.forClass(CriacaoAvaliacaoDTO.class);
        verify(avaliarPrestadorUseCase).execute(captor.capture());
        assertThat(captor.getValue().clienteId()).isEqualTo(clienteId);
        assertThat(captor.getValue().dados().solicitacaoId()).isEqualTo(solicitacaoId);
    }

    @Test
    void deveRetornar400ParaNotaForaDaFaixa() throws Exception {
        for (String nota : List.of("0", "6", "null")) {
            mockMvc.perform(post("/avaliacoes").with(clienteLogado())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{ \"solicitacaoId\": \"" + solicitacaoId + "\", \"nota\": " + nota + " }"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0].field").value("nota"));
        }
        verify(avaliarPrestadorUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar409QuandoSolicitacaoJaFoiAvaliada() throws Exception {
        when(avaliarPrestadorUseCase.execute(any(CriacaoAvaliacaoDTO.class)))
                .thenThrow(new RecursoJaExistenteException("Esta solicitação já foi avaliada."));

        mockMvc.perform(post("/avaliacoes").with(clienteLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"solicitacaoId\": \"" + solicitacaoId + "\", \"nota\": 4 }"))
                .andExpect(status().isConflict());
    }

    @Test
    void deveListarAvaliacoesDoPrestador() throws Exception {
        UUID prestadorId = UUID.randomUUID();
        when(listarAvaliacoesPrestadorUseCase.execute(any(ListagemAvaliacoesDTO.class)))
                .thenReturn(new PageImpl<>(List.of(resposta), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/prestadores/{id}/avaliacoes", prestadorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].comentario").value("Ótimo"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<ListagemAvaliacoesDTO> captor = ArgumentCaptor.forClass(ListagemAvaliacoesDTO.class);
        verify(listarAvaliacoesPrestadorUseCase).execute(captor.capture());
        assertThat(captor.getValue().prestadorId()).isEqualTo(prestadorId);
    }

    private RequestPostProcessor clienteLogado() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(clienteId, "maria@email.com", null, StatusContaEnum.ATIVA, List.of());
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities()));
            return requisicao;
        };
    }
}
