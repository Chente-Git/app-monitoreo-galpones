package cl.duoc.galpones.msalertas.dto;

import cl.duoc.galpones.msalertas.model.TipoAccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos para registrar una acción. */
public record AccionRequest(
        @NotNull Long alertaId,
        @NotNull Integer usuarioId,
        @NotNull TipoAccion tipo,
        @NotBlank @Size(min = 10) String descripcion,
        @NotNull Long fechaHora
) {
}
