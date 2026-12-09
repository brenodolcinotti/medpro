package com.medpro.medpro.model.entity;

import com.medpro.medpro.enums.Especialidade;
import com.medpro.medpro.model.dto.DadosCadastroMedico;
import jakarta.persistence.*;

@Entity
@Table(name = "medicos")
public class Medico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 6)
    private String crm;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private Especialidade especialidade;

    @Embedded
    private Endereco endereco;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Medico() {}

    public Medico(DadosCadastroMedico dados) {
        atualizarInformacoes(dados);
    }

    public void atualizarInformacoes(DadosCadastroMedico dados) {
        if (dados == null) throw new IllegalArgumentException("Os dados do médico são obrigatórios.");
        this.nome = normalizar(dados.nome());
        this.email = normalizar(dados.email());
        this.telefone = normalizar(dados.telefone());
        this.crm = normalizar(dados.crm());
        this.especialidade = dados.especialidade();
        this.endereco = new Endereco(dados.endereco());
    }

    private static String normalizar(String valor) { return valor == null ? null : valor.trim(); }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getCrm() { return crm; }
    public String getTelefone() { return telefone; }
    public Especialidade getEspecialidade() { return especialidade; }
    public Endereco getEndereco() { return endereco; }
    public boolean isAtivo() { return ativo; }

    /** Marca o médico como inativo: ele deixa de poder receber novas consultas. */
    public void inativar() { this.ativo = false; }
}
