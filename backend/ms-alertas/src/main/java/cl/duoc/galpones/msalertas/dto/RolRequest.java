package cl.duoc.galpones.msalertas.dto;

import cl.duoc.galpones.msalertas.model.Rol;
import jakarta.validation.constraints.NotNull;

/** Nuevo rol que el administrador asigna a un usuario. */
public record RolRequest(@NotNull Rol rol) {
}
