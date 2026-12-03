package Repository;

import Model.Cita;
import Model.Tatuador;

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
     * Endpoint con filtro: GET /tatuadores?disponible=true
     *
     * @param disponible true para ver solo los disponibles, false para los no disponibles
     * @return lista filtrada de tatuadores
     */
    public List<Tatuador> listarPorDisponibilidad(boolean disponible) {
        return api.enviar("GET", rutaBase + "?disponible=" + disponible, null, api.tipoLista(Tatuador.class));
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
}
