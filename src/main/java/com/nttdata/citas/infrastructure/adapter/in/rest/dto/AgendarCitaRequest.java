package com.nttdata.citas.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AgendarCitaRequest(
        @NotBlank @Size(max = 80) String paciente,
        @NotBlank String especialidad,
        @NotNull LocalDateTime fechaHora) {
}
