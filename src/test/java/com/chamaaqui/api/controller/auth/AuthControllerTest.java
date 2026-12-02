package com.chamaaqui.api.controller.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.LoginRequestDTO;
import com.chamaaqui.api.model.usuario.dto.RefreshTokenRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;
import com.chamaaqui.api.application.auth.CadastrarUsuarioUseCase;
import com.chamaaqui.api.application.auth.LoginUseCase;
import com.chamaaqui.api.application.auth.RefreshTokenUseCase;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CadastrarUsuarioUseCase cadastrarUsuarioUseCase;

    @MockitoBean
    private LoginUseCase loginUseCase;

    @MockitoBean
    private RefreshTokenUseCase refreshTokenUseCase;

    @Test
    void deveCadastrarUsuarioERetornar201() throws Exception {
        UUID id = UUID.randomUUID();
        when(cadastrarUsuarioUseCase.execute(any(CadastroUsuarioRequestDTO.class)))
                .thenReturn(new UsuarioCadastradoResponseDTO(id, "Maria", "maria@email.com", "CLIENTE"));

        mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Maria",
                                  "email": "maria@email.com",
                                  "senha": "senhaSegura123",
                                  "telefone": "31999999999",
                                  "tipoPerfil": "CLIENTE",
                                  "aceiteTermos": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"));
    }

    @Test
    void deveRetornar400QuandoCadastroForInvalido() throws Exception {
        mockMvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "email": "email-invalido",
                                  "senha": "123",
                                  "tipoPerfil": "CLIENTE",
                                  "aceiteTermos": false
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(cadastrarUsuarioUseCase, never()).execute(any());
    }

    @Test
    void deveRetornarTokensNoLogin() throws Exception {
        when(loginUseCase.execute(any(LoginRequestDTO.class)))
                .thenReturn(new TokenResponseDTO("access", "refresh", "Bearer", 900));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "maria@email.com", "senha": "senhaSegura123" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").value("refresh"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEmSegundos").value(900));
    }

    @Test
    void deveRetornar401QuandoCredenciaisForemInvalidas() throws Exception {
        when(loginUseCase.execute(any(LoginRequestDTO.class)))
                .thenThrow(new BadCredentialsException("E-mail ou senha inválidos."));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "maria@email.com", "senha": "errada" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha inválidos."));
    }

    @Test
    void deveRetornar400QuandoLoginNaoTiverSenha() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "maria@email.com" }
                                """))
                .andExpect(status().isBadRequest());

        verify(loginUseCase, never()).execute(any());
    }

    @Test
    void deveRenovarTokens() throws Exception {
        when(refreshTokenUseCase.execute(any(RefreshTokenRequestDTO.class)))
                .thenReturn(new TokenResponseDTO("novo-access", "novo-refresh", "Bearer", 900));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "refreshToken": "refresh-antigo" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("novo-access"))
                .andExpect(jsonPath("$.refreshToken").value("novo-refresh"));
    }

    @Test
    void deveRetornar204NoLogout() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isNoContent());
    }
}
