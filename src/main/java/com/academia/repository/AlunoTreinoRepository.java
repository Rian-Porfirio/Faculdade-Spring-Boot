package com.academia.repository;

import com.academia.entity.AlunoTreino;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlunoTreinoRepository extends JpaRepository<AlunoTreino, Long> {
    List<AlunoTreino> findByAlunoId(Long alunoId);
}
