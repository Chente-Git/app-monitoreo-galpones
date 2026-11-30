package cl.duoc.galpones.msalertas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla de alertas. */
@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer galponId;

    @Enumerated(EnumType.STRING) // guarda el nombre del enum como texto
    private EstadoGalpon nivel;

    private double temperatura;
    private double humedad;
    private long fechaHora;

    @Enumerated(EnumType.STRING)
    private EstadoAlerta estado;

    public Alerta() {
    }

    public Alerta(Integer galponId, EstadoGalpon nivel, double temperatura, double humedad,
                  long fechaHora, EstadoAlerta estado) {
        this.galponId = galponId;
        this.nivel = nivel;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.fechaHora = fechaHora;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Integer getGalponId() { return galponId; }
    public EstadoGalpon getNivel() { return nivel; }
    public double getTemperatura() { return temperatura; }
    public double getHumedad() { return humedad; }
    public long getFechaHora() { return fechaHora; }
    public EstadoAlerta getEstado() { return estado; }

    public void cambiarEstado(EstadoAlerta estado) {
        this.estado = estado;
    }
}
