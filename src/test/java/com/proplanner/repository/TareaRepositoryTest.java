package com.proplanner.repository;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Proyecto;
import com.proplanner.model.Tarea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@ActiveProfiles("test")
class TareaRepositoryTest {

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    private Proyecto proyecto;

    @BeforeEach
    void setUp() {
        // Crear proyecto de prueba
        proyecto = new Proyecto("Proyecto Test", "Descripcion del proyecto");
        proyecto.setFechaInicio(LocalDate.now());
        proyecto.setFechaFin(LocalDate.now().plusMonths(1));
        proyecto = proyectoRepository.save(proyecto);

        // Crear algunas tareas de prueba
        crearTarea("Tarea 1", EstadoTarea.TODO, 1);
        crearTarea("Tarea 2", EstadoTarea.TODO, 2);
        crearTarea("Tarea 3", EstadoTarea.DOING, 3);
        crearTarea("Tarea 4", EstadoTarea.DONE, 4);
        crearTarea("Tarea 5", EstadoTarea.DONE, 5);
    }

    private Tarea crearTarea(String nombre, EstadoTarea estado, int orden) {
        Tarea tarea = new Tarea();
        tarea.setNombre(nombre);
        tarea.setDescripcion("Descripcion de " + nombre);
        tarea.setProyecto(proyecto);
        tarea.setEstado(estado);
        tarea.setOrden(orden);
        tarea.setFechaInicioEst(LocalDate.now().plusDays(orden));
        tarea.setFechaFinEst(LocalDate.now().plusDays(orden + 3));
        return tareaRepository.save(tarea);
    }

    @Test
    @DisplayName("Debe encontrar tareas por proyecto ordenadas por orden")
    void findByProyectoIdOrderByOrdenAsc_DebeRetornarTareasOrdenadas() {
        // Act
        List<Tarea> tareas = tareaRepository.findByProyectoIdOrderByOrdenAsc(proyecto.getId());

        // Assert
        assertEquals(5, tareas.size());
        assertEquals("Tarea 1", tareas.get(0).getNombre());
        assertEquals("Tarea 5", tareas.get(4).getNombre());
    }

    @Test
    @DisplayName("Debe filtrar tareas por estado")
    void findByProyectoIdAndEstadoOrderByOrdenAsc_DebeRetornarTareasDelEstado() {
        // Act
        List<Tarea> tareasTodo = tareaRepository.findByProyectoIdAndEstadoOrderByOrdenAsc(
                proyecto.getId(), EstadoTarea.TODO);
        List<Tarea> tareasDoing = tareaRepository.findByProyectoIdAndEstadoOrderByOrdenAsc(
                proyecto.getId(), EstadoTarea.DOING);
        List<Tarea> tareasDone = tareaRepository.findByProyectoIdAndEstadoOrderByOrdenAsc(
                proyecto.getId(), EstadoTarea.DONE);

        // Assert
        assertEquals(2, tareasTodo.size());
        assertEquals(1, tareasDoing.size());
        assertEquals(2, tareasDone.size());
    }

    @Test
    @DisplayName("Debe contar tareas por estado correctamente")
    void countByProyectoIdAndEstado_DebeContarCorrectamente() {
        // Act
        long countTodo = tareaRepository.countByProyectoIdAndEstado(proyecto.getId(), EstadoTarea.TODO);
        long countDoing = tareaRepository.countByProyectoIdAndEstado(proyecto.getId(), EstadoTarea.DOING);
        long countDone = tareaRepository.countByProyectoIdAndEstado(proyecto.getId(), EstadoTarea.DONE);

        // Assert
        assertEquals(2, countTodo);
        assertEquals(1, countDoing);
        assertEquals(2, countDone);
    }

    @Test
    @DisplayName("Debe encontrar el orden maximo de las tareas")
    void findMaxOrdenByProyectoId_DebeRetornarMaximoOrden() {
        // Act
        Integer maxOrden = tareaRepository.findMaxOrdenByProyectoId(proyecto.getId());

        // Assert
        assertEquals(5, maxOrden);
    }

    @Test
    @DisplayName("Debe retornar 0 si no hay tareas en el proyecto")
    void findMaxOrdenByProyectoId_ProyectoSinTareas_DebeRetornarCero() {
        // Arrange
        Proyecto nuevoProyecto = new Proyecto("Proyecto Vacio", "Sin tareas");
        nuevoProyecto = proyectoRepository.save(nuevoProyecto);

        // Act
        Integer maxOrden = tareaRepository.findMaxOrdenByProyectoId(nuevoProyecto.getId());

        // Assert
        assertEquals(0, maxOrden);
    }

    @Test
    @DisplayName("Debe encontrar tareas para el Gantt (con fechas estimadas)")
    void findTareasParaGantt_DebeRetornarTareasConFechasEstimadas() {
        // Act
        List<Tarea> tareasGantt = tareaRepository.findTareasParaGantt(proyecto.getId());

        // Assert
        assertEquals(5, tareasGantt.size());

        // Verificar que estan ordenadas por fecha de inicio
        for (int i = 1; i < tareasGantt.size(); i++) {
            assertTrue(tareasGantt.get(i - 1).getFechaInicioEst()
                    .isBefore(tareasGantt.get(i).getFechaInicioEst()) ||
                    tareasGantt.get(i - 1).getFechaInicioEst()
                    .isEqual(tareasGantt.get(i).getFechaInicioEst()));
        }
    }

    @Test
    @DisplayName("Debe buscar tareas por nombre (case insensitive)")
    void findByNombreContainingIgnoreCase_DebeBuscarSinImportarMayusculas() {
        // Act
        List<Tarea> resultados = tareaRepository.findByNombreContainingIgnoreCase("tarea");

        // Assert
        assertEquals(5, resultados.size());

        // Buscar con mayusculas
        List<Tarea> resultadosMayus = tareaRepository.findByNombreContainingIgnoreCase("TAREA");
        assertEquals(5, resultadosMayus.size());
    }

    @Test
    @DisplayName("Debe eliminar tarea correctamente")
    void deleteById_DebeEliminarTarea() {
        // Arrange
        List<Tarea> tareasAntes = tareaRepository.findByProyectoIdOrderByOrdenAsc(proyecto.getId());
        Long idAEliminar = tareasAntes.get(0).getId();

        // Act
        tareaRepository.deleteById(idAEliminar);

        // Assert
        List<Tarea> tareasDespues = tareaRepository.findByProyectoIdOrderByOrdenAsc(proyecto.getId());
        assertEquals(4, tareasDespues.size());
        assertFalse(tareaRepository.existsById(idAEliminar));
    }
}
