package com.medpro.medpro.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/** DTO de entrada para o cadastro e a atualização de pacientes. */
public record DadosCadastroPaciente(
        @NotBlank(message = "O nome é obrigatório.") String nome,
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um endereço de e-mail válido.") String email,
        @NotBlank(message = "O telefone é obrigatório.") String telefone,
        @NotBlank(message = "O CPF é obrigatório.")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter exatamente 11 números, sem pontos ou traços.") String cpf,
        LocalDate dataNascimento,
        @NotNull(message = "O endereço é obrigatório.") @Valid DadosEndereco endereco) {

    /** Construtor de compatibilidade com chamadas antigas sem data de nascimento. */
    public DadosCadastroPaciente(String nome, String email, String telefone, String cpf,
                                 DadosEndereco endereco) {
        this(nome, email, telefone, cpf, null, endereco);
    }
}
