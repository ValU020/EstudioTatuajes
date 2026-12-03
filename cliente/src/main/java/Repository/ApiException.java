package Repository;

/**
 * Excepción propia para errores de la API (404, 409, 422...) o de conexión.
 * Permite que el controlador muestre un mensaje limpio sin stack trace.
 */
public class ApiException extends RuntimeException {

    private final int statusCode;

    /**
     * @param statusCode código HTTP del error (0 si fue un fallo de conexión)
     * @param mensaje    mensaje legible para el usuario
     */
    public ApiException(int statusCode, String mensaje) {
        super(mensaje);
        this.statusCode = statusCode;
    }

    /** @return código HTTP asociado al error */
    public int getStatusCode() {
        return statusCode;
    }
}
