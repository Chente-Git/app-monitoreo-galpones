package cl.duoc.galpones.msgalpones.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla de galpones con sus umbrales de temperatura y humedad. */
@Entity
@Table(name = "galpones")
public class Galpon {

    @Id
    private Integer id;
    private String granja;
    private String nombre;
    private double tempMin;
    private double tempMax;
    private double humMin;
    private double humMax;

    /** Constructor vacío que exige JPA. */
    public Galpon() {
    }

    public Galpon(Integer id, String granja, String nombre,
                  double tempMin, double tempMax, double humMin, double humMax) {
        this.id = id;
        this.granja = granja;
        this.nombre = nombre;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.humMin = humMin;
        this.humMax = humMax;
    }

    public Integer getId() { return id; }
    public String getGranja() { return granja; }
    public String getNombre() { return nombre; }
    public double getTempMin() { return tempMin; }
    public double getTempMax() { return tempMax; }
    public double getHumMin() { return humMin; }
    public double getHumMax() { return humMax; }

    /** Cambia solo los cuatro umbrales. */
    public void cambiarUmbrales(double tempMin, double tempMax, double humMin, double humMax) {
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.humMin = humMin;
        this.humMax = humMax;
    }
}
