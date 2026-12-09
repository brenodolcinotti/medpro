package com.medpro.medpro.repository;

import com.medpro.medpro.model.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

/** Repositório das consultas. Consultas canceladas não contam para as regras de conflito. */
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    boolean existsByPacienteIdAndDataHoraBetweenAndMotivoCancelamentoIsNull(
            Long pacienteId, LocalDateTime inicio, LocalDateTime fim);

    boolean existsByMedicoIdAndDataHoraAndMotivoCancelamentoIsNull(Long medicoId, LocalDateTime dataHora);
}
