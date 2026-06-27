package com.itsqmet.evaluacion2.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "patrocinadores")
public class Patrocinador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El campo empresa no puede estar vacio")
    @Size(min = 2,max = 100,message = "La empresa no cumple con el rango de caracteres de 2 - 100")
    @Column(nullable = false)
    private String empresa;

    @NotBlank(message = "El campo sector no puede estar vacio")
    @Column(nullable = false)
    private String sector;

    @NotNull(message = "El campo monto no puede estar vacio")
    @Min(value = 0, message = "El monto no puede ser negativo")
    @Column(nullable = false)
    private Double montoAporte;

    /////////////////////////

    @ManyToMany
    @JoinTable(
            name = "patrocinador-evento",
            joinColumns = @JoinColumn(name = "patrocinador_id"),
            inverseJoinColumns = @JoinColumn(name = "evento_id")
    )
    private List<Evento> eventos = new ArrayList<>();

    /////////////////////////

    public Patrocinador() {
    }

    public Patrocinador(String empresa, String sector, Double montoAporte, List<Evento> eventos) {
        this.empresa = empresa;
        this.sector = sector;
        this.montoAporte = montoAporte;
        this.eventos = eventos;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public Double getMontoAporte() {
        return montoAporte;
    }

    public void setMontoAporte(Double montoAporte) {
        this.montoAporte = montoAporte;
    }

    public List<Evento> getEventos() {
        return eventos;
    }

    public void setEventos(List<Evento> eventos) {
        this.eventos = eventos;
    }
}
