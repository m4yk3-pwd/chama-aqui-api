package com.chamaaqui.api.application.fotoprestador.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;

class FotoPrestadorMapperTest {

    private static final String URL = "https://imagens.chamaaqui.com.br/prestadores/foto.jpg";

    private final FotoPrestadorMapper fotoPrestadorMapper = new FotoPrestadorMapper();

    @Test
    void deveCriarModelComUrlDoArmazenamentoETextoAlternativoLimpo() {
        PrestadorModel prestador = new PrestadorModel();

        FotoPrestadorModel foto = fotoPrestadorMapper.paraModel(
                new EnvioFotoPrestadorDTO(UUID.randomUUID(), null, "  Quadro de energia  "), prestador, URL);
        FotoPrestadorModel semTexto = fotoPrestadorMapper.paraModel(
                new EnvioFotoPrestadorDTO(UUID.randomUUID(), null, " "), prestador, URL);

        assertThat(foto.getPrestador()).isSameAs(prestador);
        assertThat(foto.getUrl()).isEqualTo(URL);
        assertThat(foto.getTextoAlternativo()).isEqualTo("Quadro de energia");
        assertThat(semTexto.getTextoAlternativo()).isNull();
    }

    @Test
    void deveConverterModelParaResponse() {
        FotoPrestadorModel foto = new FotoPrestadorModel();
        foto.setId(UUID.randomUUID());
        foto.setUrl(URL);
        foto.setOrdem((short) 2);

        assertThat(fotoPrestadorMapper.paraResponse(foto))
                .isEqualTo(new FotoPrestadorResponseDTO(foto.getId(), URL, null, (short) 2));
    }
}
