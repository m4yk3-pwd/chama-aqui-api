package com.chamaaqui.api.application.prestador;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.fotoprestador.FotoPrestadorService;
import com.chamaaqui.api.service.prestador.PrestadorService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdicionarFotoPrestadorUseCase implements IUseCase<EnvioFotoPrestadorDTO, FotoPrestadorResponseDTO> {

    private final PrestadorService prestadorService;
    private final FotoPrestadorService fotoPrestadorService;
    private final ArmazenamentoImagemService armazenamentoImagemService;
    private final FotoPrestadorMapper fotoPrestadorMapper;

    @Override
    @Transactional
    public FotoPrestadorResponseDTO execute(EnvioFotoPrestadorDTO envio) {
        PrestadorModel prestador = prestadorService.buscarDoUsuario(envio.usuarioId());
        fotoPrestadorService.validarNovaFoto(prestador, envio.textoAlternativo());

        String url = armazenamentoImagemService.enviar(envio.arquivo(), ArmazenamentoImagemService.PASTA_PRESTADORES);
        FotoPrestadorModel foto = fotoPrestadorService.adicionar(prestador, fotoPrestadorMapper.paraModel(envio, prestador, url));
        return fotoPrestadorMapper.paraResponse(foto);
    }
}
