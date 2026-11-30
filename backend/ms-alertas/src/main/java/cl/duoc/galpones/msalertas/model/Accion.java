package cl.duoc.galpones.msalertas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla de acciones realizadas sobre una alerta. */
@Entity
@Table(name = "acciones")
public class Accion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long alertaId;
    private Integer usuarioId;

    @Enumerated(EnumType.STRING)
    private TipoAccion tipo;

    private String descripcion;
    private long fechaHora;

    public Accion() {
    }

    public Accion(Long alertaId, Integer usuarioId, TipoAccion tipo,
                  String descripcion, long fechaHora) {
        this.alertaId = alertaId;
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public Long getAlertaId() { return alertaId; }
    public Integer getUsuarioId() { return usuarioId; }
    public TipoAccion getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public long getFechaHora() { return fechaHora; }
}
