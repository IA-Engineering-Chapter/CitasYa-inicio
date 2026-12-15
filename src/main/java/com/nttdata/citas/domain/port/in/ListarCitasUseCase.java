package com.nttdata.citas.domain.port.in;

import com.nttdata.citas.domain.model.Cita;

import java.time.LocalDate;
import java.util.List;

public interface ListarCitasUseCase {

    List<Cita> listarPorFecha(LocalDate fecha);
}
