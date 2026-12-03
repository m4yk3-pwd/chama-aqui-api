package com.chamaaqui.api.repository.tipocontato;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.tipocontato.TipoContatoModel;

public interface TipoContatoRepository extends JpaRepository<TipoContatoModel, UUID> {

    List<TipoContatoModel> findAllByAtivoTrueOrderByNome();

    Optional<TipoContatoModel> findByCodigoAndAtivoTrue(String codigo);
}
