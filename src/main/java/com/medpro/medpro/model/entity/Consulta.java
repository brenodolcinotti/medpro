package com.medpro.medpro.model.entity;

import com.medpro.medpro.enums.MotivoCancelamento;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Consulta agendada entre um paciente e um médico. A duração é fixa de 1 hora. */
@Entity
@Table(name = "consultas")
public class Consulta {

    public static final int DURACAO_EM_HORAS = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_cancelamento", length = 30)
    private MotivoCancelamento motivoCancelamento;

    /** Construtor exigido pelo JPA. */
    protected Consulta() {
    }

    public Consulta(Paciente paciente, Medico medico, LocalDateTime dataHora) {
        this.paciente = paciente;
        this.medico = medico;
        this.dataHora = dataHora;
    }

    /** Registra o cancelamento. A consulta fica preservada, identificada como cancelada. */
    public void cancelar(MotivoCancelamento motivo) {
        this.motivoCancelamento = motivo;
    }

    public boolean isCancelada() {
        return motivoCancelamento != null;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHora.plusHours(DURACAO_EM_HORAS);
    }

    public Long getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public Medico getMedico() { return medico; }
    public LocalDateTime getDataHora() { return dataHora; }
    public MotivoCancelamento getMotivoCancelamento() { return motivoCancelamento; }
}
