package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Tabla TIPOS (tipo del texto: digital o impreso). */
@Entity
@Table(name = "tipos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codtipo")
    private Integer codtipo;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    // 1 = Activo, 0 = Anulado (baja logica)
    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    // 1 = este tipo requiere que se suba el libro digital ("Con Documento"), 0 = por defecto
    @Column(name = "sw", nullable = false)
    private Integer sw = 0;
}
