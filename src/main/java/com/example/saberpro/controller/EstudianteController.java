package com.example.saberpro.controller;

import com.example.saberpro.config.SecurityConfig;
import com.example.saberpro.model.Estudiante;
import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.EstudianteRepository;
import com.example.saberpro.repository.FacultadRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;

@Controller
@RequestMapping("/coordinacion/estudiantes")
public class EstudianteController {
    private final EstudianteRepository estudianteRepository;
    private final FacultadRepository facultadRepository;
    private final ResultadoSaberProRepository resultadoRepository;

    public EstudianteController(EstudianteRepository estudianteRepository,
                                FacultadRepository facultadRepository,
                                ResultadoSaberProRepository resultadoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.facultadRepository = facultadRepository;
        this.resultadoRepository = resultadoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("estudiantes", estudianteRepository.findAll());
        model.addAttribute("resultadoRepository", resultadoRepository);
        return "coordinacion/estudiantes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "coordinacion/estudiante-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteRepository.findById(id).orElse(new Estudiante()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "coordinacion/estudiante-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Estudiante estudiante, @RequestParam Long facultadId) {
        estudiante.setFacultad(facultadRepository.findById(facultadId).orElse(null));

        if (estudiante.getFacultad() != null && (estudiante.getPrograma() == null || estudiante.getPrograma().isBlank())) {
            estudiante.setPrograma(estudiante.getFacultad().getPrograma());
        }

        if (estudiante.getId() == null || estudiante.getNumeroRegistro() == null || estudiante.getNumeroRegistro().isBlank()) {
            estudiante.setNumeroRegistro(generarNumeroRegistro());
        }

        if (estudiante.getClaveAcceso() == null || estudiante.getClaveAcceso().isBlank()) {
            estudiante.setClaveAcceso(SecurityConfig.generarClaveEstudiante(estudiante.getNumeroDocumento()));
        }

        estudianteRepository.save(estudiante);
        return "redirect:/coordinacion/estudiantes";
    }

    @GetMapping("/resultado/{id}")
    public String formularioResultado(@PathVariable Long id, Model model) {
        Estudiante estudiante = estudianteRepository.findById(id).orElse(null);
        if (estudiante == null) {
            return "redirect:/coordinacion/estudiantes";
        }

        ResultadoSaberPro resultado = resultadoRepository.findByEstudianteId(id).orElseGet(() -> {
            ResultadoSaberPro nuevo = new ResultadoSaberPro();
            nuevo.setEstudiante(estudiante);
            nuevo.setNumeroRegistro(estudiante.getNumeroRegistro());
            nuevo.setEstado("PRESENTADO");
            nuevo.setFechaRegistro(LocalDate.now());
            return nuevo;
        });

        if (resultado.getFechaRegistro() == null) {
            resultado.setFechaRegistro(LocalDate.now());
        }
        if (resultado.getNumeroRegistro() == null || resultado.getNumeroRegistro().isBlank()) {
            resultado.setNumeroRegistro(estudiante.getNumeroRegistro());
        }

        model.addAttribute("estudiante", estudiante);
        model.addAttribute("resultado", resultado);
        return "coordinacion/resultado-form";
    }

    @PostMapping("/resultado/guardar")
    public String guardarResultado(@ModelAttribute ResultadoSaberPro resultado,
                                   @RequestParam Long estudianteId) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId).orElse(null);
        if (estudiante == null) {
            return "redirect:/coordinacion/estudiantes";
        }

        if (resultado.getId() == null) {
            resultadoRepository.findByEstudianteId(estudianteId).ifPresent(existente -> resultado.setId(existente.getId()));
        }

        resultado.setEstudiante(estudiante);
        resultado.setNumeroRegistro(estudiante.getNumeroRegistro());

        if (resultado.getFechaRegistro() == null) {
            resultado.setFechaRegistro(LocalDate.now());
        }

        normalizarResultado(resultado);
        resultadoRepository.save(resultado);

        return "redirect:/coordinacion/estudiantes?resultadoGuardado";
    }

    private void normalizarResultado(ResultadoSaberPro resultado) {
        if (resultado.getEstado() == null || resultado.getEstado().isBlank()) {
            resultado.setEstado("PRESENTADO");
        }

        normalizarPuntajes(resultado);

        if ("ANULADO".equalsIgnoreCase(resultado.getEstado()) || "PENDIENTE".equalsIgnoreCase(resultado.getEstado())) {
            resultado.setPuntajeGlobal(null);
            resultado.setNivelGlobal("Sin nivel");
            resultado.setNivelInglesMarco("Sin nivel");
            return;
        }

        resultado.setPuntajeGlobal(calcularPuntajeGlobal(resultado));
        resultado.setNivelGlobal(nivelPorPuntaje(resultado.getPuntajeGlobal()));

        if (resultado.getNivelComunicacion() == null || resultado.getNivelComunicacion().isBlank()) {
            resultado.setNivelComunicacion(nivelPorPuntaje(resultado.getComunicacionEscrita()));
        }
        if (resultado.getNivelRazonamiento() == null || resultado.getNivelRazonamiento().isBlank()) {
            resultado.setNivelRazonamiento(nivelPorPuntaje(resultado.getRazonamientoCuantitativo()));
        }
        if (resultado.getNivelLectura() == null || resultado.getNivelLectura().isBlank()) {
            resultado.setNivelLectura(nivelPorPuntaje(resultado.getLecturaCritica()));
        }
        if (resultado.getNivelCompetencias() == null || resultado.getNivelCompetencias().isBlank()) {
            resultado.setNivelCompetencias(nivelPorPuntaje(resultado.getCompetenciasCiudadanas()));
        }
        if (resultado.getNivelIngles() == null || resultado.getNivelIngles().isBlank()) {
            resultado.setNivelIngles(nivelPorPuntaje(resultado.getIngles()));
        }
        if (resultado.getNivelFormulacion() == null || resultado.getNivelFormulacion().isBlank()) {
            resultado.setNivelFormulacion(nivelPorPuntaje(resultado.getFormulacionProyectos()));
        }
        if (resultado.getNivelPensamiento() == null || resultado.getNivelPensamiento().isBlank()) {
            resultado.setNivelPensamiento(nivelPorPuntaje(resultado.getPensamientoCientifico()));
        }
        if (resultado.getNivelDiseno() == null || resultado.getNivelDiseno().isBlank()) {
            resultado.setNivelDiseno(nivelPorPuntaje(resultado.getDisenoSoftware()));
        }
        if (resultado.getNivelInglesMarco() == null || resultado.getNivelInglesMarco().isBlank()) {
            resultado.setNivelInglesMarco(nivelInglesMarco(resultado.getIngles()));
        }
    }

    private void normalizarPuntajes(ResultadoSaberPro resultado) {
        resultado.setComunicacionEscrita(limitarPuntaje(resultado.getComunicacionEscrita()));
        resultado.setRazonamientoCuantitativo(limitarPuntaje(resultado.getRazonamientoCuantitativo()));
        resultado.setLecturaCritica(limitarPuntaje(resultado.getLecturaCritica()));
        resultado.setCompetenciasCiudadanas(limitarPuntaje(resultado.getCompetenciasCiudadanas()));
        resultado.setIngles(limitarPuntaje(resultado.getIngles()));
        resultado.setFormulacionProyectos(limitarPuntaje(resultado.getFormulacionProyectos()));
        resultado.setPensamientoCientifico(limitarPuntaje(resultado.getPensamientoCientifico()));
        resultado.setDisenoSoftware(limitarPuntaje(resultado.getDisenoSoftware()));
    }

    private Integer limitarPuntaje(Integer puntaje) {
        if (puntaje == null) return null;
        if (puntaje < 0) return 0;
        if (puntaje > 300) return 300;
        return puntaje;
    }

    private Integer calcularPuntajeGlobal(ResultadoSaberPro resultado) {
        int suma = 0;
        int cantidad = 0;

        Integer[] genericas = {
                resultado.getComunicacionEscrita(),
                resultado.getRazonamientoCuantitativo(),
                resultado.getLecturaCritica(),
                resultado.getCompetenciasCiudadanas(),
                resultado.getIngles()
        };

        for (Integer puntaje : genericas) {
            if (puntaje != null) {
                suma += puntaje;
                cantidad++;
            }
        }

        if (cantidad == 0) return null;
        return Math.round((float) suma / cantidad);
    }

    private String nivelPorPuntaje(Integer puntaje) {
        if (puntaje == null) return "Sin nivel";
        if (puntaje < 125) return "Nivel 1";
        if (puntaje < 150) return "Nivel 2";
        if (puntaje < 175) return "Nivel 3";
        return "Nivel 4";
    }

    private String nivelInglesMarco(Integer puntaje) {
        if (puntaje == null) return "Sin nivel";
        if (puntaje < 125) return "A-";
        if (puntaje < 150) return "A1";
        if (puntaje < 175) return "A2";
        if (puntaje < 200) return "B1";
        return "B2";
    }

    private String generarNumeroRegistro() {
        String prefijo = "EK" + Year.now().getValue();

        int siguienteConsecutivo = estudianteRepository.findAll().stream()
                .map(Estudiante::getNumeroRegistro)
                .filter(registro -> registro != null && registro.startsWith(prefijo))
                .map(registro -> registro.substring(prefijo.length()))
                .filter(consecutivo -> consecutivo.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0) + 1;

        return prefijo + String.format("%07d", siguienteConsecutivo);
    }

    @GetMapping("/aprobar/{id}")
    public String aprobar(@PathVariable Long id) {
        estudianteRepository.findById(id).ifPresent(estudiante -> {
            estudiante.setAprobadoSaberPro(true);
            estudianteRepository.save(estudiante);
        });
        return "redirect:/coordinacion/estudiantes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        resultadoRepository.findByEstudianteId(id).ifPresent(resultadoRepository::delete);
        estudianteRepository.deleteById(id);
        return "redirect:/coordinacion/estudiantes";
    }
}
