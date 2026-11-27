package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.AutorE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AutorRepo extends JpaRepository<AutorE, Integer> {

    /**
     * Filtro de la pantalla B-9: Nombre + Apellido Paterno + Apellido Materno.
     * Igual que PersonaRepo, los parametros NUNCA son null:
     *   filtro = "" (sin filtro), estado = -1 (todos; 1 = Activos, 0 = Bajas).
     */
    @Query("SELECT a FROM AutorE a WHERE "
         + "(:filtro = '' OR LOWER(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) "
         + "     LIKE LOWER(CONCAT('%', :filtro, '%'))) "
         + "AND (:estado = -1 OR a.estado = :estado)")
    Page<AutorE> buscar(@Param("filtro") String filtro,
                        @Param("estado") int estado,
                        Pageable pageable);
}
