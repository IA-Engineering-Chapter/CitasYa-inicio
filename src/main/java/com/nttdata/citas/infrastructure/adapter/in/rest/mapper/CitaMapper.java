package com.nttdata.citas.infrastructure.adapter.in.rest.mapper;

import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.infrastructure.adapter.in.rest.dto.CitaResponse;

public final class CitaMapper {

    private CitaMapper() {
    }

    public static CitaResponse toResponse(Cita cita) {
        return new CitaResponse(cita.id(), cita.paciente(), cita.especialidad(), cita.fechaHora(), cita.estado().name());
    }
}
