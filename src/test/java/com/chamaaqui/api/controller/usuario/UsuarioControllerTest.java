package com.chamaaqui.api.controller.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.chamaaqui.api.application.usuario.AlterarSenhaUseCase;
import com.chamaaqui.api.application.usuario.AtualizarFotoUsuarioUseCase;
import com.chamaaqui.api.application.usuario.AtualizarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.ExcluirContaUseCase;
import com.chamaaqui.api.application.usuario.RemoverFotoUsuarioUseCase;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.EnvioFotoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    private static final String CORPO_ATUALIZACAO = """
            { "nome": "Maria Souza", "email": "maria.souza@email.com", "telefone": "31988887777" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuscarUsuarioUseCase buscarUsuarioUseCase;

    @MockitoBean
    private AtualizarUsuarioUseCase atualizarUsuarioUseCase;

    @MockitoBean
    private AlterarSenhaUseCase alterarSenhaUseCase;

    @MockitoBean
    private AtualizarFotoUsuarioUseCase atualizarFotoUsuarioUseCase;

    @MockitoBean
    private RemoverFotoUsuarioUseCase removerFotoUsuarioUseCase;

    @MockitoBean
    private ExcluirContaUseCase excluirContaUseCase;

    private final UUID usuarioId = UUID.randomUUID();
    private final UsuarioResponseDTO resposta = new UsuarioResponseDTO(usuarioId, "Maria Souza",
            "maria.souza@email.com", "31988887777", null, StatusContaEnum.ATIVA, LocalDateTime.now());

    @Test
    void deveBuscarContaDoUsuarioLogado() throws Exception {
        when(buscarUsuarioUseCase.execute(usuarioId)).thenReturn(resposta);

        mockMvc.perform(get("/usuarios/me").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maria.souza@email.com"))
                .andExpect(jsonPath("$.status").value("ATIVA"));
    }

    @Test
    void deveAtualizarContaDoUsuarioLogado() throws Exception {
        when(atualizarUsuarioUseCase.execute(any(AtualizacaoUsuarioDTO.class))).thenReturn(resposta);

        mockMvc.perform(put("/usuarios/me").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_ATUALIZACAO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Souza"));

        ArgumentCaptor<AtualizacaoUsuarioDTO> captor = ArgumentCaptor.forClass(AtualizacaoUsuarioDTO.class);
        verify(atualizarUsuarioUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().dados().email()).isEqualTo("maria.souza@email.com");
    }

    @Test
    void deveRetornar400QuandoDadosDaContaForemInvalidos() throws Exception {
        mockMvc.perform(put("/usuarios/me").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"nome\": \"\", \"email\": \"invalido\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));

        verify(atualizarUsuarioUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar409QuandoEmailJaEstiverEmUso() throws Exception {
        when(atualizarUsuarioUseCase.execute(any(AtualizacaoUsuarioDTO.class)))
                .thenThrow(new RecursoJaExistenteException("Já existe uma conta cadastrada com este e-mail."));

        mockMvc.perform(put("/usuarios/me").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_ATUALIZACAO))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAlterarSenhaDoUsuarioLogado() throws Exception {
        mockMvc.perform(patch("/usuarios/me/senha").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"senhaAtual\": \"senhaSegura123\", \"novaSenha\": \"novaSenha456\" }"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<AlteracaoSenhaDTO> captor = ArgumentCaptor.forClass(AlteracaoSenhaDTO.class);
        verify(alterarSenhaUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().dados().novaSenha()).isEqualTo("novaSenha456");
    }

    @Test
    void deveRetornar400QuandoSenhaAtualEstiverIncorretaOuNovaForCurta() throws Exception {
        when(alterarSenhaUseCase.execute(any(AlteracaoSenhaDTO.class)))
                .thenThrow(new ValidacaoException("A senha atual está incorreta."));

        mockMvc.perform(patch("/usuarios/me/senha").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"senhaAtual\": \"errada\", \"novaSenha\": \"novaSenha456\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A senha atual está incorreta."));
        mockMvc.perform(patch("/usuarios/me/senha").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"senhaAtual\": \"senhaSegura123\", \"novaSenha\": \"curta\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("novaSenha"));
    }

    @Test
    void deveEnviarFotoDoUsuarioLogado() throws Exception {
        when(atualizarFotoUsuarioUseCase.execute(any(EnvioFotoUsuarioDTO.class))).thenReturn(resposta);
        MockMultipartFile imagem = new MockMultipartFile("arquivo", "eu.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1});

        mockMvc.perform(multipart(HttpMethod.PUT, "/usuarios/me/foto").file(imagem).with(usuarioLogado()))
                .andExpect(status().isOk());

        ArgumentCaptor<EnvioFotoUsuarioDTO> captor = ArgumentCaptor.forClass(EnvioFotoUsuarioDTO.class);
        verify(atualizarFotoUsuarioUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().arquivo().getOriginalFilename()).isEqualTo("eu.png");
    }

    @Test
    void deveRemoverFotoDoUsuarioLogado() throws Exception {
        mockMvc.perform(delete("/usuarios/me/foto").with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(removerFotoUsuarioUseCase).execute(usuarioId);
    }

    @Test
    void deveExcluirContaDoUsuarioLogado() throws Exception {
        mockMvc.perform(delete("/usuarios/me").with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirContaUseCase).execute(usuarioId);
    }

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    private RequestPostProcessor usuarioLogado() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(usuarioId, "maria@email.com", null, StatusContaEnum.ATIVA,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE")));
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities()));
            return requisicao;
        };
    }
}
