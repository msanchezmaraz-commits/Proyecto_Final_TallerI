package com.uajms.biblioteca.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uajms.biblioteca.model.MenuE;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuRepo extends JpaRepository<MenuE, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);

    // B-16: filtro por nombre + estado (-1 = todos)
    @Query("SELECT x FROM MenuE x WHERE (:filtro = '' OR LOWER(x.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))) "
         + "AND (:estado = -1 OR x.estado = :estado)")
    Page<MenuE> buscar(@Param("filtro") String filtro, @Param("estado") int estado, Pageable pageable);

}
