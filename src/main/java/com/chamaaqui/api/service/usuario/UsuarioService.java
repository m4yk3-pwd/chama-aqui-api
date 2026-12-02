package com.chamaaqui.api.service.usuario;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilId;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilModel;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;
import com.chamaaqui.api.repository.usuarioperfil.UsuarioPerfilRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String EMAIL_EM_USO = "Já existe uma conta cadastrada com este e-mail.";
    private static final String NOME_CONTA_EXCLUIDA = "Usuário excluído";
    private static final String DOMINIO_EMAIL_CONTA_EXCLUIDA = "@excluido.chamaaqui.invalid";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioPerfilRepository usuarioPerfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioModel buscarReferencia(UUID id) {
        return usuarioRepository.getReferenceById(id);
    }

    public UsuarioModel buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado."));
    }

    public Page<UsuarioModel> buscar(FiltroBuscaUsuarioDTO filtro, Pageable pageable) {
        return usuarioRepository.buscar(filtro, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
    }

    public boolean existePorEmail(String email) {
        return usuarioRepository.existsByEmailIgnoreCase(normalizarEmail(email));
    }

    public void validarEmailDisponivel(String email) {
        if (existePorEmail(email)) {
            throw new RecursoJaExistenteException(EMAIL_EM_USO);
        }
    }

    public void validarEmailDisponivel(String email, UUID idIgnorado) {
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(normalizarEmail(email), idIgnorado)) {
            throw new RecursoJaExistenteException(EMAIL_EM_USO);
        }
    }

    public UsuarioModel criar(UsuarioModel novoUsuario, String senha, PerfilModel perfil) {
        novoUsuario.setEmail(normalizarEmail(novoUsuario.getEmail()));
        novoUsuario.setSenhaHash(passwordEncoder.encode(senha));
        UsuarioModel usuario = usuarioRepository.save(novoUsuario);

        UsuarioPerfilModel usuarioPerfil = new UsuarioPerfilModel();
        usuarioPerfil.setId(new UsuarioPerfilId(usuario.getId(), perfil.getId()));
        usuarioPerfil.setUsuario(usuario);
        usuarioPerfil.setPerfil(perfil);
        usuarioPerfilRepository.save(usuarioPerfil);

        return usuario;
    }

    public UsuarioModel salvarDados(UsuarioModel usuario) {
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        return usuarioRepository.save(usuario);
    }

    public void alterarSenha(UsuarioModel usuario, String senhaAtual, String novaSenha) {
        if (!passwordEncoder.matches(senhaAtual, usuario.getSenhaHash())) {
            throw new ValidacaoException("A senha atual está incorreta.");
        }
        usuario.setSenhaHash(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    public UsuarioModel alterarFoto(UsuarioModel usuario, String fotoUrl) {
        usuario.setFotoUrl(fotoUrl);
        return usuarioRepository.save(usuario);
    }

    public void excluir(UsuarioModel usuario) {
        usuario.setNome(NOME_CONTA_EXCLUIDA);
        usuario.setEmail(usuario.getId() + DOMINIO_EMAIL_CONTA_EXCLUIDA);
        usuario.setTelefone(null);
        usuario.setFotoUrl(null);
        usuario.setCidade(null);
        usuario.setLatitude(null);
        usuario.setLongitude(null);
        usuario.setStatus(StatusContaEnum.EXCLUIDA);
        usuario.setExcluidoEm(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    public void alterarStatus(UsuarioModel usuario, StatusContaEnum novoStatus, UUID administradorId) {
        if (usuario.getId().equals(administradorId)) {
            throw new ValidacaoException("Você não pode alterar a situação da sua própria conta.");
        }
        if (usuario.getStatus() == StatusContaEnum.EXCLUIDA) {
            throw new ValidacaoException("Contas excluídas não podem ser suspensas nem reativadas.");
        }
        usuario.setStatus(novoStatus);
        usuarioRepository.save(usuario);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
