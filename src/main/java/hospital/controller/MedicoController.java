package hospital.controller;

import hospital.dto.request.MedicoRequest;
import hospital.dto.response.MedicoRankingResponse;
import hospital.dto.response.MedicoResponse;
import hospital.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @PostMapping
    public ResponseEntity<MedicoResponse> cadastrar(@Valid @RequestBody MedicoRequest requisicao) {
        MedicoResponse resposta = medicoService.cadastrar(requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<MedicoResponse>> listar() {
        return ResponseEntity.ok(medicoService.listarTodos());
    }

    @GetMapping("/ranking-consultas")
    public ResponseEntity<List<MedicoRankingResponse>> rankingPorConsultas() {
        return ResponseEntity.ok(medicoService.buscarRankingPorConsultas());
    }
}
