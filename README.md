# proPlanner - Sistema de Gestion de Proyectos

## Descripcion

proPlanner es una aplicacion web para la gestion de proyectos personales que permite planificar, organizar y hacer seguimiento de tareas mediante dos herramientas visuales complementarias: un tablero Kanban para la gestion del flujo de trabajo y un diagrama de Gantt para la visualizacion temporal.

El sistema permite comparar el tiempo estimado de las tareas con el tiempo real empleado, facilitando la identificacion de desviaciones y la mejora continua en la planificacion.

---

## Tecnologias Utilizadas

| Componente | Tecnologia | Version |
|------------|------------|---------|
| Lenguaje de programacion | Java | 17 LTS |
| Framework backend | Spring Boot | 3.2.x |
| Persistencia | Spring Data JPA + Hibernate | 6.4 |
| Base de datos | MySQL | 8.0 |
| Motor de plantillas | JSP + JSTL | Jakarta EE |
| Frontend | HTML5, CSS3, JavaScript | - |
| Libreria JavaScript | jQuery + jQuery UI | 3.7 / 1.13 |
| Gestor de dependencias | Maven | 3.9 |
| Contenedorizacion | Docker + Docker Compose | - |

---

## Funcionalidades Principales

### Gestion de Proyectos
- Crear, editar y eliminar proyectos
- Visualizar estadisticas generales en el dashboard
- Acceso rapido a las herramientas de cada proyecto

### Tablero Kanban
- Organizacion de tareas en tres columnas: Por Hacer, En Progreso y Completadas
- Funcionalidad de arrastrar y soltar (drag & drop) para cambiar el estado de las tareas
- Registro automatico de fechas reales de inicio y finalizacion

### Diagrama de Gantt
- Visualizacion temporal de todas las tareas del proyecto
- Representacion dual: tiempo estimado (barra superior) y tiempo real (barra inferior)
- Indicador visual de desviaciones (verde: dentro del plazo, rojo: con retraso)
- Controles de zoom para ajustar la escala temporal
- Marcador del dia actual

---

## Requisitos del Sistema

- Docker Desktop 20.10 o superior
- 4 GB de memoria RAM disponible
- Puertos 8080 y 3307 disponibles

---

## Instrucciones de Instalacion

### Paso 1: Obtener el proyecto
Descargar o clonar el repositorio en el directorio deseado.

### Paso 2: Iniciar la aplicacion
Ejecutar el siguiente comando en la terminal desde el directorio del proyecto:

```
docker-compose up -d
```

### Paso 3: Verificar el estado
Comprobar que los contenedores estan en ejecucion:

```
docker-compose ps
```

### Paso 4: Acceder a la aplicacion
Abrir un navegador web y acceder a:

```
http://localhost:8080
```

---

## Arquitectura del Sistema

El proyecto sigue una arquitectura en capas basada en el patron Modelo-Vista-Controlador (MVC):

```
┌─────────────────────────────────────────────────────────┐
│                      PRESENTACION                       │
│              (JSP + JSTL + JavaScript)                  │
└─────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                     CONTROLADORES                       │
│         (Spring MVC Controllers + REST API)             │
└─────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                   LOGICA DE NEGOCIO                     │
│                    (Spring Services)                    │
└─────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                   ACCESO A DATOS                        │
│              (Spring Data JPA Repositories)             │
└─────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                    BASE DE DATOS                        │
│                       (MySQL)                           │
└─────────────────────────────────────────────────────────┘
```

---

## Estructura del Proyecto

```
proPlanner/
├── src/main/java/com/proplanner/
│   ├── ProPlannerApplication.java      # Punto de entrada
│   ├── config/                          # Configuraciones
│   ├── controller/                      # Controladores MVC y REST
│   ├── model/                           # Entidades JPA
│   ├── repository/                      # Repositorios de datos
│   └── service/                         # Servicios de negocio
├── src/main/webapp/WEB-INF/views/       # Vistas JSP
├── src/main/resources/static/           # Recursos estaticos (CSS, JS)
├── docker-compose.yml                   # Configuracion de contenedores
├── Dockerfile                           # Definicion de imagen
└── pom.xml                              # Dependencias del proyecto
```

---

## Modelo de Datos

### Entidad: Proyecto
| Atributo | Tipo | Descripcion |
|----------|------|-------------|
| id | Long | Identificador unico |
| nombre | String | Nombre del proyecto |
| descripcion | String | Descripcion detallada |
| fechaCreacion | LocalDate | Fecha de creacion |

### Entidad: Tarea
| Atributo | Tipo | Descripcion |
|----------|------|-------------|
| id | Long | Identificador unico |
| nombre | String | Nombre de la tarea |
| descripcion | String | Descripcion detallada |
| estado | EstadoTarea | TODO, DOING, DONE |
| fechaInicioEst | LocalDate | Fecha inicio estimada |
| fechaFinEst | LocalDate | Fecha fin estimada |
| fechaInicioReal | LocalDateTime | Fecha inicio real |
| fechaFinReal | LocalDateTime | Fecha fin real |
| proyecto | Proyecto | Proyecto asociado |

---

## API REST

El sistema expone una API REST para las operaciones del tablero Kanban:

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | /api/tareas/proyecto/{id} | Obtener tareas de un proyecto |
| PUT | /api/tareas/{id}/estado | Actualizar estado de una tarea |
| PUT | /api/tareas/reordenar | Modificar orden de las tareas |
| GET | /api/tareas/proyecto/{id}/estadisticas | Obtener metricas del proyecto |

---

## Consideraciones Tecnicas

### Persistencia
Se utiliza JPA (Java Persistence API) con Hibernate como implementacion para el mapeo objeto-relacional. Las entidades se definen mediante anotaciones y Spring Data JPA proporciona la implementacion automatica de los repositorios.

### Interfaz de Usuario
Las vistas se generan en el servidor mediante JSP (JavaServer Pages) con la libreria de etiquetas JSTL. El diagrama de Gantt se implementa con HTML y CSS, utilizando JavaScript para el calculo dinamico de posiciones y dimensiones.

### Contenedorizacion
La aplicacion se despliega mediante Docker utilizando un enfoque multi-stage para optimizar el tamano de la imagen final. Docker Compose orquesta los servicios de aplicacion y base de datos.

---

## Documentacion Adicional

- [HowToRun.md](HowToRun.md) - Manual de instalacion y ejecucion
- [Structure.md](Structure.md) - Documentacion tecnica detallada
