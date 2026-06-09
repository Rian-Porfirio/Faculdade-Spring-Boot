package com.academia.repository;

import com.academia.entity.Plano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanoRepository extends JpaRepository<Plano, Long> {
    Optional<Plano> findByNomePlano(String nomePlano);
}
