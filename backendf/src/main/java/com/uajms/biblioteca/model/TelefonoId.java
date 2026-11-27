package com.uajms.biblioteca.model;

import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta de TELEFONOS: (CODPER, NUMERO). */
public class TelefonoId implements Serializable {

    private Integer persona;
    private String numero;

    public TelefonoId() {}

    public TelefonoId(Integer persona, String numero) {
        this.persona = persona;
        this.numero = numero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TelefonoId)) return false;
        TelefonoId that = (TelefonoId) o;
        return Objects.equals(persona, that.persona) && Objects.equals(numero, that.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(persona, numero);
    }
}
