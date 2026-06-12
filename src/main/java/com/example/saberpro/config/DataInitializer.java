package com.example.saberpro.config;

import com.example.saberpro.model.*;
import com.example.saberpro.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final FacultadRepository facultadRepository;
    private final DirectorRepository directorRepository;
    private final DocenteRepository docenteRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResultadoSaberProRepository resultadoRepository;
    private final BeneficioRepository beneficioRepository;

    public DataInitializer(FacultadRepository facultadRepository,
                           DirectorRepository directorRepository,
                           DocenteRepository docenteRepository,
                           EstudianteRepository estudianteRepository,
                           ResultadoSaberProRepository resultadoRepository,
                           BeneficioRepository beneficioRepository) {
        this.facultadRepository = facultadRepository;
        this.directorRepository = directorRepository;
        this.docenteRepository = docenteRepository;
        this.estudianteRepository = estudianteRepository;
        this.resultadoRepository = resultadoRepository;
        this.beneficioRepository = beneficioRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        Facultad tecnologia = facultadRepository.save(new Facultad(
                "Facultad de Ciencias Socioeconómicas y Empresariales",
                "Tecnología en Desarrollo de Sistemas Informáticos",
                "Dirección de Tecnología", "Diurna"));
        Facultad ingenieria = facultadRepository.save(new Facultad(
                "Facultad de Ingenierías",
                "Ingeniería de Sistemas",
                "Dirección de Ingeniería", "Nocturna"));

        directorRepository.save(new Director("1099000001", "Dra. Laura Méndez", "laura.mendez@uts.edu.co", "3001112233", tecnologia));
        directorRepository.save(new Director("1099000002", "Ing. Camilo Torres", "camilo.torres@uts.edu.co", "3002223344", ingenieria));

        docenteRepository.save(new Docente("1099000003", "Prof. Daniela Ríos", "daniela.rios@uts.edu.co", "3003334455", "Competencias genéricas", tecnologia));
        docenteRepository.save(new Docente("1099000004", "Prof. Julián Gómez", "julian.gomez@uts.edu.co", "3004445566", "Competencias específicas", ingenieria));

        beneficioRepository.save(new Beneficio(
                "Beneficio Saber Pro 180 a 210",
                "Todas",
                180,
                210,
                "Resultado global de la prueba Saber Pro entre 180 y 210 puntos: se exime la entrega del informe final del trabajo de grado, dándose concepto de aprobado; o se exonera realizar el espacio académico acreditable Seminario de Grado IV con nota de cuatro punto cinco (4.5).",
                true));
        beneficioRepository.save(new Beneficio(
                "Beneficio Saber Pro 211 a 240",
                "Todas",
                211,
                240,
                "Resultado global de la prueba Saber Pro entre 211 y 240 puntos: se exime la entrega del informe final del trabajo de grado, dándose concepto de aprobado; o se exonera realizar el espacio académico acreditable Seminario de Grado IV con nota de cuatro punto siete (4.7). Igualmente, se beca con el cincuenta por ciento (50%) el derecho pecuniario de grado.",
                true));
        beneficioRepository.save(new Beneficio(
                "Beneficio Saber Pro 241 a 300",
                "Todas",
                241,
                300,
                "Resultado global de la prueba Saber Pro que iguale o supere 241 puntos: se exime la entrega del informe final del trabajo de grado, dándose concepto de aprobado; o se exonera realizar el espacio académico acreditable Seminario de Grado IV con nota de cinco punto cero (5.0). Igualmente, se beca con el cien por ciento (100%) el derecho pecuniario de grado.",
                true));

        cargarResultadosDesdeCsv(tecnologia, ingenieria);
    }

    private void cargarResultadosDesdeCsv(Facultad tecnologia, Facultad ingenieria) throws Exception {
        ClassPathResource resource = new ClassPathResource("data/saberpro_resultados.csv");
        List<String[]> registros = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean primera = true;
            while ((line = reader.readLine()) != null) {
                if (primera) {
                    primera = false;
                    continue;
                }
                registros.add(line.split(";", -1));
            }
        }

        int consecutivo = 1;
        for (String[] r : registros) {
            Facultad facultad = consecutivo % 2 == 0 ? ingenieria : tecnologia;
            Estudiante estudiante = new Estudiante();
            estudiante.setTipoDocumento(valor(r, 0, "CC"));
            estudiante.setNumeroDocumento(valor(r, 1, String.valueOf(1000000000 + consecutivo)));
            estudiante.setPrimerApellido(valor(r, 2, "APELLIDO" + consecutivo));
            estudiante.setSegundoApellido(valor(r, 3, ""));
            estudiante.setPrimerNombre(valor(r, 4, "Estudiante"));
            estudiante.setSegundoNombre(valor(r, 5, String.valueOf(consecutivo)));
            estudiante.setCorreo(valor(r, 6, estudiante.getPrimerApellido().toLowerCase() + consecutivo + "@saberpro.edu.co"));
            estudiante.setTelefono(valor(r, 7, "300000" + String.format("%04d", consecutivo)));
            estudiante.setNumeroRegistro(valor(r, 8, "SIN-REGISTRO"));
            estudiante.setClaveAcceso(SecurityConfig.generarClaveEstudiante(estudiante.getNumeroDocumento()));
            estudiante.setFacultad(facultad);
            estudiante.setPrograma(facultad.getPrograma());
            estudiante.setAprobadoSaberPro(consecutivo % 3 != 0);
            estudiante = estudianteRepository.save(estudiante);

            ResultadoSaberPro resultado = new ResultadoSaberPro();
            resultado.setEstudiante(estudiante);
            resultado.setNumeroRegistro(estudiante.getNumeroRegistro());
            resultado.setFechaRegistro(LocalDate.of(2026, 6, 1));

            String puntaje = valor(r, 9, "");
            if ("ANULADO".equalsIgnoreCase(puntaje)) {
                resultado.setEstado("ANULADO");
                resultado.setNivelGlobal("Sin nivel");
            } else {
                resultado.setEstado("PRESENTADO");
                resultado.setPuntajeGlobal(entero(puntaje));
                resultado.setNivelGlobal(valor(r, 10, "Sin nivel"));
            }

            resultado.setComunicacionEscrita(entero(valor(r, 11, "")));
            resultado.setNivelComunicacion(valor(r, 12, ""));
            resultado.setRazonamientoCuantitativo(entero(valor(r, 13, "")));
            resultado.setNivelRazonamiento(valor(r, 14, ""));
            resultado.setLecturaCritica(entero(valor(r, 15, "")));
            resultado.setNivelLectura(valor(r, 16, ""));
            resultado.setCompetenciasCiudadanas(entero(valor(r, 17, "")));
            resultado.setNivelCompetencias(valor(r, 18, ""));
            resultado.setIngles(entero(valor(r, 19, "")));
            resultado.setNivelIngles(valor(r, 20, ""));
            resultado.setFormulacionProyectos(entero(valor(r, 21, "")));
            resultado.setNivelFormulacion(valor(r, 22, ""));
            resultado.setPensamientoCientifico(entero(valor(r, 23, "")));
            resultado.setNivelPensamiento(valor(r, 24, ""));
            resultado.setDisenoSoftware(entero(valor(r, 25, "")));
            resultado.setNivelDiseno(valor(r, 26, ""));
            resultado.setNivelInglesMarco(valor(r, 27, ""));
            resultadoRepository.save(resultado);
            consecutivo++;
        }
    }

    private String valor(String[] arreglo, int indice, String porDefecto) {
        if (indice >= arreglo.length || arreglo[indice] == null || arreglo[indice].trim().isEmpty()) return porDefecto;
        return arreglo[indice].trim();
    }

    private Integer entero(String valor) {
        try {
            if (valor == null || valor.trim().isEmpty()) return null;
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
