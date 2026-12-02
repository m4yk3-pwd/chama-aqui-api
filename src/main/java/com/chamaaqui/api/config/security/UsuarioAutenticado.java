package com.chamaaqui.api.config.security;

import java.util.Collection;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsuarioAutenticado implements UserDetails {

    private final UUID id;
    private final String email;
    private final String senhaHash;
    private final StatusContaEnum status;
    private final Collection<? extends GrantedAuthority> authorities;

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return senhaHash;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != StatusContaEnum.SUSPENSA;
    }

    @Override
    public boolean isEnabled() {
        return status != StatusContaEnum.EXCLUIDA;
    }
}
