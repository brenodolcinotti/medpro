package com.medpro.medpro.service.validacao;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.entity.Consulta;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Uma consulta já cancelada não pode ser cancelada novamente. */
@Component
public class ValidadorConsultaNaoCancelada implements ValidadorCancelamentoConsulta {

    @Override
    public void validar(Consulta consulta, LocalDateTime agora) {
        if (consulta.isCancelada()) {
            throw new RegraDeNegocioException("A consulta já está cancelada.");
        }
    }
}
