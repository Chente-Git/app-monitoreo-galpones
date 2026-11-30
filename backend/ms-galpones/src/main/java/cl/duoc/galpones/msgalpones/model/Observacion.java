package cl.duoc.galpones.msgalpones.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla de observaciones escritas sobre un galpón. */
@Entity
@Table(name = "observaciones")
public class Observacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer galponId;
    private String descripcion;
    private long fechaHora;

    public Observacion() {
    }

    public Observacion(Integer galponId, String descripcion, long fechaHora) {
        this.galponId = galponId;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public Integer getGalponId() { return galponId; }
    public String getDescripcion() { return descripcion; }
    public long getFechaHora() { return fechaHora; }

    /** Al editar se puede cambiar el galpón y el texto; la fecha original se mantiene. */
    public void editar(Integer galponId, String descripcion) {
        this.galponId = galponId;
        this.descripcion = descripcion;
    }
}
