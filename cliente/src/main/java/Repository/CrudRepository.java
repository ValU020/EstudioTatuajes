package Repository;

import java.util.List;

/**
 * Interfaz genérica con las 5 operaciones CRUD que debe tener todo repositorio.
 * Cada repositorio concreto la usa con su propio tipo (Tatuador, Cliente, Cita).
 *
 * @param <T> tipo de entidad que maneja el repositorio
 */
public interface CrudRepository<T> {

    /** @return todos los registros */
    List<T> listar();

    /**
     * @param id identificador a buscar
     * @return el registro encontrado
     */
    T buscarPorId(int id);

    /**
     * @param entidad datos del nuevo registro
     * @return el registro creado (ya con id)
     */
    T crear(T entidad);

    /**
     * @param id      identificador del registro a modificar
     * @param entidad nuevos datos
     * @return el registro actualizado
     */
    T actualizar(int id, T entidad);

    /** @param id identificador del registro a eliminar */
    void eliminar(int id);
}
