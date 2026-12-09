package com.medpro.medpro.model.entity;

import com.medpro.medpro.model.dto.DadosCadastroPaciente;
import jakarta.persistence.*;
import java.time.LocalDate;

/** Entidade JPA que representa um paciente cadastrado na clínica. */
@Entity
@Table(name = "pacientes")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Embedded
    private Endereco endereco;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Paciente() {
    }

    public Paciente(DadosCadastroPaciente dados) {
        atualizarInformacoes(dados);
    }

    public void atualizarInformacoes(DadosCadastroPaciente dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados do paciente são obrigatórios.");
        }
        this.nome = normalizar(dados.nome());
        this.email = normalizar(dados.email());
        this.telefone = normalizar(dados.telefone());
        this.cpf = normalizar(dados.cpf());
        this.dataNascimento = dados.dataNascimento();
        this.endereco = new Endereco(dados.endereco());
    }

    private static String normalizar(String valor) {
        return valor == null ? null : valor.trim();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getCpf() { return cpf; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public Endereco getEndereco() { return endereco; }
    public boolean isAtivo() { return ativo; }

    /** Marca o paciente como inativo: ele deixa de poder receber novas consultas. */
    public void inativar() { this.ativo = false; }
}
