import Controller.EstudioController;
import Repository.ApiClient;
import Repository.CitaRepository;
import Repository.ClienteRepository;
import Repository.TatuadorRepository;
import View.ConsolaView;

/**
 * Punto de entrada del cliente. Aquí se crean todas las piezas y se conectan
 * entre sí (inyección de dependencias manual). No tiene más lógica.
 */
public class Main {

    /**
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        ApiClient api = new ApiClient("http://127.0.0.1:8000"); // dirección de la API

        EstudioController controlador = new EstudioController(
                new ConsolaView(),
                new TatuadorRepository(api),
                new ClienteRepository(api),
                new CitaRepository(api));

        controlador.iniciar();
    }
}
