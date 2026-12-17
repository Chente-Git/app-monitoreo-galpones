package cl.duoc.galpones.msalertas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Correo de la cuenta que olvidó su clave. */
public record RecuperarRequest(@NotBlank @Email String correo) {
}
