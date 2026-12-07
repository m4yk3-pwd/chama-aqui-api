package com.chamaaqui.api.application.moderacao;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.moderacao.mapper.ModeracaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.moderacao.dto.ListagemModeracoesDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.service.moderacao.ModeracaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarModeracoesUseCase implements IUseCase<ListagemModeracoesDTO, Page<ModeracaoResponseDTO>> {

    private final ModeracaoService moderacaoService;
    private final ModeracaoMapper moderacaoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ModeracaoResponseDTO> execute(ListagemModeracoesDTO listagem) {
        return moderacaoService.listar(listagem.alvo(), listagem.pageable()).map(moderacaoMapper::paraResponse);
    }
}
