package com.proplanner.service;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Proyecto;
import com.proplanner.model.Tarea;
import com.proplanner.repository.ProyectoRepository;
import com.proplanner.repository.TareaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private Proyecto proyecto;
    private Tarea tarea;

    @BeforeEach
    void setUp() {
        // Configurar proyecto de prueba
        proyecto = new Proyecto("Proyecto Test", "Descripcion del proyecto");
        proyecto.setId(1L);

        // Configurar tarea de prueba
        tarea = new Tarea("Tarea Test", "Descripcion de la tarea", proyecto);
        tarea.setId(1L);
        tarea.setEstado(EstadoTarea.TODO);
        tarea.setFechaInicioEst(LocalDate.now());
        tarea.setFechaFinEst(LocalDate.now().plusDays(5));
    }

    @Test
    @DisplayName("Debe crear una nueva tarea con estado TODO y orden correcto")
    void crearTarea_DebeAsignarEstadoTODO_YOrdenCorrecto() {
        // Arrange
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(tareaRepository.findMaxOrdenByProyectoId(1L)).thenReturn(3);
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> {
            Tarea t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        Tarea nuevaTarea = new Tarea();
        nuevaTarea.setNombre("Nueva tarea");

        // Act
        Tarea resultado = tareaService.crearTarea(1L, nuevaTarea);

        // Assert
        assertNotNull(resultado);
        assertEquals(EstadoTarea.TODO, resultado.getEstado());
        assertEquals(4, resultado.getOrden()); // 3 + 1
        assertEquals(proyecto, resultado.getProyecto());

        verify(tareaRepository, times(1)).save(any(Tarea.class));
    }

    @Test
    @DisplayName("Debe registrar fecha inicio real al cambiar a DOING")
    void cambiarEstado_ATODO_ADOING_DebeRegistrarFechaInicioReal() {
        // Arrange
        tarea.setEstado(EstadoTarea.TODO);
        tarea.setFechaInicioReal(null);

        when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Tarea resultado = tareaService.cambiarEstado(1L, EstadoTarea.DOING);

        // Assert
        assertEquals(EstadoTarea.DOING, resultado.getEstado());
        assertNotNull(resultado.getFechaInicioReal());
        assertNull(resultado.getFechaFinReal());

        // Verificar que la fecha es reciente (en los ultimos 5 segundos)
        LocalDateTime ahora = LocalDateTime.now();
        assertTrue(resultado.getFechaInicioReal().isAfter(ahora.minusSeconds(5)));
    }

    @Test
    @DisplayName("Debe registrar fecha fin real al cambiar a DONE")
    void cambiarEstado_ADOING_ADONE_DebeRegistrarFechaFinReal() {
        // Arrange
        tarea.setEstado(EstadoTarea.DOING);
        tarea.setFechaInicioReal(LocalDateTime.now().minusHours(2));

        when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Tarea resultado = tareaService.cambiarEstado(1L, EstadoTarea.DONE);

        // Assert
        assertEquals(EstadoTarea.DONE, resultado.getEstado());
        assertNotNull(resultado.getFechaInicioReal());
        assertNotNull(resultado.getFechaFinReal());
    }

    @Test
    @DisplayName("Debe limpiar fechas reales al volver a TODO")
    void cambiarEstado_ADONE_ATODO_DebeLimpiarFechasReales() {
        // Arrange
        tarea.setEstado(EstadoTarea.DONE);
        tarea.setFechaInicioReal(LocalDateTime.now().minusDays(2));
        tarea.setFechaFinReal(LocalDateTime.now());

        when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Tarea resultado = tareaService.cambiarEstado(1L, EstadoTarea.TODO);

        // Assert
        assertEquals(EstadoTarea.TODO, resultado.getEstado());
        assertNull(resultado.getFechaInicioReal());
        assertNull(resultado.getFechaFinReal());
    }

    @Test
    @DisplayName("Debe lanzar excepcion si la tarea no existe")
    void cambiarEstado_TareaNoExiste_DebeLanzarExcepcion() {
        // Arrange
        when(tareaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            tareaService.cambiarEstado(999L, EstadoTarea.DOING);
        });

        verify(tareaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe calcular correctamente los dias estimados")
    void tarea_DebeCalcularDiasEstimados() {
        // Arrange
        tarea.setFechaInicioEst(LocalDate.of(2024, 1, 1));
        tarea.setFechaFinEst(LocalDate.of(2024, 1, 5));

        // Act
        long dias = tarea.getDiasEstimados();

        // Assert
        assertEquals(5, dias);
    }

    @Test
    @DisplayName("Debe indicar si la tarea esta dentro de estimacion")
    void tarea_DebeIndicarSiEstaDentroDeEstimacion() {
        // Arrange - Tarea completada en 3 dias (menos que los 5 estimados)
        tarea.setFechaInicioEst(LocalDate.of(2024, 1, 1));
        tarea.setFechaFinEst(LocalDate.of(2024, 1, 5)); // 5 dias estimados

        tarea.setFechaInicioReal(LocalDateTime.of(2024, 1, 1, 9, 0));
        tarea.setFechaFinReal(LocalDateTime.of(2024, 1, 3, 17, 0)); // 3 dias reales

        // Act & Assert
        assertTrue(tarea.isDentroDeEstimacion());
        assertEquals(-2, tarea.getDesviacionDias()); // 2 dias de adelanto
    }

    @Test
    @DisplayName("Debe indicar retraso cuando dias reales exceden estimados")
    void tarea_DebeIndicarRetraso() {
        // Arrange - Tarea completada en 8 dias (mas que los 5 estimados)
        tarea.setFechaInicioEst(LocalDate.of(2024, 1, 1));
        tarea.setFechaFinEst(LocalDate.of(2024, 1, 5)); // 5 dias estimados

        tarea.setFechaInicioReal(LocalDateTime.of(2024, 1, 1, 9, 0));
        tarea.setFechaFinReal(LocalDateTime.of(2024, 1, 8, 17, 0)); // 8 dias reales

        // Act & Assert
        assertFalse(tarea.isDentroDeEstimacion());
        assertEquals(3, tarea.getDesviacionDias()); // 3 dias de retraso
    }
}
