package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosCadastroPaciente;
import com.medpro.medpro.model.dto.DadosDetalhamentoPaciente;
import com.medpro.medpro.model.dto.DadosListagemPaciente;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.PacienteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/** Endpoints REST de cadastro, listagem, atualização, exclusão e detalhe de pacientes. */
@RestController
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteRepository pacienteRepository;

    public PacienteController(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoPaciente> cadastrar(
            @RequestBody @Valid DadosCadastroPaciente dados,
            UriComponentsBuilder uriBuilder) {

        Paciente pacienteSalvo = pacienteRepository.save(new Paciente(dados));
        var uri = uriBuilder.path("/pacientes/{id}")
                .buildAndExpand(pacienteSalvo.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoPaciente(pacienteSalvo));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemPaciente>> listar(
            @PageableDefault(size = 100, sort = "nome") Pageable paginacao) {
        var pagina = pacienteRepository.findAll(paginacao).map(DadosListagemPaciente::new);
        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoPaciente> detalhar(@PathVariable Long id) {
        var paciente = buscarPaciente(id);
        return ResponseEntity.ok(new DadosDetalhamentoPaciente(paciente));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoPaciente> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid DadosCadastroPaciente dados) {
        var paciente = buscarPaciente(id);
        paciente.atualizarInformacoes(dados);
        return ResponseEntity.ok(new DadosDetalhamentoPaciente(paciente));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        var paciente = buscarPaciente(id);
        pacienteRepository.delete(paciente);
        return ResponseEntity.noContent().build();
    }

    /** Inativa o paciente: ele não poderá mais receber novas consultas. */
    @PatchMapping("/{id}/inativacao")
    @Transactional
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        buscarPaciente(id).inativar();
        return ResponseEntity.noContent().build();
    }

    private Paciente buscarPaciente(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado."));
    }
}
