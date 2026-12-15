package com.nttdata.citas.domain.port.in;

import com.nttdata.citas.domain.model.Cita;

public interface ConsultarCitaUseCase {

    Cita consultar(Long id);
}
