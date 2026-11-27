package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.UsuarioE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepo extends JpaRepository<UsuarioE, String> {
    Optional<UsuarioE> findByLogin(String login);
    Boolean existsByLogin(String login);
    List<UsuarioE> findByPersona_Codper(Integer codper);
}
