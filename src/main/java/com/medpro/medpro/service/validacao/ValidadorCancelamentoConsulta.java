package com.medpro.medpro.service.validacao;

import com.medpro.medpro.model.entity.Consulta;

import java.time.LocalDateTime;

/** Regra de negócio aplicada ao cancelamento de uma consulta. */
public interface ValidadorCancelamentoConsulta {

    /**
     * @throws com.medpro.medpro.infra.exception.RegraDeNegocioException se a regra for violada
     */
    void validar(Consulta consulta, LocalDateTime agora);
}
