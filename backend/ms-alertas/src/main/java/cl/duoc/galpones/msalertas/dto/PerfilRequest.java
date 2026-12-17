package cl.duoc.galpones.msalertas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cambios del perfil. claveNueva puede venir vacía si la persona no quiere cambiarla. */
public record PerfilRequest(
        @NotBlank @Size(min = 3, max = 50) String nombre,
        @NotBlank @Email String correo,
        String claveNueva
) {
}
