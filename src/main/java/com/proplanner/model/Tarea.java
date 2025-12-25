package com.proplanner.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entidad JPA que representa una Tarea dentro de un Proyecto.
 *
 * Caracteristicas:
 * - Pertenece a un proyecto (ManyToOne)
 * - Tiene fechas estimadas para el Gantt
 * - Tiene fechas reales que se actualizan con el Kanban
 * - Estado: TODO, DOING, DONE
 */
@Entity
@Table(name = "tarea")
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200, message = "El nombre no puede superar los 200 caracteres")
    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTarea estado = EstadoTarea.TODO;

    // Fechas estimadas (Gantt - fila superior)
    @Column(name = "fecha_inicio_est")
    private LocalDate fechaInicioEst;

    @Column(name = "fecha_fin_est")
    private LocalDate fechaFinEst;

    // Fechas reales (Gantt - fila inferior, actualizadas por Kanban)
    @Column(name = "fecha_inicio_real")
    private LocalDateTime fechaInicioReal;

    @Column(name = "fecha_fin_real")
    private LocalDateTime fechaFinReal;

    // Orden en el tablero Kanban
    @Column(name = "orden")
    private Integer orden = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructores
    public Tarea() {
    }

    public Tarea(String nombre, String descripcion, Proyecto proyecto) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.proyecto = proyecto;
    }

    // Callbacks JPA
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Metodos de negocio

    /**
     * Calcula los dias estimados para completar la tarea.
     */
    public long getDiasEstimados() {
        if (fechaInicioEst != null && fechaFinEst != null) {
            return ChronoUnit.DAYS.between(fechaInicioEst, fechaFinEst) + 1;
        }
        return 0;
    }

    /**
     * Calcula los dias reales que tomo completar la tarea.
     */
    public long getDiasReales() {
        if (fechaInicioReal != null && fechaFinReal != null) {
            return ChronoUnit.DAYS.between(fechaInicioReal.toLocalDate(), fechaFinReal.toLocalDate()) + 1;
        } else if (fechaInicioReal != null) {
            // Tarea en progreso, calcular hasta hoy
            return ChronoUnit.DAYS.between(fechaInicioReal.toLocalDate(), LocalDate.now()) + 1;
        }
        return 0;
    }

    /**
     * Indica si la tarea se completo dentro del tiempo estimado.
     */
    public boolean isDentroDeEstimacion() {
        return getDiasReales() <= getDiasEstimados();
    }

    /**
     * Devuelve la desviacion en dias (positivo = retraso, negativo = adelanto).
     */
    public long getDesviacionDias() {
        return getDiasReales() - getDiasEstimados();
    }

    /**
     * Devuelve la fecha de inicio real formateada como yyyy-MM-dd para JSON/Gantt.
     */
    public String getFechaInicioRealStr() {
        if (fechaInicioReal != null) {
            return fechaInicioReal.toLocalDate().toString();
        }
        return "";
    }

    /**
     * Devuelve la fecha de fin real formateada como yyyy-MM-dd para JSON/Gantt.
     */
    public String getFechaFinRealStr() {
        if (fechaFinReal != null) {
            return fechaFinReal.toLocalDate().toString();
        }
        return "";
    }

    /**
     * Devuelve la fecha de inicio real formateada como dd/MM HH:mm para Kanban.
     */
    public String getFechaInicioRealFormatted() {
        if (fechaInicioReal != null) {
            return String.format("%02d/%02d %02d:%02d",
                    fechaInicioReal.getDayOfMonth(),
                    fechaInicioReal.getMonthValue(),
                    fechaInicioReal.getHour(),
                    fechaInicioReal.getMinute());
        }
        return "";
    }

    /**
     * Devuelve la fecha de fin real formateada como dd/MM HH:mm para Kanban.
     */
    public String getFechaFinRealFormatted() {
        if (fechaFinReal != null) {
            return String.format("%02d/%02d %02d:%02d",
                    fechaFinReal.getDayOfMonth(),
                    fechaFinReal.getMonthValue(),
                    fechaFinReal.getHour(),
                    fechaFinReal.getMinute());
        }
        return "";
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public EstadoTarea getEstado() {
        return estado;
    }

    public void setEstado(EstadoTarea estado) {
        this.estado = estado;
    }

    public LocalDate getFechaInicioEst() {
        return fechaInicioEst;
    }

    public void setFechaInicioEst(LocalDate fechaInicioEst) {
        this.fechaInicioEst = fechaInicioEst;
    }

    public LocalDate getFechaFinEst() {
        return fechaFinEst;
    }

    public void setFechaFinEst(LocalDate fechaFinEst) {
        this.fechaFinEst = fechaFinEst;
    }

    public LocalDateTime getFechaInicioReal() {
        return fechaInicioReal;
    }

    public void setFechaInicioReal(LocalDateTime fechaInicioReal) {
        this.fechaInicioReal = fechaInicioReal;
    }

    public LocalDateTime getFechaFinReal() {
        return fechaFinReal;
    }

    public void setFechaFinReal(LocalDateTime fechaFinReal) {
        this.fechaFinReal = fechaFinReal;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Tarea{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", estado=" + estado +
                ", orden=" + orden +
                '}';
    }
}
