package Controller;

import Repository.ApiException;
import Repository.CitaRepository;
import Repository.ClienteRepository;
import Repository.CrudRepository;
import Repository.TatuadorRepository;
import View.ConsolaView;

import java.util.function.Supplier;

/**
 * CONTROLADOR: coordina el flujo del programa.
 * Recibe las opciones desde la Vista, llama a los Repositorios y le devuelve
 * los resultados a la Vista. Las dependencias llegan por el constructor.
 */
public class EstudioController {

    private final ConsolaView vista;
    private final TatuadorRepository tatuadorRepo;
    private final ClienteRepository clienteRepo;
    private final CitaRepository citaRepo;

    /**
     * @param vista        vista de consola
     * @param tatuadorRepo repositorio de tatuadores
     * @param clienteRepo  repositorio de clientes
     * @param citaRepo     repositorio de citas
     */
    public EstudioController(ConsolaView vista, TatuadorRepository tatuadorRepo,
                             ClienteRepository clienteRepo, CitaRepository citaRepo) {
        this.vista = vista;
        this.tatuadorRepo = tatuadorRepo;
        this.clienteRepo = clienteRepo;
        this.citaRepo = citaRepo;
    }

    /**
     * Bucle principal del programa. El try-catch está DENTRO del bucle, así un error
     * de la API (404, 409, 422...) se muestra y el programa continúa funcionando.
     */
    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            try {
                switch (vista.mostrarMenuPrincipal()) {
                    case 1 -> gestionarCrud("Tatuadores", tatuadorRepo, vista::pedirDatosTatuador);
                    case 2 -> gestionarCrud("Clientes", clienteRepo, vista::pedirDatosCliente);
                    case 3 -> gestionarCrud("Citas", citaRepo, vista::pedirDatosCita);
                    case 4 -> verCitasDeTatuador();
                    case 5 -> verTatuadoresPorDisponibilidad();
                    case 0 -> salir = true;
                    default -> vista.mostrarError("Opción no válida.");
                }
            } catch (ApiException e) {
                vista.mostrarError(e.getMessage());
            }
        }
        vista.mostrarMensaje("¡Hasta pronto!");
    }

    /**
     * Submenú CRUD GENÉRICO: sirve para tatuadores, clientes y citas porque trabaja
     * con la interfaz CrudRepository (polimorfismo).
     *
     * @param nombre     nombre de la entidad para mostrar en los menús
     * @param repo       repositorio que ejecuta las operaciones
     * @param formulario función de la vista que pide los datos de una entidad nueva
     * @param <T>        tipo de entidad
     */
    private <T> void gestionarCrud(String nombre, CrudRepository<T> repo, Supplier<T> formulario) {
        boolean volver = false;
        while (!volver) {
            try {
                switch (vista.mostrarMenuCrud(nombre)) {
                    case 1 -> vista.mostrarLista(repo.listar());
                    case 2 -> vista.mostrarElemento(repo.buscarPorId(vista.leerEntero("Id: ")));
                    case 3 -> {
                        T creado = repo.crear(formulario.get());
                        vista.mostrarMensaje("✔ Creado correctamente:");
                        vista.mostrarElemento(creado);
                    }
                    case 4 -> {
                        int id = vista.leerEntero("Id a actualizar: ");
                        repo.buscarPorId(id); // si no existe lanza 404 antes de pedir los datos
                        T actualizado = repo.actualizar(id, formulario.get());
                        vista.mostrarMensaje("✔ Actualizado correctamente:");
                        vista.mostrarElemento(actualizado);
                    }
                    case 5 -> {
                        repo.eliminar(vista.leerEntero("Id a eliminar: "));
                        vista.mostrarMensaje("✔ Eliminado correctamente.");
                    }
                    case 0 -> volver = true;
                    default -> vista.mostrarError("Opción no válida.");
                }
            } catch (ApiException e) {
                vista.mostrarError(e.getMessage()); // se queda en el submenú
            }
        }
    }

    /** Endpoint de relación: muestra las citas de un tatuador (GET /tatuadores/{id}/citas). */
    private void verCitasDeTatuador() {
        int id = vista.leerEntero("Id del tatuador: ");
        vista.mostrarLista(tatuadorRepo.listarCitas(id));
    }

    /** Endpoint con filtro: lista tatuadores según disponibilidad (GET /tatuadores?disponible=...). */
    private void verTatuadoresPorDisponibilidad() {
        boolean disponible = vista.leerSiNo("¿Ver solo los tatuadores DISPONIBLES?");
        vista.mostrarLista(tatuadorRepo.listarPorDisponibilidad(disponible));
    }
}
