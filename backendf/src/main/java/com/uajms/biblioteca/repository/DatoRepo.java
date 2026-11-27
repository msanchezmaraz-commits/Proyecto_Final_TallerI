package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.DatoE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DatoRepo extends JpaRepository<DatoE, String> {
    Optional<DatoE> findByPersona_Codper(Integer codper);
}
