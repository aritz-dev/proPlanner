package com.proplanner.controller.api;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Tarea;
import com.proplanner.service.TareaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la API de Tareas.
 *
 * Endpoints principales:
 * - GET    /api/tareas/proyecto/{proyectoId}     - Listar tareas de un proyecto
 * - GET    /api/tareas/{id}                       - Obtener una tarea
 * - POST   /api/tareas/proyecto/{proyectoId}     - Crear tarea en proyecto
 * - PUT    /api/tareas/{id}                       - Actualizar tarea
 * - DELETE /api/tareas/{id}                       - Eliminar tarea
 *
 * Endpoints especiales para Kanban:
 * - PUT    /api/tareas/{id}/estado               - Cambiar estado (actualiza fechas reales)
 * - PUT    /api/tareas/reordenar                 - Reordenar tareas (drag & drop)
 */
@RestController
@RequestMapping("/api/tareas")
public class TareaRestController {

    private final TareaService tareaService;

    @Autowired
    public TareaRestController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    /**
     * GET /api/tareas/proyecto/{proyectoId} - Listar tareas de un proyecto.
     */
    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<Tarea>> listarPorProyecto(@PathVariable Long proyectoId) {
        List<Tarea> tareas = tareaService.findByProyectoId(proyectoId);
        return ResponseEntity.ok(tareas);
    }

    /**
     * GET /api/tareas/proyecto/{proyectoId}/estado/{estado} - Filtrar por estado.
     */
    @GetMapping("/proyecto/{proyectoId}/estado/{estado}")
    public ResponseEntity<List<Tarea>> listarPorEstado(@PathVariable Long proyectoId,
                                                        @PathVariable EstadoTarea estado) {
        List<Tarea> tareas = tareaService.findByProyectoIdAndEstado(proyectoId, estado);
        return ResponseEntity.ok(tareas);
    }

    /**
     * GET /api/tareas/proyecto/{proyectoId}/gantt - Tareas para el Gantt.
     */
    @GetMapping("/proyecto/{proyectoId}/gantt")
    public ResponseEntity<List<Tarea>> tareasParaGantt(@PathVariable Long proyectoId) {
        List<Tarea> tareas = tareaService.findTareasParaGantt(proyectoId);
        return ResponseEntity.ok(tareas);
    }

    /**
     * GET /api/tareas/{id} - Obtener una tarea por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Tarea> obtener(@PathVariable Long id) {
        return tareaService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/tareas/proyecto/{proyectoId} - Crear una nueva tarea.
     */
    @PostMapping("/proyecto/{proyectoId}")
    public ResponseEntity<Tarea> crear(@PathVariable Long proyectoId,
                                        @Valid @RequestBody Tarea tarea) {
        try {
            Tarea nuevaTarea = tareaService.crearTarea(proyectoId, tarea);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaTarea);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * PUT /api/tareas/{id} - Actualizar una tarea.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Tarea> actualizar(@PathVariable Long id,
                                             @Valid @RequestBody Tarea tarea) {
        return tareaService.findById(id)
                .map(tareaExistente -> {
                    tarea.setId(id);
                    tarea.setProyecto(tareaExistente.getProyecto());
                    Tarea tareaActualizada = tareaService.save(tarea);
                    return ResponseEntity.ok(tareaActualizada);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/tareas/{id}/estado - Cambiar el estado de una tarea.
     *
     * Este endpoint es usado por el Kanban para mover tareas entre columnas.
     * Actualiza automaticamente las fechas reales:
     * - Al pasar a DOING: fecha_inicio_real = NOW()
     * - Al pasar a DONE: fecha_fin_real = NOW()
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<Tarea> cambiarEstado(@PathVariable Long id,
                                                @RequestBody Map<String, String> body) {
        try {
            String estadoStr = body.get("estado");
            EstadoTarea nuevoEstado = EstadoTarea.valueOf(estadoStr);

            Tarea tareaActualizada = tareaService.cambiarEstado(id, nuevoEstado);
            return ResponseEntity.ok(tareaActualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * PUT /api/tareas/reordenar - Reordenar tareas (drag & drop en Kanban).
     *
     * Recibe un array de IDs de tareas en el nuevo orden.
     */
    @PutMapping("/reordenar")
    public ResponseEntity<Void> reordenar(@RequestBody List<Long> tareasIds) {
        tareaService.reordenarTareas(tareasIds);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/tareas/{id} - Eliminar una tarea.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return tareaService.findById(id)
                .map(tarea -> {
                    tareaService.deleteById(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/tareas/proyecto/{proyectoId}/estadisticas - Estadisticas del proyecto.
     */
    @GetMapping("/proyecto/{proyectoId}/estadisticas")
    public ResponseEntity<Map<String, Long>> estadisticas(@PathVariable Long proyectoId) {
        Map<String, Long> stats = Map.of(
                "todo", tareaService.countByEstado(proyectoId, EstadoTarea.TODO),
                "doing", tareaService.countByEstado(proyectoId, EstadoTarea.DOING),
                "done", tareaService.countByEstado(proyectoId, EstadoTarea.DONE)
        );
        return ResponseEntity.ok(stats);
    }
}
