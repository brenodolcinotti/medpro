package com.medpro.medpro.model.dto;

import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.model.entity.Consulta;

import java.time.LocalDateTime;

/** Representação de uma consulta, usada no agendamento, na listagem e nas respostas. */
public record DadosDetalhamentoConsulta(
        Long id,
        Long idPaciente,
        String nomePaciente,
        Long idMedico,
        String nomeMedico,
        LocalDateTime dataHora,
        boolean cancelada,
        MotivoCancelamento motivoCancelamento) {

    public DadosDetalhamentoConsulta(Consulta consulta) {
        this(consulta.getId(),
                consulta.getPaciente().getId(), consulta.getPaciente().getNome(),
                consulta.getMedico().getId(), consulta.getMedico().getNome(),
                consulta.getDataHora(), consulta.isCancelada(), consulta.getMotivoCancelamento());
    }
}
