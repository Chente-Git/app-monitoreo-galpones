package cl.duoc.galpones.msgalpones.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** Datos que envía la app para cambiar umbrales. Mismos límites que valida la app. */
public record UmbralesRequest(
        @NotNull @DecimalMin("0") @DecimalMax("50") Double tempMin,
        @NotNull @DecimalMin("0") @DecimalMax("50") Double tempMax,
        @NotNull @DecimalMin("0") @DecimalMax("100") Double humMin,
        @NotNull @DecimalMin("0") @DecimalMax("100") Double humMax
) {
}
