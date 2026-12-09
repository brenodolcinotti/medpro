package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/** Um mesmo paciente não pode ter mais de uma consulta (não cancelada) no mesmo dia. */
@Component
public class ValidadorPacienteSemConsultaNoDia implements ValidadorAgendamentoConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorPacienteSemConsultaNoDia(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        var dia = dados.dataHora().toLocalDate();
        var existeConsulta = consultaRepository
                .existsByPacienteIdAndDataHoraBetweenAndMotivoCancelamentoIsNull(
                        paciente.getId(), dia.atStartOfDay(), dia.atTime(LocalTime.MAX));

        if (existeConsulta) {
            throw new RegraDeNegocioException("O paciente já possui uma consulta marcada neste dia.");
        }
    }
}
