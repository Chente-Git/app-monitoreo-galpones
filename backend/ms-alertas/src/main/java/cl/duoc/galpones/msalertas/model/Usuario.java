package cl.duoc.galpones.msalertas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabla de usuarios de prueba.
 * Limitación conocida: la clave está en texto plano; en producción debe guardarse con hash.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private Integer id;
    private String nombre;
    private String correo;
    private String clave;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    public Usuario() {
    }

    public Usuario(Integer id, String nombre, String correo, String clave, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.clave = clave;
        this.rol = rol;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getClave() { return clave; }
    public Rol getRol() { return rol; }
}
