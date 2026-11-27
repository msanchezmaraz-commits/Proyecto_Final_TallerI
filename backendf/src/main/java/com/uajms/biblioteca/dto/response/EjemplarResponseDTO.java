package com.uajms.biblioteca.dto.response;

/** Pantalla B-11: disponible 1 = Libre, 0 = Ocupado (prestado). */
public record EjemplarResponseDTO(Integer codinv, Integer disponible, Integer estado, Integer codt,
                                  String perResp, String perAnula) {}
