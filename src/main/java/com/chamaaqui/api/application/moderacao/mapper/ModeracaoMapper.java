package com.chamaaqui.api.application.moderacao.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;

@Component
public class ModeracaoMapper {

    public ModeracaoResponseDTO paraResponse(ModeracaoModel moderacao) {
        return new ModeracaoResponseDTO(
                moderacao.getId(),
                moderacao.getUsuario().getId(),
                moderacao.getUsuario().getNome(),
                moderacao.getAlvo(),
                moderacao.getAlvoId(),
                moderacao.getAcao(),
                moderacao.getMotivo(),
                moderacao.getCreatedAt());
    }

    public ModeracaoModel paraModel(ModeracaoDTO dados, AlvoModeracaoEnum alvo, UsuarioModel administrador) {
        ModeracaoModel moderacao = new ModeracaoModel();
        moderacao.setUsuario(administrador);
        moderacao.setAlvo(alvo);
        moderacao.setAlvoId(dados.alvoId());
        moderacao.setAcao(dados.acao());
        moderacao.setMotivo(textoOpcional(dados.motivo()));
        return moderacao;
    }
}
