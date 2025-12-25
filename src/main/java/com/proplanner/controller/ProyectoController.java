package com.proplanner.controller;

import com.proplanner.model.Proyecto;
import com.proplanner.service.ProyectoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para la gestion de Proyectos.
 *
 * Maneja las vistas JSP para:
 * - Listar proyectos
 * - Crear nuevo proyecto
 * - Editar proyecto existente
 * - Eliminar proyecto
 */
@Controller
@RequestMapping("/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;

    @Autowired
    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    /**
     * Lista todos los proyectos.
     */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proyectos", proyectoService.findAll());
        return "proyectos/lista";
    }

    /**
     * Muestra el formulario para crear un nuevo proyecto.
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("proyecto", new Proyecto());
        model.addAttribute("esNuevo", true);
        return "proyectos/form";
    }

    /**
     * Muestra el formulario para editar un proyecto existente.
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model,
                                           RedirectAttributes redirectAttributes) {
        return proyectoService.findById(id)
                .map(proyecto -> {
                    model.addAttribute("proyecto", proyecto);
                    model.addAttribute("esNuevo", false);
                    return "proyectos/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
                    return "redirect:/proyectos";
                });
    }

    /**
     * Guarda un proyecto (nuevo o editado).
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Proyecto proyecto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("esNuevo", proyecto.getId() == null);
            return "proyectos/form";
        }

        try {
            proyectoService.save(proyecto);
            redirectAttributes.addFlashAttribute("mensaje",
                    proyecto.getId() == null ? "Proyecto creado correctamente" : "Proyecto actualizado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar el proyecto: " + e.getMessage());
        }

        return "redirect:/proyectos";
    }

    /**
     * Elimina un proyecto.
     */
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            if (proyectoService.existsById(id)) {
                proyectoService.deleteById(id);
                redirectAttributes.addFlashAttribute("mensaje", "Proyecto eliminado correctamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el proyecto: " + e.getMessage());
        }

        return "redirect:/proyectos";
    }

    /**
     * Ver detalle de un proyecto.
     */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return proyectoService.findById(id)
                .map(proyecto -> {
                    model.addAttribute("proyecto", proyecto);
                    return "proyectos/detalle";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Proyecto no encontrado");
                    return "redirect:/proyectos";
                });
    }
}
