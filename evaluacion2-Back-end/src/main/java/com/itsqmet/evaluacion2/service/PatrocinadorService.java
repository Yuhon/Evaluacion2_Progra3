package com.itsqmet.evaluacion2.service;

import com.itsqmet.evaluacion2.model.Patrocinador;
import com.itsqmet.evaluacion2.repository.PatrocinadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatrocinadorService {

    @Autowired
    private PatrocinadorRepository patrocinadorRepository;

    public List<Patrocinador> obtenerTodo(){
        return patrocinadorRepository.findAll();
    }

    public Optional<Patrocinador> buscarporId(Long id){
        return patrocinadorRepository.findById(id);
    }

    public Patrocinador crearPatrocinador (Patrocinador patrocinador){
        return patrocinadorRepository.save(patrocinador);
    }

    public boolean eliminar(Long id){
        if (patrocinadorRepository.existsById(id)){
            patrocinadorRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Patrocinador> actualizar(Long id, Patrocinador patrocinadorActualizado){
        return patrocinadorRepository.findById(id).map(patrocinador -> {
            patrocinador.setEmpresa(patrocinadorActualizado.getEmpresa());
            patrocinador.setSector(patrocinadorActualizado.getSector());
            patrocinador.setMontoAporte(patrocinadorActualizado.getMontoAporte());
            patrocinador.setEventos(patrocinadorActualizado.getEventos());
            return patrocinadorRepository.save(patrocinador);
        });
    }

    ///////////////

    //4°

    public List<Patrocinador> buscarAporte(Double minimo, Double maximo){
        return patrocinadorRepository.findByMontoAporteBetweenOrderByMontoAporteDesc(minimo,maximo);
    }
    
}
