package com.uajms.biblioteca.security.services;

import com.uajms.biblioteca.model.UsuarioE;
import com.uajms.biblioteca.repository.DatoRepo;
import com.uajms.biblioteca.repository.UsuarioRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Autowired
    private DatoRepo datoRepo;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + login));

        if (usuario.getEstado() == null || usuario.getEstado() != 1) {
            throw new UsernameNotFoundException("Usuario anulado: " + login);
        }

        String cedula = usuario.getPersona() != null
                ? datoRepo.findByPersona_Codper(usuario.getPersona().getCodper())
                    .map(d -> d.getCi())
                    .orElse(null)
                : null;

        return UserDetailsImpl.build(usuario, cedula);
    }
}
