# Documentacion Tecnica del Proyecto

## 1. Vision General

proPlanner es una aplicacion web desarrollada siguiendo los principios de la arquitectura empresarial Java. El sistema implementa un patron Modelo-Vista-Controlador (MVC) con separacion clara de responsabilidades entre las distintas capas de la aplicacion.

---

## 2. Stack Tecnologico

### 2.1 Backend

| Tecnologia | Descripcion | Justificacion |
|------------|-------------|---------------|
| **Java 17** | Lenguaje de programacion | Version LTS con soporte extendido y caracteristicas modernas |
| **Spring Boot 3.2** | Framework de aplicacion | Configuracion automatica y servidor embebido |
| **Spring MVC** | Framework web | Implementacion del patron MVC para peticiones HTTP |
| **Spring Data JPA** | Capa de persistencia | Abstraccion sobre JPA para acceso a datos simplificado |
| **Hibernate 6.4** | ORM | Mapeo objeto-relacional y gestion de entidades |
| **MySQL 8.0** | Base de datos | Sistema gestor de base de datos relacional |

### 2.2 Frontend

| Tecnologia | Descripcion | Justificacion |
|------------|-------------|---------------|
| **JSP** | Motor de plantillas | Generacion de vistas en el servidor |
| **JSTL** | Libreria de etiquetas | Logica de presentacion sin scriptlets |
| **CSS3** | Estilos | Diseno visual con variables CSS y Flexbox |
| **JavaScript** | Interactividad | Logica del cliente para Gantt y Kanban |
| **jQuery** | Libreria JavaScript | Manipulacion del DOM y peticiones AJAX |
| **jQuery UI** | Componentes UI | Funcionalidad drag & drop |

### 2.3 Infraestructura

| Tecnologia | Descripcion | Justificacion |
|------------|-------------|---------------|
| **Maven** | Gestor de proyectos | Gestion de dependencias y ciclo de vida |
| **Docker** | Contenedores | Empaquetado y despliegue consistente |
| **Docker Compose** | Orquestacion | Coordinacion de multiples servicios |

---

## 3. Arquitectura del Sistema

### 3.1 Arquitectura en Capas

El sistema se organiza en cuatro capas principales:

```
┌────────────────────────────────────────┐
│         CAPA DE PRESENTACION           │
│         (Views - JSP/JSTL)             │
└────────────────────────────────────────┘
                    │
                    ▼
┌────────────────────────────────────────┐
│         CAPA DE CONTROLADOR            │
│    (Controllers - Spring MVC/REST)     │
└────────────────────────────────────────┘
                    │
                    ▼
┌────────────────────────────────────────┐
│          CAPA DE SERVICIO              │
│      (Services - Logica de negocio)    │
└────────────────────────────────────────┘
                    │
                    ▼
┌────────────────────────────────────────┐
│        CAPA DE PERSISTENCIA            │
│   (Repositories - Spring Data JPA)     │
└────────────────────────────────────────┘
```

### 3.2 Descripcion de Capas

**Capa de Presentacion**: Responsable de la interfaz de usuario. Las vistas JSP renderizan el HTML que se envia al cliente. JavaScript gestiona la interactividad en el navegador.

**Capa de Controlador**: Recibe las peticiones HTTP, invoca la logica de negocio apropiada y selecciona la vista a renderizar. Incluye controladores MVC para navegacion y controladores REST para operaciones AJAX.

**Capa de Servicio**: Contiene la logica de negocio de la aplicacion. Coordina las operaciones entre controladores y repositorios, implementando las reglas de negocio.

**Capa de Persistencia**: Gestiona el acceso a la base de datos mediante Spring Data JPA. Los repositorios proporcionan metodos para operaciones CRUD y consultas personalizadas.

---

## 4. Estructura de Directorios

```
proPlanner/
│
├── src/main/java/com/proplanner/
│   │
│   ├── ProPlannerApplication.java
│   │   Clase principal que inicia la aplicacion Spring Boot.
│   │   Anotada con @SpringBootApplication para habilitar
│   │   la configuracion automatica.
│   │
│   ├── config/
│   │   └── WebConfig.java
│   │       Configuracion del ViewResolver para JSP.
│   │       Define el prefijo y sufijo de las vistas.
│   │
│   ├── controller/
│   │   ├── HomeController.java
│   │   │   Controlador del dashboard principal.
│   │   │   Proporciona estadisticas generales.
│   │   │
│   │   ├── ProyectoController.java
│   │   │   Operaciones CRUD para proyectos.
│   │   │   Maneja formularios y listados.
│   │   │
│   │   ├── TareaController.java
│   │   │   Operaciones CRUD para tareas.
│   │   │   Incluye vistas Kanban y Gantt.
│   │   │
│   │   └── api/
│   │       └── TareaRestController.java
│   │           API REST para operaciones asincronas.
│   │           Utilizado por el tablero Kanban.
│   │
│   ├── model/
│   │   ├── EstadoTarea.java
│   │   │   Enumeracion con estados: TODO, DOING, DONE.
│   │   │
│   │   ├── Proyecto.java
│   │   │   Entidad JPA que representa un proyecto.
│   │   │   Relacion OneToMany con Tarea.
│   │   │
│   │   └── Tarea.java
│   │       Entidad JPA que representa una tarea.
│   │       Incluye fechas estimadas y reales.
│   │
│   ├── repository/
│   │   ├── ProyectoRepository.java
│   │   │   Interfaz Spring Data JPA para Proyecto.
│   │   │
│   │   └── TareaRepository.java
│   │       Interfaz Spring Data JPA para Tarea.
│   │       Incluye metodos de consulta derivados.
│   │
│   └── service/
│       ├── ProyectoService.java
│       │   Logica de negocio para proyectos.
│       │
│       └── TareaService.java
│           Logica de negocio para tareas.
│           Gestiona cambios de estado y fechas.
│
├── src/main/webapp/WEB-INF/views/
│   ├── index.jsp              Dashboard principal
│   ├── proyectos.jsp          Lista de proyectos
│   ├── proyecto-form.jsp      Formulario de proyecto
│   ├── tareas.jsp             Lista de tareas
│   ├── tarea-form.jsp         Formulario de tarea
│   ├── kanban.jsp             Tablero Kanban
│   └── gantt.jsp              Diagrama de Gantt
│
├── src/main/resources/
│   ├── application.properties  Configuracion de la aplicacion
│   └── static/
│       ├── css/
│       │   └── styles.css      Estilos de la aplicacion
│       └── js/
│           ├── kanban.js       Logica del tablero Kanban
│           └── gantt.js        Logica del diagrama Gantt
│
├── pom.xml                     Configuracion Maven
├── Dockerfile                  Definicion de imagen Docker
└── docker-compose.yml          Orquestacion de servicios
```

---

## 5. Modelo de Datos

### 5.1 Diagrama Entidad-Relacion

```
┌─────────────────────┐         ┌─────────────────────┐
│      PROYECTO       │         │        TAREA        │
├─────────────────────┤         ├─────────────────────┤
│ id (PK)             │────────<│ id (PK)             │
│ nombre              │         │ nombre              │
│ descripcion         │         │ descripcion         │
│ fecha_creacion      │         │ estado              │
└─────────────────────┘         │ fecha_inicio_est    │
                                │ fecha_fin_est       │
                                │ fecha_inicio_real   │
                                │ fecha_fin_real      │
                                │ orden               │
                                │ proyecto_id (FK)    │
                                └─────────────────────┘
```

### 5.2 Descripcion de Entidades

**Proyecto**: Representa un proyecto de trabajo. Contiene un nombre, descripcion opcional y fecha de creacion. Mantiene una relacion uno-a-muchos con las tareas.

**Tarea**: Representa una unidad de trabajo dentro de un proyecto. Incluye:
- Fechas estimadas para planificacion
- Fechas reales para seguimiento
- Estado del flujo de trabajo (TODO, DOING, DONE)
- Orden para visualizacion en el Kanban

---

## 6. Componentes Principales

### 6.1 Spring Boot
Framework que proporciona configuracion automatica para la aplicacion. Incluye un servidor Tomcat embebido, eliminando la necesidad de desplegar en un servidor externo. La anotacion @SpringBootApplication habilita el escaneo de componentes y la autoconfiguracion.

### 6.2 Spring MVC
Implementa el patron Modelo-Vista-Controlador. Los controladores anotados con @Controller manejan peticiones HTTP y devuelven nombres de vista. El Model transporta datos entre controlador y vista.

### 6.3 Spring Data JPA
Proporciona una abstraccion sobre JPA que simplifica el acceso a datos. Al extender JpaRepository, los repositorios obtienen implementaciones automaticas de operaciones CRUD. Los metodos de consulta derivados permiten definir consultas mediante convencion de nombres.

### 6.4 Hibernate
Implementacion de JPA que realiza el mapeo objeto-relacional. Las anotaciones @Entity, @Table, @Column definen el mapeo entre clases Java y tablas de base de datos. Gestiona el ciclo de vida de las entidades y genera las sentencias SQL.

### 6.5 JSP + JSTL
JavaServer Pages permite mezclar codigo Java con HTML para generar contenido dinamico. JSTL (JSP Standard Tag Library) proporciona etiquetas para iteraciones, condicionales y formato, evitando el uso de scriptlets.

### 6.6 jQuery UI
Libreria que extiende jQuery con widgets de interfaz de usuario. Se utiliza para implementar la funcionalidad de arrastrar y soltar en el tablero Kanban mediante los componentes draggable, droppable y sortable.

---

## 7. Flujo de Datos

### 7.1 Peticion Web (MVC)

```
1. Navegador envia peticion HTTP
          │
          ▼
2. DispatcherServlet recibe la peticion
          │
          ▼
3. Controller procesa y llama al Service
          │
          ▼
4. Service ejecuta logica de negocio
          │
          ▼
5. Repository accede a base de datos
          │
          ▼
6. Datos retornan al Controller
          │
          ▼
7. Controller anade datos al Model
          │
          ▼
8. ViewResolver localiza la vista JSP
          │
          ▼
9. JSP renderiza HTML con datos del Model
          │
          ▼
10. HTML se envia al navegador
```

### 7.2 Peticion REST (Kanban)

```
1. JavaScript envia peticion AJAX
          │
          ▼
2. RestController recibe JSON
          │
          ▼
3. Service procesa cambio de estado
          │
          ▼
4. Repository actualiza base de datos
          │
          ▼
5. RestController devuelve JSON
          │
          ▼
6. JavaScript actualiza interfaz
```

---

## 8. Configuracion Docker

### 8.1 Dockerfile (Multi-stage Build)

**Etapa 1 - Build**: Utiliza imagen Maven para compilar el proyecto y generar el archivo WAR.

**Etapa 2 - Runtime**: Utiliza imagen JRE ligera para ejecutar la aplicacion, reduciendo el tamano final de la imagen.

### 8.2 Docker Compose

Define dos servicios:
- **mysql**: Base de datos con volumen persistente
- **app**: Aplicacion Spring Boot dependiente de MySQL

El healthcheck asegura que la aplicacion espere a que MySQL este disponible antes de iniciar.
