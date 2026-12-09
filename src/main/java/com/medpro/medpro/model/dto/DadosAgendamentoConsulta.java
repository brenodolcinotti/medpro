package com.medpro.medpro.model.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** Dados para agendar uma consulta. O médico é opcional: se omitido, o sistema escolhe um disponível. */
public record DadosAgendamentoConsulta(
        @NotNull(message = "O id do paciente é obrigatório.") Long idPaciente,
        Long idMedico,
        @NotNull(message = "A data e a hora da consulta são obrigatórias.") LocalDateTime dataHora) {
}
