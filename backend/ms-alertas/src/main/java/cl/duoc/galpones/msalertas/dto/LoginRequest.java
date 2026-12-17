package cl.duoc.galpones.msalertas.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciales que envía la app. El rol no se envía: lo decide el servidor. */
public record LoginRequest(
        @NotBlank String correo,
        @NotBlank String clave
) {
}
