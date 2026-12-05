package com.chamaaqui.api.repository.prestador;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chamaaqui.api.model.prestador.PrestadorModel;

import jakarta.persistence.LockModeType;

public interface PrestadorRepository extends JpaRepository<PrestadorModel, UUID>, PrestadorBuscaRepository {

    Optional<PrestadorModel> findByUsuarioId(UUID usuarioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PrestadorModel p WHERE p.id = :id")
    Optional<PrestadorModel> buscarComTravaParaAtualizacao(@Param("id") UUID id);
}
