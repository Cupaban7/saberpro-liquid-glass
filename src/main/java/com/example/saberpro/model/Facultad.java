package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Facultad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String programa;
    private String decanatura;
    private String jornada;

    public Facultad() {}

    public Facultad(String nombre, String programa, String decanatura, String jornada) {
        this.nombre = nombre;
        this.programa = programa;
        this.decanatura = decanatura;
        this.jornada = jornada;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPrograma() { return programa; }
    public void setPrograma(String programa) { this.programa = programa; }
    public String getDecanatura() { return decanatura; }
    public void setDecanatura(String decanatura) { this.decanatura = decanatura; }
    public String getJornada() { return jornada; }
    public void setJornada(String jornada) { this.jornada = jornada; }
}
