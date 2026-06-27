package com.itsqmet.evaluacion2.service;

import com.itsqmet.evaluacion2.model.Evento;
import com.itsqmet.evaluacion2.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    public List<Evento> obtenerTodo(){
        return eventoRepository.findAll();
    }

    public Optional<Evento> buscarporId(Long id){
        return eventoRepository.findById(id);
    }

    public Evento crearEvento (Evento evento){
        return eventoRepository.save(evento);
    }

    public boolean eliminar(Long id){
        if (eventoRepository.existsById(id)){
            eventoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Evento> actualizar(Long id, Evento eventoActualizado){
        return eventoRepository.findById(id).map(evento -> {
            evento.setNombre(eventoActualizado.getNombre());
            evento.setTipo(eventoActualizado.getTipo());
            evento.setFecha(eventoActualizado.getFecha());
            evento.setCapacidad(eventoActualizado.getCapacidad());
            evento.setPonente(eventoActualizado.getPonente());
            evento.setPatrocinadores(eventoActualizado.getPatrocinadores());
            return eventoRepository.save(evento);
        });
    }


    /////////////////////////

    //1°

    public List<Evento> buscarPorTipo(String tipo){
        return eventoRepository.findByTipoOrderByNombreAsc(tipo);
    }

    //3°

    public List<Evento> buscarCapacidad(Integer capacidad, Long id) {
        return eventoRepository.findByCapacidadGreaterThanEqualAndPonenteId(capacidad, id);
    }

    //5°
    public List<Evento> eventosPorPonente(Long id){
        return eventoRepository.findByPonenteIdOrderByFechaDesc(id);
    }
}
