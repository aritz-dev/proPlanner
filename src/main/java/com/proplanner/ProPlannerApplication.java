package com.proplanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Clase principal de la aplicacion proPlanner.
 *
 * proPlanner es un planificador de proyectos personal que incluye:
 * - Diagrama de Gantt con tiempo estimado vs tiempo real
 * - Tablero Kanban con columnas TODO, DOING, DONE
 *
 * Alineado con ODS 8: Trabajo Decente y Crecimiento Economico
 * - Meta 8.2: Elevar la productividad mediante modernizacion tecnologica
 * - Meta 8.5: Lograr empleo pleno y productivo
 *
 * @author proPlanner Team
 * @version 1.0.0
 */
@SpringBootApplication
public class ProPlannerApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(ProPlannerApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ProPlannerApplication.class);
    }
}
