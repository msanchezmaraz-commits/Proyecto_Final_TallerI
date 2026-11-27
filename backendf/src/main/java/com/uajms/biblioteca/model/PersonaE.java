package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "personas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codper")
    private Integer codper;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1, nullable = false)
    private String genero; // F o M

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    @Column(name = "tipoper", length = 1, nullable = false)
    private String tipoper; // A = administrativo, P = publico

    @Column(name = "foto", length = 40)
    private String foto;

    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder(nombre);
        if (ap != null && !ap.isBlank()) sb.append(' ').append(ap);
        if (am != null && !am.isBlank()) sb.append(' ').append(am);
        return sb.toString();
    }
}
