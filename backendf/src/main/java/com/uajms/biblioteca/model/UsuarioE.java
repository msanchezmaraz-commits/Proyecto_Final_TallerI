package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioE {

    @Id
    @Column(name = "login", length = 15)
    private String login;

    @Column(name = "passwd", length = 200, nullable = false)
    private String passwd;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false)
    private PersonaE persona;

    // Un usuario tiene varios roles (tabla intermedia ROLUSU)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "rolusu",
        joinColumns = @JoinColumn(name = "login", referencedColumnName = "login"),
        inverseJoinColumns = @JoinColumn(name = "codr", referencedColumnName = "codr")
    )
    private Set<RolE> roles = new HashSet<>();
}
