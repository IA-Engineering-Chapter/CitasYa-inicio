package com.nttdata.citas.infrastructure.config;

import com.nttdata.citas.application.service.CitaService;
import com.nttdata.citas.domain.port.out.CitaRepositoryPort;
import com.nttdata.citas.infrastructure.adapter.out.persistence.InMemoryCitaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public CitaRepositoryPort citaRepositoryPort() {
        return new InMemoryCitaRepository();
    }

    @Bean
    public CitaService citaService(CitaRepositoryPort citaRepositoryPort) {
        return new CitaService(citaRepositoryPort);
    }
}
