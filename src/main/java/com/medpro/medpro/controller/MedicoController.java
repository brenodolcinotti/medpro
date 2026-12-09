package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosCadastroMedico;
import com.medpro.medpro.model.dto.DadosDetalhamentoMedico;
import com.medpro.medpro.model.dto.DadosListagemMedico;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.repository.MedicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/** Endpoints REST de cadastro, listagem, atualização, exclusão e detalhe de médicos. */
@RestController
@RequestMapping("/medicos")
public class MedicoController {

    private final MedicoRepository medicoRepository;

    public MedicoController(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoMedico> cadastrar(
            @RequestBody @Valid DadosCadastroMedico dados,
            UriComponentsBuilder uriBuilder) {
        Medico medicoSalvo = medicoRepository.save(new Medico(dados));
        var uri = uriBuilder.path("/medicos/{id}")
                .buildAndExpand(medicoSalvo.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoMedico(medicoSalvo));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemMedico>> listar(
            @PageableDefault(size = 100, sort = "nome") Pageable paginacao) {
        var pagina = medicoRepository.findAll(paginacao).map(DadosListagemMedico::new);
        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoMedico> detalhar(@PathVariable Long id) {
        var medico = buscarMedico(id);
        return ResponseEntity.ok(new DadosDetalhamentoMedico(medico));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoMedico> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid DadosCadastroMedico dados) {
        var medico = buscarMedico(id);
        medico.atualizarInformacoes(dados);
        return ResponseEntity.ok(new DadosDetalhamentoMedico(medico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        var medico = buscarMedico(id);
        medicoRepository.delete(medico);
        return ResponseEntity.noContent().build();
    }

    /** Inativa o médico: ele não poderá mais receber novas consultas. */
    @PatchMapping("/{id}/inativacao")
    @Transactional
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        buscarMedico(id).inativar();
        return ResponseEntity.noContent().build();
    }

    private Medico buscarMedico(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Médico não encontrado."));
    }
}
