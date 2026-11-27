package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.PersonaE;
import com.uajms.biblioteca.repository.PersonaRepo;
import com.uajms.biblioteca.service.IFotoService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Set;

@Service
public class FotoServiceImpl implements IFotoService {

    private static final Logger log = LoggerFactory.getLogger(FotoServiceImpl.class);

    private static final String FOTO_DEFECTO = "default-user.svg";
    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    // Foto por defecto (silueta gris). Se escribe en la carpeta "fotos" si no existe el archivo.
    private static final String SVG_DEFECTO = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200" width="200" height="200">
              <rect width="200" height="200" fill="#cbd5e1"/>
              <circle cx="100" cy="78" r="38" fill="#f8fafc"/>
              <path d="M30 200c0-44 31-72 70-72s70 28 70 72z" fill="#f8fafc"/>
            </svg>
            """;

    @Value("${app.fotos.dir}")
    private String carpetaConfigurada;

    @Autowired
    private PersonaRepo personaRepo;

    private Path carpeta;

    @PostConstruct
    public void iniciar() {
        carpeta = Paths.get(carpetaConfigurada).toAbsolutePath().normalize();
        try {
            Files.createDirectories(carpeta);

            Path defecto = carpeta.resolve(FOTO_DEFECTO);
            if (!Files.exists(defecto)) {
                Files.writeString(defecto, SVG_DEFECTO, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo preparar la carpeta de fotos: " + carpeta, e);
        }
        log.info("Carpeta de fotos del backend: {}", carpeta);
    }

    @Override
    public Path rutaFoto(Integer codper) {
        Path foto = buscarArchivo(codper);
        return foto != null ? foto : carpeta.resolve(FOTO_DEFECTO);
    }

    @Override
    public String nombreFoto(Integer codper) {
        Path foto = buscarArchivo(codper);
        return foto != null ? foto.getFileName().toString() : null;
    }

    @Override
    public String tipoContenido(Path ruta) {
        String ext = extension(ruta.getFileName().toString());
        return switch (ext) {
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            case "svg" -> "image/svg+xml";
            default -> "application/octet-stream";
        };
    }

    @Override
    @Transactional
    public String guardar(Integer codper, MultipartFile archivo) {
        PersonaE persona = buscarPersona(codper);

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar una imagen");
        }
        if (archivo.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException("La imagen es demasiado grande (maximo 2 MB)");
        }

        String ext = extension(archivo.getOriginalFilename());
        String tipo = archivo.getContentType();
        if (!EXTENSIONES_PERMITIDAS.contains(ext) || tipo == null || !tipo.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen (jpg, png, webp o gif)");
        }

        // El nombre del archivo es el codigo de la persona: <codper>.<extension>
        String nombre = codper + "." + ext;

        try (InputStream entrada = archivo.getInputStream()) {
            borrarArchivos(codper);   // por si tenia una foto anterior con otra extension
            Files.copy(entrada, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la foto: " + e.getMessage());
        }

        persona.setFoto(nombre);
        personaRepo.save(persona);
        log.info("Foto guardada en {} (persona codper={})", carpeta.resolve(nombre), codper);
        return nombre;
    }

    @Override
    @Transactional
    public void eliminar(Integer codper) {
        PersonaE persona = buscarPersona(codper);
        borrarArchivos(codper);
        persona.setFoto(null);
        personaRepo.save(persona);
        log.info("Foto eliminada (persona codper={})", codper);
    }

    // ------------------------------------------------------------------

    private PersonaE buscarPersona(Integer codper) {
        return personaRepo.findById(codper)
                .orElseThrow(() -> new ResourceNotFoundException("Persona no encontrada: " + codper));
    }

    // Busca "<codper>.*" dentro de la carpeta (la extension puede ser png, webp, jpg...)
    private Path buscarArchivo(Integer codper) {
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta, codper + ".*")) {
            Iterator<Path> it = archivos.iterator();
            return it.hasNext() ? it.next() : null;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la carpeta de fotos: " + e.getMessage());
        }
    }

    private void borrarArchivos(Integer codper) {
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta, codper + ".*")) {
            for (Path archivo : archivos) {
                Files.deleteIfExists(archivo);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo borrar la foto: " + e.getMessage());
        }
    }

    private String extension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) return "";
        return nombreArchivo.substring(nombreArchivo.lastIndexOf('.') + 1).toLowerCase();
    }
}
