package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Tabla TELEFONOS: PK compuesta (CODPER, NUMERO) segun el modelo conceptual del PDF. */
@Entity
@Table(name = "telefonos")
@IdClass(TelefonoId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelefonoE {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false)
    private PersonaE persona;

    @Id
    @Column(name = "numero", length = 20)
    private String numero;
}
