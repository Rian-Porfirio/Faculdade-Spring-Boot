package com.example.passagensapi.controllers;

import com.example.passagensapi.dtos.PassagemRequestDTO;
import com.example.passagensapi.dtos.PassagemResponseDTO;
import com.example.passagensapi.services.PassagemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/passagens")
public class PassagemController {

    private final PassagemService passagemService;

    public PassagemController(PassagemService passagemService) {
        this.passagemService = passagemService;
    }

    @GetMapping
    public ResponseEntity<List<PassagemResponseDTO>> listarTodas() {
        return ResponseEntity.ok(passagemService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PassagemResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(passagemService.buscarPorId(id));
    }

    @GetMapping("/busca")
    public ResponseEntity<List<PassagemResponseDTO>> buscarPorDestino(
            @RequestParam String destino) {
        return ResponseEntity.ok(passagemService.buscarPorDestino(destino));
    }

    @PostMapping
    public ResponseEntity<PassagemResponseDTO> criar(
            @RequestBody PassagemRequestDTO dto) {
        PassagemResponseDTO criada = passagemService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PassagemResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestBody PassagemRequestDTO dto) {
        return ResponseEntity.ok(passagemService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        passagemService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
