package com.chamaaqui.api.application.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.dto.AdministradorInicialDTO;
import com.chamaaqui.api.service.perfil.PerfilService;
import com.chamaaqui.api.service.usuario.UsuarioService;

@ExtendWith(MockitoExtension.class)
class CriarAdministradorInicialUseCaseTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PerfilService perfilService;

    @Spy
    private UsuarioMapper usuarioMapper = new UsuarioMapper();

    @InjectMocks
    private CriarAdministradorInicialUseCase criarAdministradorInicialUseCase;

    private final AdministradorInicialDTO dados =
            new AdministradorInicialDTO("Administrador", "admin@chamaaqui.com", "senhaAdmin123");

    @Test
    void deveCriarAdministradorQuandoEmailNaoExistir() {
        PerfilModel perfilAdministrador = new PerfilModel();
        perfilAdministrador.setCodigo(PerfilService.CODIGO_ADMINISTRADOR);
        when(usuarioService.existePorEmail("admin@chamaaqui.com")).thenReturn(false);
        when(perfilService.buscarPorCodigo(PerfilService.CODIGO_ADMINISTRADOR)).thenReturn(perfilAdministrador);

        boolean criado = criarAdministradorInicialUseCase.execute(dados);

        assertThat(criado).isTrue();
        verify(usuarioService).criar(argThat(admin -> "Administrador".equals(admin.getNome())
                && "admin@chamaaqui.com".equals(admin.getEmail()) && admin.getAceiteTermosEm() == null),
                eq("senhaAdmin123"), eq(perfilAdministrador));
    }

    @Test
    void naoDeveFazerNadaQuandoEmailJaExistir() {
        when(usuarioService.existePorEmail("admin@chamaaqui.com")).thenReturn(true);

        boolean criado = criarAdministradorInicialUseCase.execute(dados);

        assertThat(criado).isFalse();
        verify(perfilService, never()).buscarPorCodigo(anyString());
        verify(usuarioService, never()).criar(any(), anyString(), any());
    }
}
