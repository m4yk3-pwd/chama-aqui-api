package com.chamaaqui.api.config.inicializacao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.usuario.CriarAdministradorInicialUseCase;
import com.chamaaqui.api.model.usuario.dto.AdministradorInicialDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AdministradorInicialRunner implements ApplicationRunner {

    private final CriarAdministradorInicialUseCase criarAdministradorInicialUseCase;
    private final String nome;
    private final String email;
    private final String senha;

    public AdministradorInicialRunner(CriarAdministradorInicialUseCase criarAdministradorInicialUseCase,
                                      @Value("${api.admin.nome}") String nome,
                                      @Value("${api.admin.email}") String email,
                                      @Value("${api.admin.senha}") String senha) {
        this.criarAdministradorInicialUseCase = criarAdministradorInicialUseCase;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || senha.isBlank()) {
            log.warn("ADMIN_EMAIL/ADMIN_SENHA não definidos: o administrador inicial não foi verificado.");
            return;
        }

        boolean criado = criarAdministradorInicialUseCase.execute(new AdministradorInicialDTO(nome, email, senha));
        if (criado) {
            log.info("Administrador inicial {} criado.", email);
        }
    }
}
