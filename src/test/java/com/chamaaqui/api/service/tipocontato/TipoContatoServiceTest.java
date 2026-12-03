package com.chamaaqui.api.service.tipocontato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.repository.tipocontato.TipoContatoRepository;

@ExtendWith(MockitoExtension.class)
class TipoContatoServiceTest {

    @Mock
    private TipoContatoRepository tipoContatoRepository;

    @InjectMocks
    private TipoContatoService tipoContatoService;

    @Test
    void deveListarTiposAtivos() {
        TipoContatoModel whatsapp = new TipoContatoModel();
        when(tipoContatoRepository.findAllByAtivoTrueOrderByNome()).thenReturn(List.of(whatsapp));

        assertThat(tipoContatoService.listarAtivos()).containsExactly(whatsapp);
    }

    @Test
    void deveBuscarTipoAtivoComCodigoNormalizado() {
        TipoContatoModel whatsapp = new TipoContatoModel();
        when(tipoContatoRepository.findByCodigoAndAtivoTrue("WHATSAPP")).thenReturn(Optional.of(whatsapp));

        assertThat(tipoContatoService.buscarAtivoPorCodigo(" whatsapp ")).isSameAs(whatsapp);
    }

    @Test
    void deveRejeitarTipoInexistenteOuInativo() {
        when(tipoContatoRepository.findByCodigoAndAtivoTrue("FAX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tipoContatoService.buscarAtivoPorCodigo("fax"))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Tipo de contato FAX inválido.");
    }
}
