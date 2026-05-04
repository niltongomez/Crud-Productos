package com.example.Sistema_de_venta.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Service
public class ReniecService {

    private static final Logger logger = LoggerFactory.getLogger(ReniecService.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${app.reniec.api.token}")
    private String apiToken;

    public ReniecService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Consulta los datos de una persona en RENIEC por su DNI
     * @param dni Número de DNI de 8 dígitos
     * @return Map con los datos del ciudadano o null si no se encuentra
     */
    public Map<String, String> consultarDni(String dni) {
        try {
            // Validar formato de DNI
            if (dni == null || !dni.matches("\\d{8}")) {
                logger.warn("❌ DNI inválido: debe tener 8 dígitos numéricos. DNI recibido: {}", dni);
                return null;
            }
            
            // API de json.pe (usa POST, no GET)
            String url = "https://api.json.pe/api/v1/dni";
            
            // Logar inicio de consulta
            logger.info("📞 === INICIANDO CONSULTA A RENIEC ===");
            logger.info("🔍 DNI solicitado: {}", dni);
            logger.info("🌐 URL: {}", url);
            logger.info("🔐 Token configurado: {}", apiToken != null ? "SÍ (primeros 10 caracteres: " + apiToken.substring(0, Math.min(10, apiToken.length())) + "...)" : "NO CONFIGURADO");
            
            // Validar que el token está configurado
            if (apiToken == null || apiToken.trim().isEmpty()) {
                logger.error("❌ ERROR CRÍTICO: Token de RENIEC no está configurado en application.properties");
                return null;
            }
            
            // Configurar headers con el token de autorización
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(apiToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            logger.debug("📋 Headers configurados: Authorization y Content-Type");
            
            // JSON que se enviará en el body
            String body = "{\"dni\":\"" + dni + "\"}";
            logger.debug("📦 Body de la petición: {}", body);
            
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            
            // Hacer la petición POST con el DNI en el body
            logger.info("🚀 Enviando petición POST a RENIEC...");
            ResponseEntity<String> response = restTemplate.exchange(
                url, 
                HttpMethod.POST, 
                entity, 
                String.class
            );
            
            logger.info("✅ Respuesta recibida - Status Code: {}", response.getStatusCode());
            logger.debug("📄 Response Headers: {}", response.getHeaders());
            logger.debug("📝 Response Body: {}", response.getBody());
            
            if (response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                logger.debug("✅ JSON parseado correctamente");
                
                // json.pe devuelve: {"success":true, "message":"...", "data":{...}}
                if (root.has("success")) {
                    boolean success = root.get("success").asBoolean();
                    logger.info("📊 Campo 'success': {}", success);
                }
                
                if (root.has("data") && root.get("data") != null && !root.get("data").isNull()) {
                    JsonNode data = root.get("data");
                    
                    Map<String, String> datos = new HashMap<>();
                    datos.put("dni", dni);
                    datos.put("nombres", data.get("nombres").asText());
                    datos.put("apellidoPaterno", data.get("apellidoPaterno").asText());
                    datos.put("apellidoMaterno", data.get("apellidoMaterno").asText());
                    datos.put("nombreCompleto", data.get("nombres").asText() + " " + 
                              data.get("apellidoPaterno").asText() + " " + 
                              data.get("apellidoMaterno").asText());
                    
                    logger.info("✅ ¡ÉXITO! Datos encontrados para DNI {}: {}", dni, datos.get("nombreCompleto"));
                    logger.info("📋 === FIN CONSULTA EXITOSA ===\n");
                    return datos;
                } else {
                    logger.warn("⚠️ La API no devolvió datos en el campo 'data'");
                    if (root.has("message")) {
                        logger.warn("📄 Mensaje de la API: {}", root.get("message").asText());
                    }
                    logger.info("📋 === FIN CONSULTA SIN DATOS ===\n");
                }
            }
            
        } catch (HttpClientErrorException e) {
            logger.error("❌ ERROR HTTP {}: {}", e.getStatusCode(), e.getMessage());
            logger.error("📋 Status Code Razón: {}", e.getStatusCode().toString());
            logger.error("📝 Response Body: {}", e.getResponseBodyAsString());
            
            // Casos específicos
            if (e.getStatusCode().value() == 401) {
                logger.error("🔒 ERROR 401 UNAUTHORIZED - El token no es válido o ha expirado");
                logger.error("   ⚠️  Verifica que el token en application.properties sea correcto");
                logger.error("   ⚠️  Token actual (primeros caracteres): {}", 
                    apiToken != null ? apiToken.substring(0, Math.min(20, apiToken.length())) + "..." : "NULL");
            } else if (e.getStatusCode().value() == 400) {
                logger.error("❌ ERROR 400 BAD REQUEST - La petición está malformada");
                logger.error("   ⚠️  Verifica el formato del DNI y la estructura del JSON");
            } else if (e.getStatusCode().value() == 404) {
                logger.error("❌ ERROR 404 NOT FOUND - La URL de la API no es correcta");
            } else if (e.getStatusCode().value() == 429) {
                logger.error("⏱️ ERROR 429 TOO MANY REQUESTS - Demasiadas peticiones. Espera unos momentos");
            }
            
            logger.info("📋 === FIN CONSULTA CON ERROR ===\n");
            
        } catch (Exception e) {
            logger.error("❌ ERROR INESPERADO: {}", e.getMessage());
            logger.error("⚠️  Tipo de excepción: {}", e.getClass().getName());
            logger.debug("Stack trace completo:", e);
            logger.info("📋 === FIN CONSULTA CON EXCEPCIÓN ===\n");
        }
        
        return null;
    }
}
