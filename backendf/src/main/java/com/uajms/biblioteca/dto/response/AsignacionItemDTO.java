package com.uajms.biblioteca.dto.response;

/** Lista de la derecha de B-17 / B-18 / B-19 (proceso, menu o rol) con su check. */
public record AsignacionItemDTO(String id, String nombre, String extra, boolean asignado) {}
