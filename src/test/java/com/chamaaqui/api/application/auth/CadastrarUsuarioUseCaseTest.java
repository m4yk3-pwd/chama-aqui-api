package com.chamaaqui.api.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;
import com.chamaaqui.api.model.usuario.enums.TipoPerfilCadastroEnum;
import com.chamaaqui.api.service.perfil.PerfilService;
import com.chamaaqui.api.service.usuario.UsuarioService;

@ExtendWith(MockitoExtension.class)
class CadastrarUsuarioUseCaseTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PerfilService perfilService;

    @Spy
    private UsuarioMapper usuarioMapper = new UsuarioMapper();

    @InjectMocks
    private CadastrarUsuarioUseCase cadastrarUsuarioUseCase;

    private final CadastroUsuarioRequestDTO dados = new CadastroUsuarioRequestDTO(
            "Maria", "maria@email.com", "senhaSegura123", null, TipoPerfilCadastroEnum.PRESTADOR, true);

    @Test
    void deveValidarEmailBuscarPerfilECriarUsuario() {
        PerfilModel perfil = new PerfilModel();
        perfil.setCodigo("PRESTADOR");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Maria");
        usuario.setEmail("maria@email.com");
        when(perfilService.buscarAutoatribuivelPorCodigo("PRESTADOR")).thenReturn(perfil);
        when(usuarioService.criar(any(UsuarioModel.class), eq("senhaSegura123"), eq(perfil))).thenReturn(usuario);

        UsuarioCadastradoResponseDTO resultado = cadastrarUsuarioUseCase.execute(dados);

        assertThat(resultado.id()).isEqualTo(usuario.getId());
        assertThat(resultado.nome()).isEqualTo("Maria");
        assertThat(resultado.email()).isEqualTo("maria@email.com");
        assertThat(resultado.perfil()).isEqualTo("PRESTADOR");

        InOrder ordem = inOrder(usuarioService, perfilService);
        ordem.verify(usuarioService).validarEmailDisponivel("maria@email.com");
        ordem.verify(perfilService).buscarAutoatribuivelPorCodigo("PRESTADOR");
        ordem.verify(usuarioService).criar(argThat(novo -> "Maria".equals(novo.getNome())
                && "maria@email.com".equals(novo.getEmail()) && novo.getAceiteTermosEm() != null),
                eq("senhaSegura123"), eq(perfil));
    }

    @Test
    void naoDeveCriarUsuarioQuandoEmailJaExistir() {
        doThrow(new RecursoJaExistenteException("Já existe uma conta cadastrada com este e-mail."))
                .when(usuarioService).validarEmailDisponivel("maria@email.com");

        assertThatThrownBy(() -> cadastrarUsuarioUseCase.execute(dados))
                .isInstanceOf(RecursoJaExistenteException.class);
        verify(perfilService, never()).buscarAutoatribuivelPorCodigo(anyString());
        verify(usuarioService, never()).criar(any(), any(), any());
    }
}
