package com.itsqmet.evaluacion2.repository;

import com.itsqmet.evaluacion2.model.Ponente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PonenteRepository extends JpaRepository<Ponente, Long> {

    //2°

    List<Ponente> findByEspecialidadContainingIgnoreCase(
            String palabra);

}
