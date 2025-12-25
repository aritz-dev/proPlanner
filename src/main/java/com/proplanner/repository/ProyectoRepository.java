package com.proplanner.repository;

import com.proplanner.model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad Proyecto.
 *
 * Spring Data JPA genera automaticamente la implementacion
 * de los metodos CRUD basicos.
 */
@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    /**
     * Busca proyectos por nombre (coincidencia parcial, case insensitive).
     */
    List<Proyecto> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Obtiene todos los proyectos ordenados por fecha de creacion descendente.
     */
    List<Proyecto> findAllByOrderByCreatedAtDesc();

    /**
     * Cuenta el numero de tareas en un proyecto.
     */
    @Query("SELECT COUNT(t) FROM Tarea t WHERE t.proyecto.id = :proyectoId")
    long countTareasByProyectoId(Long proyectoId);

    /**
     * Obtiene proyectos con sus tareas (evita N+1 queries).
     */
    @Query("SELECT DISTINCT p FROM Proyecto p LEFT JOIN FETCH p.tareas ORDER BY p.createdAt DESC")
    List<Proyecto> findAllWithTareas();
}
