package Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa una cita de tatuaje (espejo del modelo Cita de la API).
 * Está relacionada con un Tatuador y un Cliente mediante sus ids.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Cita {

    private Integer id;
    private String fecha;

    @JsonProperty("zona_cuerpo")
    private String zonaCuerpo;

    @JsonProperty("tamano_cm")
    private int tamanoCm;

    private String estado;

    @JsonProperty("tatuador_id") // llave foránea hacia Tatuador
    private int tatuadorId;

    @JsonProperty("cliente_id")  // llave foránea hacia Cliente
    private int clienteId;

    /** Constructor vacío (obligatorio para Jackson). */
    public Cita() {
    }

    /**
     * Constructor para crear una cita nueva (sin id).
     *
     * @param fecha      fecha de la cita (ej. 2026-12-05)
     * @param zonaCuerpo zona del cuerpo a tatuar
     * @param tamanoCm   tamaño del tatuaje en centímetros
     * @param estado     reservada, completada o cancelada
     * @param tatuadorId id del tatuador asignado
     * @param clienteId  id del cliente
     */
    public Cita(String fecha, String zonaCuerpo, int tamanoCm, String estado, int tatuadorId, int clienteId) {
        this.fecha = fecha;
        this.zonaCuerpo = zonaCuerpo;
        this.tamanoCm = tamanoCm;
        this.estado = estado;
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

    /** @return zona del cuerpo */
    public String getZonaCuerpo() { return zonaCuerpo; }

    /** @param zonaCuerpo zona del cuerpo */
    public void setZonaCuerpo(String zonaCuerpo) { this.zonaCuerpo = zonaCuerpo; }

    /** @return tamaño en centímetros */
    public int getTamanoCm() { return tamanoCm; }

    /** @param tamanoCm tamaño en centímetros */
    public void setTamanoCm(int tamanoCm) { this.tamanoCm = tamanoCm; }

    /** @return estado de la cita */
    public String getEstado() { return estado; }

    /** @param estado estado de la cita */
    public void setEstado(String estado) { this.estado = estado; }

    /** @return id del tatuador asignado */
    public int getTatuadorId() { return tatuadorId; }

    /** @param tatuadorId id del tatuador */
    public void setTatuadorId(int tatuadorId) { this.tatuadorId = tatuadorId; }

    /** @return id del cliente */
    public int getClienteId() { return clienteId; }

    /** @param clienteId id del cliente */
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    /** @return texto legible para mostrar en consola */
    @Override
    public String toString() {
        return String.format("[%d] %s | Zona: %s | %d cm | Estado: %s | Tatuador #%d | Cliente #%d",
                id, fecha, zonaCuerpo, tamanoCm, estado, tatuadorId, clienteId);
    }
}
