package com.academia.repository;

import com.academia.entity.Instrutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstrutorRepository extends JpaRepository<Instrutor, Long> {
    Optional<Instrutor> findByCref(String cref);
}
