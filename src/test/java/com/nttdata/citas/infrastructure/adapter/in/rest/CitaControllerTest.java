package com.nttdata.citas.infrastructure.adapter.in.rest;

import com.nttdata.citas.domain.exception.CitaNoEncontradaException;
import com.nttdata.citas.domain.model.Cita;
import com.nttdata.citas.domain.model.EstadoCita;
import com.nttdata.citas.domain.port.in.AgendarCitaUseCase;
import com.nttdata.citas.domain.port.in.ConsultarCitaUseCase;
import com.nttdata.citas.domain.port.in.ListarCitasUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CitaController.class)
class CitaControllerTest {

    private static final Cita CITA = new Cita(1L, "Ana Rojas", "Cardiologia",
            LocalDateTime.parse("2026-12-10T09:00"), EstadoCita.PROGRAMADA);

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AgendarCitaUseCase agendarCita;

    @MockBean
    private ConsultarCitaUseCase consultarCita;

    @MockBean
    private ListarCitasUseCase listarCitas;

    @Test
    void consultarDevuelveLaCita() throws Exception {
        when(consultarCita.consultar(1L)).thenReturn(CITA);
        mvc.perform(get("/api/citas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paciente").value("Ana Rojas"));
    }

    @Test
    void consultarUnaCitaQueNoExisteDevuelve404() throws Exception {
        when(consultarCita.consultar(99L)).thenThrow(new CitaNoEncontradaException(99L));
        mvc.perform(get("/api/citas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Cita no encontrada"));
    }

    @Test
    void agendarDevuelve201ConLocation() throws Exception {
        when(agendarCita.agendar(anyString(), anyString(), any())).thenReturn(CITA);
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paciente\":\"Ana Rojas\",\"especialidad\":\"Cardiologia\",\"fechaHora\":\"2026-12-10T09:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/citas/1"));
    }

    @Test
    void agendarSinPacienteDevuelve400() throws Exception {
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paciente\":\"\",\"especialidad\":\"Cardiologia\",\"fechaHora\":\"2026-12-10T09:00\"}"))
                .andExpect(status().isBadRequest());
    }
}
