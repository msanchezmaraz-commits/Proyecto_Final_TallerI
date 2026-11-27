package com.uajms.biblioteca.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Los scripts SQL dejan un password de relleno (no es un hash BCrypt valido). Al arrancar,
 * si encuentra ese relleno, lo reemplaza por el BCrypt real de la clave de prueba:
 *   admin / admin123      alumno / alumno123
 * Si ya cambiaste la clave (hash real), no la toca.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        reparar("admin", "admin123");
        reparar("alumno", "alumno123");
    }

    private void reparar(String login, String clave) {
        try {
            List<String> actual = jdbc.queryForList("SELECT passwd FROM usuarios WHERE login = ?", String.class, login);
            if (!actual.isEmpty() && actual.get(0) != null && actual.get(0).contains("CHANGE_THIS")) {
                jdbc.update("UPDATE usuarios SET passwd = ? WHERE login = ?", passwordEncoder.encode(clave), login);
                System.out.println(">> Password de prueba listo para el usuario: " + login);
            }
        } catch (Exception e) {
            System.out.println(">> No se pudo preparar el password de '" + login + "': " + e.getMessage());
        }
    }
}
