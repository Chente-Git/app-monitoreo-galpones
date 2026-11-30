package cl.duoc.galpones.msalertas.dto;

import cl.duoc.galpones.msalertas.model.Rol;

/** Usuario que se devuelve a la app. No incluye la clave. */
public record UsuarioResponse(Integer id, String nombre, String correo, Rol rol) {
}
