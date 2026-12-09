package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import org.springframework.stereotype.Component;

/** Médico inativo não pode ter consulta agendada. Quando o médico não é informado, o sorteio só considera ativos. */
@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        if (medico != null && !medico.isAtivo()) {
            throw new RegraDeNegocioException("Não é possível agendar consulta para médico inativo.");
        }
    }
}
