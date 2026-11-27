package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TipoE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TipoRepo extends JpaRepository<TipoE, Integer> {

    /**
     * Busca con filtros opcionales. Igual que PersonaRepo: los parametros NUNCA son null
     * (PostgreSQL + Hibernate fallan con LOWER(bytea)); se usan valores centinela:
     *   filtro = "" (sin filtro de texto), estado = -1 (todos; 1 = Activos, 0 = Bajas).
     */
    @Query("SELECT x FROM TipoE x WHERE "
         + "(:filtro = '' OR LOWER(x.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))) "
         + "AND (:estado = -1 OR x.estado = :estado)")
    Page<TipoE> buscar(@Param("filtro") String filtro,
                       @Param("estado") int estado,
                       Pageable pageable);

    Optional<TipoE> findFirstByNombreIgnoreCase(String nombre);
}
