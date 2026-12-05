package com.chamaaqui.api.service.moderacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.repository.moderacao.ModeracaoRepository;

class ModeracaoServiceTest {

    private static final PageRequest MAIS_RECENTES = PageRequest.of(1, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

    private final ModeracaoRepository moderacaoRepository = mock(ModeracaoRepository.class);
    private final ModeracaoService moderacaoService = new ModeracaoService(moderacaoRepository);

    @Test
    void deveIndicarSeAAcaoRemoveOuRestauraConteudo() {
        assertThat(moderacaoService.indicaRemocao(AcaoModeracaoEnum.REMOVER)).isTrue();
        assertThat(moderacaoService.indicaRemocao(AcaoModeracaoEnum.RESTAURAR)).isFalse();
    }

    @Test
    void deveRecusarAcaoQueNaoSejaDeConteudo() {
        assertThatThrownBy(() -> moderacaoService.indicaRemocao(AcaoModeracaoEnum.SUSPENDER))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveRegistrarAcao() {
        ModeracaoModel moderacao = new ModeracaoModel();

        moderacaoService.registrar(moderacao);

        verify(moderacaoRepository).save(moderacao);
    }

    @Test
    void deveListarTudoDoMaisRecenteParaOMaisAntigoIgnorandoSort() {
        moderacaoService.listar(null, PageRequest.of(1, 10, Sort.by("motivo")));

        verify(moderacaoRepository).findAllBy(MAIS_RECENTES);
    }

    @Test
    void deveFiltrarPorAlvo() {
        moderacaoService.listar(AlvoModeracaoEnum.AVALIACAO, PageRequest.of(1, 10));

        verify(moderacaoRepository).findByAlvo(AlvoModeracaoEnum.AVALIACAO, MAIS_RECENTES);
    }
}
