package com.academia.repository;

import com.academia.dto.RankingDTO;
import com.academia.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {


    List<Aluno> findByAtivoTrue();

    boolean existsByEmail(String email);

    @Query("""
            SELECT new com.academia.dto.RankingDTO(a.nome, COUNT(at))
            FROM AlunoTreino at
            JOIN at.aluno a
            WHERE at.statusConclusao = com.academia.enums.StatusConclusao.CONCLUIDO
            GROUP BY a.id, a.nome
            ORDER BY COUNT(at) DESC
            """)
    List<RankingDTO> buscarRanking();
}
