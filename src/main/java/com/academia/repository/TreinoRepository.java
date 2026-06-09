package com.academia.repository;

import com.academia.entity.Treino;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TreinoRepository extends JpaRepository<Treino, Long> {
    List<Treino> findByInstrutorId(Long instrutorId);
}
