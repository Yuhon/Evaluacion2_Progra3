package com.itsqmet.evaluacion2.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "perfiles")
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 500, message = "La bibliografía sobrepasa los 500 caracteres")
    private String bibliografia;

    @Size(max = 255, message = "El linkedin sobrepasa los 255 caracteres")
    private String linkedin;

    @Size(max = 255, message = "La páginaWeb sobrepasa los 255 caracteres")
    private String paginaWeb;

    /////////////////////////

    @OneToOne
    @JoinColumn(name = "ponente_id", nullable = false)
    @JsonBackReference("ponente-perfil")
    private Ponente ponente;

    ////////////////////////

    public Perfil() {
    }

    public Perfil(String bibliografia, String linkedin, String paginaWeb, Ponente ponente) {
        this.bibliografia = bibliografia;
        this.linkedin = linkedin;
        this.paginaWeb = paginaWeb;
        this.ponente = ponente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBibliografia() {
        return bibliografia;
    }

    public void setBibliografia(String bibliografia) {
        this.bibliografia = bibliografia;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public Ponente getPonente() {
        return ponente;
    }

    public void setPonente(Ponente ponente) {
        this.ponente = ponente;
    }

    public String getPaginaWeb() {
        return paginaWeb;
    }

    public void setPaginaWeb(String paginaWeb) {
        this.paginaWeb = paginaWeb;
    }
}
