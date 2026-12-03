package Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa un cliente del estudio (espejo del modelo Cliente de la API).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Cliente {

    private Integer id;
    private String nombre;
    private String telefono;
    private String correo;

    @JsonProperty("mayor_edad") // en JSON se llama mayor_edad
    private boolean mayorEdad;

    /** Constructor vacío (obligatorio para Jackson). */
    public Cliente() {
    }

    /**
     * Constructor para crear un cliente nuevo (sin id).
     *
     * @param nombre    nombre completo
     * @param telefono  número de contacto
     * @param correo    correo electrónico
     * @param mayorEdad true si el cliente es mayor de edad
     */
    public Cliente(String nombre, String telefono, String correo, boolean mayorEdad) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.mayorEdad = mayorEdad;
    }

    /** @return id asignado por la API */
    public Integer getId() { return id; }

    /** @param id identificador del cliente */
    public void setId(Integer id) { this.id = id; }

    /** @return nombre del cliente */
    public String getNombre() { return nombre; }

    /** @param nombre nombre del cliente */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** @return teléfono del cliente */
    public String getTelefono() { return telefono; }

    /** @param telefono teléfono del cliente */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** @return correo del cliente */
    public String getCorreo() { return correo; }

    /** @param correo correo del cliente */
    public void setCorreo(String correo) { this.correo = correo; }

    /** @return true si es mayor de edad */
    public boolean isMayorEdad() { return mayorEdad; }

    /** @param mayorEdad indica si es mayor de edad */
    public void setMayorEdad(boolean mayorEdad) { this.mayorEdad = mayorEdad; }

    /** @return texto legible para mostrar en consola */
    @Override
    public String toString() {
        return String.format("[%d] %s | Tel: %s | %s | %s",
                id, nombre, telefono, correo, mayorEdad ? "Mayor de edad" : "Menor de edad");
    }
}
