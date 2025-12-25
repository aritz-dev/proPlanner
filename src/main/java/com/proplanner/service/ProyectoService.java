package com.proplanner.service;

import com.proplanner.model.Proyecto;
import com.proplanner.repository.ProyectoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para la gestion de Proyectos.
 *
 * Implementa la logica de negocio para operaciones CRUD
 * y consultas especializadas.
 */
@Service
@Transactional
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public ProyectoService(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Obtiene todos los proyectos ordenados por fecha de creacion.
     */
    @Transactional(readOnly = true)
    public List<Proyecto> findAll() {
        return proyectoRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Obtiene todos los proyectos con sus tareas cargadas.
     */
    @Transactional(readOnly = true)
    public List<Proyecto> findAllWithTareas() {
        return proyectoRepository.findAllWithTareas();
    }

    /**
     * Busca un proyecto por su ID.
     */
    @Transactional(readOnly = true)
    public Optional<Proyecto> findById(Long id) {
        return proyectoRepository.findById(id);
    }

    /**
     * Busca proyectos por nombre.
     */
    @Transactional(readOnly = true)
    public List<Proyecto> findByNombre(String nombre) {
        return proyectoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    /**
     * Guarda o actualiza un proyecto.
     */
    public Proyecto save(Proyecto proyecto) {
        return proyectoRepository.save(proyecto);
    }

    /**
     * Elimina un proyecto por su ID.
     */
    public void deleteById(Long id) {
        proyectoRepository.deleteById(id);
    }

    /**
     * Verifica si existe un proyecto con el ID dado.
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return proyectoRepository.existsById(id);
    }

    /**
     * Cuenta el total de proyectos.
     */
    @Transactional(readOnly = true)
    public long count() {
        return proyectoRepository.count();
    }

    /**
     * Cuenta las tareas de un proyecto.
     */
    @Transactional(readOnly = true)
    public long countTareas(Long proyectoId) {
        return proyectoRepository.countTareasByProyectoId(proyectoId);
    }
}
