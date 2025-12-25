package com.proplanner.controller.api;

import com.proplanner.model.Proyecto;
import com.proplanner.service.ProyectoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST para la API de Proyectos.
 *
 * Endpoints:
 * - GET    /api/proyectos         - Listar todos
 * - GET    /api/proyectos/{id}    - Obtener uno
 * - POST   /api/proyectos         - Crear nuevo
 * - PUT    /api/proyectos/{id}    - Actualizar
 * - DELETE /api/proyectos/{id}    - Eliminar
 */
@RestController
@RequestMapping("/api/proyectos")
public class ProyectoRestController {

    private final ProyectoService proyectoService;

    @Autowired
    public ProyectoRestController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    /**
     * GET /api/proyectos - Listar todos los proyectos.
     */
    @GetMapping
    public ResponseEntity<List<Proyecto>> listar() {
        List<Proyecto> proyectos = proyectoService.findAll();
        return ResponseEntity.ok(proyectos);
    }

    /**
     * GET /api/proyectos/{id} - Obtener un proyecto por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Proyecto> obtener(@PathVariable Long id) {
        return proyectoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/proyectos - Crear un nuevo proyecto.
     */
    @PostMapping
    public ResponseEntity<Proyecto> crear(@Valid @RequestBody Proyecto proyecto) {
        Proyecto nuevoProyecto = proyectoService.save(proyecto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProyecto);
    }

    /**
     * PUT /api/proyectos/{id} - Actualizar un proyecto existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Proyecto> actualizar(@PathVariable Long id,
                                                @Valid @RequestBody Proyecto proyecto) {
        if (!proyectoService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        proyecto.setId(id);
        Proyecto proyectoActualizado = proyectoService.save(proyecto);
        return ResponseEntity.ok(proyectoActualizado);
    }

    /**
     * DELETE /api/proyectos/{id} - Eliminar un proyecto.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!proyectoService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        proyectoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/proyectos/buscar?nombre=xxx - Buscar proyectos por nombre.
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Proyecto>> buscar(@RequestParam String nombre) {
        List<Proyecto> proyectos = proyectoService.findByNombre(nombre);
        return ResponseEntity.ok(proyectos);
    }
}
