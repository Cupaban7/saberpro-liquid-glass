package com.example.saberpro.service;

import com.example.saberpro.model.Beneficio;
import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.BeneficioRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ResultadoService {
    private final ResultadoSaberProRepository resultadoRepository;
    private final BeneficioRepository beneficioRepository;

    public ResultadoService(ResultadoSaberProRepository resultadoRepository, BeneficioRepository beneficioRepository) {
        this.resultadoRepository = resultadoRepository;
        this.beneficioRepository = beneficioRepository;
    }

    public List<ResultadoSaberPro> todosOrdenados() {
        return resultadoRepository.findAll().stream()
                .sorted(Comparator.comparing(r -> r.getPuntajeGlobal() == null ? -1 : r.getPuntajeGlobal(), Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public double promedioGlobal() {
        return resultadoRepository.findAll().stream()
                .filter(ResultadoSaberPro::presentado)
                .mapToInt(ResultadoSaberPro::getPuntajeGlobal)
                .average()
                .orElse(0);
    }

    public long presentados() {
        return resultadoRepository.findAll().stream().filter(ResultadoSaberPro::presentado).count();
    }

    public long anulados() {
        return resultadoRepository.findAll().stream().filter(r -> "ANULADO".equalsIgnoreCase(r.getEstado())).count();
    }

    public Optional<ResultadoSaberPro> mejorResultado() {
        return resultadoRepository.findAll().stream()
                .filter(ResultadoSaberPro::presentado)
                .max(Comparator.comparing(ResultadoSaberPro::getPuntajeGlobal));
    }

    public List<ResultadoSaberPro> filtrarPorFacultad(Long facultadId) {
        return resultadoRepository.findAll().stream()
                .filter(r -> r.getEstudiante() != null && r.getEstudiante().getFacultad() != null)
                .filter(r -> facultadId == null || r.getEstudiante().getFacultad().getId().equals(facultadId))
                .collect(Collectors.toList());
    }

    public List<ResultadoSaberPro> filtrarPorCedula(String cedula) {
        String filtro = cedula == null ? "" : cedula.trim().toLowerCase();
        return resultadoRepository.findAll().stream()
                .filter(r -> r.getEstudiante() != null)
                .filter(r -> filtro.isEmpty() || r.getEstudiante().getNumeroDocumento().toLowerCase().contains(filtro))
                .collect(Collectors.toList());
    }

    public List<Beneficio> beneficiosPara(ResultadoSaberPro resultado) {
        return beneficioRepository.findByActivoTrue().stream()
                .filter(b -> b.aplicaPara(resultado))
                .sorted(Comparator.comparing(b -> b.getPuntajeMinimo() == null ? 0 : b.getPuntajeMinimo()))
                .collect(Collectors.toList());
    }

    public long estudiantesConBeneficio() {
        return resultadoRepository.findAll().stream()
                .filter(r -> !beneficiosPara(r).isEmpty())
                .count();
    }
}
