package com.uajms.biblioteca.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uajms.biblioteca.model.RolE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepo extends JpaRepository<RolE, Integer> {
    Optional<RolE> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);

    // B-15: filtro por nombre + estado (-1 = todos). Los parametros nunca son null (ver AreaRepo)
    @Query("SELECT x FROM RolE x WHERE (:filtro = '' OR LOWER(x.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))) "
         + "AND (:estado = -1 OR x.estado = :estado)")
    Page<RolE> buscar(@Param("filtro") String filtro, @Param("estado") int estado, Pageable pageable);

}
