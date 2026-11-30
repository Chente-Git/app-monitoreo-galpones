package cl.duoc.galpones.msgalpones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos para crear o editar una observación. */
public record ObservacionRequest(
        @NotNull Integer galponId,
        @NotBlank @Size(min = 10, max = 200) String descripcion,
        @NotNull Long fechaHora
) {
}
