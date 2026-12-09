package com.medpro.medpro.model.dto;

import com.medpro.medpro.enums.MotivoCancelamento;
import jakarta.validation.constraints.NotNull;

/** Motivo do cancelamento. Valores aceitos: PACIENTE_DESISTIU, MEDICO_CANCELOU, OUTROS. */
public record DadosCancelamentoConsulta(
        @NotNull(message = "O motivo do cancelamento é obrigatório.") MotivoCancelamento motivo) {
}
