package com.example.saberpro.controller;

import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.FacultadRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import com.example.saberpro.service.ResultadoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ReporteController {
    private final ResultadoSaberProRepository resultadoRepository;
    private final FacultadRepository facultadRepository;
    private final ResultadoService resultadoService;

    public ReporteController(ResultadoSaberProRepository resultadoRepository,
                             FacultadRepository facultadRepository,
                             ResultadoService resultadoService) {
        this.resultadoRepository = resultadoRepository;
        this.facultadRepository = facultadRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/coordinacion/informes/general")
    public String informeGeneral(Model model) {
        cargarModeloGeneral(model, resultadoService.todosOrdenados());
        return "informes/general";
    }

    @GetMapping("/coordinacion/informes/detalle/{id}")
    public String detalleCoordinacion(@PathVariable Long id, Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findById(id).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "informes/detalle";
    }

    @GetMapping("/coordinacion/informes/beneficios")
    public String beneficiosCoordinacion(Model model) {
        cargarModeloBeneficios(model, resultadoService.todosOrdenados());
        return "informes/beneficios";
    }

    @GetMapping("/docente/reportes")
    public String reportesDocente(@RequestParam(required = false) Long facultadId,
                                  @RequestParam(required = false) String cedula,
                                  Model model) {
        List<ResultadoSaberPro> resultados = facultadId != null
                ? resultadoService.filtrarPorFacultad(facultadId)
                : resultadoService.filtrarPorCedula(cedula);
        model.addAttribute("facultades", facultadRepository.findAll());
        model.addAttribute("facultadId", facultadId);
        model.addAttribute("cedula", cedula);
        cargarModeloGeneral(model, resultados);
        return "docente/reportes";
    }

    @GetMapping("/docente/resultados/{id}")
    public String detalleDocente(@PathVariable Long id, Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findById(id).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "informes/detalle";
    }

    @GetMapping("/docente/informes/beneficios")
    public String beneficiosDocente(Model model) {
        cargarModeloBeneficios(model, resultadoService.todosOrdenados());
        return "informes/beneficios";
    }

    private void cargarModeloGeneral(Model model, List<ResultadoSaberPro> resultados) {
        model.addAttribute("resultados", resultados);
        model.addAttribute("promedio", Math.round(resultados.stream()
                .filter(ResultadoSaberPro::presentado)
                .mapToInt(ResultadoSaberPro::getPuntajeGlobal)
                .average()
                .orElse(0) * 10.0) / 10.0);
        model.addAttribute("presentados", resultados.stream().filter(ResultadoSaberPro::presentado).count());
        model.addAttribute("anulados", resultados.stream().filter(r -> "ANULADO".equalsIgnoreCase(r.getEstado())).count());
        model.addAttribute("conBeneficio", resultados.stream().filter(r -> !resultadoService.beneficiosPara(r).isEmpty()).count());
    }

    private void cargarModeloBeneficios(Model model, List<ResultadoSaberPro> resultados) {
        model.addAttribute("resultados", resultados);
        model.addAttribute("resultadoService", resultadoService);
    }
}
