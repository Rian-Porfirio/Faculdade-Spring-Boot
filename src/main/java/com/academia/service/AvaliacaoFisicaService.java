package com.academia.service;

import com.academia.document.AvaliacaoFisica;
import com.academia.dto.AvaliacaoFisicaRequestDTO;
import com.academia.repository.AvaliacaoFisicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvaliacaoFisicaService {

    private final AvaliacaoFisicaRepository avaliacaoFisicaRepository;

    public AvaliacaoFisica cadastrar(AvaliacaoFisicaRequestDTO dto) {
        AvaliacaoFisica avaliacao = AvaliacaoFisica.builder()
                .alunoId(dto.getAlunoId())
                .peso(dto.getPeso())
                .altura(dto.getAltura())
                .percentualGordura(dto.getPercentualGordura())
                .anotacoesMedicas(dto.getAnotacoesMedicas())
                .build();

        return avaliacaoFisicaRepository.save(avaliacao);
    }

    public List<AvaliacaoFisica> buscarPorAluno(Long alunoId) {
        return avaliacaoFisicaRepository.findByAlunoId(alunoId);
    }
}
