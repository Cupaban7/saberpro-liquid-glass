package com.example.saberpro.controller;

import com.example.saberpro.model.Director;
import com.example.saberpro.repository.DirectorRepository;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/directores")
public class DirectorController {
    private final DirectorRepository directorRepository;
    private final FacultadRepository facultadRepository;

    public DirectorController(DirectorRepository directorRepository, FacultadRepository facultadRepository) {
        this.directorRepository = directorRepository;
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("directores", directorRepository.findAll());
        return "admin/directores";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("director", new Director());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/director-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("director", directorRepository.findById(id).orElse(new Director()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/director-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Director director, @RequestParam Long facultadId) {
        director.setFacultad(facultadRepository.findById(facultadId).orElse(null));
        directorRepository.save(director);
        return "redirect:/admin/directores";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        directorRepository.deleteById(id);
        return "redirect:/admin/directores";
    }
}
