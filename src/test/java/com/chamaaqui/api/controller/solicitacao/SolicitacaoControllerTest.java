package com.chamaaqui.api.controller.solicitacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

import com.chamaaqui.api.application.solicitacao.BuscarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.CancelarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.ConcluirSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.CriarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.ListarSolicitacoesEnviadasUseCase;
import com.chamaaqui.api.application.solicitacao.ListarSolicitacoesRecebidasUseCase;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.solicitacao.dto.AcaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CancelamentoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CriacaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.ListagemSolicitacoesDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(SolicitacaoController.class)
@AutoConfigureMockMvc(addFilters = false)
class SolicitacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarSolicitacaoUseCase criarSolicitacaoUseCase;

    @MockitoBean
    private ListarSolicitacoesEnviadasUseCase listarSolicitacoesEnviadasUseCase;

    @MockitoBean
    private ListarSolicitacoesRecebidasUseCase listarSolicitacoesRecebidasUseCase;

    @MockitoBean
    private BuscarSolicitacaoUseCase buscarSolicitacaoUseCase;

    @MockitoBean
    private ConcluirSolicitacaoUseCase concluirSolicitacaoUseCase;

    @MockitoBean
    private CancelarSolicitacaoUseCase cancelarSolicitacaoUseCase;

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID solicitacaoId = UUID.randomUUID();
    private final UUID prestadorId = UUID.randomUUID();

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void clienteDeveSolicitarServico() throws Exception {
        SolicitacaoResponseDTO criada = resposta(StatusSolicitacaoEnum.SOLICITADA);
        when(criarSolicitacaoUseCase.execute(any(CriacaoSolicitacaoDTO.class)))
                .thenReturn(new SolicitacaoResponseDTO(criada.id(), criada.status(), criada.descricao(),
                        criada.prestadorId(), criada.prestadorNome(), null, null, null, criada.clienteNome(),
                        criada.clienteEmail(), criada.clienteTelefone(), criada.solicitadaEm(), null, null, null, false,
                        "https://wa.me/5531999998888?text=Ol%C3%A1"));

        mockMvc.perform(post("/solicitacoes").with(logado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"prestadorId\": \"" + prestadorId + "\", \"descricao\": \"Trocar chuveiro\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SOLICITADA"))
                .andExpect(jsonPath("$.linkWhatsapp").value("https://wa.me/5531999998888?text=Ol%C3%A1"));

        ArgumentCaptor<CriacaoSolicitacaoDTO> captor = ArgumentCaptor.forClass(CriacaoSolicitacaoDTO.class);
        verify(criarSolicitacaoUseCase).execute(captor.capture());
        assertThat(captor.getValue().clienteId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().dados().prestadorId()).isEqualTo(prestadorId);
        assertThat(captor.getValue().dados().servicoId()).isNull();
    }

    @Test
    void deveRetornar400QuandoSolicitacaoForInvalida() throws Exception {
        mockMvc.perform(post("/solicitacoes").with(logado())
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"descricao\": \" \" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));

        verify(criarSolicitacaoUseCase, never()).execute(any());
    }

    @Test
    void deveListarEnviadasComFiltroDeStatus() throws Exception {
        when(listarSolicitacoesEnviadasUseCase.execute(any(ListagemSolicitacoesDTO.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(StatusSolicitacaoEnum.CONCLUIDA)), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/solicitacoes/enviadas").with(logado()).param("status", "CONCLUIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.content[0].avaliada").value(false))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<ListagemSolicitacoesDTO> captor = ArgumentCaptor.forClass(ListagemSolicitacoesDTO.class);
        verify(listarSolicitacoesEnviadasUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().status()).isEqualTo(StatusSolicitacaoEnum.CONCLUIDA);
    }

    @Test
    void deveListarRecebidasComContatoDoCliente() throws Exception {
        when(listarSolicitacoesRecebidasUseCase.execute(any(ListagemSolicitacoesDTO.class)))
                .thenReturn(new PageImpl<>(List.of(resposta(StatusSolicitacaoEnum.SOLICITADA)), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/solicitacoes/recebidas").with(logado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].clienteEmail").value("maria@email.com"))
                .andExpect(jsonPath("$.content[0].clienteTelefone").value("31988887777"));
    }

    @Test
    void deveRetornar400ParaStatusInvalido() throws Exception {
        mockMvc.perform(get("/solicitacoes/enviadas").with(logado()).param("status", "QUALQUER"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Valor inválido para o parâmetro 'status'."));
        mockMvc.perform(get("/solicitacoes/{id}", "nao-e-uuid").with(logado()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarSolicitacaoOuRetornar404() throws Exception {
        UUID outra = UUID.randomUUID();
        when(buscarSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(solicitacaoId, usuarioId)))
                .thenReturn(resposta(StatusSolicitacaoEnum.SOLICITADA));
        when(buscarSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(outra, usuarioId)))
                .thenThrow(new EntidadeNaoEncontradaException("Solicitação não encontrada."));

        mockMvc.perform(get("/solicitacoes/{id}", solicitacaoId).with(logado()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/solicitacoes/{id}", outra).with(logado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void prestadorDeveConcluirSolicitacao() throws Exception {
        when(concluirSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(solicitacaoId, usuarioId)))
                .thenReturn(resposta(StatusSolicitacaoEnum.CONCLUIDA));

        mockMvc.perform(patch("/solicitacoes/{id}/concluir", solicitacaoId).with(logado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"));
    }

    @Test
    void deveRetornar400AoConcluirSolicitacaoFinalizada() throws Exception {
        when(concluirSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(solicitacaoId, usuarioId)))
                .thenThrow(new ValidacaoException("Só é possível concluir uma solicitação com status SOLICITADA."));

        mockMvc.perform(patch("/solicitacoes/{id}/concluir", solicitacaoId).with(logado()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clienteDeveCancelarComOuSemMotivo() throws Exception {
        when(cancelarSolicitacaoUseCase.execute(any(CancelamentoSolicitacaoDTO.class)))
                .thenReturn(resposta(StatusSolicitacaoEnum.CANCELADA));

        mockMvc.perform(patch("/solicitacoes/{id}/cancelar", solicitacaoId).with(logado())
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"motivo\": \"Desisti\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
        mockMvc.perform(patch("/solicitacoes/{id}/cancelar", solicitacaoId).with(logado()))
                .andExpect(status().isOk());

        verify(cancelarSolicitacaoUseCase).execute(new CancelamentoSolicitacaoDTO(solicitacaoId, usuarioId, "Desisti"));
        verify(cancelarSolicitacaoUseCase).execute(new CancelamentoSolicitacaoDTO(solicitacaoId, usuarioId, null));
    }

    private RequestPostProcessor logado() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(usuarioId, "usuario@email.com", null, StatusContaEnum.ATIVA, List.of());
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities()));
            return requisicao;
        };
    }

    private SolicitacaoResponseDTO resposta(StatusSolicitacaoEnum status) {
        return new SolicitacaoResponseDTO(solicitacaoId, status, "Trocar chuveiro", prestadorId, "João Eletricista",
                null, null, null, "Maria", "maria@email.com", "31988887777", LocalDateTime.now(), null, null, null, false, null);
    }
}
