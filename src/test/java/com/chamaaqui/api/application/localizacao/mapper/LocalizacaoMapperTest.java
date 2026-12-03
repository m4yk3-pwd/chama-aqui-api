package com.chamaaqui.api.application.localizacao.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;

class LocalizacaoMapperTest {

    private final LocalizacaoMapper localizacaoMapper = new LocalizacaoMapper();

    @Test
    void deveConverterEstadoECidadeComSiglaDoEstado() {
        EstadoModel minas = new EstadoModel();
        minas.setId(UUID.randomUUID());
        minas.setCodigoIbge((short) 31);
        minas.setSigla("MG");
        minas.setNome("Minas Gerais");
        CidadeModel ouroPreto = new CidadeModel();
        ouroPreto.setId(UUID.randomUUID());
        ouroPreto.setCodigoIbge(3146107);
        ouroPreto.setNome("Ouro Preto");
        ouroPreto.setEstado(minas);

        assertThat(localizacaoMapper.paraEstadoResponse(minas))
                .isEqualTo(new EstadoResponseDTO(minas.getId(), (short) 31, "MG", "Minas Gerais"));
        assertThat(localizacaoMapper.paraCidadeResponse(ouroPreto))
                .isEqualTo(new CidadeResponseDTO(ouroPreto.getId(), 3146107, "Ouro Preto", "MG"));
    }

    @Test
    void deveRetornarNuloQuandoCidadeNaoForInformada() {
        assertThat(localizacaoMapper.paraCidadeResponse(null)).isNull();
    }
}
