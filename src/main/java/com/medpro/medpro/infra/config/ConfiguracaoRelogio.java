package com.medpro.medpro.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Relógio da clínica, no fuso de Brasília. Injetável, para que as regras de tempo sejam testáveis. */
@Configuration
public class ConfiguracaoRelogio {

    @Bean
    public Clock relogioDaClinica() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }
}
