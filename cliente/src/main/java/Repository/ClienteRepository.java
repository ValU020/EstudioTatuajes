package Repository;

import Model.Cliente;

/** Repositorio de clientes. Todo su CRUD viene heredado de {@link ApiCrudRepository}. */
public class ClienteRepository extends ApiCrudRepository<Cliente> {

    /** @param api cliente HTTP compartido */
    public ClienteRepository(ApiClient api) {
        super(api, "/clientes", Cliente.class);
    }
}
