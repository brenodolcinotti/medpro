package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** A clínica funciona de segunda a sábado, das 07:00 às 19:00. Consultas têm 1 hora. */
@Component
public class ValidadorHorarioFuncionamento implements ValidadorAgendamentoConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    /** Última hora de início possível: a consulta de 1 hora termina às 19:00. */
    private static final LocalTime ULTIMO_INICIO = LocalTime.of(18, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        var dataHora = dados.dataHora();

        if (dataHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new RegraDeNegocioException("A clínica não atende aos domingos.");
        }

        var hora = dataHora.toLocalTime();
        if (hora.isBefore(ABERTURA) || hora.isAfter(ULTIMO_INICIO)) {
            throw new RegraDeNegocioException(
                    "A clínica atende das 07:00 às 19:00 e a consulta dura 1 hora: o horário de início deve estar entre 07:00 e 18:00.");
        }
    }
}
