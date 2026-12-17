package com.duoc.galpones.domain

/** Excepción propia: el correo ya pertenece a otra cuenta (el servidor responde 409). */
class CorreoEnUsoException : Exception("El correo ya está registrado")
