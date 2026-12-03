package Repository;

import Model.Cita;
import Model.Tatuador;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Repositorio de tatuadores. Hereda el CRUD completo y agrega los dos
 * endpoints adicionales del proyecto.
 */
public class TatuadorRepository extends ApiCrudRepository<Tatuador> {

    /** @param api cliente HTTP compartido */
    public TatuadorRepository(ApiClient api) {
        super(api, "/tatuadores", Tatuador.class);
    }

    /**
     * Endpoint con filtro: GET /tatuadores/disponibles?fecha=AAAA-MM-DD&amp;hora=HH:MM
     * Devuelve los tatuadores SIN cita en ese bloque (ni una cita de todo el día en esa fecha).
     *
     * @param fecha fecha a consultar (AAAA-MM-DD)
     * @param hora  hora HH:MM, o null para buscar quién está libre todo ese día
     * @return tatuadores disponibles
     */
    public List<Tatuador> listarDisponibles(String fecha, String hora) {
        String ruta = rutaBase + "/disponibles?fecha=" + codificar(fecha);
        if (hora != null) {
            ruta += "&hora=" + codificar(hora);
        }
        return api.enviar("GET", ruta, null, api.tipoLista(Tatuador.class));
    }

    /**
     * Endpoint de relación: GET /tatuadores/{id}/citas
     *
     * @param tatuadorId id del tatuador
     * @return citas agendadas para ese tatuador
     */
    public List<Cita> listarCitas(int tatuadorId) {
        return api.enviar("GET", rutaBase + "/" + tatuadorId + "/citas", null, api.tipoLista(Cita.class));
    }

    /** Codifica un valor para usarlo dentro de la URL (ej. 10:30 -> 10%3A30). */
    private String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
