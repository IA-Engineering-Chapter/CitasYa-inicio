package com.nttdata.citas.infrastructure.adapter.in.rest;

import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.domain.port.in.AgendarCitaUseCase;
import com.nttdata.citas.domain.port.in.ConsultarCitaUseCase;
import com.nttdata.citas.domain.port.in.ListarCitasUseCase;
import com.nttdata.citas.infrastructure.adapter.in.rest.dto.AgendarCitaRequest;
import com.nttdata.citas.infrastructure.adapter.in.rest.dto.CitaResponse;
import com.nttdata.citas.infrastructure.adapter.in.rest.mapper.CitaMapper;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final AgendarCitaUseCase agendarCita;
    private final ConsultarCitaUseCase consultarCita;
    private final ListarCitasUseCase listarCitas;

    public CitaController(AgendarCitaUseCase agendarCita, ConsultarCitaUseCase consultarCita,
                          ListarCitasUseCase listarCitas) {
        this.agendarCita = agendarCita;
        this.consultarCita = consultarCita;
        this.listarCitas = listarCitas;
    }

    @PostMapping
    public ResponseEntity<CitaResponse> agendar(@Valid @RequestBody AgendarCitaRequest request) {
        Cita cita = agendarCita.agendar(request.paciente(), request.especialidad(), request.fechaHora());
        return ResponseEntity.created(URI.create("/api/citas/" + cita.id())).body(CitaMapper.toResponse(cita));
    }

    @GetMapping("/{id}")
    public CitaResponse consultar(@PathVariable("id") Long id) {
        return CitaMapper.toResponse(consultarCita.consultar(id));
    }

    @GetMapping
    public List<CitaResponse> listar(@RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return listarCitas.listarPorFecha(fecha).stream().map(CitaMapper::toResponse).toList();
    }
}
