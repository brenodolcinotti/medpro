package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/** Toda consulta deve ser agendada com pelo menos 30 minutos de antecedência. */
@Component
public class ValidadorAntecedenciaMinima implements ValidadorAgendamentoConsulta {

    private final Clock relogio;

    public ValidadorAntecedenciaMinima(Clock relogio) {
        this.relogio = relogio;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        var limite = LocalDateTime.now(relogio).plusMinutes(30);
        if (dados.dataHora().isBefore(limite)) {
            throw new RegraDeNegocioException(
                    "As consultas devem ser agendadas com no mínimo 30 minutos de antecedência.");
        }
    }
}
