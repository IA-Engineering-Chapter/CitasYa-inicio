package com.nttdata.citas.domain.port.in;

import com.nttdata.citas.domain.model.Cita;

import java.time.LocalDateTime;

public interface AgendarCitaUseCase {

    Cita agendar(String paciente, String especialidad, LocalDateTime fechaHora);
}
