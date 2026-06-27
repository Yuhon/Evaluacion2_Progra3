package com.itsqmet.evaluacion2.controller;

import com.itsqmet.evaluacion2.model.Evento;
import com.itsqmet.evaluacion2.repository.EventoRepository;
import com.itsqmet.evaluacion2.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eventos")
@CrossOrigin("*")
public class EventoController {

    @Autowired
    private EventoService eventoService;

    @GetMapping
    public ResponseEntity<List<Evento>> obtenerTodos(){
        List<Evento> eventos = eventoService.obtenerTodo();
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return eventoService.buscarporId(id)
                .map(evento -> ResponseEntity.ok((Object) evento))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Evento con id " + id + " no encontrado")));
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Evento evento, BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Evento nuevo = eventoService.crearEvento(evento);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Evento creado correctamente", "evento", nuevo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (eventoService.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Evento eliminado correctamente")); // 200
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Evento con id " + id + " no encontrado")); // 404
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Evento evento,
            BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        return eventoService.actualizar(id, evento)
                .map(actualizado -> ResponseEntity.ok(
                        Map.of("mensaje", "Evento actualizado correctamente", "Evento", actualizado)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Evento con id " + id + " no encontrada")));
    }

    /////////////////////////

    //1°
    @GetMapping("/tipo/{tipo}")
    public List<Evento> buscarPorTipo(@PathVariable String tipo){
        return eventoService.buscarPorTipo(tipo);
    }


    //3°
    @GetMapping("/capacidad/{capacidad}/ponente/{id}")
    public List<Evento> buscarCapacidad(@PathVariable Integer capacidad, @PathVariable Long id){
        return eventoService.buscarCapacidad(capacidad,id);
    }

    //5°
    @GetMapping("/ponente/{id}")
    public List<Evento> eventosPonente(@PathVariable Long id){
        return eventoService.eventosPorPonente(id);
    }

}
