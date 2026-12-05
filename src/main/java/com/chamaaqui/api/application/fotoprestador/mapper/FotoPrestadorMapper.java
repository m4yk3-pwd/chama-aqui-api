package com.chamaaqui.api.application.fotoprestador.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;

@Component
public class FotoPrestadorMapper {

    public FotoPrestadorResponseDTO paraResponse(FotoPrestadorModel foto) {
        return new FotoPrestadorResponseDTO(foto.getId(), foto.getUrl(), foto.getTextoAlternativo(), foto.getOrdem());
    }

    public FotoPrestadorModel paraModel(EnvioFotoPrestadorDTO envio, PrestadorModel prestador, String url) {
        FotoPrestadorModel foto = new FotoPrestadorModel();
        foto.setPrestador(prestador);
        foto.setUrl(url);
        foto.setTextoAlternativo(textoOpcional(envio.textoAlternativo()));
        return foto;
    }
}
