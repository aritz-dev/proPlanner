package com.proplanner.controller;

import com.proplanner.model.EstadoTarea;
import com.proplanner.service.ProyectoService;
import com.proplanner.service.TareaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para la pagina principal (Dashboard).
 *
 * Muestra estadisticas generales y acceso rapido
 * a proyectos, Gantt y Kanban.
 */
@Controller
public class HomeController {

    private final ProyectoService proyectoService;
    private final TareaService tareaService;

    @Autowired
    public HomeController(ProyectoService proyectoService, TareaService tareaService) {
        this.proyectoService = proyectoService;
        this.tareaService = tareaService;
    }

    /**
     * Pagina principal - Dashboard.
     */
    @GetMapping("/")
    public String index(Model model) {
        // Estadisticas generales
        model.addAttribute("totalProyectos", proyectoService.count());
        model.addAttribute("proyectos", proyectoService.findAll());

        // Conteo de tareas por estado (de todos los proyectos)
        long tareasTodo = tareaService.findAll().stream()
                .filter(t -> t.getEstado() == EstadoTarea.TODO)
                .count();
        long tareasDoing = tareaService.findAll().stream()
                .filter(t -> t.getEstado() == EstadoTarea.DOING)
                .count();
        long tareasDone = tareaService.findAll().stream()
                .filter(t -> t.getEstado() == EstadoTarea.DONE)
                .count();

        model.addAttribute("tareasTodo", tareasTodo);
        model.addAttribute("tareasDoing", tareasDoing);
        model.addAttribute("tareasDone", tareasDone);
        model.addAttribute("totalTareas", tareasTodo + tareasDoing + tareasDone);

        return "index";
    }
}
