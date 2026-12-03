package Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa un tatuador del estudio (espejo del modelo Tatuador de la API).
 * Las anotaciones de Jackson indican cómo se convierte a/desde JSON.
 * Su disponibilidad ya no es un campo: se consulta por fecha y hora según sus citas.
 */
@JsonIgnoreProperties(ignoreUnknown = true) // ignora campos JSON que no existan aquí
@JsonInclude(JsonInclude.Include.NON_NULL)  // no envía el id cuando es null (al crear)
public class Tatuador {

    private Integer id;
    private String nombre;
    private String especialidad;

    @JsonProperty("tarifa_hora") // en JSON se llama tarifa_hora (snake_case)
    private double tarifaHora;

    private String telefono;
    private String correo;

    /** Constructor vacío (obligatorio para que Jackson pueda crear el objeto). */
    public Tatuador() {
    }

    /**
     * Constructor para crear un tatuador nuevo (sin id, lo asigna la API).
     *
     * @param nombre       nombre del tatuador (solo letras y espacios)
     * @param especialidad estilo en el que se especializa
     * @param tarifaHora   precio por hora
     * @param telefono     teléfono (solo dígitos, 7 a 15)
     * @param correo       correo electrónico
     */
    public Tatuador(String nombre, String especialidad, double tarifaHora, String telefono, String correo) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.tarifaHora = tarifaHora;
        this.telefono = telefono;
        this.correo = correo;
    }

    /** @return id asignado por la API (null si aún no se ha guardado) */
    public Integer getId() { return id; }

    /** @param id identificador del tatuador */
    public void setId(Integer id) { this.id = id; }

    /** @return nombre del tatuador */
    public String getNombre() { return nombre; }

    /** @param nombre nombre del tatuador */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** @return especialidad del tatuador */
    public String getEspecialidad() { return especialidad; }

    /** @param especialidad especialidad del tatuador */
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    /** @return tarifa por hora */
    public double getTarifaHora() { return tarifaHora; }

    /** @param tarifaHora tarifa por hora */
    public void setTarifaHora(double tarifaHora) { this.tarifaHora = tarifaHora; }

    /** @return teléfono del tatuador */
    public String getTelefono() { return telefono; }

    /** @param telefono teléfono del tatuador */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** @return correo del tatuador */
    public String getCorreo() { return correo; }

    /** @param correo correo del tatuador */
    public void setCorreo(String correo) { this.correo = correo; }

    /** @return texto legible para mostrar en consola */
    @Override
    public String toString() {
        return String.format("[%d] %s | %s | $%.2f/hora | Tel: %s | %s",
                id, nombre, especialidad, tarifaHora, telefono, correo);
    }
}
