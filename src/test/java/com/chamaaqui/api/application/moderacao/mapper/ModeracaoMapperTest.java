package com.chamaaqui.api.application.moderacao.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;

class ModeracaoMapperTest {

    private final ModeracaoMapper moderacaoMapper = new ModeracaoMapper();

    @Test
    void deveCriarRegistroLimpandoMotivo() {
        UsuarioModel administrador = administrador();
        UUID alvoId = UUID.randomUUID();

        ModeracaoModel moderacao = moderacaoMapper.paraModel(
                new ModeracaoDTO(administrador.getId(), alvoId, AcaoModeracaoEnum.REMOVER, "  Ofensivo  "),
                AlvoModeracaoEnum.AVALIACAO, administrador);

        assertThat(moderacao.getUsuario()).isSameAs(administrador);
        assertThat(moderacao.getAlvo()).isEqualTo(AlvoModeracaoEnum.AVALIACAO);
        assertThat(moderacao.getAlvoId()).isEqualTo(alvoId);
        assertThat(moderacao.getAcao()).isEqualTo(AcaoModeracaoEnum.REMOVER);
        assertThat(moderacao.getMotivo()).isEqualTo("Ofensivo");
        assertThat(moderacaoMapper.paraModel(new ModeracaoDTO(administrador.getId(), alvoId,
                AcaoModeracaoEnum.RESTAURAR, " "), AlvoModeracaoEnum.AVALIACAO, administrador).getMotivo()).isNull();
    }

    @Test
    void deveConverterParaResponseComDadosDoAdministrador() {
        ModeracaoModel moderacao = new ModeracaoModel();
        moderacao.setId(UUID.randomUUID());
        moderacao.setUsuario(administrador());
        moderacao.setAlvo(AlvoModeracaoEnum.PRESTADOR);
        moderacao.setAlvoId(UUID.randomUUID());
        moderacao.setAcao(AcaoModeracaoEnum.REMOVER);
        moderacao.setMotivo("Perfil falso.");
        moderacao.setCreatedAt(LocalDateTime.of(2026, 12, 2, 10, 30));

        ModeracaoResponseDTO resposta = moderacaoMapper.paraResponse(moderacao);

        assertThat(resposta.id()).isEqualTo(moderacao.getId());
        assertThat(resposta.administradorId()).isEqualTo(moderacao.getUsuario().getId());
        assertThat(resposta.administradorNome()).isEqualTo("Administrador");
        assertThat(resposta.alvo()).isEqualTo(AlvoModeracaoEnum.PRESTADOR);
        assertThat(resposta.alvoId()).isEqualTo(moderacao.getAlvoId());
        assertThat(resposta.acao()).isEqualTo(AcaoModeracaoEnum.REMOVER);
        assertThat(resposta.motivo()).isEqualTo("Perfil falso.");
        assertThat(resposta.createdAt()).isEqualTo(LocalDateTime.of(2026, 12, 2, 10, 30));
    }

    private UsuarioModel administrador() {
        UsuarioModel administrador = new UsuarioModel();
        administrador.setId(UUID.randomUUID());
        administrador.setNome("Administrador");
        return administrador;
    }
}
