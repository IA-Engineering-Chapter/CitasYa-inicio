package com.nttdata.citas.infrastructure.adapter.in.rest.dto;

import java.time.LocalDateTime;

public record CitaResponse(Long id, String paciente, String especialidad, LocalDateTime fechaHora, String estado) {
}
