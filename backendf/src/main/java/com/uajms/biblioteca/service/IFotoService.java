package com.uajms.biblioteca.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

/**
 * Fotos de las personas. Cada foto es un archivo dentro de la carpeta "fotos" del backend
 * y se llama igual que el codigo de la persona (CODPER): 1.webp, 7.png, etc.
 */
public interface IFotoService {

    /** Ruta del archivo de la foto de la persona; si no tiene, la ruta de la foto por defecto. */
    Path rutaFoto(Integer codper);

    /** Nombre real del archivo de la foto en la carpeta del backend ("1.webp"), o null si no tiene foto. */
    String nombreFoto(Integer codper);

    /** Tipo de contenido (image/png, image/webp...) segun la extension del archivo. */
    String tipoContenido(Path ruta);

    /** Guarda (o reemplaza) la foto de la persona como "<codper>.<ext>" y actualiza PERSONAS.FOTO. */
    String guardar(Integer codper, MultipartFile archivo);

    /** Borra el archivo de la foto y deja PERSONAS.FOTO en null (vuelve a verse la foto por defecto). */
    void eliminar(Integer codper);
}
