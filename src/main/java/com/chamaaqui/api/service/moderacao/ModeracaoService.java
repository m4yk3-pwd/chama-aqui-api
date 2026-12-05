package com.chamaaqui.api.service.moderacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.repository.moderacao.ModeracaoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ModeracaoService {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "createdAt");

    private final ModeracaoRepository moderacaoRepository;

    public boolean indicaRemocao(AcaoModeracaoEnum acao) {
        return switch (acao) {
            case REMOVER -> true;
            case RESTAURAR -> false;
            default -> throw new ValidacaoException("Ação de moderação inválida para este conteúdo.");
        };
    }

    public ModeracaoModel registrar(ModeracaoModel moderacao) {
        return moderacaoRepository.save(moderacao);
    }

    public Page<ModeracaoModel> listar(AlvoModeracaoEnum alvo, Pageable pageable) {
        PageRequest pagina = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), MAIS_RECENTES_PRIMEIRO);
        return alvo == null
                ? moderacaoRepository.findAllBy(pagina)
                : moderacaoRepository.findByAlvo(alvo, pagina);
    }
}
