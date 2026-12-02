package com.chamaaqui.api.application.usuario.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AdministradorInicialDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;

@Component
public class UsuarioMapper {

    public UsuarioResponseDTO paraResponse(UsuarioModel usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getFotoUrl(),
                usuario.getStatus(),
                usuario.getCreatedAt());
    }

    public UsuarioCadastradoResponseDTO paraCadastradoResponse(UsuarioModel usuario, PerfilModel perfil) {
        return new UsuarioCadastradoResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(), perfil.getCodigo());
    }

    public UsuarioModel paraModel(CadastroUsuarioRequestDTO dados) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(dados.nome().trim());
        usuario.setEmail(dados.email());
        usuario.setTelefone(dados.telefone());
        usuario.setAceiteTermosEm(LocalDateTime.now());
        return usuario;
    }

    public UsuarioModel paraModel(AdministradorInicialDTO dados) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(dados.nome().trim());
        usuario.setEmail(dados.email());
        return usuario;
    }

    public void atualizarModel(UsuarioModel usuario, AtualizacaoUsuarioRequestDTO dados) {
        usuario.setNome(dados.nome().trim());
        usuario.setEmail(dados.email());
        usuario.setTelefone(textoOpcional(dados.telefone()));
    }
}
