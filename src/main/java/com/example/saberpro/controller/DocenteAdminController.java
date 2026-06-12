package com.example.saberpro.controller;

import com.example.saberpro.model.Docente;
import com.example.saberpro.repository.DocenteRepository;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/docentes")
public class DocenteAdminController {
    private final DocenteRepository docenteRepository;
    private final FacultadRepository facultadRepository;

    public DocenteAdminController(DocenteRepository docenteRepository, FacultadRepository facultadRepository) {
        this.docenteRepository = docenteRepository;
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("docentes", docenteRepository.findAll());
        return "admin/docentes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("docente", new Docente());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/docente-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("docente", docenteRepository.findById(id).orElse(new Docente()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/docente-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Docente docente, @RequestParam Long facultadId) {
        docente.setFacultad(facultadRepository.findById(facultadId).orElse(null));
        docenteRepository.save(docente);
        return "redirect:/admin/docentes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        docenteRepository.deleteById(id);
        return "redirect:/admin/docentes";
    }
}
