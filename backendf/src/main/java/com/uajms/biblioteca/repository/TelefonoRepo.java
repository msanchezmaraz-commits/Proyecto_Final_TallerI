package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TelefonoE;
import com.uajms.biblioteca.model.TelefonoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelefonoRepo extends JpaRepository<TelefonoE, TelefonoId> {
    List<TelefonoE> findByPersona_Codper(Integer codper);
    void deleteByPersona_Codper(Integer codper);
}
