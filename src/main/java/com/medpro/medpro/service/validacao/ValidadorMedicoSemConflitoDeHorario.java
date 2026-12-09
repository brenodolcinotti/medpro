package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import org.springframework.stereotype.Component;

/** Um mesmo médico não pode ter duas consultas (não canceladas) na mesma data e hora. */
@Component
public class ValidadorMedicoSemConflitoDeHorario implements ValidadorAgendamentoConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorMedicoSemConflitoDeHorario(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados, Paciente paciente, Medico medico) {
        if (medico == null) {
            return; // médico sorteado depois, já considerando apenas os disponíveis
        }
        if (consultaRepository.existsByMedicoIdAndDataHoraAndMotivoCancelamentoIsNull(
                medico.getId(), dados.dataHora())) {
            throw new RegraDeNegocioException("O médico já possui uma consulta neste horário.");
        }
    }
}
