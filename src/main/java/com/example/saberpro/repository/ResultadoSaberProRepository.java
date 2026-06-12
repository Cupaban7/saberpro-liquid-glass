package com.example.saberpro.repository;

import com.example.saberpro.model.ResultadoSaberPro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResultadoSaberProRepository extends JpaRepository<ResultadoSaberPro, Long> {
    Optional<ResultadoSaberPro> findByEstudianteId(Long estudianteId);
}
