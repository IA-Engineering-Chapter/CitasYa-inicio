package com.nttdata.citas.domain.model;

import com.nttdata.citas.domain.exception.ReglaDeNegocioException;

import java.time.LocalDateTime;

public record Cita(Long id, String paciente, String especialidad, LocalDateTime fechaHora, EstadoCita estado) {

    public Cita {
        if (paciente == null || paciente.isBlank() || paciente.length() > 80) {
            throw new ReglaDeNegocioException("El paciente debe tener entre 1 y 80 caracteres");
        }
        if (especialidad == null || especialidad.isBlank()) {
            throw new ReglaDeNegocioException("La especialidad es obligatoria");
        }
        if (fechaHora == null) {
            throw new ReglaDeNegocioException("La fecha y hora son obligatorias");
        }
        paciente = paciente.trim();
        especialidad = especialidad.trim();
        estado = estado == null ? EstadoCita.PROGRAMADA : estado;
    }

    public static Cita nueva(String paciente, String especialidad, LocalDateTime fechaHora) {
        return new Cita(null, paciente, especialidad, fechaHora, EstadoCita.PROGRAMADA);
    }

    public Cita conId(Long nuevoId) {
        return new Cita(nuevoId, paciente, especialidad, fechaHora, estado);
    }
}
