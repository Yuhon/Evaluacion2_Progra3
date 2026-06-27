package com.itsqmet.evaluacion2.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Entity
@Table(name = "ponentes")
public class Ponente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El campo nombre no puede estar vacio")
    @Size(min = 3,max = 100,message = "El nombre no cumple con el rango de caracteres de 3 - 100")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El campo especialidad no puede esta vacio")
    private String especialidad;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene el formato válido")
    @Column(unique = true, nullable = false)
    private String email;

    @NotNull(message = "Los años de experiencia no pueden estar vacios")
    @Min(value = 0, message = "Los años no pueden ser negativos")
    @Column(nullable = false)
    private Integer experiencia;  //Profe decidi dejarlo en experiencia ya que al no usar ñ suena muy mal

    /////////////////////

    @OneToOne(mappedBy = "ponente", cascade = CascadeType.ALL)
    @JsonManagedReference("ponente-perfil")
    private Perfil perfil;

    @OneToMany(mappedBy = "ponente", cascade = CascadeType.ALL)
    @JsonManagedReference("ponente-evento")
    private List<Evento> evento;

    ////////////////////

    public Ponente() {
    }

    public Ponente(String nombre, String especialidad, String email, Integer experiencia, Perfil perfil, List<Evento> evento) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.email = email;
        this.experiencia = experiencia;
        this.perfil = perfil;
        this.evento = evento;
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

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(Integer experiencia) {
        this.experiencia = experiencia;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }

    public List<Evento> getEvento() {
        return evento;
    }

    public void setEvento(List<Evento> evento) {
        this.evento = evento;
    }
}
