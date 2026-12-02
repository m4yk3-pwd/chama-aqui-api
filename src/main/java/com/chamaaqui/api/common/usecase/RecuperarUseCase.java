package com.chamaaqui.api.common.usecase;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;

import java.lang.reflect.ParameterizedType;
import java.util.UUID;

public abstract class RecuperarUseCase<M, O>
        implements IUseCase<UUID, O> {

    protected final JpaRepository<M, UUID> repository;

    protected RecuperarUseCase(JpaRepository<M, UUID> repository) {
        this.repository = repository;
    }

    @Override
    public O execute(UUID input) {
        M entidade = recuperarEntidade(input);
        return toResponse(entidade);

    }

    protected M recuperarEntidade(UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new EntidadeNaoEncontradaException(
                                String.format("%s com id %s não encontrado.", getNomeModelo() , id)
                        )
                );
    }

    private String getNomeModelo() {
        return inferirNomeModelo();
    }

    private String inferirNomeModelo() {
        var type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        Class<?> clazz = (Class<?>) type;
        return clazz.getSimpleName().replace("Model", "");
    }

    protected abstract O toResponse(M entidade);
}
