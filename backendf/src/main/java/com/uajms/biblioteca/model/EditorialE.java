package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Tabla EDITORIALES (editoriales de los textos). */
@Entity
@Table(name = "editoriales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EditorialE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code")
    private Integer code;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    // 1 = Activo, 0 = Anulado (baja logica)
    @Column(name = "estado", nullable = false)
    private Integer estado = 1;
}
