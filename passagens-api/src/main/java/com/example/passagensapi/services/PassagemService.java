package com.example.passagensapi.services;

import com.example.passagensapi.dtos.PassagemRequestDTO;
import com.example.passagensapi.dtos.PassagemResponseDTO;
import com.example.passagensapi.mappers.PassagemMapper;
import com.example.passagensapi.models.Passagem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PassagemService {

    private List<Passagem> passagens = new ArrayList<>();
    private Long idCounter = 1L;

    private final PassagemMapper passagemMapper;

    public PassagemService(PassagemMapper passagemMapper) {
        this.passagemMapper = passagemMapper;
        seedData();
    }

    private void seedData() {
        Passagem p1 = new Passagem(idCounter++, "Ana Silva",   12,
                "São Paulo (Tietê)", "Rio de Janeiro (Novo Rio)",
                LocalDate.of(2025, 7, 10), "CONFIRMADO");

        Passagem p2 = new Passagem(idCounter++, "Carlos Souza", 7,
                "Brasília (Rodoviária do Plano Piloto)",
                "Fortaleza (Rodoviária Engenheiro João Thomé)",
                LocalDate.of(2025, 8, 5), "PENDENTE");

        Passagem p3 = new Passagem(idCounter++, "Marina Costa", 22,
                "Curitiba (Rodoviária de Curitiba)",
                "Florianópolis (TICEN)",
                LocalDate.of(2025, 9, 20), "CONFIRMADO");

        passagens.add(p1);
        passagens.add(p2);
        passagens.add(p3);
    }

    public List<PassagemResponseDTO> listarTodas() {
        return passagens.stream()
                .map(passagemMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public PassagemResponseDTO buscarPorId(Long id) {
        return passagens.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(passagemMapper::toResponseDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Passagem com id " + id + " não encontrada."));
    }

    public PassagemResponseDTO criar(PassagemRequestDTO dto) {
        boolean assentoOcupado = passagens.stream()
                .anyMatch(p -> p.getAssento().equals(dto.getAssento()));

        if (assentoOcupado) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assento " + dto.getAssento() + " já está ocupado.");
        }

        Passagem novaPassagem = passagemMapper.toEntity(dto);
        novaPassagem.setId(idCounter++);
        passagens.add(novaPassagem);

        return passagemMapper.toResponseDTO(novaPassagem);
    }

    public PassagemResponseDTO atualizar(Long id, PassagemRequestDTO dto) {
        Passagem passagem = passagens.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Passagem com id " + id + " não encontrada."));

        passagemMapper.updateEntityFromDTO(dto, passagem);

        return passagemMapper.toResponseDTO(passagem);
    }

    public void remover(Long id) {
        buscarPorId(id);
        passagens.removeIf(p -> p.getId().equals(id));
    }

    public List<PassagemResponseDTO> buscarPorDestino(String destino) {
        return passagens.stream()
                .filter(p -> p.getDestino().toLowerCase()
                              .contains(destino.toLowerCase()))
                .map(passagemMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
