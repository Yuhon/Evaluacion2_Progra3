package com.itsqmet.evaluacion2.service;

import com.itsqmet.evaluacion2.model.Perfil;
import com.itsqmet.evaluacion2.repository.PerfilRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PerfilService {

    @Autowired
    private PerfilRepository perfilRepository;

    public List<Perfil> obtenerTodo(){
        return perfilRepository.findAll();
    }

    public Optional<Perfil> buscarporId(Long id){
        return perfilRepository.findById(id);
    }

    public Perfil crearPerfil (Perfil perfil){
        return perfilRepository.save(perfil);
    }

    public boolean eliminar(Long id){
        if (perfilRepository.existsById(id)){
            perfilRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Perfil> actualizar(Long id, Perfil perfilActualizado){
        return perfilRepository.findById(id).map(perfil -> {
            perfil.setBibliografia(perfilActualizado.getBibliografia());
            perfil.setLinkedin(perfilActualizado.getLinkedin());
            perfil.setPaginaWeb(perfilActualizado.getPaginaWeb());
            perfil.setPonente(perfilActualizado.getPonente());
            return perfilRepository.save(perfil);
        });
    }


}
