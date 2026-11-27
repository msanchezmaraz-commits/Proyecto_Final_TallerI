package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.PersonaE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonaRepo extends JpaRepository<PersonaE, Integer> {

    /**
     * Busca personas con filtros opcionales (pantalla B-4 "Gestion Usuarios").
     *
     * IMPORTANTE: los parametros NUNCA deben ser null. PostgreSQL + Hibernate envian un
     * null como tipo "bytea" y la funcion LOWER() falla ("no existe la funcion lower(bytea)").
     * Por eso se usan valores centinela:
     *   - filtro  : "" (cadena vacia) = sin filtro de texto
     *   - estado  : -1 = todos (1 = Activos, 0 = Bajas)
     *   - tipoper : "" = todos ('A' = Administrativos, 'P' = Publico)
     */
    @Query("SELECT p FROM PersonaE p WHERE "
         + "(:filtro = '' OR LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''))) "
         + "     LIKE LOWER(CONCAT('%', :filtro, '%'))) "
         + "AND (:estado = -1 OR p.estado = :estado) "
         + "AND (:tipoper = '' OR p.tipoper = :tipoper)")
    Page<PersonaE> buscar(@Param("filtro") String filtro,
                           @Param("estado") int estado,
                           @Param("tipoper") String tipoper,
                           Pageable pageable);
}
