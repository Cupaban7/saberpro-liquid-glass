package com.example.saberpro.repository;

import com.example.saberpro.model.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {
    List<Beneficio> findByActivoTrue();
}
