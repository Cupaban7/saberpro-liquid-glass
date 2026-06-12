package com.example.saberpro.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class ResultadoSaberPro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Estudiante estudiante;

    private String numeroRegistro;
    private Integer puntajeGlobal;
    private String nivelGlobal;
    private String estado;
    private Integer comunicacionEscrita;
    private String nivelComunicacion;
    private Integer razonamientoCuantitativo;
    private String nivelRazonamiento;
    private Integer lecturaCritica;
    private String nivelLectura;
    private Integer competenciasCiudadanas;
    private String nivelCompetencias;
    private Integer ingles;
    private String nivelIngles;
    private Integer formulacionProyectos;
    private String nivelFormulacion;
    private Integer pensamientoCientifico;
    private String nivelPensamiento;
    private Integer disenoSoftware;
    private String nivelDiseno;
    private String nivelInglesMarco;
    private LocalDate fechaRegistro;

    public ResultadoSaberPro() {}

    public boolean presentado() {
        return "PRESENTADO".equalsIgnoreCase(estado) && puntajeGlobal != null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public String getNumeroRegistro() { return numeroRegistro; }
    public void setNumeroRegistro(String numeroRegistro) { this.numeroRegistro = numeroRegistro; }
    public Integer getPuntajeGlobal() { return puntajeGlobal; }
    public void setPuntajeGlobal(Integer puntajeGlobal) { this.puntajeGlobal = puntajeGlobal; }
    public String getNivelGlobal() { return nivelGlobal; }
    public void setNivelGlobal(String nivelGlobal) { this.nivelGlobal = nivelGlobal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getComunicacionEscrita() { return comunicacionEscrita; }
    public void setComunicacionEscrita(Integer comunicacionEscrita) { this.comunicacionEscrita = comunicacionEscrita; }
    public String getNivelComunicacion() { return nivelComunicacion; }
    public void setNivelComunicacion(String nivelComunicacion) { this.nivelComunicacion = nivelComunicacion; }
    public Integer getRazonamientoCuantitativo() { return razonamientoCuantitativo; }
    public void setRazonamientoCuantitativo(Integer razonamientoCuantitativo) { this.razonamientoCuantitativo = razonamientoCuantitativo; }
    public String getNivelRazonamiento() { return nivelRazonamiento; }
    public void setNivelRazonamiento(String nivelRazonamiento) { this.nivelRazonamiento = nivelRazonamiento; }
    public Integer getLecturaCritica() { return lecturaCritica; }
    public void setLecturaCritica(Integer lecturaCritica) { this.lecturaCritica = lecturaCritica; }
    public String getNivelLectura() { return nivelLectura; }
    public void setNivelLectura(String nivelLectura) { this.nivelLectura = nivelLectura; }
    public Integer getCompetenciasCiudadanas() { return competenciasCiudadanas; }
    public void setCompetenciasCiudadanas(Integer competenciasCiudadanas) { this.competenciasCiudadanas = competenciasCiudadanas; }
    public String getNivelCompetencias() { return nivelCompetencias; }
    public void setNivelCompetencias(String nivelCompetencias) { this.nivelCompetencias = nivelCompetencias; }
    public Integer getIngles() { return ingles; }
    public void setIngles(Integer ingles) { this.ingles = ingles; }
    public String getNivelIngles() { return nivelIngles; }
    public void setNivelIngles(String nivelIngles) { this.nivelIngles = nivelIngles; }
    public Integer getFormulacionProyectos() { return formulacionProyectos; }
    public void setFormulacionProyectos(Integer formulacionProyectos) { this.formulacionProyectos = formulacionProyectos; }
    public String getNivelFormulacion() { return nivelFormulacion; }
    public void setNivelFormulacion(String nivelFormulacion) { this.nivelFormulacion = nivelFormulacion; }
    public Integer getPensamientoCientifico() { return pensamientoCientifico; }
    public void setPensamientoCientifico(Integer pensamientoCientifico) { this.pensamientoCientifico = pensamientoCientifico; }
    public String getNivelPensamiento() { return nivelPensamiento; }
    public void setNivelPensamiento(String nivelPensamiento) { this.nivelPensamiento = nivelPensamiento; }
    public Integer getDisenoSoftware() { return disenoSoftware; }
    public void setDisenoSoftware(Integer disenoSoftware) { this.disenoSoftware = disenoSoftware; }
    public String getNivelDiseno() { return nivelDiseno; }
    public void setNivelDiseno(String nivelDiseno) { this.nivelDiseno = nivelDiseno; }
    public String getNivelInglesMarco() { return nivelInglesMarco; }
    public void setNivelInglesMarco(String nivelInglesMarco) { this.nivelInglesMarco = nivelInglesMarco; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
