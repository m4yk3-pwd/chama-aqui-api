package com.chamaaqui.api.application.localizacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.FiltroCidadesDTO;
import com.chamaaqui.api.service.localizacao.LocalizacaoService;

class LocalizacaoUseCasesTest {

    private final Pageable pageable = PageRequest.of(0, 20);

    private LocalizacaoService localizacaoService;
    private EstadoModel minas;

    @BeforeEach
    void setUp() {
        localizacaoService = mock(LocalizacaoService.class);
        minas = new EstadoModel();
        minas.setId(UUID.randomUUID());
        minas.setCodigoIbge((short) 31);
        minas.setSigla("MG");
        minas.setNome("Minas Gerais");
    }

    @Test
    void listarEstadosDeveConverterParaDTO() {
        when(localizacaoService.listarEstados()).thenReturn(List.of(minas));

        List<EstadoResponseDTO> estados = new ListarEstadosUseCase(localizacaoService, new LocalizacaoMapper()).execute(null);

        assertThat(estados).extracting(EstadoResponseDTO::sigla).containsExactly("MG");
    }

    @Test
    void listarCidadesDeveBuscarEstadoEConverterParaDTO() {
        CidadeModel ouroPreto = new CidadeModel();
        ouroPreto.setCodigoIbge(3146107);
        ouroPreto.setNome("Ouro Preto");
        ouroPreto.setEstado(minas);
        when(localizacaoService.buscarEstadoPorSigla("mg")).thenReturn(minas);
        when(localizacaoService.listarCidades(minas, "ouro", pageable))
                .thenReturn(new PageImpl<>(List.of(ouroPreto), pageable, 1));

        Page<CidadeResponseDTO> cidades = new ListarCidadesPorEstadoUseCase(localizacaoService, new LocalizacaoMapper())
                .execute(new FiltroCidadesDTO("mg", "ouro", pageable));

        assertThat(cidades.getContent()).extracting(CidadeResponseDTO::nome, CidadeResponseDTO::uf)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Ouro Preto", "MG"));
    }

    @Test
    void listarCidadesNaoDeveConsultarCidadesQuandoEstadoNaoExistir() {
        when(localizacaoService.buscarEstadoPorSigla("xx"))
                .thenThrow(new EntidadeNaoEncontradaException("Estado com sigla XX não encontrado."));

        assertThatThrownBy(() -> new ListarCidadesPorEstadoUseCase(localizacaoService, new LocalizacaoMapper())
                .execute(new FiltroCidadesDTO("xx", null, pageable)))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(localizacaoService, never()).listarCidades(any(), any(), any());
    }
}
