package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Tabla AREAS (areas donde pertenecen los libros). */
@Entity
@Table(name = "areas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    // 1 = Activo, 0 = Anulado (baja logica)
    @Column(name = "estado", nullable = false)
    private Integer estado = 1;
    
    @Column(name = "nivel", nullable = false)
    private Integer nivel = 1;
}
