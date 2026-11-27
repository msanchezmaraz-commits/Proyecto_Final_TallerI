package com.uajms.biblioteca.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Datos del usuario conectado (el que mando el token JWT). */
public final class SesionUtil {

    private SesionUtil() {}

    /** Login del usuario conectado (ej: "admin"). */
    public static String loginActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("No hay un usuario conectado");
        }
        return auth.getName();
    }
}
