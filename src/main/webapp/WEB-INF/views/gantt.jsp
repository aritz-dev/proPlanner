<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - Gantt: ${proyecto.nombre}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/">proPlanner</a>
        </div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/proyectos">Proyectos</a></li>
            <li>
                <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}">
                    Kanban
                </a>
            </li>
            <li><a href="#" class="active">Gantt</a></li>
        </ul>
    </nav>

    <main class="container container-fluid">
        <header class="page-header">
            <div>
                <h1>Diagrama de Gantt</h1>
                <p class="subtitle">Proyecto: ${proyecto.nombre}</p>
            </div>
            <div class="header-actions">
                <a href="${pageContext.request.contextPath}/tareas/nueva/${proyecto.id}"
                   class="btn btn-primary">+ Nueva Tarea</a>
                <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}"
                   class="btn btn-secondary">Ver Kanban</a>
            </div>
        </header>

        <!-- Leyenda -->
        <div class="gantt-legend">
            <div class="legend-item">
                <span class="legend-color legend-estimated"></span>
                <span>Tiempo Estimado</span>
            </div>
            <div class="legend-item">
                <span class="legend-color legend-real-ok"></span>
                <span>Tiempo Real (dentro de estimacion)</span>
            </div>
            <div class="legend-item">
                <span class="legend-color legend-real-delay"></span>
                <span>Tiempo Real (con retraso)</span>
            </div>
        </div>

        <!-- Controles de zoom -->
        <div class="gantt-controls">
            <label>Zoom:</label>
            <button id="zoomOut" class="btn btn-sm">-</button>
            <span id="zoomLevel">100%</span>
            <button id="zoomIn" class="btn btn-sm">+</button>
            <button id="zoomReset" class="btn btn-sm">Reset</button>
        </div>

        <!-- Gantt con HTML/CSS -->
        <div class="gantt-container">
            <c:choose>
                <c:when test="${empty tareas}">
                    <div class="gantt-empty">
                        <p>No hay tareas con fechas estimadas para mostrar</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="gantt-chart" id="ganttChart">
                        <!-- Header con fechas - generado por JS -->
                        <div class="gantt-header" id="ganttHeader">
                            <div class="gantt-header-label">TAREA</div>
                            <div class="gantt-header-dates" id="ganttDates"></div>
                        </div>

                        <!-- Filas de tareas -->
                        <div class="gantt-body" id="ganttBody">
                            <c:forEach items="${tareas}" var="tarea" varStatus="status">
                                <div class="gantt-row" data-tarea-id="${tarea.id}">
                                    <div class="gantt-row-label">
                                        <span class="gantt-task-name">${tarea.nombre}</span>
                                        <span class="gantt-task-status gantt-status-${tarea.estado.name().toLowerCase()}"></span>
                                    </div>
                                    <div class="gantt-row-bars"
                                         data-inicio-est="${tarea.fechaInicioEst}"
                                         data-fin-est="${tarea.fechaFinEst}"
                                         data-inicio-real="${tarea.fechaInicioRealStr}"
                                         data-fin-real="${tarea.fechaFinRealStr}"
                                         data-dias-est="${tarea.diasEstimados}"
                                         data-dias-real="${tarea.diasReales}">
                                        <!-- Barras generadas por JS -->
                                    </div>
                                </div>
                            </c:forEach>
                        </div>

                        <!-- Linea del dia actual -->
                        <div class="gantt-today-line" id="ganttTodayLine">
                            <span class="gantt-today-label">HOY</span>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Tabla resumen -->
        <section class="section">
            <h2>Resumen de Tareas</h2>
            <c:choose>
                <c:when test="${empty tareas}">
                    <div class="empty-state">
                        <p>No hay tareas con fechas estimadas definidas.</p>
                        <a href="${pageContext.request.contextPath}/tareas/nueva/${proyecto.id}"
                           class="btn btn-primary">Crear primera tarea</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Tarea</th>
                                    <th>Estado</th>
                                    <th>Inicio Est.</th>
                                    <th>Fin Est.</th>
                                    <th>Dias Est.</th>
                                    <th>Inicio Real</th>
                                    <th>Fin Real</th>
                                    <th>Dias Real</th>
                                    <th>Desviacion</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${tareas}" var="tarea">
                                    <tr class="${tarea.diasReales > tarea.diasEstimados ? 'row-delay' : ''}">
                                        <td><strong>${tarea.nombre}</strong></td>
                                        <td>
                                            <span class="badge badge-${tarea.estado.name().toLowerCase()}">
                                                ${tarea.estado.descripcion}
                                            </span>
                                        </td>
                                        <td>${tarea.fechaInicioEst}</td>
                                        <td>${tarea.fechaFinEst}</td>
                                        <td>${tarea.diasEstimados}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty tarea.fechaInicioReal}">
                                                    ${tarea.fechaInicioRealStr}
                                                </c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty tarea.fechaFinReal}">
                                                    ${tarea.fechaFinRealStr}
                                                </c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>${tarea.diasReales > 0 ? tarea.diasReales : '-'}</td>
                                        <td>
                                            <c:if test="${tarea.diasReales > 0}">
                                                <c:set var="desviacion" value="${tarea.diasReales - tarea.diasEstimados}"/>
                                                <span class="${desviacion > 0 ? 'text-danger' : 'text-success'}">
                                                    ${desviacion > 0 ? '+' : ''}${desviacion} dias
                                                </span>
                                            </c:if>
                                            <c:if test="${tarea.diasReales == 0}">-</c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>

    <script src="${pageContext.request.contextPath}/js/gantt.js"></script>
</body>
</html>
