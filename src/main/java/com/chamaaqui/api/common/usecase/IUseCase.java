package com.chamaaqui.api.common.usecase;

public interface IUseCase<I, O> {

    O execute(I i);

}
