package com.proplanner.controller;

import com.proplanner.model.EstadoTarea;
import com.proplanner.model.Tarea;
import com.proplanner.service.ProyectoService;
import com.proplanner.service.TareaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para las vistas de Gantt y Kanban.
 *
 * Maneja las vistas JSP para:
 * - Diagrama de Gantt
 * - Tablero Kanban
 * - CRUD de tareas
 */
@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;
    private final ProyectoService proyectoService;

    @Autowired
    public TareaController(TareaService tareaService, ProyectoService proyectoService) {
        this.tareaService = tareaService;
        this.proyectoService = proyectoService;
    }

    /**
     * Vista del diagrama de Gantt para un proyecto.
     */
    @GetMapping("/gantt/{proyectoId}")
    public String gantt(@PathVariable Long proyectoId, Model model,
                        RedirectAttributes redirectAttributes) {
        return proyectoService.findById(proyectoId)
                .map(proyecto -> {
                    model.addAttribute("proyecto", proyecto);
                    model.addAttribute("tareas", tareaService.findTareasParaGantt(proyectoId));
                    return "gantt";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
                    return "redirect:/proyectos";
                });
    }

    /**
     * Vista del tablero Kanban para un proyecto.
     */
    @GetMapping("/kanban/{proyectoId}")
    public String kanban(@PathVariable Long proyectoId, Model model,
                         RedirectAttributes redirectAttributes) {
        return proyectoService.findById(proyectoId)
                .map(proyecto -> {
                    model.addAttribute("proyecto", proyecto);
                    model.addAttribute("tareasTodo",
                            tareaService.findByProyectoIdAndEstado(proyectoId, EstadoTarea.TODO));
                    model.addAttribute("tareasDoing",
                            tareaService.findByProyectoIdAndEstado(proyectoId, EstadoTarea.DOING));
                    model.addAttribute("tareasDone",
                            tareaService.findByProyectoIdAndEstado(proyectoId, EstadoTarea.DONE));
                    model.addAttribute("estados", EstadoTarea.values());
                    return "kanban";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
                    return "redirect:/proyectos";
                });
    }

    /**
     * Formulario para crear nueva tarea.
     */
    @GetMapping("/nueva/{proyectoId}")
    public String mostrarFormularioNueva(@PathVariable Long proyectoId, Model model,
                                          RedirectAttributes redirectAttributes) {
        return proyectoService.findById(proyectoId)
                .map(proyecto -> {
                    Tarea tarea = new Tarea();
                    tarea.setProyecto(proyecto);
                    model.addAttribute("tarea", tarea);
                    model.addAttribute("proyecto", proyecto);
                    model.addAttribute("esNueva", true);
                    model.addAttribute("estados", EstadoTarea.values());
                    return "tareas/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
                    return "redirect:/proyectos";
                });
    }

    /**
     * Formulario para editar tarea existente.
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model,
                                           RedirectAttributes redirectAttributes) {
        return tareaService.findById(id)
                .map(tarea -> {
                    model.addAttribute("tarea", tarea);
                    model.addAttribute("proyecto", tarea.getProyecto());
                    model.addAttribute("esNueva", false);
                    model.addAttribute("estados", EstadoTarea.values());
                    return "tareas/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Tarea no encontrada");
                    return "redirect:/proyectos";
                });
    }

    /**
     * Guarda una tarea (nueva o editada).
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Tarea tarea,
                          BindingResult bindingResult,
                          @RequestParam Long proyectoId,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            proyectoService.findById(proyectoId).ifPresent(p -> model.addAttribute("proyecto", p));
            model.addAttribute("esNueva", tarea.getId() == null);
            model.addAttribute("estados", EstadoTarea.values());
            return "tareas/form";
        }

        try {
            if (tarea.getId() == null) {
                tareaService.crearTarea(proyectoId, tarea);
                redirectAttributes.addFlashAttribute("mensaje", "Tarea creada correctamente");
            } else {
                tareaService.save(tarea);
                redirectAttributes.addFlashAttribute("mensaje", "Tarea actualizada correctamente");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar la tarea: " + e.getMessage());
        }

        return "redirect:/tareas/kanban/" + proyectoId;
    }

    /**
     * Elimina una tarea.
     */
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return tareaService.findById(id)
                .map(tarea -> {
                    Long proyectoId = tarea.getProyecto().getId();
                    tareaService.deleteById(id);
                    redirectAttributes.addFlashAttribute("mensaje", "Tarea eliminada correctamente");
                    return "redirect:/tareas/kanban/" + proyectoId;
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Tarea no encontrada");
                    return "redirect:/proyectos";
                });
    }
}
