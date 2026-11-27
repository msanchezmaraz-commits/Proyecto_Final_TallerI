package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.DevolucionRequestDTO;
import com.uajms.biblioteca.dto.response.DetalleDevolucionDTO;
import com.uajms.biblioteca.dto.response.DevolucionResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PrestamoResponseDTO;
import com.uajms.biblioteca.service.IDevolucionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** B-13 Gestion Devoluciones y B-14 Anulacion de Devoluciones. */
@RestController
@RequestMapping("/api/biblioteca/devoluciones")
public class DevolucionController {

    @Autowired
    private IDevolucionService service;

    /** B-13: prestamos (situacion P = Prestados, D = Devueltos). [5] nro = numero de prestamo o de inventario. */
    @GetMapping("/prestamos")
    public ResponseEntity<PageResponseDTO<PrestamoResponseDTO>> prestamos(
            @RequestParam(required = false) String fechaIni,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(required = false) String nro,
            @RequestParam(defaultValue = "P") String situacion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(service.listarPrestamos(fechaIni, fechaFin, estudiante, nro, situacion, page, size));
    }

    /** B-13: boton [Guardar Devolucion] (tablas MDEVOL, DDEVOL y estado de DPRESTAMO). */
    @PostMapping
    public ResponseEntity<Map<String, Integer>> registrar(@Valid @RequestBody DevolucionRequestDTO dto) {
        Integer codd = service.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("codd", codd));
    }

    /** B-14: devoluciones registradas (estado 1 Activos / 0 Bajas / vacio Todos). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<DevolucionResponseDTO>> listar(
            @RequestParam(required = false) String fechaIni,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(service.listarDevoluciones(fechaIni, fechaFin, estudiante, estado, page, size));
    }

    @GetMapping("/{codd}/detalle")
    public ResponseEntity<List<DetalleDevolucionDTO>> detalle(@PathVariable Integer codd) {
        return ResponseEntity.ok(service.detalle(codd));
    }

    /** B-14: elimina la devolucion y revierte los ejemplares a prestados. */
    @DeleteMapping("/{codd}")
    public ResponseEntity<Void> anular(@PathVariable Integer codd) {
        service.anular(codd);
        return ResponseEntity.noContent().build();
    }
}
