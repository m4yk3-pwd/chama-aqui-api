package com.chamaaqui.api.service.auth;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.config.exception.InvalidJwtAuthenticationException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuarioacao.UsuarioAcaoModel;
import com.chamaaqui.api.model.usuarioacao.enums.EfeitoPermissaoEnum;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilModel;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;
import com.chamaaqui.api.repository.usuarioacao.UsuarioAcaoRepository;
import com.chamaaqui.api.repository.usuarioperfil.UsuarioPerfilRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private static final String PREFIXO_ROLE = "ROLE_";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioPerfilRepository usuarioPerfilRepository;
    private final UsuarioAcaoRepository usuarioAcaoRepository;

    @Override
    @Transactional(readOnly = true)
    public UsuarioAutenticado loadUserByUsername(String email) {
        UsuarioModel usuario = usuarioRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
        return montarUsuarioAutenticado(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioAutenticado carregarPorId(UUID id) {
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new InvalidJwtAuthenticationException("Usuário do token não encontrado."));
        return montarUsuarioAutenticado(usuario);
    }

    private UsuarioAutenticado montarUsuarioAutenticado(UsuarioModel usuario) {
        List<SimpleGrantedAuthority> authorities = calcularAuthorities(usuario.getId()).stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        return new UsuarioAutenticado(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getSenhaHash(),
                usuario.getStatus(),
                authorities);
    }

    private Set<String> calcularAuthorities(UUID usuarioId) {
        Set<String> authorities = new LinkedHashSet<>();

        for (UsuarioPerfilModel usuarioPerfil : usuarioPerfilRepository.buscarComPerfilEAcoesPorUsuario(usuarioId)) {
            authorities.add(PREFIXO_ROLE + usuarioPerfil.getPerfil().getCodigo());
            usuarioPerfil.getPerfil().getAcoes().forEach(acao -> authorities.add(acao.getCodigo()));
        }

        LocalDateTime agora = LocalDateTime.now();
        Set<String> acoesNegadas = new HashSet<>();
        for (UsuarioAcaoModel usuarioAcao : usuarioAcaoRepository.buscarComAcaoPorUsuario(usuarioId)) {
            if (usuarioAcao.getExpiraEm() != null && !usuarioAcao.getExpiraEm().isAfter(agora)) {
                continue;
            }
            String codigoAcao = usuarioAcao.getAcao().getCodigo();
            if (usuarioAcao.getEfeito() == EfeitoPermissaoEnum.PERMITIR) {
                authorities.add(codigoAcao);
            } else {
                acoesNegadas.add(codigoAcao);
            }
        }
        authorities.removeAll(acoesNegadas);

        return authorities;
    }
}
