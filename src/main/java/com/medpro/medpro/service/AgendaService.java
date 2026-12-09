package com.medpro.medpro.service;

import com.medpro.medpro.infra.exception.RegraDeNegocioException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import com.medpro.medpro.service.validacao.ValidadorAgendamentoConsulta;
import com.medpro.medpro.service.validacao.ValidadorCancelamentoConsulta;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Orquestra o agendamento e o cancelamento de consultas, aplicando as regras de negócio. */
@Service
public class AgendaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final List<ValidadorAgendamentoConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoConsulta> validadoresCancelamento;
    private final Clock relogio;

    public AgendaService(ConsultaRepository consultaRepository,
                         PacienteRepository pacienteRepository,
                         MedicoRepository medicoRepository,
                         List<ValidadorAgendamentoConsulta> validadoresAgendamento,
                         List<ValidadorCancelamentoConsulta> validadoresCancelamento,
                         Clock relogio) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
        this.relogio = relogio;
    }

    @Transactional
    public Consulta agendar(DadosAgendamentoConsulta dados) {
        Paciente paciente = pacienteRepository.findById(dados.idPaciente())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado."));

        Medico medicoInformado = null;
        if (dados.idMedico() != null) {
            medicoInformado = medicoRepository.findById(dados.idMedico())
                    .orElseThrow(() -> new EntityNotFoundException("Médico não encontrado."));
        }

        for (ValidadorAgendamentoConsulta validador : validadoresAgendamento) {
            validador.validar(dados, paciente, medicoInformado);
        }

        Medico medico = medicoInformado != null
                ? medicoInformado
                : sortearMedicoDisponivel(dados.dataHora());

        return consultaRepository.save(new Consulta(paciente, medico, dados.dataHora()));
    }

    @Transactional
    public void cancelar(Long idConsulta, DadosCancelamentoConsulta dados) {
        Consulta consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada."));

        LocalDateTime agora = LocalDateTime.now(relogio);
        for (ValidadorCancelamentoConsulta validador : validadoresCancelamento) {
            validador.validar(consulta, agora);
        }

        consulta.cancelar(dados.motivo());
    }

    /** Sorteia, entre os médicos ativos, um que esteja livre no horário. */
    private Medico sortearMedicoDisponivel(LocalDateTime dataHora) {
        List<Medico> disponiveis = medicoRepository.findAllByAtivoTrue().stream()
                .filter(medico -> !consultaRepository
                        .existsByMedicoIdAndDataHoraAndMotivoCancelamentoIsNull(medico.getId(), dataHora))
                .toList();

        if (disponiveis.isEmpty()) {
            throw new RegraDeNegocioException("Não há médico disponível neste horário.");
        }
        return disponiveis.get(ThreadLocalRandom.current().nextInt(disponiveis.size()));
    }
}
