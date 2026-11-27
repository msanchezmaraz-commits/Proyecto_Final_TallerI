package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.ProcesoE;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcesoRepo extends JpaRepository<ProcesoE, Integer> {
}
