package com.chamaaqui.api.repository.prestador;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;

public interface PrestadorBuscaRepository {

    Page<PrestadorEncontradoDTO> buscar(FiltroBuscaPrestadorDTO filtro, OrdenacaoBuscaPrestadorEnum ordenacao,
                                        Pageable pageable);
}
