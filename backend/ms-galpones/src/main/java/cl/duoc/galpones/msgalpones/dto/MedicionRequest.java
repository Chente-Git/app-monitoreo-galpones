package cl.duoc.galpones.msgalpones.dto;

import jakarta.validation.constraints.NotNull;

/** Nueva lectura de un galpón. La fecha la pone el servidor. */
public record MedicionRequest(
        @NotNull Integer galponId,
        @NotNull Double temperatura,
        @NotNull Double humedad
) {
}
