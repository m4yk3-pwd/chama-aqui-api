package com.chamaaqui.api.repository.servico;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.servico.ServicoModel;

public interface ServicoRepository extends JpaRepository<ServicoModel, UUID> {

    Optional<ServicoModel> findByIdAndPrestadorIdAndAtivoTrue(UUID id, UUID prestadorId);
}
