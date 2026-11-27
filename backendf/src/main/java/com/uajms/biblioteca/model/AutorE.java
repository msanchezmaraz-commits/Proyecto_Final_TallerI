package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Tabla AUTORES (autores de los textos). */
@Entity
@Table(name = "autores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutorE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    // F = Femenino, M = Masculino (en AUTORES el genero puede quedar vacio)
    @Column(name = "genero", length = 1)
    private String genero;

    // 1 = Activo, 0 = Anulado (baja logica)
    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    /** "Apellidos y Nombres", tal como se muestra en la lista (B-9). */
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();
        if (ap != null && !ap.isBlank()) sb.append(ap.trim()).append(' ');
        if (am != null && !am.isBlank()) sb.append(am.trim()).append(' ');
        sb.append(nombre != null ? nombre.trim() : "");
        return sb.toString().trim();
    }
}
