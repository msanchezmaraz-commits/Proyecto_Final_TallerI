package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "procesos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codp")
    private Integer codp;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "enlace", length = 60, nullable = false)
    private String enlace;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;
}
