package cl.duoc.galpones.msalertas.dto;

import cl.duoc.galpones.msalertas.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Credenciales que envía la app. */
public record LoginRequest(
        @NotBlank String correo,
        @NotBlank String clave,
        @NotNull Rol rol
) {
}
