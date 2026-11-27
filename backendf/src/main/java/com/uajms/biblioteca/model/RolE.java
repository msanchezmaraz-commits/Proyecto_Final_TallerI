package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codr")
    private Integer codr;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    // Un rol ve varios menus (tabla intermedia ROLME)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rolme",
        joinColumns = @JoinColumn(name = "codr", referencedColumnName = "codr"),
        inverseJoinColumns = @JoinColumn(name = "codm", referencedColumnName = "codm")
    )
    private Set<MenuE> menus = new HashSet<>();
}
