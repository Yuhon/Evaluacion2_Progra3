package com.itsqmet.evaluacion2.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;


@Entity
@Table(name = "eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El campo nombre no puede estar vacio")
    @Size(min = 5,max = 150,message = "El nombre no cumple con el rango de caracteres de 5 - 150")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El campo tipo no puede estar vacio")
    @Column(nullable = false)
    private String tipo;

    @NotBlank(message = "El campo fecha no puede estar vacio")
    @Column(nullable = false)
    private String fecha;

    @NotNull(message = "El campo capacidad no pueden estar vacios")
    @Min(value = 0, message = "La capacidad no puede ser negativa")
    @Column(nullable = false)
    private Integer capacidad;

    /////////////////////

    @ManyToOne
    @JoinColumn(name = "ponente_id", nullable = false)
    @JsonBackReference("ponente-evento")
    private Ponente ponente;

    @ManyToMany(mappedBy = "eventos")
    @JsonIgnore
    private List<Patrocinador> patrocinadores;

    /////////////////////

    public Evento() {
    }

    public Evento(String nombre, String tipo, String fecha, Integer capacidad, Ponente ponente, List<Patrocinador> patrocinadores) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.fecha = fecha;
        this.capacidad = capacidad;
        this.ponente = ponente;
        this.patrocinadores = patrocinadores;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public Ponente getPonente() {
        return ponente;
    }

    public void setPonente(Ponente ponente) {
        this.ponente = ponente;
    }

    public List<Patrocinador> getPatrocinadores() {
        return patrocinadores;
    }

    public void setPatrocinadores(List<Patrocinador> patrocinadores) {
        this.patrocinadores = patrocinadores;
    }
}
