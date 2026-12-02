package com.chamaaqui.api.application.usuario.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AdministradorInicialDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.model.usuario.enums.TipoPerfilCadastroEnum;

class UsuarioMapperTest {

    private final UsuarioMapper usuarioMapper = new UsuarioMapper();

    @Test
    void deveCriarModelDoCadastroRegistrandoAceiteDosTermosSemSenha() {
        UsuarioModel usuario = usuarioMapper.paraModel(new CadastroUsuarioRequestDTO(
                " Maria ", "maria@email.com", "senhaSegura123", "31999999999", TipoPerfilCadastroEnum.CLIENTE, true));

        assertThat(usuario.getNome()).isEqualTo("Maria");
        assertThat(usuario.getEmail()).isEqualTo("maria@email.com");
        assertThat(usuario.getTelefone()).isEqualTo("31999999999");
        assertThat(usuario.getAceiteTermosEm()).isNotNull();
        assertThat(usuario.getSenhaHash()).isNull();
        assertThat(usuario.getStatus()).isEqualTo(StatusContaEnum.ATIVA);
    }

    @Test
    void deveCriarModelDoAdministradorSemAceiteDeTermos() {
        UsuarioModel administrador = usuarioMapper.paraModel(
                new AdministradorInicialDTO(" Administrador ", "admin@chamaaqui.com", "senhaAdmin123"));

        assertThat(administrador.getNome()).isEqualTo("Administrador");
        assertThat(administrador.getEmail()).isEqualTo("admin@chamaaqui.com");
        assertThat(administrador.getAceiteTermosEm()).isNull();
    }

    @Test
    void deveAtualizarDadosPessoaisRemovendoTelefoneVazio() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setTelefone("31999999999");

        usuarioMapper.atualizarModel(usuario, new AtualizacaoUsuarioRequestDTO(" Maria Souza ", "souza@email.com", " "));

        assertThat(usuario.getNome()).isEqualTo("Maria Souza");
        assertThat(usuario.getEmail()).isEqualTo("souza@email.com");
        assertThat(usuario.getTelefone()).isNull();
    }

    @Test
    void deveConverterModelParaResponses() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Maria");
        usuario.setEmail("maria@email.com");
        usuario.setFotoUrl("https://imagens.chamaaqui.com.br/usuarios/maria.jpg");
        usuario.setCreatedAt(LocalDateTime.of(2026, 11, 30, 14, 0));
        PerfilModel perfil = new PerfilModel();
        perfil.setCodigo("CLIENTE");

        assertThat(usuarioMapper.paraResponse(usuario)).isEqualTo(new UsuarioResponseDTO(usuario.getId(), "Maria",
                "maria@email.com", null, usuario.getFotoUrl(), StatusContaEnum.ATIVA, usuario.getCreatedAt()));
        assertThat(usuarioMapper.paraCadastradoResponse(usuario, perfil))
                .isEqualTo(new UsuarioCadastradoResponseDTO(usuario.getId(), "Maria", "maria@email.com", "CLIENTE"));
    }
}
