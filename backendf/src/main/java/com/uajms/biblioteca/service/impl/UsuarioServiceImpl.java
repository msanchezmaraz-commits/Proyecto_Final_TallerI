package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.UsuarioCreateDTO;
import com.uajms.biblioteca.dto.response.UsuarioResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.DatoE;
import com.uajms.biblioteca.model.PersonaE;
import com.uajms.biblioteca.model.RolE;
import com.uajms.biblioteca.model.UsuarioE;
import com.uajms.biblioteca.repository.DatoRepo;
import com.uajms.biblioteca.repository.PersonaRepo;
import com.uajms.biblioteca.repository.RolRepo;
import com.uajms.biblioteca.repository.UsuarioRepo;
import com.uajms.biblioteca.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Autowired
    private PersonaRepo personaRepo;

    @Autowired
    private DatoRepo datoRepo;

    @Autowired
    private RolRepo rolRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepo.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorLogin(String login) {
        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + login));
        return toResponseDTO(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO crear(UsuarioCreateDTO dto) {
        if (usuarioRepo.existsByLogin(dto.getLogin())) {
            throw new IllegalArgumentException("El login ya existe: " + dto.getLogin());
        }

        PersonaE persona = new PersonaE();
        persona.setNombre(dto.getNombre());
        persona.setAp(dto.getAp());
        persona.setAm(dto.getAm());
        persona.setGenero(dto.getGenero());
        persona.setTipoper(dto.getTipoper());
        persona.setEstado(1);
        persona = personaRepo.save(persona);

        DatoE dato = new DatoE();
        dato.setCi(dto.getCi());
        dato.setPersona(persona);
        datoRepo.save(dato);

        UsuarioE usuario = new UsuarioE();
        usuario.setLogin(dto.getLogin());
        usuario.setPasswd(passwordEncoder.encode(dto.getPassword()));
        usuario.setEstado(1);
        usuario.setPersona(persona);

        Set<RolE> roles = new HashSet<>();
        if (dto.getIdsRoles() != null) {
            dto.getIdsRoles().forEach(idRol -> rolRepo.findById(idRol).ifPresent(roles::add));
        }
        usuario.setRoles(roles);

        usuario = usuarioRepo.save(usuario);
        return toResponseDTO(usuario);
    }

    @Override
    @Transactional
    public void anular(String login) {
        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + login));
        usuario.setEstado(0);
        usuarioRepo.save(usuario);
    }

    private UsuarioResponseDTO toResponseDTO(UsuarioE usuario) {
        String nombreCompleto = usuario.getPersona() != null
                ? usuario.getPersona().getNombreCompleto()
                : "";

        String cedula = usuario.getPersona() != null
                ? datoRepo.findByPersona_Codper(usuario.getPersona().getCodper())
                    .map(DatoE::getCi)
                    .orElse("")
                : "";

        List<String> roles = usuario.getRoles().stream()
                .map(RolE::getNombre)
                .collect(Collectors.toList());

        return new UsuarioResponseDTO(usuario.getLogin(), usuario.getEstado(), nombreCompleto, cedula, roles);
    }
}
