package com.nttdata.citas.domain.exception;

public class CitaNoEncontradaException extends RuntimeException {

    public CitaNoEncontradaException(Long id) {
        super("No existe la cita " + id);
    }
}
