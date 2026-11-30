package com.medpro.medpro.model.dto;

import com.medpro.medpro.model.entity.Paciente;
import java.time.LocalDate;

public record DadosListagemPaciente(
        Long id, String nome, String email, String telefone, String cpf,
        LocalDate dataNascimento, DadosEndereco endereco) {
    public DadosListagemPaciente(Paciente paciente) {
        this(paciente.getId(), paciente.getNome(), paciente.getEmail(), paciente.getTelefone(),
                paciente.getCpf(), paciente.getDataNascimento(),
                new DadosEndereco(paciente.getEndereco().getLogradouro(), paciente.getEndereco().getBairro(),
                        paciente.getEndereco().getCep(), paciente.getEndereco().getCidade(),
                        paciente.getEndereco().getUf(), paciente.getEndereco().getNumero(),
                        paciente.getEndereco().getComplemento()));
    }
}
