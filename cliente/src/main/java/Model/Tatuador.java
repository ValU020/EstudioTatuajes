package Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa un tatuador del estudio (espejo del modelo Tatuador de la API).
 * Las anotaciones de Jackson indican cómo se convierte a/desde JSON.
 */
@JsonIgnoreProperties(ignoreUnknown = true) // ignora campos JSON que no existan aquí
@JsonInclude(JsonInclude.Include.NON_NULL)  // no envía el id cuando es null (al crear)
public class Tatuador {

    private Integer id;
    private String nombre;
    private String especialidad;

    @JsonProperty("tarifa_hora") // en JSON se llama tarifa_hora (snake_case)
    private double tarifaHora;

    private boolean disponible;

    /** Constructor vacío (obligatorio para que Jackson pueda crear el objeto). */
    public Tatuador() {
    }

    /**
     * Constructor para crear un tatuador nuevo (sin id, lo asigna la API).
     *
     * @param nombre       nombre del tatuador
     * @param especialidad estilo en el que se especializa
     * @param tarifaHora   precio por hora
     * @param disponible   si tiene la agenda disponible
     */
    public Tatuador(String nombre, String especialidad, double tarifaHora, boolean disponible) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.tarifaHora = tarifaHora;
        this.disponible = disponible;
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

    /** @return true si el tatuador está disponible */
    public boolean isDisponible() { return disponible; }

    /** @param disponible disponibilidad del tatuador */
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    /** @return texto legible para mostrar en consola */
    @Override
    public String toString() {
        return String.format("[%d] %s | %s | $%.2f/hora | %s",
                id, nombre, especialidad, tarifaHora, disponible ? "Disponible" : "No disponible");
    }
}
