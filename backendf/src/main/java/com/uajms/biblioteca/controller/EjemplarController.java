package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EjemplarCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplarUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplarResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.IEjemplarService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** B-11 Gestion de Ejemplares (detalle de ejemplares del texto seleccionado). */
@RestController
@RequestMapping("/api/biblioteca/ejemplares")
public class EjemplarController {

    @Autowired
    private IEjemplarService service;

    /** Ejemplares de un texto: estado 1 = Activos, 0 = Bajas, vacio = todos. Paginador de 10. */
    @GetMapping
    public ResponseEntity<PageResponseDTO<EjemplarResponseDTO>> listar(
            @RequestParam Integer codt,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.listar(codt, estado, page, size));
    }

    // B-11.1 Adicionar
    @PostMapping
    public ResponseEntity<EjemplarResponseDTO> crear(@Valid @RequestBody EjemplarCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // B-11.2 Modificar (dato anterior = codinv de la URL, nuevo = body)
    @PutMapping("/{codinv}")
    public ResponseEntity<EjemplarResponseDTO> modificar(@PathVariable Integer codinv,
                                                         @Valid @RequestBody EjemplarUpdateDTO dto) {
        return ResponseEntity.ok(service.modificarInventario(codinv, dto));
    }

    // B-11.3 Eliminar (baja logica)
    @DeleteMapping("/{codinv}")
    public ResponseEntity<Void> anular(@PathVariable Integer codinv) {
        service.anular(codinv);
        return ResponseEntity.noContent().build();
    }

    // B-11.4 Habilitar
    @PutMapping("/{codinv}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codinv) {
        service.habilitar(codinv);
        return ResponseEntity.noContent().build();
    }
}
