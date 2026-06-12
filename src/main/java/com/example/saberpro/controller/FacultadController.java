package com.example.saberpro.controller;

import com.example.saberpro.model.Facultad;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/facultades")
public class FacultadController {
    private final FacultadRepository facultadRepository;

    public FacultadController(FacultadRepository facultadRepository) {
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/facultades";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("facultad", new Facultad());
        return "admin/facultad-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("facultad", facultadRepository.findById(id).orElse(new Facultad()));
        return "admin/facultad-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Facultad facultad) {
        facultadRepository.save(facultad);
        return "redirect:/admin/facultades";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        try { facultadRepository.deleteById(id); } catch (Exception ignored) {}
        return "redirect:/admin/facultades";
    }
}
