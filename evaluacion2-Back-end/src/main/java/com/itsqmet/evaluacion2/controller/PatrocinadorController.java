package com.itsqmet.evaluacion2.controller;

import com.itsqmet.evaluacion2.model.Patrocinador;
import com.itsqmet.evaluacion2.service.PatrocinadorService;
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
@RequestMapping("/api/patrocinadores")
@CrossOrigin("*")
public class PatrocinadorController {

    @Autowired
    private PatrocinadorService patrocinadorService;

    @GetMapping
    public ResponseEntity<List<Patrocinador>> obtenerTodos(){
        List<Patrocinador> patrocinadores = patrocinadorService.obtenerTodo();
        return ResponseEntity.ok(patrocinadores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return patrocinadorService.buscarporId(id)
                .map(patrocinador -> ResponseEntity.ok((Object) patrocinador))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Patrocinador con id " + id + " no encontrado")));
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Patrocinador patrocinador, BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Patrocinador nuevo = patrocinadorService.crearPatrocinador(patrocinador);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Patrocinador creado correctamente", "patrocinador", nuevo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (patrocinadorService.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Patrocinador eliminado correctamente")); // 200
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Patrocinador con id " + id + " no encontrado")); // 404
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Patrocinador patrocinador,
            BindingResult result) {

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        return patrocinadorService.actualizar(id, patrocinador)
                .map(actualizado -> ResponseEntity.ok(
                        Map.of("mensaje", "Patrocinador actualizado correctamente", "venta", actualizado)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Patrocinador con id " + id + " no encontrada")));
    }

    //////////////////////

    //4°

    @GetMapping("/aporte/{min}/{max}") public List<Patrocinador> buscarAporte(@PathVariable Double min, @PathVariable Double max){
        return patrocinadorService.buscarAporte(min,max);
    }

}
