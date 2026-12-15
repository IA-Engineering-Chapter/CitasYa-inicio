package com.nttdata.citas.domain.model;

import com.nttdata.citas.domain.exception.ReglaDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CitaTest {

    private static final LocalDateTime FECHA = LocalDateTime.parse("2026-12-10T09:00");

    @Test
    void unaCitaNuevaQuedaProgramada() {
        assertEquals(EstadoCita.PROGRAMADA, Cita.nueva(" Ana Rojas ", "Cardiologia", FECHA).estado());
    }

    @Test
    void normalizaElNombreDelPaciente() {
        assertEquals("Ana Rojas", Cita.nueva(" Ana Rojas ", "Cardiologia", FECHA).paciente());
    }

    @Test
    void rechazaUnPacienteVacio() {
        assertThrows(ReglaDeNegocioException.class, () -> Cita.nueva(" ", "Cardiologia", FECHA));
    }
}
