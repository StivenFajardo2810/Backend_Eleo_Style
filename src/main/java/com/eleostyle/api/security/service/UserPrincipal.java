package com.eleostyle.api.security.service;

import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Implementación de UserDetails para vincular la entidad Usuario con el contexto de Spring Security.
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String nombre;
    private final String email;

    @JsonIgnore
    private final String password;

    private final Boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String nombre, String email, String password, Boolean activo,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.activo = activo;
        this.authorities = authorities;
    }

    public static UserPrincipal create(Usuario usuario) {
        String rol = usuario.getRol();
        if (rol != null && !rol.startsWith("ROLE_")) {
            rol = "ROLE_" + rol;
        }
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(rol != null ? rol : "ROLE_OPERARIO"));

        return new UserPrincipal(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getPassword(),
                usuario.getActivo(),
                authorities
        );
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(activo);
    }
}
