package com.proplanner.model;

/**
 * Enum que representa los estados posibles de una tarea en el tablero Kanban.
 *
 * Estados:
 * - TODO: Tarea pendiente, aun no iniciada
 * - DOING: Tarea en progreso, se registra fecha_inicio_real
 * - DONE: Tarea completada, se registra fecha_fin_real
 */
public enum EstadoTarea {

    TODO("Por Hacer"),
    DOING("En Progreso"),
    DONE("Completada");

    private final String descripcion;

    EstadoTarea(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
