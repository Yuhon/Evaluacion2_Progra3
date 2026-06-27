package com.itsqmet.evaluacion2.controller;


import com.itsqmet.evaluacion2.model.Ponente;
import com.itsqmet.evaluacion2.service.PonenteService;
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
@RequestMapping("/api/ponentes")
@CrossOrigin("*")
public class PonenteController {

    @Autowired
    private PonenteService ponenteService;

    @GetMapping
    public ResponseEntity<List<Ponente>> obtenerTodos(){
        List<Ponente> ponentes = ponenteService.obtenerTodo();
        return ResponseEntity.ok(ponentes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return ponenteService.buscarporId(id)
                .map(ponente -> ResponseEntity.ok((Object) ponente))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Ponente con id " + id + " no encontrado")));
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Ponente ponente, BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Ponente nuevo = ponenteService.crearPonente(ponente);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Ponente creado correctamente", "ponente", nuevo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (ponenteService.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Ponente eliminado correctamente")); // 200
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Ponente con id " + id + " no encontrado")); // 404
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Ponente ponente,
            BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        return ponenteService.actualizar(id, ponente)
                .map(actualizado -> ResponseEntity.ok(
                        Map.of("mensaje", "Ponente actualizado correctamente", "venta", actualizado)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Ponente con id " + id + " no encontrada")));
    }

    /////////////////////

    //2°

    @GetMapping("/buscar/{palabra}")
    public List<Ponente> buscar(@PathVariable String palabra){
        return ponenteService.buscarEspecialidad(palabra);
    }


}
