package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.PrestamoRequestDTO;
import com.uajms.biblioteca.dto.response.*;
import com.uajms.biblioteca.service.IPrestamoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** B-12 Gestion Prestamos de Ejemplares. */
@RestController
@RequestMapping("/api/biblioteca/prestamos")
public class PrestamoController {

    @Autowired
    private IPrestamoService service;

    /** [1] fecha inicio, [2] fecha fin, [3] estudiante, [4] estado (1 Activos / 0 Bajas / vacio Todos), [5] paginador (15). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<PrestamoResponseDTO>> listar(
            @RequestParam(required = false) String fechaIni,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(service.listar(fechaIni, fechaFin, estudiante, estado, page, size));
    }

    /** Prestamo completo con su detalle (comprobante de prestamo, icono V). */
    @GetMapping("/{codp}")
    public ResponseEntity<PrestamoResponseDTO> obtener(@PathVariable Integer codp) {
        return ResponseEntity.ok(service.obtener(codp));
    }

    /** [DETALLE DE PRESTAMO]: cod. inventario, titulo y estado (prestado / devuelto). */
    @GetMapping("/{codp}/detalle")
    public ResponseEntity<List<DetallePrestamoDTO>> detalle(@PathVariable Integer codp) {
        return ResponseEntity.ok(service.detalle(codp));
    }

    // B-12.1 Adicionar nuevo prestamo
    @PostMapping
    public ResponseEntity<PrestamoResponseDTO> crear(@Valid @RequestBody PrestamoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // B-12.2 Eliminar prestamo (baja logica)
    @DeleteMapping("/{codp}")
    public ResponseEntity<Void> anular(@PathVariable Integer codp) {
        service.anular(codp);
        return ResponseEntity.noContent().build();
    }

    // Combo "Seleccionar Estudiante"
    @GetMapping("/estudiantes")
    public ResponseEntity<List<EstudianteDTO>> estudiantes(@RequestParam(required = false) String filtro) {
        return ResponseEntity.ok(service.estudiantes(filtro));
    }

    // Combos de ejemplares LIBRES de cada fila del detalle
    @GetMapping("/libres")
    public ResponseEntity<List<LibreDTO>> libres(@RequestParam(required = false) String filtro) {
        return ResponseEntity.ok(service.ejemplaresLibres(filtro));
    }
}
