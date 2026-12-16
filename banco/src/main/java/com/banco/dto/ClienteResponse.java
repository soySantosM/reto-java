package com.banco.dto;

/** La contraseña nunca se devuelve en las respuestas. */
public record ClienteResponse(
        Long id,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String clienteId,
        Boolean estado) {
}
