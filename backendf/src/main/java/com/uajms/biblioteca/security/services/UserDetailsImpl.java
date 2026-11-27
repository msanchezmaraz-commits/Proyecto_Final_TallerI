package com.uajms.biblioteca.security.services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.uajms.biblioteca.model.UsuarioE;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class UserDetailsImpl implements UserDetails {

    private static final long serialVersionUID = 1L;

    private String login;
    private Integer codper;
    private String nombreCompleto;
    private String cedula;

    @JsonIgnore
    private String password;

    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(String login, Integer codper, String nombreCompleto, String cedula,
                            String password, Collection<? extends GrantedAuthority> authorities) {
        this.login = login;
        this.codper = codper;
        this.nombreCompleto = nombreCompleto;
        this.cedula = cedula;
        this.password = password;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(UsuarioE usuario, String cedula) {
        List<GrantedAuthority> authorities = usuario.getRoles().stream()
                .filter(rol -> rol.getEstado() != null && rol.getEstado() == 1)
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombre()))
                .collect(Collectors.toList());

        String nombreCompleto = usuario.getPersona() != null
                ? usuario.getPersona().getNombreCompleto()
                : usuario.getLogin();

        return new UserDetailsImpl(
                usuario.getLogin(),
                usuario.getPersona() != null ? usuario.getPersona().getCodper() : null,
                nombreCompleto,
                cedula,
                usuario.getPasswd(),
                authorities);
    }

    public Integer getCodper() { return codper; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCedula() { return cedula; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return login; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
