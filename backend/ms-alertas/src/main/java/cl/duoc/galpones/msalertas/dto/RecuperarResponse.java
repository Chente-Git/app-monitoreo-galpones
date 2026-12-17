package cl.duoc.galpones.msalertas.dto;

/**
 * Respuesta de la recuperación de clave.
 * Simula el correo que recibiría la persona: trae la clave temporal.
 */
public record RecuperarResponse(String mensaje, String claveTemporal) {
}
