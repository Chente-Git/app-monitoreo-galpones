package cl.duoc.galpones.msalertas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear una cuenta nueva. */
public record RegistroRequest(
        @NotBlank @Size(min = 3, max = 50) String nombre,
        @NotBlank @Email String correo,
        @NotBlank @Size(min = 8) String clave
) {
}
