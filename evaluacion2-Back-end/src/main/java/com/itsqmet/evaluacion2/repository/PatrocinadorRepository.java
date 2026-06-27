package com.itsqmet.evaluacion2.repository;

import com.itsqmet.evaluacion2.model.Patrocinador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatrocinadorRepository extends JpaRepository<Patrocinador, Long> {

    //4°
    List<Patrocinador> findByMontoAporteBetweenOrderByMontoAporteDesc(Double minimo, Double maximo);

}
