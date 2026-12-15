package com.nttdata.citas.domain.port.out;

import com.nttdata.citas.domain.model.Cita;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CitaRepositoryPort {

    Cita guardar(Cita cita);

    Optional<Cita> buscarPorId(Long id);

    List<Cita> buscarPorFecha(LocalDate fecha);

    boolean existeProgramada(String especialidad, LocalDateTime fechaHora);
}
