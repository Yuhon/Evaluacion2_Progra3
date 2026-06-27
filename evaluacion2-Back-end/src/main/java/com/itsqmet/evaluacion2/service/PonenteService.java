package com.itsqmet.evaluacion2.service;

import com.itsqmet.evaluacion2.model.Ponente;
import com.itsqmet.evaluacion2.repository.PonenteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PonenteService {

    @Autowired
    private PonenteRepository ponenteRepository;

    public List<Ponente> obtenerTodo(){
        return ponenteRepository.findAll();
    }

    public Optional<Ponente> buscarporId(Long id){
        return ponenteRepository.findById(id);
    }

    public Ponente crearPonente (Ponente ponente){
        return ponenteRepository.save(ponente);
    }

    public boolean eliminar(Long id){
        if (ponenteRepository.existsById(id)){
            ponenteRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Ponente> actualizar(Long id, Ponente ponenteActualizado){
        return ponenteRepository.findById(id).map(ponente -> {
            ponente.setNombre(ponenteActualizado.getNombre());
            ponente.setEspecialidad(ponenteActualizado.getEspecialidad());
            ponente.setEmail(ponenteActualizado.getEmail());
            ponente.setExperiencia(ponenteActualizado.getExperiencia());
            ponente.setPerfil(ponenteActualizado.getPerfil());
            ponente.setEvento(ponenteActualizado.getEvento());
            return ponenteRepository.save(ponente);
        });
    }

    ////////////////////////

    //2°

    public List<Ponente> buscarEspecialidad(String palabra){
        return ponenteRepository.findByEspecialidadContainingIgnoreCase(palabra);

    }


}
