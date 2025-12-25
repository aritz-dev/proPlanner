-- Script de inicializacion para MySQL
-- Este script se ejecuta automaticamente cuando se crea el contenedor

USE proplanner;

-- Las tablas se crean automaticamente por Hibernate (ddl-auto=update)
-- Este archivo es para datos iniciales de ejemplo

-- Proyecto de ejemplo
INSERT INTO proyecto (nombre, descripcion, fecha_inicio, fecha_fin, created_at, updated_at)
VALUES ('Proyecto Demo', 'Proyecto de demostracion de proPlanner', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 30 DAY), NOW(), NOW());

-- Tareas de ejemplo para el proyecto demo
INSERT INTO tarea (proyecto_id, nombre, descripcion, estado, fecha_inicio_est, fecha_fin_est, orden, created_at, updated_at)
VALUES
(1, 'Analisis de requisitos', 'Definir los requisitos del proyecto', 'DONE', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 1, NOW(), NOW()),
(1, 'Diseno de arquitectura', 'Disenar la arquitectura del sistema', 'DOING', DATE_ADD(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 2, NOW(), NOW()),
(1, 'Desarrollo backend', 'Implementar la logica de negocio', 'TODO', DATE_ADD(CURDATE(), INTERVAL 8 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 3, NOW(), NOW()),
(1, 'Desarrollo frontend', 'Implementar la interfaz de usuario', 'TODO', DATE_ADD(CURDATE(), INTERVAL 16 DAY), DATE_ADD(CURDATE(), INTERVAL 23 DAY), 4, NOW(), NOW()),
(1, 'Testing', 'Pruebas unitarias e integracion', 'TODO', DATE_ADD(CURDATE(), INTERVAL 24 DAY), DATE_ADD(CURDATE(), INTERVAL 28 DAY), 5, NOW(), NOW());

-- Actualizar fechas reales para tareas completadas y en progreso
UPDATE tarea SET fecha_inicio_real = created_at, fecha_fin_real = DATE_ADD(created_at, INTERVAL 2 DAY) WHERE estado = 'DONE';
UPDATE tarea SET fecha_inicio_real = NOW() WHERE estado = 'DOING';
