package Repository;

import Model.Cita;

/** Repositorio de citas. Todo su CRUD viene heredado de {@link ApiCrudRepository}. */
public class CitaRepository extends ApiCrudRepository<Cita> {

    /** @param api cliente HTTP compartido */
    public CitaRepository(ApiClient api) {
        super(api, "/citas", Cita.class);
    }
}
