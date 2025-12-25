<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - Kanban: ${proyecto.nombre}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <!-- jQuery y jQuery UI para drag & drop -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="https://code.jquery.com/ui/1.13.2/jquery-ui.min.js"></script>
    <link rel="stylesheet" href="https://code.jquery.com/ui/1.13.2/themes/base/jquery-ui.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/">proPlanner</a>
        </div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/proyectos">Proyectos</a></li>
            <li><a href="#" class="active">Kanban</a></li>
            <li>
                <a href="${pageContext.request.contextPath}/tareas/gantt/${proyecto.id}">
                    Gantt
                </a>
            </li>
        </ul>
    </nav>

    <main class="container container-fluid">
        <header class="page-header">
            <div>
                <h1>Tablero Kanban</h1>
                <p class="subtitle">Proyecto: ${proyecto.nombre}</p>
            </div>
            <div class="header-actions">
                <a href="${pageContext.request.contextPath}/tareas/nueva/${proyecto.id}"
                   class="btn btn-primary">+ Nueva Tarea</a>
                <a href="${pageContext.request.contextPath}/tareas/gantt/${proyecto.id}"
                   class="btn btn-secondary">Ver Gantt</a>
            </div>
        </header>

        <!-- Mensajes flash -->
        <c:if test="${not empty mensaje}">
            <div class="alert alert-success">${mensaje}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <!-- Tablero Kanban -->
        <div class="kanban-board">
            <!-- Columna TODO -->
            <div class="kanban-column" data-estado="TODO">
                <div class="kanban-column-header todo-header">
                    <h2>Por Hacer</h2>
                    <span class="task-count">${tareasTodo.size()}</span>
                </div>
                <div class="kanban-column-body" id="todo-column">
                    <c:forEach items="${tareasTodo}" var="tarea">
                        <div class="kanban-card" data-id="${tarea.id}">
                            <div class="card-header">
                                <span class="card-title">${tarea.nombre}</span>
                                <div class="card-menu">
                                    <a href="${pageContext.request.contextPath}/tareas/editar/${tarea.id}"
                                       class="card-action" title="Editar">E</a>
                                    <a href="${pageContext.request.contextPath}/tareas/eliminar/${tarea.id}"
                                       class="card-action delete"
                                       onclick="return confirm('¿Eliminar esta tarea?')"
                                       title="Eliminar">X</a>
                                </div>
                            </div>
                            <c:if test="${not empty tarea.descripcion}">
                                <p class="card-description">${tarea.descripcion}</p>
                            </c:if>
                            <div class="card-footer">
                                <c:if test="${not empty tarea.fechaInicioEst}">
                                    <span class="card-date">
                                        ${tarea.fechaInicioEst} - ${tarea.fechaFinEst}
                                    </span>
                                </c:if>
                                <span class="card-days">
                                    Est: ${tarea.diasEstimados}d
                                </span>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <!-- Columna DOING -->
            <div class="kanban-column" data-estado="DOING">
                <div class="kanban-column-header doing-header">
                    <h2>En Progreso</h2>
                    <span class="task-count">${tareasDoing.size()}</span>
                </div>
                <div class="kanban-column-body" id="doing-column">
                    <c:forEach items="${tareasDoing}" var="tarea">
                        <div class="kanban-card doing" data-id="${tarea.id}">
                            <div class="card-header">
                                <span class="card-title">${tarea.nombre}</span>
                                <div class="card-menu">
                                    <a href="${pageContext.request.contextPath}/tareas/editar/${tarea.id}"
                                       class="card-action" title="Editar">E</a>
                                    <a href="${pageContext.request.contextPath}/tareas/eliminar/${tarea.id}"
                                       class="card-action delete"
                                       onclick="return confirm('¿Eliminar esta tarea?')"
                                       title="Eliminar">X</a>
                                </div>
                            </div>
                            <c:if test="${not empty tarea.descripcion}">
                                <p class="card-description">${tarea.descripcion}</p>
                            </c:if>
                            <div class="card-footer">
                                <c:if test="${not empty tarea.fechaInicioReal}">
                                    <span class="card-date started">
                                        Iniciado: ${tarea.fechaInicioRealFormatted}
                                    </span>
                                </c:if>
                                <span class="card-days">
                                    Real: ${tarea.diasReales}d / Est: ${tarea.diasEstimados}d
                                </span>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <!-- Columna DONE -->
            <div class="kanban-column" data-estado="DONE">
                <div class="kanban-column-header done-header">
                    <h2>Completadas</h2>
                    <span class="task-count">${tareasDone.size()}</span>
                </div>
                <div class="kanban-column-body" id="done-column">
                    <c:forEach items="${tareasDone}" var="tarea">
                        <div class="kanban-card done ${tarea.diasReales > tarea.diasEstimados ? 'delayed' : 'on-time'}"
                             data-id="${tarea.id}">
                            <div class="card-header">
                                <span class="card-title">${tarea.nombre}</span>
                                <div class="card-menu">
                                    <a href="${pageContext.request.contextPath}/tareas/editar/${tarea.id}"
                                       class="card-action" title="Editar">E</a>
                                    <a href="${pageContext.request.contextPath}/tareas/eliminar/${tarea.id}"
                                       class="card-action delete"
                                       onclick="return confirm('¿Eliminar esta tarea?')"
                                       title="Eliminar">X</a>
                                </div>
                            </div>
                            <c:if test="${not empty tarea.descripcion}">
                                <p class="card-description">${tarea.descripcion}</p>
                            </c:if>
                            <div class="card-footer">
                                <c:if test="${not empty tarea.fechaFinReal}">
                                    <span class="card-date completed">
                                        Completado: ${tarea.fechaFinRealFormatted}
                                    </span>
                                </c:if>
                                <span class="card-days ${tarea.diasReales > tarea.diasEstimados ? 'delayed' : 'on-time'}">
                                    Real: ${tarea.diasReales}d / Est: ${tarea.diasEstimados}d
                                    <c:if test="${tarea.diasReales != tarea.diasEstimados}">
                                        <c:set var="diff" value="${tarea.diasReales - tarea.diasEstimados}"/>
                                        (${diff > 0 ? '+' : ''}${diff}d)
                                    </c:if>
                                </span>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- ID del proyecto para JavaScript -->
        <input type="hidden" id="proyectoId" value="${proyecto.id}"/>
    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>

    <script src="${pageContext.request.contextPath}/js/kanban.js"></script>
</body>
</html>
