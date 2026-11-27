package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "menus")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codm")
    private Integer codm;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    // Un menu tiene varios procesos/opciones (tabla intermedia MEPRO)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "mepro",
        joinColumns = @JoinColumn(name = "codm", referencedColumnName = "codm"),
        inverseJoinColumns = @JoinColumn(name = "codp", referencedColumnName = "codp")
    )
    private Set<ProcesoE> procesos = new HashSet<>();
}
