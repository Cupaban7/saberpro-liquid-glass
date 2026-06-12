package com.example.saberpro.controller;

import com.example.saberpro.repository.*;
import com.example.saberpro.service.ResultadoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final FacultadRepository facultadRepository;
    private final DirectorRepository directorRepository;
    private final DocenteRepository docenteRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResultadoService resultadoService;

    public DashboardController(FacultadRepository facultadRepository,
                               DirectorRepository directorRepository,
                               DocenteRepository docenteRepository,
                               EstudianteRepository estudianteRepository,
                               ResultadoService resultadoService) {
        this.facultadRepository = facultadRepository;
        this.directorRepository = directorRepository;
        this.docenteRepository = docenteRepository;
        this.estudianteRepository = estudianteRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("totalFacultades", facultadRepository.count());
        model.addAttribute("totalDirectores", directorRepository.count());
        model.addAttribute("totalDocentes", docenteRepository.count());
        model.addAttribute("totalEstudiantes", estudianteRepository.count());
        model.addAttribute("promedio", Math.round(resultadoService.promedioGlobal() * 10.0) / 10.0);
        model.addAttribute("presentados", resultadoService.presentados());
        model.addAttribute("anulados", resultadoService.anulados());
        model.addAttribute("conBeneficio", resultadoService.estudiantesConBeneficio());
        model.addAttribute("mejor", resultadoService.mejorResultado().orElse(null));

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
            return "dashboard/admin";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_COORDINACION"))) {
            return "dashboard/coordinacion";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCENTE"))) {
            return "dashboard/docente";
        }
        return "dashboard/estudiante";
    }
}
