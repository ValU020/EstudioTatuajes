package Controller;

import Model.Cita;
import Model.Tatuador;
import Repository.ApiException;
import Repository.CitaRepository;
import Repository.ClienteRepository;
import Repository.CrudRepository;
import Repository.TatuadorRepository;
import View.ConsolaView;

import java.util.List;
import java.util.function.Supplier;

/**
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
                    case 3 -> gestionarCitas();
                    case 4 -> verCitasDeTatuador();
                    case 5 -> verTatuadoresDisponibles();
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
     * con la interfaz CrudRepository 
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
                        vista.mostrarMensaje("Creado correctamente:");
                        vista.mostrarElemento(creado);
                    }
                    case 4 -> {
                        int id = vista.leerEntero("Id a actualizar: ");
                        repo.buscarPorId(id); // si no existe lanza 404 antes de pedir los datos
                        T actualizado = repo.actualizar(id, formulario.get());
                        vista.mostrarMensaje("Actualizado correctamente:");
                        vista.mostrarElemento(actualizado);
                    }
                    case 5 -> {
                        repo.eliminar(vista.leerEntero("Id a eliminar: "));
                        vista.mostrarMensaje("Eliminado correctamente.");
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

    /**
     * Endpoint con filtro: lista los tatuadores libres en una fecha y hora
     * (GET /tatuadores/disponibles?fecha=...&hora=...). Sin hora = libres todo el día.
     */
    private void verTatuadoresDisponibles() {
        String fecha = vista.leerFechaFutura("Fecha (AAAA-MM-DD): ");
        String hora = vista.leerHoraOpcional("Hora (HH:MM, o Enter / N/A para todo el día): ");
        vista.mostrarLista(tatuadorRepo.listarDisponibles(fecha, hora));
    }


    /**
     * Submenú de citas: agendar, consultar, reagendar y cancelar. Igual que el CRUD genérico,
     * el try-catch está dentro del bucle para que un error de la API no cierre el programa.
     */
    private void gestionarCitas() {
        boolean volver = false;
        while (!volver) {
            try {
                switch (vista.mostrarMenuCitas()) {
                    case 1 -> agendarCita();
                    case 2 -> consultarCitas();
                    case 3 -> reagendarCita();
                    case 4 -> cancelarCita();
                    case 0 -> volver = true;
                    default -> vista.mostrarError("Opción no válida.");
                }
            } catch (ApiException e) {
                vista.mostrarError(e.getMessage()); // se queda en el submenú
            }
        }
    }

    /**
     * Agendar: primero fecha y hora, luego se consultan los tatuadores libres en ese bloque
     * y solo ellos se ofrecen. (Si aun así otro usuario lo ocupa, la API responde 409.)
     */
    private void agendarCita() {
        String fecha = vista.leerFechaFutura("Fecha (AAAA-MM-DD): ");
        String hora = vista.leerHoraOpcional("Hora (HH:MM, o Enter / N/A para todo el día): ");

        List<Tatuador> libres = tatuadorRepo.listarDisponibles(fecha, hora);
        if (libres.isEmpty()) {
            vista.mostrarMensaje("No hay tatuadores disponibles en ese horario. Prueba con otra fecha u hora.");
            return;
        }

        int tatuadorId = vista.elegirTatuador(libres);
        int clienteId = vista.leerEntero("Id del cliente: ");
        clienteRepo.buscarPorId(clienteId); // si no existe lanza 404 antes de pedir más datos

        Cita creada = citaRepo.crear(vista.pedirDatosCita(fecha, hora, tatuadorId, clienteId));
        vista.mostrarMensaje("Cita agendada correctamente:");
        vista.mostrarElemento(creada);
    }

    /** Consultar: con un id muestra esa cita; con Enter lista todas (con su estado calculado). */
    private void consultarCitas() {
        Integer id = vista.leerEnteroOpcional("Id de la cita (Enter para ver todas): ");
        if (id == null) {
            vista.mostrarLista(citaRepo.listar());
        } else {
            vista.mostrarElemento(citaRepo.buscarPorId(id));
        }
    }

    /** Reagendar / modificar: cambia fecha, hora, zona o tamaño (PUT). La API revisa que el tatuador siga libre. */
    private void reagendarCita() {
        int id = vista.leerEntero("Id de la cita a reagendar/modificar: ");
        Cita actual = citaRepo.buscarPorId(id); // si no existe lanza 404 antes de pedir los datos
        vista.mostrarElemento(actual);

        Cita actualizada = citaRepo.actualizar(id, vista.pedirCambiosCita(actual));
        vista.mostrarMensaje("Cita actualizada correctamente:");
        vista.mostrarElemento(actualizada);
    }

    /** Cancelar: pide confirmación y ejecuta DELETE /citas/{id}; la cita desaparece del sistema. */
    private void cancelarCita() {
        int id = vista.leerEntero("Id de la cita a cancelar: ");
        vista.mostrarElemento(citaRepo.buscarPorId(id));
        if (vista.leerSiNo("¿Seguro que deseas cancelar esta cita?")) {
            citaRepo.eliminar(id);
            vista.mostrarMensaje("Cita cancelada y eliminada del sistema.");
        } else {
            vista.mostrarMensaje("No se canceló la cita.");
        }
    }
}
