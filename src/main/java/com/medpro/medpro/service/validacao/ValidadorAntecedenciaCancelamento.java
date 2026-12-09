package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.entity.Consulta;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** O cancelamento só é permitido com pelo menos 24 horas de antecedência. */
@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamentoConsulta {

    @Override
    public void validar(Consulta consulta, LocalDateTime agora) {
        if (agora.plusHours(24).isAfter(consulta.getDataHora())) {
            throw new RegraDeNegocioException(
                    "O cancelamento só é permitido com no mínimo 24 horas de antecedência.");
        }
    }
}
