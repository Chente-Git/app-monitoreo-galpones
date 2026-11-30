package cl.duoc.galpones.msgalpones.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla de lecturas de temperatura y humedad. */
@Entity
@Table(name = "mediciones")
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer galponId;
    private double temperatura;
    private double humedad;
    private long fechaHora; // milisegundos, el mismo formato que usa la app

    public Medicion() {
    }

    public Medicion(Integer galponId, double temperatura, double humedad, long fechaHora) {
        this.galponId = galponId;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public Integer getGalponId() { return galponId; }
    public double getTemperatura() { return temperatura; }
    public double getHumedad() { return humedad; }
    public long getFechaHora() { return fechaHora; }
}
