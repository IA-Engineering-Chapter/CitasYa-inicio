package com.nttdata.citas.application.service;

import com.nttdata.citas.domain.exception.CitaNoEncontradaException;
import com.nttdata.citas.domain.exception.ReglaDeNegocioException;
import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.domain.port.in.AgendarCitaUseCase;
import com.nttdata.citas.domain.port.in.ConsultarCitaUseCase;
import com.nttdata.citas.domain.port.in.ListarCitasUseCase;
import com.nttdata.citas.domain.port.out.CitaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CitaService implements AgendarCitaUseCase, ConsultarCitaUseCase, ListarCitasUseCase {

    private static final Logger log = LoggerFactory.getLogger(CitaService.class);

    private final CitaRepositoryPort repositorio;

    public CitaService(CitaRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Cita agendar(String paciente, String especialidad, LocalDateTime fechaHora) {
        Cita nueva = Cita.nueva(paciente, especialidad, fechaHora);
        if (repositorio.existeProgramada(nueva.especialidad(), fechaHora)) {
            throw new ReglaDeNegocioException("Ya hay una cita de " + nueva.especialidad() + " a esa hora");
        }
        Cita guardada = repositorio.guardar(nueva);
        log.info("cita agendada id={} especialidad={}", guardada.id(), guardada.especialidad());
        return guardada;
    }

    @Override
    public Cita consultar(Long id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new CitaNoEncontradaException(id));
    }

    @Override
    public List<Cita> listarPorFecha(LocalDate fecha) {
        return repositorio.buscarPorFecha(fecha);
    }
}
