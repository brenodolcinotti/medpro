package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import org.springframework.stereotype.Component;

/** Paciente inativo não pode ter consulta agendada. */
@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamentoConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        if (!paciente.isAtivo()) {
            throw new RegraDeNegocioException("Não é possível agendar consulta para paciente inativo.");
        }
    }
}
