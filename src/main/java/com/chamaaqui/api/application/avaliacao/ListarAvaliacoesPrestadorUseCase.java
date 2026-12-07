package com.chamaaqui.api.application.avaliacao;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.avaliacao.mapper.AvaliacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.avaliacao.dto.ListagemAvaliacoesDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarAvaliacoesPrestadorUseCase implements IUseCase<ListagemAvaliacoesDTO, Page<AvaliacaoResponseDTO>> {

    private final PrestadorService prestadorService;
    private final AvaliacaoService avaliacaoService;
    private final AvaliacaoMapper avaliacaoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<AvaliacaoResponseDTO> execute(ListagemAvaliacoesDTO listagem) {
        PrestadorModel prestador = prestadorService.buscarPublico(listagem.prestadorId());
        return avaliacaoService.listarDoPrestador(prestador.getId(), listagem.pageable())
                .map(avaliacaoMapper::paraResponse);
    }
}
