package com.itsqmet.evaluacion2.repository;

import com.itsqmet.evaluacion2.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    //1°
    List<Evento> findByTipoOrderByNombreAsc(String tipo);

    //3°
    List<Evento> findByCapacidadGreaterThanEqualAndPonenteId(Integer capacidad, Long id);

    //5°
    List<Evento> findByPonenteIdOrderByFechaDesc(Long id);

}
