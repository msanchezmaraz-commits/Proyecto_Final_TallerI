package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.response.ComboDTO;
import com.uajms.biblioteca.service.IComboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ComboServiceImpl implements IComboService {

    @Autowired
    private JdbcTemplate jdbc;

    private static final RowMapper<ComboDTO> MAPPER = (rs, n) -> new ComboDTO(
            rs.getInt("id"), rs.getString("nombre"), rs.getObject("sw") == null ? null : rs.getInt("sw"));

    @Override
    @Transactional(readOnly = true)
    public List<ComboDTO> areas() {
        return jdbc.query("SELECT coda AS id, nombre, NULL AS sw FROM areas WHERE estado = 1 ORDER BY nombre", MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComboDTO> editoriales() {
        return jdbc.query("SELECT code AS id, nombre, NULL AS sw FROM editoriales WHERE estado = 1 ORDER BY nombre", MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComboDTO> tipos(boolean soloDigitales) {
        String sql = "SELECT codtipo AS id, nombre, sw FROM tipos WHERE estado = 1"
                + (soloDigitales ? " AND sw = 1" : "") + " ORDER BY codtipo";
        return jdbc.query(sql, MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComboDTO> autores() {
        return jdbc.query("SELECT coda AS id, TRIM(CONCAT(nombre, ' ', COALESCE(ap, ''), ' ', COALESCE(am, ''))) AS nombre, "
                + "NULL AS sw FROM autores WHERE estado = 1 ORDER BY ap, nombre", MAPPER);
    }
}
