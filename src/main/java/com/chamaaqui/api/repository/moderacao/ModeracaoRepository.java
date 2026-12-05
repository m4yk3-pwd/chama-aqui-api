package com.chamaaqui.api.repository.moderacao;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;

public interface ModeracaoRepository extends JpaRepository<ModeracaoModel, UUID> {

    @EntityGraph(attributePaths = "usuario")
    Page<ModeracaoModel> findAllBy(Pageable pageable);

    @EntityGraph(attributePaths = "usuario")
    Page<ModeracaoModel> findByAlvo(AlvoModeracaoEnum alvo, Pageable pageable);
}
