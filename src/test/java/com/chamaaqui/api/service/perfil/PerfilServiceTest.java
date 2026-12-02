package com.chamaaqui.api.service.perfil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.repository.perfil.PerfilRepository;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private PerfilRepository perfilRepository;

    @InjectMocks
    private PerfilService perfilService;

    @Test
    void deveRetornarPerfilAutoatribuivel() {
        PerfilModel perfil = perfil("CLIENTE", true);
        when(perfilRepository.findByCodigo("CLIENTE")).thenReturn(Optional.of(perfil));

        assertThat(perfilService.buscarAutoatribuivelPorCodigo("CLIENTE")).isSameAs(perfil);
    }

    @Test
    void deveRejeitarPerfilNaoAutoatribuivel() {
        when(perfilRepository.findByCodigo("ADMINISTRADOR")).thenReturn(Optional.of(perfil("ADMINISTRADOR", false)));

        assertThatThrownBy(() -> perfilService.buscarAutoatribuivelPorCodigo("ADMINISTRADOR"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveLancarExcecaoQuandoPerfilNaoExistir() {
        when(perfilRepository.findByCodigo("PRESTADOR")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> perfilService.buscarAutoatribuivelPorCodigo("PRESTADOR"))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveBuscarPerfilNaoAutoatribuivelPorCodigo() {
        PerfilModel administrador = perfil(PerfilService.CODIGO_ADMINISTRADOR, false);
        when(perfilRepository.findByCodigo(PerfilService.CODIGO_ADMINISTRADOR)).thenReturn(Optional.of(administrador));

        assertThat(perfilService.buscarPorCodigo(PerfilService.CODIGO_ADMINISTRADOR)).isSameAs(administrador);
    }

    @Test
    void deveLancarExcecaoQuandoCodigoNaoExistir() {
        when(perfilRepository.findByCodigo("INEXISTENTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> perfilService.buscarPorCodigo("INEXISTENTE"))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    private PerfilModel perfil(String codigo, boolean autoatribuivel) {
        PerfilModel perfil = new PerfilModel();
        perfil.setCodigo(codigo);
        perfil.setAutoatribuivel(autoatribuivel);
        return perfil;
    }
}
