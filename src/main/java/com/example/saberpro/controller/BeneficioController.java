package com.example.saberpro.controller;

import com.example.saberpro.model.Beneficio;
import com.example.saberpro.repository.BeneficioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BeneficioController {
    private final BeneficioRepository beneficioRepository;

    public BeneficioController(BeneficioRepository beneficioRepository) {
        this.beneficioRepository = beneficioRepository;
    }

    @GetMapping("/admin/beneficios")
    public String listar(Model model) {
        model.addAttribute("beneficios", beneficioRepository.findAll());
        return "admin/beneficios";
    }

    @GetMapping("/admin/beneficios/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("beneficio", new Beneficio());
        return "admin/beneficio-form";
    }

    @GetMapping("/admin/beneficios/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("beneficio", beneficioRepository.findById(id).orElse(new Beneficio()));
        return "admin/beneficio-form";
    }

    @PostMapping("/admin/beneficios/guardar")
    public String guardar(@ModelAttribute Beneficio beneficio) {
        beneficioRepository.save(beneficio);
        return "redirect:/admin/beneficios";
    }

    @GetMapping("/admin/beneficios/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        beneficioRepository.deleteById(id);
        return "redirect:/admin/beneficios";
    }

    @GetMapping("/beneficios/resolucion")
    public String resolucion(Model model) {
        model.addAttribute("beneficios", beneficioRepository.findByActivoTrue());
        return "beneficios/resolucion";
    }
}
