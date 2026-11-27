package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.response.MovilLibroDTO;
import com.uajms.biblioteca.dto.response.MovilPrestamoDTO;
import com.uajms.biblioteca.service.IMovilService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Modulo de la aplicacion movil (Ionic): los prestamos del usuario que inicio sesion. */
@Service
public class MovilServiceImpl implements IMovilService {

    @Autowired
    private JdbcTemplate jdbc;

    @Override
    @Transactional(readOnly = true)
    public List<MovilPrestamoDTO> misPrestamos(String login) {
        // La cedula del usuario (DATOS) une al usuario con los prestamos (MPRESTAMO.CI)
        List<String> cis = jdbc.queryForList(
                "SELECT d.ci FROM usuarios u JOIN datos d ON d.codper = u.codper WHERE u.login = ?", String.class, login);
        if (cis.isEmpty()) {
            return List.of();
        }

        List<Object[]> cabeceras = jdbc.query(
                "SELECT codp, fecha, fini, ffin, tipopres FROM mprestamo WHERE ci = ? AND estado = 1 ORDER BY codp DESC",
                (rs, n) -> new Object[]{rs.getInt("codp"), PaginacionJdbc.leerFecha(rs, "fecha"),
                        PaginacionJdbc.leerFecha(rs, "fini"), PaginacionJdbc.leerFecha(rs, "ffin"), rs.getInt("tipopres")},
                cis.get(0));

        List<MovilPrestamoDTO> resultado = new ArrayList<>();
        for (Object[] c : cabeceras) {
            Integer codp = (Integer) c[0];
            List<MovilLibroDTO> libros = jdbc.query(
                    "SELECT d.codinv, t.titulo, d.estado FROM dprestamo d JOIN ejemplares e ON e.codinv = d.codinv "
                  + "JOIN textos t ON t.codt = e.codt WHERE d.codp = ? ORDER BY d.codinv",
                    (rs, n) -> new MovilLibroDTO(rs.getInt("codinv"), rs.getString("titulo"), rs.getInt("estado") == 0), codp);

            boolean pendiente = libros.stream().anyMatch(l -> !l.devuelto());
            resultado.add(new MovilPrestamoDTO(codp, (String) c[1], (String) c[2], (String) c[3],
                    ((Integer) c[4]) == 1 ? "Domicilio" : "En sala", pendiente ? "Prestado" : "Devuelto", libros));
        }
        return resultado;
    }
}
