package com.example.Sistema_de_venta.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.path}")
    private String uploadPath;

    /**
     * Guarda un archivo de imagen y retorna el nombre del archivo guardado
     */
    public String guardarImagen(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return null;
        }

        // Crear el directorio si no existe
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
            System.out.println("📁 Directorio creado: " + uploadDir.toAbsolutePath());
        }

        // Generar nombre único para el archivo
        String nombreOriginal = file.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
        }
        String nombreArchivo = UUID.randomUUID().toString() + extension;

        // Guardar el archivo
        Path destinoArchivo = uploadDir.resolve(nombreArchivo);
        Files.copy(file.getInputStream(), destinoArchivo, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("✅ Imagen guardada: " + destinoArchivo.toAbsolutePath());
        System.out.println("📝 Nombre a guardar en BD: " + nombreArchivo);
        
        return nombreArchivo;
    }

    /**
     * Elimina un archivo de imagen
     */
    public void eliminarImagen(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) {
            return;
        }

        try {
            Path archivoPath = Paths.get(uploadPath).resolve(nombreArchivo);
            Files.deleteIfExists(archivoPath);
        } catch (IOException e) {
            // Log del error pero no interrumpir el flujo
            System.err.println("Error al eliminar imagen: " + e.getMessage());
        }
    }
}
