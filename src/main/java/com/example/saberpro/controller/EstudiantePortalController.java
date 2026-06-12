package com.example.saberpro.controller;

import com.example.saberpro.model.Estudiante;
import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.EstudianteRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import com.example.saberpro.service.ResultadoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/estudiante")
public class EstudiantePortalController {
    private final EstudianteRepository estudianteRepository;
    private final ResultadoSaberProRepository resultadoRepository;
    private final ResultadoService resultadoService;

    public EstudiantePortalController(EstudianteRepository estudianteRepository,
                                      ResultadoSaberProRepository resultadoRepository,
                                      ResultadoService resultadoService) {
        this.estudianteRepository = estudianteRepository;
        this.resultadoRepository = resultadoRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/datos")
    public String datos(Model model, Authentication authentication) {
        model.addAttribute("estudiante", estudianteActual(authentication));
        return "estudiante/datos";
    }

    @GetMapping("/resultado")
    public String ultimoResultado(Model model, Authentication authentication) {
        ResultadoSaberPro resultado = resultadoRepository.findByEstudianteId(estudianteActual(authentication).getId()).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "estudiante/resultado";
    }

    @GetMapping("/resultados")
    public String todosResultados(Model model, Authentication authentication) {
        model.addAttribute("resultados", resultadoRepository.findByEstudianteId(estudianteActual(authentication).getId()).stream().toList());
        return "estudiante/resultados";
    }

    @GetMapping("/beneficios")
    public String beneficios(Model model, Authentication authentication) {
        ResultadoSaberPro resultado = resultadoRepository.findByEstudianteId(estudianteActual(authentication).getId()).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "estudiante/beneficios";
    }

    @GetMapping("/pago")
    public String pago(Model model, Authentication authentication) {
        model.addAttribute("estudiante", estudianteActual(authentication));
        return "estudiante/pago";
    }

    @PostMapping("/pago")
    public String cargarPago(@RequestParam("archivo") MultipartFile archivo, Authentication authentication) {
        Estudiante estudiante = estudianteActual(authentication);
        if (!archivo.isEmpty()) {
            estudiante.setComprobantePago(archivo.getOriginalFilename());
            estudianteRepository.save(estudiante);
        }
        return "redirect:/estudiante/pago?ok";
    }

    private Estudiante estudianteActual(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return estudianteRepository.findByNumeroDocumento(authentication.getName())
                    .orElseGet(() -> estudianteRepository.findByNumeroDocumento("1000000001")
                            .orElseGet(() -> estudianteRepository.findAll().stream().findFirst().orElse(new Estudiante())));
        }
        return estudianteRepository.findByNumeroDocumento("1000000001")
                .orElseGet(() -> estudianteRepository.findAll().stream().findFirst().orElse(new Estudiante()));
    }
}
