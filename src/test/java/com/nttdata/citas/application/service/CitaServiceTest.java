package com.nttdata.citas.application.service;

import com.nttdata.citas.domain.exception.CitaNoEncontradaException;
import com.nttdata.citas.domain.exception.ReglaDeNegocioException;
import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.domain.model.EstadoCita;
import com.nttdata.citas.domain.port.out.CitaRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CitaServiceTest {

    private static final LocalDateTime FECHA = LocalDateTime.parse("2026-12-10T09:00");

    private CitaService servicio;

    @BeforeEach
    void setUp() {
        servicio = new CitaService(new FakeRepositorio());
        servicio.agendar("Ana Rojas", "Cardiologia", FECHA);
    }

    @Test
    void agendarAsignaUnId() {
        assertEquals(2L, servicio.agendar("Luis Vargas", "Pediatria", FECHA).id());
    }

    @Test
    void noPermiteDosCitasDeLaMismaEspecialidadALaMismaHora() {
        assertThrows(ReglaDeNegocioException.class, () -> servicio.agendar("Luis Vargas", "Cardiologia", FECHA));
    }

    @Test
    void consultarUnaCitaQueNoExisteLanzaExcepcion() {
        assertThrows(CitaNoEncontradaException.class, () -> servicio.consultar(99L));
    }

    @Test
    void listarPorFechaDevuelveLasCitasDelDia() {
        assertEquals(1, servicio.listarPorFecha(LocalDate.parse("2026-12-10")).size());
    }

    /** Puerto de salida falso: sin Spring y sin base de datos. */
    private static class FakeRepositorio implements CitaRepositoryPort {
        private final List<Cita> citas = new ArrayList<>();

        @Override
        public Cita guardar(Cita cita) {
            Cita conId = cita.id() == null ? cita.conId((long) citas.size() + 1) : cita;
            citas.removeIf(c -> c.id().equals(conId.id()));
            citas.add(conId);
            return conId;
        }

        @Override
        public Optional<Cita> buscarPorId(Long id) {
            return citas.stream().filter(c -> c.id().equals(id)).findFirst();
        }

        @Override
        public List<Cita> buscarPorFecha(LocalDate fecha) {
            return citas.stream().filter(c -> c.fechaHora().toLocalDate().equals(fecha)).toList();
        }

        @Override
        public boolean existeProgramada(String especialidad, LocalDateTime fechaHora) {
            return citas.stream().anyMatch(c -> c.estado() == EstadoCita.PROGRAMADA
                    && c.especialidad().equals(especialidad) && c.fechaHora().equals(fechaHora));
        }
    }
}
