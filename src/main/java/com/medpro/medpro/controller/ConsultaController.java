package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.dto.DadosDetalhamentoConsulta;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.service.AgendaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/** Endpoints de agendamento, listagem e cancelamento de consultas. Todas exigem token JWT. */
@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final AgendaService agendaService;
    private final ConsultaRepository consultaRepository;

    public ConsultaController(AgendaService agendaService, ConsultaRepository consultaRepository) {
        this.agendaService = agendaService;
        this.consultaRepository = consultaRepository;
    }

    @PostMapping
    public ResponseEntity<DadosDetalhamentoConsulta> agendar(
            @RequestBody @Valid DadosAgendamentoConsulta dados,
            UriComponentsBuilder uriBuilder) {
        var consulta = agendaService.agendar(dados);
        var uri = uriBuilder.path("/consultas/{id}")
                .buildAndExpand(consulta.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoConsulta(consulta));
    }

    @GetMapping
    public ResponseEntity<Page<DadosDetalhamentoConsulta>> listar(
            @PageableDefault(size = 100, sort = "dataHora") Pageable paginacao) {
        var pagina = consultaRepository.findAll(paginacao).map(DadosDetalhamentoConsulta::new);
        return ResponseEntity.ok(pagina);
    }

    @PostMapping("/{id}/cancelamento")
    public ResponseEntity<Void> cancelar(
            @PathVariable Long id,
            @RequestBody @Valid DadosCancelamentoConsulta dados) {
        agendaService.cancelar(id, dados);
        return ResponseEntity.noContent().build();
    }
}
