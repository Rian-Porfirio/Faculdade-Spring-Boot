package com.academia.service;

import com.academia.dto.AlunoRequestDTO;
import com.academia.dto.RankingDTO;
import com.academia.entity.Aluno;
import com.academia.entity.Plano;
import com.academia.repository.AlunoRepository;
import com.academia.repository.PlanoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final PlanoRepository planoRepository;

    public Aluno cadastrar(AlunoRequestDTO dto) {
        if (alunoRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email ja cadastrado");
        }

        Plano plano = null;
        if (dto.getPlanoId() != null) {
            plano = planoRepository.findById(dto.getPlanoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Plano nao encontrado"));
        }

        Aluno aluno = Aluno.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .dataNascimento(dto.getDataNascimento())
                .ativo(dto.getAtivo() != null ? dto.getAtivo() : Boolean.TRUE)
                .plano(plano)
                .build();

        return alunoRepository.save(aluno);
    }

    public List<Aluno> listarAtivos() {
        return alunoRepository.findByAtivoTrue();
    }

    public List<RankingDTO> ranking() {
        return alunoRepository.buscarRanking();
    }
}
