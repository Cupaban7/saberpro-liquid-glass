package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Beneficio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String tipoPrograma;
    private Integer puntajeMinimo;
    private Integer puntajeMaximo;

    @Column(length = 1600)
    private String descripcion;

    private boolean activo;

    public Beneficio() {}

    public Beneficio(String nombre, String tipoPrograma, Integer puntajeMinimo, String descripcion, boolean activo) {
        this(nombre, tipoPrograma, puntajeMinimo, null, descripcion, activo);
    }

    public Beneficio(String nombre, String tipoPrograma, Integer puntajeMinimo, Integer puntajeMaximo, String descripcion, boolean activo) {
        this.nombre = nombre;
        this.tipoPrograma = tipoPrograma;
        this.puntajeMinimo = puntajeMinimo;
        this.puntajeMaximo = puntajeMaximo;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public boolean aplicaPara(ResultadoSaberPro resultado) {
        if (!activo || resultado == null || !resultado.presentado() || resultado.getEstudiante() == null || resultado.getPuntajeGlobal() == null) {
            return false;
        }

        String programa = resultado.getEstudiante().getPrograma() == null ? "" : resultado.getEstudiante().getPrograma().toLowerCase();
        String tipo = tipoPrograma == null ? "todas" : tipoPrograma.toLowerCase();

        boolean coincidePrograma = tipo.contains("todas")
                || programa.contains(tipo)
                || (tipo.contains("tecnología") && programa.contains("tecnolog"))
                || (tipo.contains("ingeniería") && programa.contains("ingenier"));

        if (!coincidePrograma) {
            return false;
        }

        int puntaje = resultado.getPuntajeGlobal();
        boolean cumpleMinimo = puntajeMinimo == null || puntaje >= puntajeMinimo;
        boolean cumpleMaximo = puntajeMaximo == null || puntaje <= puntajeMaximo;

        return cumpleMinimo && cumpleMaximo;
    }

    public String getRangoPuntaje() {
        if (puntajeMinimo == null && puntajeMaximo == null) {
            return "Sin rango definido";
        }
        if (puntajeMinimo != null && puntajeMaximo != null) {
            return puntajeMinimo + " a " + puntajeMaximo;
        }
        if (puntajeMinimo != null) {
            return "Desde " + puntajeMinimo;
        }
        return "Hasta " + puntajeMaximo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipoPrograma() { return tipoPrograma; }
    public void setTipoPrograma(String tipoPrograma) { this.tipoPrograma = tipoPrograma; }

    public Integer getPuntajeMinimo() { return puntajeMinimo; }
    public void setPuntajeMinimo(Integer puntajeMinimo) { this.puntajeMinimo = puntajeMinimo; }

    public Integer getPuntajeMaximo() { return puntajeMaximo; }
    public void setPuntajeMaximo(Integer puntajeMaximo) { this.puntajeMaximo = puntajeMaximo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
