package cl.duoc.galpones.msalertas.dto;

import cl.duoc.galpones.msalertas.model.EstadoAlerta;
import jakarta.validation.constraints.NotNull;

/** Nuevo estado de una alerta. */
public record EstadoRequest(@NotNull EstadoAlerta estado) {
}
