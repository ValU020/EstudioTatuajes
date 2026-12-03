package Repository;

import java.util.List;

/**
 * Implementación genérica del CRUD usando la API REST.
 * Se escribe UNA sola vez y la heredan los tres repositorios concretos
 * (herencia + polimorfismo).
 *
 * @param <T> tipo de entidad
 */
public abstract class ApiCrudRepository<T> implements CrudRepository<T> {

    /** Cliente HTTP compartido. */
    protected final ApiClient api;
    /** Ruta base del recurso, ej. /tatuadores. */
    protected final String rutaBase;
    /** Clase de la entidad, necesaria para que Jackson sepa qué crear. */
    protected final Class<T> clase;

    /**
     * @param api      cliente HTTP
     * @param rutaBase ruta del recurso en la API
     * @param clase    clase de la entidad
     */
    protected ApiCrudRepository(ApiClient api, String rutaBase, Class<T> clase) {
        this.api = api;
        this.rutaBase = rutaBase;
        this.clase = clase;
    }

    /** GET /recurso */
    @Override
    public List<T> listar() {
        return api.enviar("GET", rutaBase, null, api.tipoLista(clase));
    }

    /** GET /recurso/{id} */
    @Override
    public T buscarPorId(int id) {
        return api.enviar("GET", rutaBase + "/" + id, null, api.tipo(clase));
    }

    /** POST /recurso */
    @Override
    public T crear(T entidad) {
        return api.enviar("POST", rutaBase, entidad, api.tipo(clase));
    }

    /** PUT /recurso/{id} */
    @Override
    public T actualizar(int id, T entidad) {
        return api.enviar("PUT", rutaBase + "/" + id, entidad, api.tipo(clase));
    }

    /** DELETE /recurso/{id} */
    @Override
    public void eliminar(int id) {
        api.enviar("DELETE", rutaBase + "/" + id, null, null);
    }
}
