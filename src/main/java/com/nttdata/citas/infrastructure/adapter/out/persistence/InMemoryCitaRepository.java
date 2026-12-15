package com.nttdata.citas.infrastructure.adapter.out.persistence;

import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.domain.model.EstadoCita;
import com.nttdata.citas.domain.port.out.CitaRepositoryPort;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryCitaRepository implements CitaRepositoryPort {

    private final Map<Long, Cita> citas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    public InMemoryCitaRepository() {
        guardar(new Cita(null, "Ana Rojas", "Cardiologia", LocalDateTime.parse("2026-12-10T09:00"), EstadoCita.PROGRAMADA));
        guardar(new Cita(null, "Luis Vargas", "Pediatria", LocalDateTime.parse("2026-12-10T10:30"), EstadoCita.PROGRAMADA));
        guardar(new Cita(null, "Marta Silva", "Dermatologia", LocalDateTime.parse("2026-12-11T15:00"), EstadoCita.ATENDIDA));
    }

    @Override
    public Cita guardar(Cita cita) {
        Cita conId = cita.id() == null ? cita.conId(secuencia.incrementAndGet()) : cita;
        citas.put(conId.id(), conId);
        return conId;
    }

    @Override
    public Optional<Cita> buscarPorId(Long id) {
        return Optional.ofNullable(citas.get(id));
    }

    @Override
    public List<Cita> buscarPorFecha(LocalDate fecha) {
        return citas.values().stream()
                .filter(c -> c.fechaHora().toLocalDate().equals(fecha))
                .sorted(Comparator.comparing(Cita::fechaHora))
                .toList();
    }

    @Override
    public boolean existeProgramada(String especialidad, LocalDateTime fechaHora) {
        return citas.values().stream().anyMatch(c -> c.estado() == EstadoCita.PROGRAMADA
                && c.especialidad().equalsIgnoreCase(especialidad) && c.fechaHora().equals(fechaHora));
    }
}
