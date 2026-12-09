package com.medpro.medpro.service.validacao;

import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;

/** Regra de negócio aplicada ao agendamento. Cada regra fica em sua própria classe. */
public interface ValidadorAgendamentoConsulta {

    /**
     * @param medico médico informado na requisição, ou null quando o sistema vai sorteá-lo
     * @throws com.medpro.medpro.infra.exception.RegraDeNegocioException se a regra for violada
     */
    void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico);
}
