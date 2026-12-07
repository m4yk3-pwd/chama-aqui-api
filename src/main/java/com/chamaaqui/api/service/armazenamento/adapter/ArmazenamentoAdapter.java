package com.chamaaqui.api.service.armazenamento.adapter;

public interface ArmazenamentoAdapter {

    boolean configurado();

    String enviar(String caminho, byte[] conteudo, String contentType);

    boolean armazenadoAqui(String url);

    void remover(String url);
}
