package Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa una cita de tatuaje (espejo del modelo Cita de la API).
 * Está relacionada con un Tatuador y un Cliente mediante sus ids.
 * El estado (Pendiente / Completada) lo calcula la API; el cliente nunca lo envía.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL) // los campos null (hora, estado...) no se envían
public class Cita {

    private Integer id;
    private String fecha;

    /** Formato HH:MM. Null significa que la cita ocupa todo el día. */
    private String hora;

    @JsonProperty("todo_el_dia") // lo calcula la API: true cuando no hay hora
    private Boolean todoElDia;

    @JsonProperty("zona_cuerpo")
    private String zonaCuerpo;

    @JsonProperty("tamano_cm")
    private int tamanoCm;

    /** Solo lectura: la API lo calcula al consultar (Pendiente o Completada). */
    private String estado;

    @JsonProperty("tatuador_id") // llave foránea hacia Tatuador
    private int tatuadorId;

    @JsonProperty("cliente_id")  // llave foránea hacia Cliente
    private int clienteId;

    /** Constructor vacío (obligatorio para Jackson). */
    public Cita() {
    }

    /**
     * Constructor para crear o reagendar una cita (sin id ni estado).
     *
     * @param fecha      fecha de la cita (AAAA-MM-DD, no anterior a hoy)
     * @param hora       hora HH:MM, o null si es una cita de todo el día
     * @param zonaCuerpo zona del cuerpo a tatuar
     * @param tamanoCm   tamaño del tatuaje en centímetros
     * @param tatuadorId id del tatuador asignado
     * @param clienteId  id del cliente
     */
    public Cita(String fecha, String hora, String zonaCuerpo, int tamanoCm, int tatuadorId, int clienteId) {
        this.fecha = fecha;
        this.hora = hora;
        this.zonaCuerpo = zonaCuerpo;
        this.tamanoCm = tamanoCm;
        this.tatuadorId = tatuadorId;
        this.clienteId = clienteId;
    }

    /** @return id asignado por la API */
    public Integer getId() { return id; }

    /** @param id identificador de la cita */
    public void setId(Integer id) { this.id = id; }

    /** @return fecha de la cita */
    public String getFecha() { return fecha; }

    /** @param fecha fecha de la cita */
    public void setFecha(String fecha) { this.fecha = fecha; }

    /** @return hora HH:MM, o null si es de todo el día */
    public String getHora() { return hora; }

    /** @param hora hora HH:MM, o null para todo el día */
    public void setHora(String hora) { this.hora = hora; }

    /** @return true si la cita ocupa todo el día */
    public Boolean getTodoElDia() { return todoElDia; }

    /** @param todoElDia indica si la cita ocupa todo el día */
    public void setTodoElDia(Boolean todoElDia) { this.todoElDia = todoElDia; }

    /** @return zona del cuerpo */
    public String getZonaCuerpo() { return zonaCuerpo; }

    /** @param zonaCuerpo zona del cuerpo */
    public void setZonaCuerpo(String zonaCuerpo) { this.zonaCuerpo = zonaCuerpo; }

    /** @return tamaño en centímetros */
    public int getTamanoCm() { return tamanoCm; }

    /** @param tamanoCm tamaño en centímetros */
    public void setTamanoCm(int tamanoCm) { this.tamanoCm = tamanoCm; }

    /** @return estado calculado por la API (Pendiente o Completada) */
    public String getEstado() { return estado; }

    /** @param estado estado calculado por la API */
    public void setEstado(String estado) { this.estado = estado; }

    /** @return id del tatuador asignado */
    public int getTatuadorId() { return tatuadorId; }

    /** @param tatuadorId id del tatuador */
    public void setTatuadorId(int tatuadorId) { this.tatuadorId = tatuadorId; }

    /** @return id del cliente */
    public int getClienteId() { return clienteId; }

    /** @param clienteId id del cliente */
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    /** @return texto legible para mostrar en consola ("Todo el día" si no hay hora) */
    @Override
    public String toString() {
        String momento = Boolean.TRUE.equals(todoElDia) || hora == null ? "Todo el día" : hora;
        return String.format("[%d] %s %s | Zona: %s | %d cm | Estado: %s | Tatuador #%d | Cliente #%d",
                id, fecha, momento, zonaCuerpo, tamanoCm, estado, tatuadorId, clienteId);
    }
}
