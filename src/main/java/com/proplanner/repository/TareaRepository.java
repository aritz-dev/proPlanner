package com.proplanner.repository;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad Tarea.
 *
 * Incluye queries personalizadas para:
 * - Filtrar por proyecto
 * - Filtrar por estado (Kanban)
 * - Ordenar por posicion
 */
@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    /**
     * Obtiene todas las tareas de un proyecto ordenadas por posicion.
     */
    List<Tarea> findByProyectoIdOrderByOrdenAsc(Long proyectoId);

    /**
     * Obtiene tareas de un proyecto filtradas por estado.
     */
    List<Tarea> findByProyectoIdAndEstadoOrderByOrdenAsc(Long proyectoId, EstadoTarea estado);

    /**
     * Obtiene tareas por estado (para estadisticas).
     */
    List<Tarea> findByEstado(EstadoTarea estado);

    /**
     * Cuenta tareas por estado en un proyecto.
     */
    long countByProyectoIdAndEstado(Long proyectoId, EstadoTarea estado);

    /**
     * Obtiene el maximo orden de las tareas en un proyecto.
     */
    @Query("SELECT COALESCE(MAX(t.orden), 0) FROM Tarea t WHERE t.proyecto.id = :proyectoId")
    Integer findMaxOrdenByProyectoId(@Param("proyectoId") Long proyectoId);

    /**
     * Actualiza el orden de una tarea.
     */
    @Modifying
    @Query("UPDATE Tarea t SET t.orden = :orden WHERE t.id = :tareaId")
    void updateOrden(@Param("tareaId") Long tareaId, @Param("orden") Integer orden);

    /**
     * Obtiene tareas para el Gantt (con fechas estimadas definidas).
     */
    @Query("SELECT t FROM Tarea t WHERE t.proyecto.id = :proyectoId " +
           "AND t.fechaInicioEst IS NOT NULL AND t.fechaFinEst IS NOT NULL " +
           "ORDER BY t.fechaInicioEst ASC")
    List<Tarea> findTareasParaGantt(@Param("proyectoId") Long proyectoId);

    /**
     * Busca tareas por nombre (coincidencia parcial).
     */
    List<Tarea> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Obtiene tareas completadas fuera de estimacion (para reportes).
     */
    @Query("SELECT t FROM Tarea t WHERE t.proyecto.id = :proyectoId " +
           "AND t.estado = 'DONE' " +
           "AND DATEDIFF(t.fechaFinReal, t.fechaInicioReal) > DATEDIFF(t.fechaFinEst, t.fechaInicioEst)")
    List<Tarea> findTareasConRetraso(@Param("proyectoId") Long proyectoId);
}
