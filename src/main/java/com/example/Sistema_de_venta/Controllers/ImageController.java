package com.example.Sistema_de_venta.Controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CONTROLADOR PARA SERVIR IMÁGENES
 * =================================
 * 
 * Este controlador sirve las imágenes de productos almacenadas en el servidor.
 * Maneja la ruta /uploads/** y devuelve los archivos de imagen.
 */
@Controller
public class ImageController {

    @Value("${app.upload.path}")
    private String uploadPath;

    /**
     * Sirve una imagen desde la carpeta de uploads/productos
     * 
     * @param filename Nombre del archivo de imagen
     * @return ResponseEntity con la imagen
     */
    @GetMapping("/uploads/productos/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> servirImagen(@PathVariable String filename) {
        try {
            // Construir la ruta al archivo
            Path filePath = Paths.get(uploadPath).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                // Determinar el tipo de contenido
                String contentType = determinarContentType(filename);
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                System.err.println("❌ Imagen no encontrada: " + filePath.toAbsolutePath());
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("❌ Error al cargar imagen: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Endpoint adicional para servir imágenes con ruta genérica
     * Maneja rutas como /uploads/{filename}
     */
    @GetMapping("/uploads/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> servirImagenGenerica(@PathVariable String filename) {
        try {
            // Buscar primero en la carpeta de productos
            Path filePath = Paths.get(uploadPath).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = determinarContentType(filename);
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("❌ Error al cargar imagen genérica: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Determina el tipo MIME según la extensión del archivo
     */
    private String determinarContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            case "svg":
                return "image/svg+xml";
            default:
                return "application/octet-stream";
        }
    }
}
