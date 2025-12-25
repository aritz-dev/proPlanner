package com.proplanner.service;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Proyecto;
import com.proplanner.model.Tarea;
import com.proplanner.repository.TareaRepository;
import com.proplanner.repository.ProyectoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para la gestion de Tareas.
 *
 * Implementa la logica de negocio incluyendo:
 * - CRUD de tareas
 * - Cambio de estado con actualizacion de fechas reales
 * - Reordenamiento para el Kanban
 */
@Service
@Transactional
public class TareaService {

    private final TareaRepository tareaRepository;
    private final ProyectoRepository proyectoRepository;

    @Autowired
    public TareaService(TareaRepository tareaRepository, ProyectoRepository proyectoRepository) {
        this.tareaRepository = tareaRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Obtiene todas las tareas.
     */
    @Transactional(readOnly = true)
    public List<Tarea> findAll() {
        return tareaRepository.findAll();
    }

    /**
     * Busca una tarea por su ID.
     */
    @Transactional(readOnly = true)
    public Optional<Tarea> findById(Long id) {
        return tareaRepository.findById(id);
    }

    /**
     * Obtiene todas las tareas de un proyecto.
     */
    @Transactional(readOnly = true)
    public List<Tarea> findByProyectoId(Long proyectoId) {
        return tareaRepository.findByProyectoIdOrderByOrdenAsc(proyectoId);
    }

    /**
     * Obtiene tareas de un proyecto filtradas por estado.
     */
    @Transactional(readOnly = true)
    public List<Tarea> findByProyectoIdAndEstado(Long proyectoId, EstadoTarea estado) {
        return tareaRepository.findByProyectoIdAndEstadoOrderByOrdenAsc(proyectoId, estado);
    }

    /**
     * Obtiene tareas para el diagrama de Gantt.
     */
    @Transactional(readOnly = true)
    public List<Tarea> findTareasParaGantt(Long proyectoId) {
        return tareaRepository.findTareasParaGantt(proyectoId);
    }

    /**
     * Guarda o actualiza una tarea.
     */
    public Tarea save(Tarea tarea) {
        // Asignar orden si es nueva tarea
        if (tarea.getId() == null && tarea.getProyecto() != null) {
            Integer maxOrden = tareaRepository.findMaxOrdenByProyectoId(tarea.getProyecto().getId());
            tarea.setOrden(maxOrden + 1);
        }
        return tareaRepository.save(tarea);
    }

    /**
     * Crea una nueva tarea en un proyecto.
     */
    public Tarea crearTarea(Long proyectoId, Tarea tarea) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new IllegalArgumentException("Proyecto no encontrado: " + proyectoId));

        tarea.setProyecto(proyecto);
        tarea.setEstado(EstadoTarea.TODO);

        Integer maxOrden = tareaRepository.findMaxOrdenByProyectoId(proyectoId);
        tarea.setOrden(maxOrden + 1);

        return tareaRepository.save(tarea);
    }

    /**
     * Cambia el estado de una tarea.
     *
     * Logica de fechas reales:
     * - Al pasar a DOING: Registra fecha_inicio_real = NOW()
     * - Al pasar a DONE: Registra fecha_fin_real = NOW()
     * - Al volver a TODO: Limpia las fechas reales
     */
    public Tarea cambiarEstado(Long tareaId, EstadoTarea nuevoEstado) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + tareaId));

        EstadoTarea estadoAnterior = tarea.getEstado();

        // Actualizar fechas reales segun el nuevo estado
        if (nuevoEstado == EstadoTarea.DOING && estadoAnterior == EstadoTarea.TODO) {
            // Iniciando la tarea
            tarea.setFechaInicioReal(LocalDateTime.now());
            tarea.setFechaFinReal(null);
        } else if (nuevoEstado == EstadoTarea.DONE) {
            // Completando la tarea
            if (tarea.getFechaInicioReal() == null) {
                // Si no tenia fecha de inicio, poner ahora
                tarea.setFechaInicioReal(LocalDateTime.now());
            }
            tarea.setFechaFinReal(LocalDateTime.now());
        } else if (nuevoEstado == EstadoTarea.TODO) {
            // Volviendo a pendiente, limpiar fechas reales
            tarea.setFechaInicioReal(null);
            tarea.setFechaFinReal(null);
        }

        tarea.setEstado(nuevoEstado);
        return tareaRepository.save(tarea);
    }

    /**
     * Actualiza el orden de una tarea (para drag & drop en Kanban).
     */
    public void actualizarOrden(Long tareaId, Integer nuevoOrden) {
        tareaRepository.updateOrden(tareaId, nuevoOrden);
    }

    /**
     * Reordena las tareas de una columna del Kanban.
     */
    public void reordenarTareas(List<Long> tareasIds) {
        for (int i = 0; i < tareasIds.size(); i++) {
            tareaRepository.updateOrden(tareasIds.get(i), i);
        }
    }

    /**
     * Elimina una tarea por su ID.
     */
    public void deleteById(Long id) {
        tareaRepository.deleteById(id);
    }

    /**
     * Cuenta tareas por estado en un proyecto.
     */
    @Transactional(readOnly = true)
    public long countByEstado(Long proyectoId, EstadoTarea estado) {
        return tareaRepository.countByProyectoIdAndEstado(proyectoId, estado);
    }

    /**
     * Obtiene tareas que se completaron con retraso.
     */
    @Transactional(readOnly = true)
    public List<Tarea> findTareasConRetraso(Long proyectoId) {
        return tareaRepository.findTareasConRetraso(proyectoId);
    }
}
