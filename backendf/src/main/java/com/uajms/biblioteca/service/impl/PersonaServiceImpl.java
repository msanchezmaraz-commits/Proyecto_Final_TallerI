package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.AccesoRequestDTO;
import com.uajms.biblioteca.dto.request.PasswordRequestDTO;
import com.uajms.biblioteca.dto.request.PersonaRequestDTO;
import com.uajms.biblioteca.dto.request.TelefonoDTO;
import com.uajms.biblioteca.dto.response.PersonaPageResponseDTO;
import com.uajms.biblioteca.dto.response.PersonaResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.DatoE;
import com.uajms.biblioteca.model.PersonaE;
import com.uajms.biblioteca.model.TelefonoE;
import com.uajms.biblioteca.model.UsuarioE;
import com.uajms.biblioteca.repository.DatoRepo;
import com.uajms.biblioteca.repository.PersonaRepo;
import com.uajms.biblioteca.repository.TelefonoRepo;
import com.uajms.biblioteca.repository.UsuarioRepo;
import com.uajms.biblioteca.service.IPersonaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * CRUD de Personal (pantalla B-4 "Gestion Usuarios" del PDF v3).
 * Trabaja con PERSONAS, DATOS (cedula) y TELEFONOS; y de forma separada,
 * con USUARIOS para "asignar/modificar datos de acceso" (B-4.5 / B-4.6).
 */
@Service
public class PersonaServiceImpl implements IPersonaService {

    @Autowired private PersonaRepo personaRepo;
    @Autowired private DatoRepo datoRepo;
    @Autowired private TelefonoRepo telefonoRepo;
    @Autowired private UsuarioRepo usuarioRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public PersonaPageResponseDTO listar(String filtro, Integer estado, String tipoper, int page, int size) {
        // Nunca se envian null a la consulta (ver comentario en PersonaRepo.buscar)
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        String tipoFiltro = (tipoper != null && !tipoper.isBlank()) ? tipoper.trim() : "";

        Page<PersonaE> resultado = personaRepo.buscar(
                filtroLimpio, estadoFiltro, tipoFiltro,
                PageRequest.of(Math.max(page, 0), size, Sort.by("codper"))
        );

        List<PersonaResponseDTO> content = resultado.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return new PersonaPageResponseDTO(
                content,
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PersonaResponseDTO obtener(Integer codper) {
        return toDTO(buscar(codper));
    }

    @Override
    @Transactional
    public PersonaResponseDTO crear(PersonaRequestDTO dto) {
        String ci = dto.getCi().trim();
        if (datoRepo.existsById(ci)) {
            throw new IllegalArgumentException("La cedula ya esta registrada: " + ci);
        }

        PersonaE persona = new PersonaE();
        aplicarDatos(persona, dto);
        persona.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        persona = personaRepo.save(persona);

        DatoE dato = new DatoE();
        dato.setCi(ci);
        dato.setPersona(persona);
        datoRepo.save(dato);

        guardarTelefonos(persona, dto.getTelefonos());

        return toDTO(persona);
    }

    @Override
    @Transactional
    public PersonaResponseDTO actualizar(Integer codper, PersonaRequestDTO dto) {
        PersonaE persona = buscar(codper);
        aplicarDatos(persona, dto);
        if (dto.getEstado() != null) {
            persona.setEstado(dto.getEstado());
        }
        persona = personaRepo.save(persona);

        String ciNueva = dto.getCi().trim();
        DatoE actual = datoRepo.findByPersona_Codper(codper).orElse(null);

        if (actual == null) {
            if (datoRepo.existsById(ciNueva)) {
                throw new IllegalArgumentException("La cedula ya esta registrada: " + ciNueva);
            }
            DatoE nuevo = new DatoE();
            nuevo.setCi(ciNueva);
            nuevo.setPersona(persona);
            datoRepo.save(nuevo);
        } else if (!actual.getCi().equals(ciNueva)) {
            // La cedula es la clave primaria de DATOS: para cambiarla se borra la fila y se crea otra
            if (datoRepo.existsById(ciNueva)) {
                throw new IllegalArgumentException("La cedula ya esta registrada: " + ciNueva);
            }
            datoRepo.delete(actual);
            datoRepo.flush();
            DatoE nuevo = new DatoE();
            nuevo.setCi(ciNueva);
            nuevo.setPersona(persona);
            datoRepo.save(nuevo);
        }

        guardarTelefonos(persona, dto.getTelefonos());

        return toDTO(persona);
    }

    @Override
    @Transactional
    public void anular(Integer codper) {
        PersonaE persona = buscar(codper);
        persona.setEstado(0);
        personaRepo.save(persona);

        // Si la persona tiene usuarios de acceso al sistema, tambien se anulan
        for (UsuarioE usuario : usuarioRepo.findByPersona_Codper(codper)) {
            usuario.setEstado(0);
            usuarioRepo.save(usuario);
        }
    }

    @Override
    @Transactional
    public void habilitar(Integer codper) {
        PersonaE persona = buscar(codper);
        persona.setEstado(1);
        personaRepo.save(persona);
    }

    @Override
    @Transactional
    public PersonaResponseDTO asignarAcceso(Integer codper, AccesoRequestDTO dto) {
        PersonaE persona = buscar(codper);

        if (!usuarioRepo.findByPersona_Codper(codper).isEmpty()) {
            throw new IllegalArgumentException("Esta persona ya tiene datos de acceso. Usa 'Modificar' en vez de 'Asignar'.");
        }
        if (!dto.getPassword().equals(dto.getRepetirPassword())) {
            throw new IllegalArgumentException("Las contrasenas no coinciden");
        }
        String login = dto.getLogin().trim();
        if (usuarioRepo.existsByLogin(login)) {
            throw new IllegalArgumentException("El nombre de usuario ya esta en uso: " + login);
        }

        UsuarioE usuario = new UsuarioE();
        usuario.setLogin(login);
        usuario.setPasswd(passwordEncoder.encode(dto.getPassword()));
        usuario.setEstado(1);
        usuario.setPersona(persona);
        usuarioRepo.save(usuario);

        return toDTO(persona);
    }

    @Override
    @Transactional
    public PersonaResponseDTO modificarAcceso(Integer codper, PasswordRequestDTO dto) {
        PersonaE persona = buscar(codper);

        UsuarioE usuario = usuarioRepo.findByPersona_Codper(codper).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Esta persona todavia no tiene datos de acceso. Usa 'Asignar'."));

        if (!dto.getPassword().equals(dto.getRepetirPassword())) {
            throw new IllegalArgumentException("Las contrasenas no coinciden");
        }

        usuario.setPasswd(passwordEncoder.encode(dto.getPassword()));
        usuarioRepo.save(usuario);

        return toDTO(persona);
    }

    // ---------------------------------------------------------------

    private PersonaE buscar(Integer codper) {
        return personaRepo.findById(codper)
                .orElseThrow(() -> new ResourceNotFoundException("Persona no encontrada: " + codper));
    }

    private void aplicarDatos(PersonaE persona, PersonaRequestDTO dto) {
        persona.setNombre(dto.getNombre().trim());
        persona.setAp(dto.getAp() != null ? dto.getAp().trim() : null);
        persona.setAm(dto.getAm() != null ? dto.getAm().trim() : null);
        persona.setGenero(dto.getGenero());
        persona.setTipoper(dto.getTipoper());
        if (dto.getFoto() != null && !dto.getFoto().isBlank()) {
            persona.setFoto(dto.getFoto().trim());
        }
    }

    private void guardarTelefonos(PersonaE persona, List<TelefonoDTO> telefonos) {
        // Reemplaza todos los telefonos: borra los que tenia y guarda los nuevos
        telefonoRepo.deleteByPersona_Codper(persona.getCodper());
        telefonoRepo.flush();

        if (telefonos == null) return;

        for (TelefonoDTO t : telefonos) {
            if (t.getNumero() == null || t.getNumero().isBlank()) continue;
            TelefonoE tel = new TelefonoE();
            tel.setPersona(persona);
            tel.setNumero(t.getNumero().trim());
            telefonoRepo.save(tel);
        }
    }

    private PersonaResponseDTO toDTO(PersonaE persona) {
        String ci = datoRepo.findByPersona_Codper(persona.getCodper())
                .map(DatoE::getCi)
                .orElse("");

        List<String> telefonos = telefonoRepo.findByPersona_Codper(persona.getCodper()).stream()
                .map(TelefonoE::getNumero)
                .collect(Collectors.toList());

        Optional<UsuarioE> usuario = usuarioRepo.findByPersona_Codper(persona.getCodper()).stream().findFirst();

        return new PersonaResponseDTO(
                persona.getCodper(),
                persona.getNombre(),
                persona.getAp(),
                persona.getAm(),
                persona.getGenero(),
                persona.getEstado(),
                persona.getTipoper(),
                persona.getFoto(),
                ci,
                persona.getNombreCompleto(),
                telefonos,
                usuario.isPresent(),
                usuario.map(UsuarioE::getLogin).orElse(null)
        );
    }
}
