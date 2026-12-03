package Repository;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente HTTP genérico. ES LA ÚNICA CLASE que sabe hablar HTTP y JSON:
 * envía peticiones a la API, convierte JSON a objetos y traduce los errores
 * de FastAPI (campo "detail") a {@link ApiException}.
 */
public class ApiClient {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * @param baseUrl dirección base de la API, ej. http://127.0.0.1:8000
     */
    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1) // Uvicorn falla con HTTP/2 en POST
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Envía una petición a la API y devuelve la respuesta ya convertida a objeto Java.
     *
     * @param metodo        GET, POST, PUT o DELETE
     * @param ruta          ruta relativa, ej. /tatuadores/1
     * @param cuerpo        objeto a enviar como JSON (null si no hay cuerpo)
     * @param tipoRespuesta tipo esperado (null si la respuesta no tiene cuerpo, como en DELETE)
     * @param <T>           tipo devuelto
     * @return el objeto deserializado, o null si no hay cuerpo
     * @throws ApiException si la API responde con error o no hay conexión
     */
    public <T> T enviar(String metodo, String ruta, Object cuerpo, JavaType tipoRespuesta) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + ruta))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json");

            if (cuerpo != null) {
                String json = mapper.writeValueAsString(cuerpo); // objeto -> JSON
                builder.header("Content-Type", "application/json")
                       .method(metodo, HttpRequest.BodyPublishers.ofString(json));
            } else {
                builder.method(metodo, HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<String> respuesta =
                    httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());

            // Cualquier código >= 400 es un error de la API
            if (respuesta.statusCode() >= 400) {
                throw new ApiException(respuesta.statusCode(),
                        extraerMensajeError(respuesta.body(), respuesta.statusCode()));
            }

            if (tipoRespuesta == null || respuesta.body() == null || respuesta.body().isBlank()) {
                return null;
            }
            return mapper.readValue(respuesta.body(), tipoRespuesta); // JSON -> objeto

        } catch (IOException e) {
            throw new ApiException(0, "No se pudo comunicar con la API. ¿Está encendida en http://127.0.0.1:8000?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "La petición fue interrumpida.");
        }
    }

    /**
     * @param clase clase del objeto
     * @return tipo Jackson para un objeto único (ej. Tatuador)
     */
    public JavaType tipo(Class<?> clase) {
        return mapper.getTypeFactory().constructType(clase);
    }

    /**
     * @param clase clase de los elementos
     * @return tipo Jackson para una lista (ej. List&lt;Tatuador&gt;)
     */
    public JavaType tipoLista(Class<?> clase) {
        return mapper.getTypeFactory().constructCollectionType(List.class, clase);
    }

    /**
     * Lee el campo "detail" que usa FastAPI para describir errores.
     * Puede ser un texto (404, 409) o una lista de errores de validación (422).
     */
    private String extraerMensajeError(String cuerpo, int status) {
        try {
            JsonNode detail = mapper.readTree(cuerpo).get("detail");
            if (detail == null) {
                return "Error HTTP " + status;
            }
            if (detail.isTextual()) {
                return detail.asText();
            }
            if (detail.isArray()) {
                List<String> mensajes = new ArrayList<>();
                for (JsonNode error : detail) {
                    JsonNode loc = error.get("loc");
                    String campo = (loc != null && loc.size() > 0) ? loc.get(loc.size() - 1).asText() : "dato";
                    // Pydantic antepone "Value error, " a los mensajes de nuestras validaciones: se quita
                    String msg = error.path("msg").asText().replaceFirst("^Value error, ", "");
                    mensajes.add(campo + ": " + msg);
                }
                return "Datos inválidos -> " + String.join("; ", mensajes);
            }
        } catch (IOException e) {
            // si el cuerpo no es JSON se usa el mensaje genérico
        }
        return "Error HTTP " + status;
    }
}
